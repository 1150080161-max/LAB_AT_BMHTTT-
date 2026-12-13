package week_02;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.Arrays;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

public class frm_KetNoiSQL extends JFrame {
    private final JTextField txt_server = new JTextField("127.0.0.1");
    private final JTextField txt_port = new JTextField("14333");
    private final JTextField txt_database =
            new JTextField("LAB2_MaHoaHienDai");
    private final JTextField txt_user = new JTextField("lab2_app");
    private final JPasswordField txt_password = new JPasswordField();
    private final JLabel lbl_status = new JLabel("Chưa kết nối.");

    public frm_KetNoiSQL() {
        setTitle("LAB 2 - Kết nối SQL Server");
        setSize(650, 400);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        JLabel title = new JLabel("KẾT NỐI MICROSOFT SQL SERVER");
        title.setFont(new Font("Arial", Font.BOLD, 21));
        root.add(title, BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridLayout(5, 2, 10, 10));
        fields.add(new JLabel("Server:"));
        fields.add(txt_server);
        fields.add(new JLabel("Port:"));
        fields.add(txt_port);
        fields.add(new JLabel("Database:"));
        fields.add(txt_database);
        fields.add(new JLabel("User:"));
        fields.add(txt_user);
        fields.add(new JLabel("Password:"));
        fields.add(txt_password);
        root.add(fields, BorderLayout.CENTER);

        JButton btn_test = new JButton("Test Connection");
        JButton btn_history = new JButton("Xem lịch sử");
        JPanel buttons = new JPanel();
        buttons.add(btn_test);
        buttons.add(btn_history);

        JPanel bottom = new JPanel(new BorderLayout(5, 5));
        bottom.add(buttons, BorderLayout.NORTH);
        bottom.add(lbl_status, BorderLayout.SOUTH);
        root.add(bottom, BorderLayout.SOUTH);
        setContentPane(root);

        btn_test.addActionListener(event -> testConnection());
        btn_history.addActionListener(
                event -> new frm_LichSu().setVisible(true));
    }

    private void testConnection() {
        char[] password = txt_password.getPassword();
        try {
            int port = Integer.parseInt(txt_port.getText().trim());
            DbConfig.set(
                    txt_server.getText().trim(),
                    port,
                    txt_database.getText().trim(),
                    txt_user.getText().trim(),
                    password);
            String result = DbConfig.test();
            lbl_status.setForeground(new Color(0, 128, 0));
            lbl_status.setText(result);
            JOptionPane.showMessageDialog(this, result);
        } catch (IllegalArgumentException e) {
            DbConfig.clear();
            showConnectionError(e);
        } catch (SQLException e) {
            DbConfig.clear();
            showConnectionError(e);
        } finally {
            Arrays.fill(password, '\0');
            txt_password.setText("");
        }
    }

    private void showConnectionError(Exception error) {
        lbl_status.setForeground(Color.RED);
        lbl_status.setText("Kết nối thất bại!");
        String message = error.getMessage() == null
                ? error.getClass().getSimpleName()
                : error.getMessage();
        JOptionPane.showMessageDialog(
                this, message, "Lỗi SQL Server", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(
                () -> new frm_KetNoiSQL().setVisible(true));
    }
}
