package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {

    private static final String OPSI =
            "?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";

    private static final String SERVER_URL = "jdbc:mysql://localhost:3306/" + OPSI;
    private static final String DB_URL = "jdbc:mysql://localhost:3306/db_perpustakaan" + OPSI;

    private static final String USER = "root";
    private static final String PASS = ""; // XAMPP: kosong

    private static boolean siap = false;

    public static synchronized Connection getConnection() throws SQLException {
        if (!siap) {
            siapkanDatabase();
            siap = true;
        }
        return DriverManager.getConnection(DB_URL, USER, PASS);
    }

    private static void siapkanDatabase() throws SQLException {
        try (Connection c = DriverManager.getConnection(SERVER_URL, USER, PASS);
             Statement st = c.createStatement()) {

            st.executeUpdate("CREATE DATABASE IF NOT EXISTS db_perpustakaan");
            st.executeUpdate("USE db_perpustakaan");
            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS buku (" +
                "id INT PRIMARY KEY AUTO_INCREMENT, " +
                "kode VARCHAR(15) NOT NULL UNIQUE, " +
                "judul VARCHAR(150) NOT NULL, " +
                "penulis VARCHAR(100) NOT NULL, " +
                "tahun INT NOT NULL, " +
                "stok INT NOT NULL)");
        }
    }
}