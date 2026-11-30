package utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Quan ly ket noi MySQL/TiDB bang bien moi truong. */
public final class Database {
    private Database() {}

    public static Connection getConnection() throws SQLException {
        String url = System.getenv("DB_URL");
        String user = System.getenv("DB_USER");
        String password = System.getenv("DB_PASSWORD");
        if (url == null || url.isBlank()) {
            throw new SQLException("Chua cau hinh DB_URL tren Render.");
        }
        if (user == null || user.isBlank()) {
            throw new SQLException("Chua cau hinh DB_USER tren Render.");
        }
        if (password == null) {
            throw new SQLException("Chua cau hinh DB_PASSWORD tren Render.");
        }
        return DriverManager.getConnection(url, user, password);
    }
}
