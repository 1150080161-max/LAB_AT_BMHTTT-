package week_02;

import java.awt.BorderLayout;
import java.awt.Font;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;

public class frm_LichSu extends JFrame {
    private final JTable tbl_history = new JTable();
    private final JLabel lbl_status = new JLabel("Đang tải dữ liệu...");

    public frm_LichSu() {
        setTitle("LAB 2 - Lịch sử mã hóa");
        setSize(1000, 450);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        JLabel title = new JLabel("LỊCH SỬ THAO TÁC MÃ HÓA");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        root.add(title, BorderLayout.NORTH);

        tbl_history.setModel(HistoryDao.emptyModel());
        tbl_history.setRowHeight(25);
        root.add(new JScrollPane(tbl_history), BorderLayout.CENTER);

        JButton btn_refresh = new JButton("Tải lại");
        JPanel bottom = new JPanel(new BorderLayout(10, 10));
        bottom.add(btn_refresh, BorderLayout.WEST);
        bottom.add(lbl_status, BorderLayout.CENTER);
        root.add(bottom, BorderLayout.SOUTH);
        setContentPane(root);

        btn_refresh.addActionListener(event -> loadData());
        loadData();
    }

    private void loadData() {
        try {
            tbl_history.setModel(HistoryDao.loadLatest(50));
            lbl_status.setText(
                    "Đã tải " + tbl_history.getRowCount() + " bản ghi.");
        } catch (SQLException | IllegalArgumentException e) {
            lbl_status.setText("Lỗi tải lịch sử: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(
                () -> new frm_LichSu().setVisible(true));
    }
}
