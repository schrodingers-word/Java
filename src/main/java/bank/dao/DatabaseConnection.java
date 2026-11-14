package bank.dao;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {
    private static final String DEFAULT_URL = "jdbc:h2:./data/bankdb;AUTO_SERVER=TRUE";
    private static final String USER = "sa";
    private static final String PASSWORD = "";
    private static String url = DEFAULT_URL;

    public static void setUrl(String customUrl) {
        url = customUrl;
    }

    public static void resetUrl() {
        url = DEFAULT_URL;
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, USER, PASSWORD);
    }

    public static void initializeDatabase() {
        try (Connection conn = getConnection();
             InputStream is = DatabaseConnection.class.getResourceAsStream("/db/schema.sql")) {
            if (is == null) {
                throw new RuntimeException("schema.sql not found at /db/schema.sql");
            }
            String sql = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            try (Statement stmt = conn.createStatement()) {
                for (String command : sql.split(";")) {
                    if (!command.isBlank()) {
                        stmt.execute(command.trim());
                    }
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize database", e);
        }
    }
}
