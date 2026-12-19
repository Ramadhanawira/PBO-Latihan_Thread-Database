package dao;

import config.DatabaseConnection;
import model.Buku;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BukuDAO {

    private static final String SQL_INSERT =
            "INSERT INTO buku (kode, judul, penulis, tahun, stok) VALUES (?,?,?,?,?)";
    private static final String SQL_UPDATE =
            "UPDATE buku SET kode=?, judul=?, penulis=?, tahun=?, stok=? WHERE id=?";
    private static final String SQL_DELETE =
            "DELETE FROM buku WHERE id=?";
    private static final String SQL_CARI =
            "SELECT id, kode, judul, penulis, tahun, stok FROM buku " +
            "WHERE kode LIKE ? OR judul LIKE ? OR penulis LIKE ? ORDER BY judul";

    private interface PengisiParameter {
        void isi(PreparedStatement ps) throws SQLException;
    }

    private void eksekusi(String sql, PengisiParameter pengisi) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                pengisi.isi(ps);
                ps.executeUpdate();
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public void tambah(Buku b) throws SQLException {
        eksekusi(SQL_INSERT, ps -> {
            ps.setString(1, b.getKode());
            ps.setString(2, b.getJudul());
            ps.setString(3, b.getPenulis());
            ps.setInt(4, b.getTahun());
            ps.setInt(5, b.getStok());
        });
    }

    public void ubah(Buku b) throws SQLException {
        eksekusi(SQL_UPDATE, ps -> {
            ps.setString(1, b.getKode());
            ps.setString(2, b.getJudul());
            ps.setString(3, b.getPenulis());
            ps.setInt(4, b.getTahun());
            ps.setInt(5, b.getStok());
            ps.setInt(6, b.getId());
        });
    }

    public void hapus(int id) throws SQLException {
        eksekusi(SQL_DELETE, ps -> ps.setInt(1, id));
    }

    public List<Buku> cari(String kata) throws SQLException {
        List<Buku> hasil = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_CARI)) {

            String pola = "%" + kata + "%";
            ps.setString(1, pola);
            ps.setString(2, pola);
            ps.setString(3, pola);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new Buku(
                            rs.getInt("id"), rs.getString("kode"),
                            rs.getString("judul"), rs.getString("penulis"),
                            rs.getInt("tahun"), rs.getInt("stok")));
                }
            }
        }
        return hasil;
    }
}