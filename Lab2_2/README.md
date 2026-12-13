# 🔐 LAB 2 – MÃ HÓA ĐỐI XỨNG HIỆN ĐẠI

![Java](https://img.shields.io/badge/Java-17-orange)
![Python](https://img.shields.io/badge/Python-3.10+-blue)
![SQL Server](https://img.shields.io/badge/Database-SQL%20Server-red)
![Maven](https://img.shields.io/badge/Build-Maven-green)
![Status](https://img.shields.io/badge/Status-Completed-brightgreen)

## 📖 1. Giới thiệu

Đây là project thực hành LAB 2 thuộc học phần **An toàn và Bảo mật Hệ thống Thông tin**, tập trung nghiên cứu và triển khai các thuật toán mã hóa đối xứng bằng Java và Python.

Ứng dụng được xây dựng với giao diện Java Swing và Python Tkinter, kết hợp SQL Server để quản lý tài khoản người dùng và lưu trữ lịch sử mã hóa, giải mã.

Project được phát triển trên Visual Studio Code, sử dụng Maven để quản lý thư viện và biên dịch chương trình.

## 🎯 2. Mục tiêu

- Tìm hiểu nguyên lý hoạt động của các thuật toán mã hóa đối xứng.
- Triển khai các thuật toán DES, TripleDES, AES, RC4 và Twofish.
- Tìm hiểu các chế độ hoạt động CBC, GCM và CTR.
- Thực hành sinh khóa, Salt, IV và Nonce ngẫu nhiên.
- Xây dựng giao diện mã hóa và giải mã dữ liệu.
- Xây dựng chức năng đăng ký, đăng nhập và cấp Ticket.
- Kết nối Java với SQL Server thông qua JDBC.
- Lưu trữ và quản lý lịch sử mã hóa, giải mã.
- Kiểm thử tính chính xác và khả năng xử lý dữ liệu của từng thuật toán.

## 🛠️ 3. Công nghệ sử dụng

| Công nghệ | Mục đích |
|---|---|
| Java 17+ | Xây dựng ứng dụng chính |
| Java Swing | Thiết kế giao diện desktop |
| Python 3.10+ | Triển khai AES-CBC |
| Tkinter | Xây dựng giao diện Python |
| Maven | Quản lý thư viện và build project |
| SQL Server | Quản lý tài khoản và lịch sử |
| JDBC | Kết nối Java với cơ sở dữ liệu |
| Bouncy Castle | Hỗ trợ thuật toán Twofish |
| Python Cryptography | Thực hiện mã hóa AES-CBC |
| Visual Studio Code | Môi trường phát triển |
| Git & GitHub | Quản lý mã nguồn |

## 🔑 4. Các thuật toán được triển khai

| STT | Thuật toán | Chế độ | Độ dài khóa |
|---|---|---|---|
| 1 | DES | CBC | 64 bit (56 bit hiệu dụng) |
| 2 | TripleDES | CBC | 192 bit biểu diễn |
| 3 | AES | GCM | 256 bit |
| 4 | RC4 | Stream Cipher | 1–256 byte |
| 5 | Twofish | CBC | 256 bit |
| 6 | AES | CTR | 256 bit |
| 7 | AES Python | CBC | 256 bit |

### 4.1. DES

- Sử dụng DES/CBC/PKCS5Padding.
- Khóa đầu vào có độ dài 8 byte.
- Sinh IV ngẫu nhiên 8 byte.
- Hiển thị bản mã dưới dạng Base64.
- Hỗ trợ mã hóa, giải mã, lưu và mở tệp.

### 4.2. TripleDES

- Sử dụng DESede/CBC/PKCS5Padding.
- Khóa đầu vào có độ dài 24 byte.
- Sinh IV ngẫu nhiên cho mỗi lần mã hóa.
- Kiểm tra và xử lý khóa không hợp lệ.

### 4.3. AES-GCM

- Sử dụng AES-256/GCM/NoPadding.
- Dẫn xuất khóa bằng PBKDF2-HMAC-SHA256.
- Sử dụng Salt 16 byte và Nonce 12 byte.
- Authentication Tag có độ dài 128 bit.
- Hỗ trợ xác thực tính toàn vẹn của dữ liệu.
- Tích hợp Register, Login và Ticket.
- Lưu lịch sử thao tác theo tài khoản người dùng.

### 4.4. RC4

- Triển khai thuật toán KSA và PRGA.
- Sử dụng phép toán XOR trong mã hóa và giải mã.
- Hiển thị bản mã dưới dạng HEX.
- Kiểm thử bằng Known Test Vector.

### 4.5. Twofish

- Sử dụng thư viện Bouncy Castle.
- Sử dụng chế độ CBC và PKCS7Padding.
- Khóa 256 bit được tạo từ SHA-256.
- IV ngẫu nhiên có độ dài 128 bit.
- Hỗ trợ lưu và khôi phục IV cùng bản mã.

### 4.6. AES-CTR bằng Java

- Sử dụng AES/CTR/NoPadding.
- Sinh khóa ngẫu nhiên 256 bit.
- Sinh Nonce ngẫu nhiên 96 bit.
- Hỗ trợ mã hóa văn bản dài hơn 1.000 ký tự.
- Không yêu cầu Padding.
- Lưu Nonce và bản mã vào tệp văn bản.

### 4.7. AES-CBC bằng Python

- Sử dụng thư viện Cryptography.
- Giao diện được xây dựng bằng Tkinter.
- Sử dụng khóa AES 256 bit.
- IV ngẫu nhiên 128 bit.
- Sử dụng PKCS7Padding.
- Hỗ trợ Encrypt, Decrypt, Save File và Open File.
- Tích hợp chức năng kiểm thử tự động.

## 📁 5. Cấu trúc thư mục

```text
lab2_2/
│
├── src/
│   └── main/
│       └── java/
│           └── week_02/
│               ├── CipherUtil.java
│               ├── FileTextIO.java
│               ├── CryptoForm.java
│               │
│               ├── DESCipher.java
│               ├── TripleDESCipher.java
│               ├── AESCipher.java
│               ├── RC4Cipher.java
│               ├── TwofishCipher.java
│               ├── AESCTRCipher.java
│               │
│               ├── DbConfig.java
│               ├── HistoryDao.java
│               ├── UserDao.java
│               │
│               ├── frm_Menu.java
│               ├── frm_DES.java
│               ├── frm_TripleDES.java
│               ├── frm_AES.java
│               ├── frm_RC4.java
│               ├── frm_Twofish.java
│               ├── frm_AES_CTR.java
│               ├── frm_KetNoiSQL.java
│               └── frm_LichSu.java
│
├── python/
│   └── aes_cbc_gui.py
│
├── sql/
│   ├── 01_Tao_CSDL.sql
│   ├── 02_Tao_Tai_Khoan_SQL.sql
│   └── 03_KiemTra_CSDL.sql
│
├── pom.xml
├── .gitignore
└── README.md
```

## ⚙️ 6. Yêu cầu môi trường

Trước khi chạy chương trình, cần cài đặt:

- Java Development Kit 17 hoặc mới hơn.
- Apache Maven.
- Python 3.10 hoặc mới hơn.
- Microsoft SQL Server.
- Visual Studio Code.
- Extension Pack for Java.
- SQL Server (mssql) Extension.
- Python Extension.

Kiểm tra môi trường:

```bash
java -version
mvn -version
py --version
```

## 🗄️ 7. Cấu hình cơ sở dữ liệu

### 7.1. Thông tin kết nối

| Thông số | Giá trị |
|---|---|
| Database | LAB2_MaHoaHienDai |
| Server | 127.0.0.1 |
| TCP Port | 14333 |
| Authentication | SQL Server Authentication |
| Username | lab2_app |
| Password | Tự cấu hình |

### 7.2. Khởi tạo cơ sở dữ liệu

Thực thi lần lượt các tệp SQL trong thư mục `sql`:

```text
01_Tao_CSDL.sql
02_Tao_Tai_Khoan_SQL.sql
03_KiemTra_CSDL.sql
```

Cấu hình TCP/IP cho SQL Server và bảo đảm dịch vụ đang lắng nghe trên cổng 14333.

Kiểm tra cổng kết nối trên Windows:

```cmd
netstat -ano | findstr :14333
```

### 7.3. Các bảng dữ liệu

**Bảng app_users**

Lưu trữ thông tin tài khoản người dùng.

| Column | Description |
|---|---|
| user_id | Mã người dùng |
| username | Tên đăng nhập |
| salt | Salt ngẫu nhiên |
| password_hash | Giá trị băm mật khẩu |
| created_at | Thời gian tạo tài khoản |

**Bảng crypto_history**

Lưu trữ lịch sử thực hiện mã hóa và giải mã.

| Column | Description |
|---|---|
| history_id | Mã lịch sử |
| algorithm | Thuật toán sử dụng |
| operation | Thao tác ENCRYPT hoặc DECRYPT |
| app_username | Tài khoản thực hiện |
| input_length | Độ dài dữ liệu đầu vào |
| output_length | Độ dài dữ liệu đầu ra |
| created_at | Thời gian thực hiện |

Mật khẩu người dùng không được lưu trực tiếp dưới dạng Plaintext.

## 🚀 8. Hướng dẫn chạy chương trình

### 8.1. Build project Java

Mở Terminal tại thư mục gốc của project:

```bash
mvn clean package
```

### 8.2. Khởi động ứng dụng Java

```bash
mvn exec:java
```

Menu chính cung cấp các chức năng:

- 2.1 DES
- 2.2 TripleDES
- 2.3 AES + Login
- 2.4 RC4
- 2.5 Twofish
- 2.6 AES-CTR
- Kết nối SQL Server
- Xem lịch sử
- Thoát chương trình

### 8.3. Chạy ứng dụng Python

Cài đặt thư viện cần thiết:

```bash
py -m pip install cryptography
```

Chạy kiểm thử tự động:

```bash
py python/aes_cbc_gui.py --self-test
```

Khởi động giao diện:

```bash
py python/aes_cbc_gui.py
```

## 🧪 9. Kiểm thử chương trình

### 9.1. RC4 Known Test Vector

```text
Plaintext : Plaintext
Key       : Key
Ciphertext: BBF316E8D940AF0AD3
```

Kết quả mã hóa trùng khớp với bộ dữ liệu kiểm thử chuẩn.

### 9.2. Dữ liệu kiểm thử chung

```text
Plaintext: Xin chào Lab 2 - Mã hóa hiện đại!
```

Các thuật toán được kiểm thử với văn bản tiếng Việt, khóa hợp lệ, khóa không hợp lệ và chức năng mã hóa, giải mã.

### 9.3. Kết quả kiểm thử

| Test Case | Status |
|---|---|
| Maven Build | ✅ Passed |
| DES Encrypt/Decrypt | ✅ Passed |
| TripleDES Encrypt/Decrypt | ✅ Passed |
| AES-GCM Encrypt/Decrypt | ✅ Passed |
| RC4 Known Test Vector | ✅ Passed |
| Twofish Encrypt/Decrypt | ✅ Passed |
| AES-CTR Encrypt/Decrypt | ✅ Passed |
| Python AES-CBC Self-test | ✅ Passed |
| JDBC Connection | ✅ Passed |
| Register/Login | ✅ Passed |
| Crypto History DAO | ✅ Passed |

## 📸 10. Hình ảnh chương trình

Các hình ảnh thực nghiệm có thể được bổ sung để minh họa:

- Giao diện menu chính.
- Giao diện DES và TripleDES.
- Giao diện AES Register/Login.
- Kết quả cấp Ticket.
- Kết quả kiểm thử RC4.
- Giao diện Twofish.
- Giao diện AES-CTR.
- Giao diện AES-CBC Python.
- Kết quả kết nối SQL Server.
- Lịch sử mã hóa và giải mã.

## 🛡️ 11. Các cơ chế bảo mật

- Sử dụng SecureRandom để sinh dữ liệu ngẫu nhiên trong Java.
- Sử dụng nguồn ngẫu nhiên của hệ điều hành trong Python.
- Sử dụng PBKDF2 kết hợp Salt để xử lý mật khẩu.
- Không lưu mật khẩu người dùng dưới dạng văn bản thuần túy.
- Không lưu khóa mã hóa chung với tệp bản mã.
- Sinh IV và Nonce mới cho mỗi lần mã hóa ở các chế độ phù hợp.
- Kiểm tra tính toàn vẹn dữ liệu bằng AES-GCM.
- Kiểm tra dữ liệu đầu vào và xử lý ngoại lệ.
- Kiểm soát chức năng AES thông qua trạng thái đăng nhập.

## ⚠️ 12. Lưu ý bảo mật

Project được xây dựng phục vụ mục đích học tập và nghiên cứu.

DES, TripleDES và RC4 là các thuật toán đã lỗi thời, không được khuyến nghị sử dụng trong các hệ thống bảo mật hiện đại.

Các chế độ CBC và CTR không tự cung cấp cơ chế xác thực tính toàn vẹn của bản mã.

Không tái sử dụng cùng một cặp khóa và Nonce trong chế độ CTR.

Không đưa mật khẩu SQL Server, khóa mã hóa thực tế hoặc thông tin xác thực cá nhân lên GitHub.

Trong các ứng dụng thực tế, nên ưu tiên các thuật toán mã hóa có xác thực như AES-GCM và sử dụng cơ chế quản lý khóa phù hợp.

## 📚 13. Tài liệu tham khảo

- Java Cryptography Architecture: https://docs.oracle.com/en/java/
- Bouncy Castle: https://www.bouncycastle.org/
- Python Cryptography: https://cryptography.io/
- Microsoft SQL Server: https://learn.microsoft.com/sql/
- Apache Maven: https://maven.apache.org/
- NIST Cryptographic Standards: https://csrc.nist.gov/
- Tài liệu hướng dẫn LAB 2 – Mã hóa đối xứng hiện đại.

## 🏁 14. Kết luận

Project đã triển khai các thuật toán mã hóa đối xứng từ cơ bản đến nâng cao, kết hợp giao diện desktop, xác thực người dùng và cơ sở dữ liệu SQL Server.

Thông qua bài thực hành, sinh viên củng cố kiến thức về mật mã học, lập trình Java, Python, quản lý cơ sở dữ liệu và xây dựng ứng dụng có tích hợp các cơ chế bảo mật thông tin.

---

⭐ **LAB 2 – Modern Symmetric Encryption**

🎓 Information Technology – Information Security

💻 Developed with Java, Python and SQL Server.
