package week_02;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.security.GeneralSecurityException;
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
import javax.swing.SwingUtilities;

public class frm_DES extends JFrame {
    private final JTextArea txt_plaintext = new JTextArea(5, 40);
    private final JTextArea txt_ciphertext = new JTextArea(5, 40);
    private final JTextField txt_key = new JTextField("12345678");
    private final JLabel lbl_status = new JLabel("Sẵn sàng.");

    public frm_DES() {
        setTitle("LAB 2.1 - Mật mã DES");
        setSize(750, 530);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel title = new JLabel("MẬT MÃ DES");
        title.setFont(new Font("Arial", Font.BOLD, 25));
        root.add(title, BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        txt_plaintext.setLineWrap(true);
        txt_ciphertext.setLineWrap(true);
        txt_plaintext.setWrapStyleWord(true);
        txt_ciphertext.setWrapStyleWord(true);
        content.add(new JLabel("Plaintext:"));
        content.add(new JScrollPane(txt_plaintext));
        content.add(Box.createVerticalStrut(10));
        content.add(new JLabel("Key (8 ký tự ASCII):"));
        content.add(txt_key);
        content.add(Box.createVerticalStrut(10));
        content.add(new JLabel("Ciphertext (Base64):"));
        content.add(new JScrollPane(txt_ciphertext));

        JButton btn_encrypt = new JButton("Encrypt");
        JButton btn_decrypt = new JButton("Decrypt");
        JButton btn_save = new JButton("Save File");
        JButton btn_open = new JButton("Open File");
        JPanel buttons = new JPanel(new GridLayout(1, 4, 8, 8));
        buttons.add(btn_encrypt);
        buttons.add(btn_decrypt);
        buttons.add(btn_save);
        buttons.add(btn_open);

        JPanel bottom = new JPanel(new BorderLayout(5, 5));
        bottom.add(buttons, BorderLayout.NORTH);
        bottom.add(lbl_status, BorderLayout.SOUTH);
        root.add(content, BorderLayout.CENTER);
        root.add(bottom, BorderLayout.SOUTH);
        setContentPane(root);

        btn_encrypt.addActionListener(event -> encrypt());
        btn_decrypt.addActionListener(event -> decrypt());
        btn_save.addActionListener(event -> {
            String path = FileTextIO.saveText(
                    this, txt_ciphertext, "DES_Ciphertext.txt");
            if (path != null) {
                lbl_status.setText("Đã lưu: " + path);
            }
        });
        btn_open.addActionListener(event -> {
            String path = FileTextIO.openText(this, txt_ciphertext);
            if (path != null) {
                lbl_status.setText("Đã mở: " + path);
            }
        });
    }

    private void encrypt() {
        try {
            String plaintext = txt_plaintext.getText();
            String result = DESCipher.encrypt(plaintext, txt_key.getText());
            txt_ciphertext.setText(result);
            String history = HistoryDao.tryInsert(
                    "DES",
                    "ENCRYPT",
                    null,
                    CipherUtil.utf8(plaintext).length,
                    CipherUtil.fromB64(result).length);
            lbl_status.setText("Mã hóa thành công!" + history);
        } catch (GeneralSecurityException | IllegalArgumentException e) {
            showError(e);
        }
    }

    private void decrypt() {
        try {
            String ciphertext = txt_ciphertext.getText();
            String result = DESCipher.decrypt(ciphertext, txt_key.getText());
            txt_plaintext.setText(result);
            String history = HistoryDao.tryInsert(
                    "DES",
                    "DECRYPT",
                    null,
                    CipherUtil.fromB64(ciphertext).length,
                    CipherUtil.utf8(result).length);
            lbl_status.setText("Giải mã thành công!" + history);
        } catch (GeneralSecurityException | IllegalArgumentException e) {
            showError(e);
        }
    }

    private void showError(Exception error) {
        String message = error.getMessage() == null
                ? error.getClass().getSimpleName()
                : error.getMessage();
        JOptionPane.showMessageDialog(
                this, message, "Lỗi", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new frm_DES().setVisible(true));
    }
}
