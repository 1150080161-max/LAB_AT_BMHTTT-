package week_02;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public class frm_Menu extends JFrame {
    public frm_Menu() {
        setTitle("LAB 2 - Mã hóa đối xứng hiện đại");
        setSize(800, 350);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(10, 15));
        root.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        JLabel title = new JLabel(
                "LAB 2 - MÃ HÓA ĐỐI XỨNG HIỆN ĐẠI",
                SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        root.add(title, BorderLayout.NORTH);

        JPanel buttons = new JPanel(new GridLayout(3, 3, 10, 10));
        JButton des = new JButton("2.1 DES");
        JButton tripleDes = new JButton("2.2 TripleDES");
        JButton aes = new JButton("2.3 AES + Login");
        JButton rc4 = new JButton("2.4 RC4");
        JButton twofish = new JButton("2.5 Twofish");
        JButton aesCtr = new JButton("2.6 AES-CTR");
        JButton sql = new JButton("Kết nối SQL Server");
        JButton history = new JButton("Xem lịch sử");
        JButton exit = new JButton("Thoát");

        des.addActionListener(
                event -> new frm_DES().setVisible(true));
        tripleDes.addActionListener(
                event -> new frm_TripleDES().setVisible(true));
        aes.addActionListener(
                event -> new frm_AES().setVisible(true));
        rc4.addActionListener(
                event -> new frm_RC4().setVisible(true));
        twofish.addActionListener(
                event -> new frm_Twofish().setVisible(true));
        aesCtr.addActionListener(
                event -> new frm_AES_CTR().setVisible(true));
        sql.addActionListener(
                event -> new frm_KetNoiSQL().setVisible(true));
        history.addActionListener(
                event -> new frm_LichSu().setVisible(true));
        exit.addActionListener(event -> {
            DbConfig.clear();
            System.exit(0);
        });

        buttons.add(des);
        buttons.add(tripleDes);
        buttons.add(aes);
        buttons.add(rc4);
        buttons.add(twofish);
        buttons.add(aesCtr);
        buttons.add(sql);
        buttons.add(history);
        buttons.add(exit);
        root.add(buttons, BorderLayout.CENTER);
        root.add(
                new JLabel("Bài thực hành An toàn và Bảo mật thông tin"),
                BorderLayout.SOUTH);
        setContentPane(root);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(
                () -> new frm_Menu().setVisible(true));
    }
}
