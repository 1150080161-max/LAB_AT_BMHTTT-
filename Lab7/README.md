# LAB 7 – XÂY DỰNG CHÍNH SÁCH WEB PROTECTION

**Họ và tên:** Phạm Nguyễn Anh Toàn
**MSSV:** 1150080161  
**Lớp:** THMT 
**Môn:** Thực hành An toàn Hệ thống Thông tin  

---

## 1. Mục tiêu bài thực hành

Xây dựng mô hình Web Protection trong đó:

- **pfSense** làm firewall/gateway, kiểm soát luồng mạng.
- **WEB-PROXY Ubuntu Server** chạy Squid và E2Guardian.
- Client-A/B muốn truy cập Web phải đi qua proxy.
- pfSense chặn truy cập Web trực tiếp TCP/80 và TCP/443 từ client.
- E2Guardian thực hiện lọc nội dung theo blacklist/whitelist.
- Theo dõi log truy cập và log lọc nội dung.
- Cài đặt ClamAV để hỗ trợ quét nội dung tải xuống.

---

## 2. Mô hình sử dụng

### pfSense

- WAN: `192.168.250.129/24` (DHCP)
- LAN: `10.6.0.1/24`
- MGMT: `192.168.56.254/24`
- DMZ: `172.16.6.1/24`

WebGUI pfSense:

```text
https://192.168.56.254
```

### Các máy trong LAB

| Máy | IP | Vai trò |
|---|---|---|
| DC01 | `10.6.0.10/24` | Active Directory + DNS |
| Client-A | `10.6.0.21/24` | Máy kiểm thử A |
| Client-B | `10.6.0.22/24` | Máy kiểm thử B |
| WEB-PROXY | `10.6.0.30/24` | Squid + E2Guardian + ClamAV |
| DMZ-WEB | `172.16.6.10/24` | Web server Nginx |
| DMZ-WEB phụ | `.20`, `.30`, `.40` | Website mô phỏng |

Gateway LAN:

```text
10.6.0.1
```

DNS:

```text
10.6.0.10
```

---

## 3. Phần kế thừa từ LAB 6

Mô hình LAB 7 dùng lại các thành phần đã cấu hình ở LAB 6:

- pfSense với 4 interface WAN, MGMT, LAN, DMZ.
- DC01 chạy AD DS và DNS.
- Client-A: `10.6.0.21`.
- Client-B: `10.6.0.22`.
- DMZ-WEB chạy Nginx.
- Alias pfSense:
  - `CLIENT_A`
  - `CLIENT_B`
  - `POLICY_CLIENTS`
  - `GENERAL_SITE`
  - `JOB_SITE`
  - `SOCIAL_SITE`
  - `RESTRICTED_SITE`
  - `WEB_PORTS`
- Schedule:
  - `LUNCH_WINDOW`
  - `WORK_HOURS`
  - `TEST_NOW`

---

## 4. Chuẩn bị máy WEB-PROXY

Tạo máy Ubuntu Server riêng tên:

```text
WEB-PROXY
```

IP sử dụng:

```text
10.6.0.30/24
```

Gateway:

```text
10.6.0.1
```

DNS:

```text
10.6.0.10
```

Mục đích: tách Web Proxy khỏi pfSense. pfSense chỉ làm firewall/gateway, còn proxy xử lý Web ở tầng ứng dụng.

---

## 5. Cài Squid

Squid được dùng làm proxy chuyển tiếp.

Kiểm tra dịch vụ:

```bash
systemctl status squid
```

Proxy Squid hoạt động tại:

```text
127.0.0.1:3128
```

Trong mô hình, client không truy cập trực tiếp Squid mà đi qua E2Guardian trước.

Luồng:

```text
Client -> E2Guardian:8080 -> Squid:3128 -> Internet
```

Log Squid:

```bash
sudo tail -f /var/log/squid/access.log
```

Trong log đã quan sát được các kết nối Web của Client-A `10.6.0.21`, ví dụ các request HTTPS/CONNECT tới Bing, Microsoft, SharePoint...

---

## 6. Cài E2Guardian

Cài E2Guardian:

```bash
sudo apt install e2guardian -y
```

Trong lúc cài đặt gặp tình trạng khóa APT do:

```text
unattended-upgrade
```

Kiểm tra tiến trình bằng:

```bash
ps -p 1735 -o pid,etime,cmd
```

Sau khi quá trình tự động cập nhật kết thúc, chạy lại cài đặt và cài thành công.

Kiểm tra E2Guardian:

```bash
systemctl status e2guardian
```

Kết quả:

```text
Active: active (running)
```

E2Guardian lắng nghe:

```text
0.0.0.0:8080
0.0.0.0:8443
```

Kiểm tra bằng:

```bash
sudo ss -lntp | grep e2guardian
```

---

## 7. Cấu hình E2Guardian nối tới Squid

File cấu hình chính:

```text
/etc/e2guardian/e2guardian.conf
```

Cấu hình upstream proxy:

```text
proxyip = 127.0.0.1
proxyport = 3128
```

Sau đó restart:

```bash
sudo systemctl restart e2guardian
```

Kiểm tra:

```bash
systemctl status e2guardian
```

Kết quả E2Guardian vẫn:

```text
active (running)
```

---

## 8. Kiểm thử proxy từ Client-A

Trên Client-A cấu hình proxy trình duyệt:

```text
10.6.0.30:8080
```

Kiểm thử:

```text
http://example.com
```

Khi proxy hoạt động, Client-A truy cập Web thành công.

Trong log E2Guardian/Squid xuất hiện IP:

```text
10.6.0.21
```

Điều này chứng minh request của Client-A đã đi qua WEB-PROXY.

---

## 9. Hard Block bằng E2Guardian

File blacklist:

```text
/etc/e2guardian/lists/bannedsitelist
```

Thêm:

```text
example.com
```

Không thêm `http://` và không thêm `www.`.

Sau khi lưu:

```bash
sudo systemctl restart e2guardian
```

Từ Client-A truy cập:

```text
http://example.com
```

Kết quả E2Guardian hiển thị:

```text
E2Guardian - Access Denied
Category: Banned Sites
Blocked site: example.com
IP: 10.6.0.21
```

### Kết luận

Hard block hoạt động đúng: domain nằm trong `bannedsitelist` bị chặn.

---

## 10. Whitelist / Exception

File whitelist:

```text
/etc/e2guardian/lists/exceptionsitelist
```

Thêm:

```text
example.com
```

Sau khi restart E2Guardian:

```bash
sudo systemctl restart e2guardian
```

Kiểm tra lại từ Client-A.

Kết quả:

```text
example.com
```

truy cập được bình thường.

### Kết luận

Exception/whitelist có ưu tiên cho phép truy cập domain đã khai báo.

---

## 11. pfSense ép Client đi qua WEB-PROXY

Trên pfSense tạo rule cho phép client truy cập E2Guardian.

Rule:

```text
Action: Pass
Interface: LAN
Protocol: TCP
Source: POLICY_CLIENTS
Destination: 10.6.0.30
Destination Port: 8080
Description: Allow clients to WEB-PROXY 8080
```

Rule này được đặt ở vị trí cao trong ruleset.

---

## 12. Rule cho WEB-PROXY truy cập Internet

Rule:

```text
Action: Pass
Interface: LAN
Protocol: IPv4 *
Source: 10.6.0.30
Destination: Any
Description: Allow WEB-PROXY outbound
```

WEB-PROXY được phép tạo kết nối ra ngoài để Squid/E2Guardian truy cập Web thay cho client.

---

## 13. Chặn truy cập Web trực tiếp

Tạo rule pfSense:

```text
Action: Block
Interface: LAN
Protocol: TCP
Source: POLICY_CLIENTS
Destination: Any
Destination Port: WEB_PORTS
Description: Block direct web access
```

`WEB_PORTS` gồm:

```text
80
443
```

Thứ tự rule quan trọng:

```text
1. Allow clients to WEB-PROXY 8080
2. Block direct web access
3. Allow WEB-PROXY outbound
```

Mục tiêu: Client-A/B chỉ được Web qua proxy, không được bỏ proxy để truy cập trực tiếp TCP/80 hoặc TCP/443.

---

## 14. Kiểm thử chống bypass

### Khi bật proxy

Proxy:

```text
10.6.0.30:8080
```

Truy cập:

```text
http://neverssl.com
```

Kết quả:

```text
Truy cập thành công
```

### Khi tắt proxy

Trình duyệt thử truy cập Web trực tiếp.

Kết quả:

```text
ERR_CONNECTION_TIMED_OUT
```

### Kết luận

Rule pfSense đã chặn truy cập Web trực tiếp, buộc client phải sử dụng WEB-PROXY.

---

## 15. Log E2Guardian

Log:

```text
/var/log/e2guardian/access.log
```

Lệnh:

```bash
sudo tail -n 30 /var/log/e2guardian/access.log
```

Đã quan sát được:

- IP Client-A `10.6.0.21`.
- Request HTTP/HTTPS.
- `CONNECT 200`.
- Các dòng:

```text
*SCANNED*
*DENIED*
Access denied
Content scanning
```

### Kết luận

E2Guardian đang xử lý request và ghi lại log lọc nội dung.

---

## 16. Cài ClamAV

Trong quá trình cài E2Guardian, hệ thống đã cài các package:

```text
clamav
clamav-base
clamav-daemon
clamav-freshclam
libclamav12
```

Database nằm tại:

```text
/var/lib/clamav
```

Đã có:

```text
main.cvd
daily.cvd
bytecode.cvd
```

Kiểm tra phiên bản:

```bash
clamscan --version
```

Kết quả:

```text
ClamAV 1.5.4/28160
```

---

## 17. Khởi động ClamAV daemon

Ban đầu:

```bash
systemctl status clamav-daemon
```

hiển thị trạng thái không chạy.

Sau khi database sẵn sàng:

```bash
sudo systemctl restart clamav-daemon
```

Kiểm tra lại:

```bash
systemctl status clamav-daemon
```

Kết quả:

```text
Active: active (running)
```

---

## 18. Bật ClamAV Content Scanner trong E2Guardian

Trong:

```text
/etc/e2guardian/e2guardian.conf
```

tìm phần:

```text
Content Scanners
```

Dòng ban đầu:

```text
#contentscanner = '/etc/e2guardian/contentscanners/clamdscan.conf'
```

Bỏ dấu `#`:

```text
contentscanner = '/etc/e2guardian/contentscanners/clamdscan.conf'
```

File plugin:

```text
/etc/e2guardian/contentscanners/clamdscan.conf
```

ClamAV socket:

```text
/run/clamav/clamd.ctl
```

Restart:

```bash
sudo systemctl restart e2guardian
```

Kiểm tra:

```bash
systemctl status e2guardian
```

Kết quả:

```text
Active: active (running)
```

### Kết luận

E2Guardian đã được cấu hình sử dụng plugin ClamAV.

---

## 19. Kiểm thử EICAR

Đã thử tạo tệp kiểm thử EICAR tại:

```text
/tmp/eicar.com
```

Kiểm tra bằng:

```bash
clamscan /tmp/eicar.com
```

và:

```bash
clamdscan /tmp/eicar.com
```

Kết quả hiện tại:

```text
/tmp/eicar.com: OK
Infected files: 0
```

### Trạng thái

Phần **EICAR detection chưa PASS**.

Do thời gian thực hành có hạn nên không ghi kết quả này là thành công.

Trong báo cáo có thể ghi:

> Đã cài đặt ClamAV, khởi động `clamav-daemon` và tích hợp `clamdscan` vào E2Guardian. Tuy nhiên phép thử phát hiện tệp EICAR chưa hoàn tất trong thời gian thực hành.

---

## 20. Các lệnh kiểm tra quan trọng

### E2Guardian

```bash
systemctl status e2guardian
```

```bash
sudo ss -lntp | grep e2guardian
```

```bash
sudo tail -n 30 /var/log/e2guardian/access.log
```

### Squid

```bash
systemctl status squid
```

```bash
sudo tail -f /var/log/squid/access.log
```

### ClamAV

```bash
systemctl status clamav-daemon
```

```bash
clamscan --version
```

```bash
clamscan /tmp/eicar.com
```

```bash
clamdscan /tmp/eicar.com
```

---

## 21. Các ảnh nên đưa vào báo cáo Word

1. Topology/VM của LAB 7.
2. IP WEB-PROXY `10.6.0.30`.
3. Squid `active (running)`.
4. E2Guardian `active (running)`.
5. E2Guardian lắng nghe port `8080`.
6. pfSense rule `Allow clients to WEB-PROXY 8080`.
7. pfSense rule `Allow WEB-PROXY outbound`.
8. pfSense rule `Block direct web access`.
9. Client-A truy cập Web khi bật proxy.
10. Client-A bị timeout khi tắt proxy.
11. Trang `E2Guardian - Access Denied` khi block `example.com`.
12. `example.com` truy cập lại được sau khi whitelist.
13. Cấu hình `contentscanner = ...clamdscan.conf`.
14. E2Guardian chạy lại thành công sau khi bật ClamAV.
15. Log E2Guardian có IP `10.6.0.21` và các dòng `SCANNED/DENIED`.

---

## 22. Kết quả hiện tại

| Hạng mục | Trạng thái |
|---|---|
| WEB-PROXY Ubuntu | PASS |
| Squid | PASS |
| E2Guardian | PASS |
| Client đi qua proxy | PASS |
| Hard block domain | PASS |
| Whitelist / exception | PASS |
| pfSense allow proxy 8080 | PASS |
| pfSense block direct Web | PASS |
| Bật proxy truy cập Web | PASS |
| Tắt proxy bị chặn | PASS |
| Log Squid | PASS |
| Log E2Guardian | PASS |
| ClamAV daemon | PASS |
| E2Guardian tích hợp clamdscan | PASS |
| EICAR detection | CHƯA PASS |

---

## 23. Kết luận

LAB 7 đã xây dựng được mô hình Web Protection tách thành hai lớp:

```text
Client
   |
   v
pfSense Firewall
   |
   v
E2Guardian :8080
   |
   v
Squid :3128
   |
   v
Internet
```

pfSense chịu trách nhiệm kiểm soát luồng và ngăn client bỏ qua proxy. E2Guardian thực hiện lọc Web ở tầng ứng dụng, hỗ trợ blacklist, whitelist và ghi log. Squid đảm nhiệm chức năng proxy chuyển tiếp.

Kết quả kiểm thử đã chứng minh:

- Client có thể truy cập Web thông qua proxy.
- Domain blacklist bị E2Guardian chặn.
- Domain whitelist được truy cập lại.
- Client tắt proxy thì truy cập Web trực tiếp bị pfSense chặn.
- WEB-PROXY vẫn có thể truy cập Internet.
- E2Guardian ghi nhận request của Client-A.
- ClamAV đã được cài, daemon hoạt động và plugin đã được bật trong E2Guardian.

Phần kiểm thử EICAR chưa xác nhận detection nên không ghi là PASS.

---

## 24. File nộp

Theo yêu cầu bài LAB 7:

```text
[Mã lớp]-Lab7_MSSV-HoTen.docx
```

Ví dụ:

```text
TTMT-Lab7_1150070016-LeQuocHuy.docx
```

Backup pfSense chỉ nộp nếu giảng viên yêu cầu.

Không nộp private key CA.
