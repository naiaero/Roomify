package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/roomify";
    private static final String USER = "root";
    private static final String PASS = "";

    private DatabaseConnection() {}

    // Koneksi baru tiap dipanggil, supaya aman dipakai banyak thread
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}