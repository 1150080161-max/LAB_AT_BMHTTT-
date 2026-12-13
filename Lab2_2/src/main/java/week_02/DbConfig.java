package week_02;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Arrays;

public final class DbConfig {
    private static String server;
    private static int port;
    private static String database;
    private static String user;
    private static char[] password;

    private DbConfig() {
    }

    public static synchronized void set(
            String host, int tcpPort, String db, String username, char[] pwd) {
        if (host == null || host.isBlank()
                || host.indexOf(';') >= 0
                || db == null || !db.matches("[A-Za-z0-9_]+")
                || username == null || username.isBlank()
                || pwd == null || pwd.length == 0) {
            throw new IllegalArgumentException(
                    "Kiểm tra lại Server, Database, User và Password.");
        }
        if (tcpPort < 1 || tcpPort > 65535) {
            throw new IllegalArgumentException("Port không hợp lệ!");
        }

        clear();
        server = host.trim();
        port = tcpPort;
        database = db.trim();
        user = username.trim();
        password = pwd.clone();
    }

    public static synchronized boolean isReady() {
        return server != null && password != null;
    }

    public static synchronized void clear() {
        if (password != null) {
            Arrays.fill(password, '\0');
        }
        server = null;
        database = null;
        user = null;
        port = 0;
        password = null;
    }

    public static synchronized Connection open() throws SQLException {
        if (!isReady()) {
            throw new SQLException("Chưa cấu hình kết nối SQL Server!");
        }

        String url = "jdbc:sqlserver://" + server + ":" + port
                + ";databaseName=" + database
                + ";encrypt=true"
                + ";trustServerCertificate=true"
                + ";loginTimeout=5";
        return DriverManager.getConnection(url, user, new String(password));
    }

    public static String test() throws SQLException {
        try (Connection connection = open()) {
            return "Kết nối thành công: " + connection.getCatalog();
        }
    }
}
