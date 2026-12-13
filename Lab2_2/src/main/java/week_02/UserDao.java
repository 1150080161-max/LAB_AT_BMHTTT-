package week_02;

import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDao {
    private static final int ITERATIONS = 120_000;

    private UserDao() {
    }

    public static void register(String username, char[] password)
            throws SQLException {
        validateCredentials(username, password);
        if (password.length < 8) {
            throw new IllegalArgumentException(
                    "Password phải có ít nhất 8 ký tự!");
        }

        byte[] salt = CipherUtil.randomBytes(16);
        byte[] hash = CipherUtil.pbkdf2(password, salt, ITERATIONS, 256);
        String sql = """
                INSERT INTO dbo.app_users (username, salt, password_hash)
                VALUES (?, ?, ?)
                """;

        try (Connection connection = DbConfig.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            statement.setBytes(2, salt);
            statement.setBytes(3, hash);
            statement.executeUpdate();
        }
    }

    public static boolean login(String username, char[] password)
            throws SQLException {
        validateCredentials(username, password);
        String sql = """
                SELECT salt, password_hash
                FROM dbo.app_users
                WHERE username = ?
                """;

        try (Connection connection = DbConfig.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet results = statement.executeQuery()) {
                if (!results.next()) {
                    return false;
                }

                byte[] calculatedHash = CipherUtil.pbkdf2(
                        password, results.getBytes("salt"), ITERATIONS, 256);
                return MessageDigest.isEqual(
                        calculatedHash, results.getBytes("password_hash"));
            }
        }
    }

    public static String newTicket() {
        return CipherUtil.hex(CipherUtil.randomBytes(16));
    }

    private static void validateCredentials(String username, char[] password) {
        if (username == null || !username.matches("[A-Za-z0-9_.]{3,40}")) {
            throw new IllegalArgumentException(
                    "Username phải có từ 3 đến 40 ký tự hợp lệ!");
        }
        if (password == null) {
            throw new IllegalArgumentException("Hãy nhập Password!");
        }
    }
}
