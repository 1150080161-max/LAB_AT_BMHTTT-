package week_02;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.table.DefaultTableModel;

public class HistoryDao {
    private HistoryDao() {
    }

    public static void insert(
            String algorithm, String operation, String username,
            int inputLength, int outputLength) throws SQLException {
        String sql = """
                INSERT INTO dbo.crypto_history
                (algorithm, operation, app_username, input_length, output_length)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connection = DbConfig.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, algorithm);
            statement.setString(2, operation);
            statement.setString(3, username);
            statement.setInt(4, inputLength);
            statement.setInt(5, outputLength);
            statement.executeUpdate();
        }
    }

    public static String tryInsert(
            String algorithm, String operation, String username,
            int inputLength, int outputLength) {
        if (!DbConfig.isReady()) {
            return " | Chưa kết nối SQL";
        }

        try {
            insert(algorithm, operation, username, inputLength, outputLength);
            return " | Đã lưu lịch sử SQL";
        } catch (SQLException e) {
            return " | Lỗi lưu lịch sử: " + e.getMessage();
        }
    }

    public static DefaultTableModel emptyModel() {
        String[] columns = {
            "ID", "Thời gian", "Thuật toán", "Thao tác",
            "Username", "Độ dài vào", "Độ dài ra"
        };
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public static DefaultTableModel loadLatest(int top) throws SQLException {
        if (top < 1) {
            throw new IllegalArgumentException("Số bản ghi phải lớn hơn 0.");
        }

        DefaultTableModel model = emptyModel();
        String sql = """
                SELECT TOP (?)
                    history_id, created_at, algorithm,
                    operation, app_username, input_length, output_length
                FROM dbo.crypto_history
                ORDER BY history_id DESC
                """;

        try (Connection connection = DbConfig.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, top);
            try (ResultSet results = statement.executeQuery()) {
                while (results.next()) {
                    Object[] row = new Object[7];
                    for (int column = 0; column < row.length; column++) {
                        row[column] = results.getObject(column + 1);
                    }
                    model.addRow(row);
                }
            }
        }
        return model;
    }
}
