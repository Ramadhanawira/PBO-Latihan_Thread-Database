package dao;

import config.Koneksi;
import model.Ikan;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class IkanDAO {

    private static final String SQL_TAMBAH =
            "INSERT INTO ikan (kode, nama, jenis, ukuran_cm, harga, stok) VALUES (?,?,?,?,?,?)";
    private static final String SQL_UBAH =
            "UPDATE ikan SET kode=?, nama=?, jenis=?, ukuran_cm=?, harga=?, stok=? WHERE id=?";
    private static final String SQL_HAPUS =
            "DELETE FROM ikan WHERE id=?";
    private static final String SQL_CARI =
            "SELECT id, kode, nama, jenis, ukuran_cm, harga, stok FROM ikan " +
            "WHERE kode LIKE ? OR nama LIKE ? OR jenis LIKE ? ORDER BY nama";
    private static final String SQL_RINGKASAN =
            "SELECT COUNT(*) AS jenis_ikan, COALESCE(SUM(stok), 0) AS total_ekor, " +
            "COALESCE(SUM(harga * stok), 0) AS nilai FROM ikan";

    private interface PengisiParameter {
        void isi(PreparedStatement ps) throws SQLException;
    }

    // Semua operasi tulis memakai transaksi: commit jika sukses, rollback jika gagal
    private void jalankanUpdate(String sql, PengisiParameter pengisi) throws SQLException {
        try (Connection c = Koneksi.getConnection()) {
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

    public void tambah(Ikan k) throws SQLException {
        jalankanUpdate(SQL_TAMBAH, ps -> {
            ps.setString(1, k.getKode());
            ps.setString(2, k.getNama());
            ps.setString(3, k.getJenis());
            ps.setInt(4, k.getUkuranCm());
            ps.setInt(5, k.getHarga());
            ps.setInt(6, k.getStok());
        });
    }

    public void ubah(Ikan k) throws SQLException {
        jalankanUpdate(SQL_UBAH, ps -> {
            ps.setString(1, k.getKode());
            ps.setString(2, k.getNama());
            ps.setString(3, k.getJenis());
            ps.setInt(4, k.getUkuranCm());
            ps.setInt(5, k.getHarga());
            ps.setInt(6, k.getStok());
            ps.setInt(7, k.getId());
        });
    }

    public void hapus(int id) throws SQLException {
        jalankanUpdate(SQL_HAPUS, ps -> ps.setInt(1, id));
    }

    // Kata kosong ("") = tampilkan semua
    public List<Ikan> cari(String kata) throws SQLException {
        List<Ikan> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_CARI)) {

            String pola = "%" + kata + "%";
            ps.setString(1, pola);
            ps.setString(2, pola);
            ps.setString(3, pola);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new Ikan(
                            rs.getInt("id"), rs.getString("kode"),
                            rs.getString("nama"), rs.getString("jenis"),
                            rs.getInt("ukuran_cm"), rs.getInt("harga"), rs.getInt("stok")));
                }
            }
        }
        return hasil;
    }

    // Mengembalikan {jumlah jenis ikan, total ekor, nilai stok (harga x stok)}
    public long[] ringkasan() throws SQLException {
        try (Connection c = Koneksi.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(SQL_RINGKASAN)) {
            rs.next();
            return new long[]{rs.getLong("jenis_ikan"), rs.getLong("total_ekor"), rs.getLong("nilai")};
        }
    }
}
