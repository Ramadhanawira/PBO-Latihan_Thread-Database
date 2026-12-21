package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Koneksi {

    private static final String OPSI =
            "?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";

    // Tanpa nama database: dipakai untuk MEMBUAT database
    private static final String URL_SERVER = "jdbc:mysql://localhost:3306/" + OPSI;
    // Dengan nama database: dipakai untuk bekerja sehari-hari
    private static final String URL_DB = "jdbc:mysql://localhost:3306/db_ikan_hias" + OPSI;

    private static final String USER = "root";
    private static final String PASSWORD = ""; // XAMPP: kosong

    private static boolean sudahSiap = false;

    public static synchronized Connection getConnection() throws SQLException {
        if (!sudahSiap) {
            siapkanDatabase();
            sudahSiap = true;
        }
        return DriverManager.getConnection(URL_DB, USER, PASSWORD);
    }

    private static void siapkanDatabase() throws SQLException {
        try (Connection c = DriverManager.getConnection(URL_SERVER, USER, PASSWORD);
             Statement st = c.createStatement()) {

            st.executeUpdate("CREATE DATABASE IF NOT EXISTS db_ikan_hias");
            st.executeUpdate("USE db_ikan_hias");
            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS ikan (" +
                "id INT PRIMARY KEY AUTO_INCREMENT, " +
                "kode VARCHAR(12) NOT NULL UNIQUE, " +
                "nama VARCHAR(100) NOT NULL, " +
                "jenis VARCHAR(20) NOT NULL, " +
                "ukuran_cm INT NOT NULL, " +
                "harga INT NOT NULL, " +
                "stok INT NOT NULL)");
        }
    }
}
