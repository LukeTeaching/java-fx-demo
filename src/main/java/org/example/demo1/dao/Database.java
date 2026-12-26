package org.example.demo1.dao;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Database {
    private static final Path DB_PATH = Path.of(
            System.getProperty("user.home"), ".demo-1", "app.db"
    );
    private static final String URL = "jdbc:sqlite:" + DB_PATH.toAbsolutePath();
    private static volatile boolean initialized = false;

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    public static synchronized void initialize() {
        if (initialized) {
            return;
        }

        try {
            Files.createDirectories(DB_PATH.getParent());
        } catch (IOException e) {
            throw new UncheckedIOException("Không thể tạo thư mục lưu cơ sở dữ liệu: " + DB_PATH.getParent(), e);
        }

        String sql = """
                CREATE TABLE IF NOT EXISTS students (
                    id TEXT PRIMARY KEY NOT NULL,
                    name TEXT NOT NULL
                );
                """;
        try (Connection conn = connect();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            initialized = true;
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi khi khởi tạo cơ sở dữ liệu", e);
        }
    }
}