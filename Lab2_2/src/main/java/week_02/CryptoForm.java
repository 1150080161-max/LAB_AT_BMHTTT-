package week_02;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.security.GeneralSecurityException;
import java.sql.SQLException;
import java.util.Arrays;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JPasswordField;
import javax.swing.SwingUtilities;

public class CryptoForm extends JFrame {
    protected final String algorithm;
    protected final JTextArea txt_plaintext = new JTextArea(5, 45);
    protected final JTextArea txt_ciphertext = new JTextArea(5, 45);
    protected final JTextField txt_key = new JTextField();
    protected final JTextField txt_iv = new JTextField();
    protected final JTextField txt_username = new JTextField("sinhvien01");
    protected final JPasswordField txt_password = new JPasswordField();
    protected final JTextField txt_ticket = new JTextField();
    protected final JLabel lbl_status = new JLabel("Sẵn sàng.");

    private String currentUser;
    private String currentTicket;

    public CryptoForm(String algorithm) {
        this.algorithm = algorithm;
        boolean usesLogin = algorithm.equals("AES");
        boolean usesCtr = algorithm.equals("AES-CTR");
        boolean usesTwofish = algorithm.equals("Twofish");

        setTitle("LAB 2 - " + algorithm);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        JLabel title = new JLabel("MẬT MÃ " + algorithm.toUpperCase());
        title.setFont(new Font("Arial", Font.BOLD, 25));
        root.add(title, BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        txt_plaintext.setLineWrap(true);
        txt_plaintext.setWrapStyleWord(true);
        txt_ciphertext.setLineWrap(true);
        txt_ciphertext.setWrapStyleWord(true);

        if (usesLogin) {
            addLoginControls(content);
        }

        content.add(new JLabel("Plaintext:"));
        content.add(new JScrollPane(txt_plaintext));
        content.add(Box.createVerticalStrut(8));
        content.add(new JLabel(keyLabel()));

        if (algorithm.equals("TripleDES")) {
            txt_key.setText("123456789012345678901234");
        } else if (algorithm.equals("RC4")) {
            txt_key.setText("Key");
        } else if (usesTwofish) {
            txt_key.setText("Twofish@2026");
        }

        JPanel keyPanel = new JPanel(new BorderLayout(8, 8));
        keyPanel.add(txt_key, BorderLayout.CENTER);
        if (usesCtr) {
            JButton generateKey = new JButton("Generate Key");
            generateKey.addActionListener(event -> {
                txt_key.setText(AESCTRCipher.newKey());
                lbl_status.setText("Đã sinh Key 256 bit.");
            });
            keyPanel.add(generateKey, BorderLayout.EAST);
        }
        keyPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        content.add(keyPanel);
        content.add(Box.createVerticalStrut(8));

        if (usesTwofish || usesCtr) {
            content.add(new JLabel(usesTwofish ? "IV (HEX):" : "Nonce (Base64):"));
            JPanel ivPanel = new JPanel(new BorderLayout(8, 8));
            JButton generateIv = new JButton(
                    usesTwofish ? "Generate IV" : "Generate Nonce");
            generateIv.addActionListener(event -> {
                txt_iv.setText(
                        usesTwofish
                                ? TwofishCipher.newIV()
                                : AESCTRCipher.newNonce());
                lbl_status.setText("Đã sinh giá trị ngẫu nhiên.");
            });
            ivPanel.add(txt_iv, BorderLayout.CENTER);
            ivPanel.add(generateIv, BorderLayout.EAST);
            ivPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
            content.add(ivPanel);
            content.add(Box.createVerticalStrut(8));
        }

        content.add(new JLabel(
                algorithm.equals("RC4")
                        ? "Ciphertext (HEX):"
                        : "Ciphertext (Base64):"));
        content.add(new JScrollPane(txt_ciphertext));

        JButton encrypt = new JButton("Encrypt");
        JButton decrypt = new JButton("Decrypt");
        JButton save = new JButton("Save File");
        JButton open = new JButton("Open File");
        JPanel buttons = new JPanel(new GridLayout(1, 4, 8, 8));
        buttons.add(encrypt);
        buttons.add(decrypt);
        buttons.add(save);
        buttons.add(open);

        JPanel bottom = new JPanel(new BorderLayout(5, 8));
        bottom.add(buttons, BorderLayout.NORTH);
        bottom.add(lbl_status, BorderLayout.SOUTH);
        root.add(content, BorderLayout.CENTER);
        root.add(bottom, BorderLayout.SOUTH);
        setContentPane(root);

        encrypt.addActionListener(event -> encrypt());
        decrypt.addActionListener(event -> decrypt());
        save.addActionListener(event -> saveFile());
        open.addActionListener(event -> openFile());

        setSize(850, usesLogin ? 720 : 580);
        setLocationRelativeTo(null);
    }

    private void addLoginControls(JPanel content) {
        JPanel login = new JPanel(new GridLayout(3, 2, 8, 8));
        login.setBorder(BorderFactory.createTitledBorder("ĐĂNG KÝ / ĐĂNG NHẬP"));
        login.add(new JLabel("Username:"));
        login.add(txt_username);
        login.add(new JLabel("Password tài khoản:"));
        login.add(txt_password);
        login.add(new JLabel("Ticket:"));
        login.add(txt_ticket);
        txt_ticket.setEditable(false);
        login.setMaximumSize(new Dimension(Integer.MAX_VALUE, 125));
        content.add(login);

        JPanel accountButtons = new JPanel();
        JButton sql = new JButton("Kết nối SQL Server");
        JButton register = new JButton("Register");
        JButton loginButton = new JButton("Login");
        accountButtons.add(sql);
        accountButtons.add(register);
        accountButtons.add(loginButton);
        content.add(accountButtons);

        sql.addActionListener(
                event -> new frm_KetNoiSQL().setVisible(true));
        register.addActionListener(event -> register());
        loginButton.addActionListener(event -> login());
    }

    private String keyLabel() {
        return switch (algorithm) {
            case "TripleDES" -> "Key (24 ký tự ASCII):";
            case "AES" -> "Key AES (mật khẩu mã hóa):";
            case "RC4" -> "Key (1 - 256 byte):";
            case "Twofish" -> "Key:";
            case "AES-CTR" -> "Key (Base64, 32 byte):";
            default -> "Key:";
        };
    }

    private void register() {
        char[] password = txt_password.getPassword();
        try {
            UserDao.register(txt_username.getText().trim(), password);
            lbl_status.setText("Register thành công!");
            JOptionPane.showMessageDialog(this, "Đăng ký tài khoản thành công!");
        } catch (IllegalArgumentException | SQLException error) {
            showError(error);
        } finally {
            Arrays.fill(password, '\0');
            txt_password.setText("");
        }
    }

    private void login() {
        char[] password = txt_password.getPassword();
        currentUser = null;
        currentTicket = null;
        txt_ticket.setText("");
        try {
            String username = txt_username.getText().trim();
            if (!UserDao.login(username, password)) {
                throw new IllegalArgumentException("Sai Username hoặc Password!");
            }
            currentUser = username;
            currentTicket = UserDao.newTicket();
            txt_ticket.setText(currentTicket);
            lbl_status.setText("Login thành công!");
            JOptionPane.showMessageDialog(this, "Đăng nhập thành công!");
        } catch (IllegalArgumentException | SQLException error) {
            showError(error);
        } finally {
            Arrays.fill(password, '\0');
            txt_password.setText("");
        }
    }

    private void requireLogin() {
        if (algorithm.equals("AES") && currentTicket == null) {
            throw new IllegalStateException(
                    "Hãy Login trước khi mã hóa hoặc giải mã!");
        }
    }

    private int cipherLength(String value) {
        return algorithm.equals("RC4")
                ? CipherUtil.fromHex(value).length
                : CipherUtil.fromB64(value).length;
    }

    private void encrypt() {
        try {
            requireLogin();
            String plaintext = txt_plaintext.getText();
            String key = txt_key.getText();
            if (plaintext.isEmpty()) {
                throw new IllegalArgumentException("Hãy nhập Plaintext!");
            }

            if (algorithm.equals("Twofish")) {
                txt_iv.setText(TwofishCipher.newIV());
            } else if (algorithm.equals("AES-CTR")) {
                txt_iv.setText(AESCTRCipher.newNonce());
            }

            String result = switch (algorithm) {
                case "TripleDES" -> TripleDESCipher.encrypt(plaintext, key);
                case "AES" -> AESCipher.encrypt(plaintext, key);
                case "RC4" -> RC4Cipher.encrypt(plaintext, key);
                case "Twofish" -> TwofishCipher.encrypt(
                        plaintext, key, txt_iv.getText());
                case "AES-CTR" -> AESCTRCipher.encrypt(
                        plaintext, key, txt_iv.getText());
                default -> throw new IllegalArgumentException(
                        "Thuật toán không hợp lệ!");
            };

            txt_ciphertext.setText(result);
            String history = HistoryDao.tryInsert(
                    algorithm,
                    "ENCRYPT",
                    currentUser,
                    CipherUtil.utf8(plaintext).length,
                    cipherLength(result));
            lbl_status.setText("Mã hóa thành công!" + history);
        } catch (GeneralSecurityException
                | IllegalArgumentException
                | IllegalStateException error) {
            showError(error);
        }
    }

    private void decrypt() {
        try {
            requireLogin();
            String ciphertext = txt_ciphertext.getText();
            String key = txt_key.getText();
            if (ciphertext.isBlank()) {
                throw new IllegalArgumentException("Hãy nhập Ciphertext!");
            }

            String result = switch (algorithm) {
                case "TripleDES" -> TripleDESCipher.decrypt(ciphertext, key);
                case "AES" -> AESCipher.decrypt(ciphertext, key);
                case "RC4" -> RC4Cipher.decrypt(ciphertext, key);
                case "Twofish" -> TwofishCipher.decrypt(
                        ciphertext, key, txt_iv.getText());
                case "AES-CTR" -> AESCTRCipher.decrypt(
                        ciphertext, key, txt_iv.getText());
                default -> throw new IllegalArgumentException(
                        "Thuật toán không hợp lệ!");
            };

            txt_plaintext.setText(result);
            String history = HistoryDao.tryInsert(
                    algorithm,
                    "DECRYPT",
                    currentUser,
                    cipherLength(ciphertext),
                    CipherUtil.utf8(result).length);
            lbl_status.setText("Giải mã thành công!" + history);
        } catch (GeneralSecurityException
                | IllegalArgumentException
                | IllegalStateException error) {
            showError(error);
        }
    }

    private void saveFile() {
        try {
            String ciphertext = txt_ciphertext.getText();
            if (ciphertext.isBlank()) {
                throw new IllegalArgumentException("Chưa có bản mã để lưu!");
            }
            String content = switch (algorithm) {
                case "Twofish" -> TwofishCipher.toFile(
                        txt_iv.getText(), ciphertext);
                case "AES-CTR" -> AESCTRCipher.toFile(
                        txt_iv.getText(), ciphertext);
                default -> ciphertext;
            };
            String path = FileTextIO.saveString(
                    this, content, algorithm + "_Ciphertext.txt");
            if (path != null) {
                lbl_status.setText("Đã lưu: " + path);
            }
        } catch (IllegalArgumentException error) {
            showError(error);
        }
    }

    private void openFile() {
        String content = FileTextIO.openString(this);
        if (content == null) {
            return;
        }
        try {
            if (algorithm.equals("Twofish")) {
                String[] data = TwofishCipher.fromFile(content);
                txt_iv.setText(data[0]);
                txt_ciphertext.setText(data[1]);
            } else if (algorithm.equals("AES-CTR")) {
                String[] data = AESCTRCipher.fromFile(content);
                txt_iv.setText(data[0]);
                txt_ciphertext.setText(data[1]);
            } else {
                txt_ciphertext.setText(content.trim());
            }
            lbl_status.setText("Đã mở bản mã từ file.");
        } catch (IllegalArgumentException error) {
            showError(error);
        }
    }

    private void showError(Exception error) {
        String message = error.getMessage() == null
                ? error.getClass().getSimpleName()
                : error.getMessage();
        JOptionPane.showMessageDialog(
                this, message, "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}
