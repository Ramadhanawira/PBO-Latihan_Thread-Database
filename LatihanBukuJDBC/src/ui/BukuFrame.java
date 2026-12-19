package ui;

import dao.BukuDAO;
import model.Buku;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;

public class BukuFrame extends JFrame {

    private interface Tugas { void jalankan() throws Exception; }

    private final BukuDAO dao = new BukuDAO();

    private final JTextField txtKode = new JTextField();
    private final JTextField txtJudul = new JTextField();
    private final JTextField txtPenulis = new JTextField();
    private final JTextField txtTahun = new JTextField();
    private final JTextField txtStok = new JTextField();
    private final JTextField txtCari = new JTextField(20);

    private final JButton btnSimpan = new JButton("Simpan");
    private final JButton btnUbah = new JButton("Ubah");
    private final JButton btnHapus = new JButton("Hapus");
    private final JButton btnReset = new JButton("Reset");
    private final JButton btnCari = new JButton("Cari");
    private final JButton btnMuat = new JButton("Muat Ulang");
    private final JButton[] semuaTombol = {btnSimpan, btnUbah, btnHapus, btnReset, btnCari, btnMuat};

    private final JLabel lblStatus = new JLabel("Siap");

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Kode", "Judul", "Penulis", "Tahun", "Stok"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tabel = new JTable(model);

    private List<Buku> dataTampil = new ArrayList<>();
    private int idTerpilih = -1;

    public BukuFrame() {
        super("Manajemen Buku Perpustakaan");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(800, 520);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        JPanel form = new JPanel(new GridLayout(5, 2, 6, 6));
        form.setBorder(BorderFactory.createTitledBorder("Data Buku"));
        form.add(new JLabel("Kode"));         form.add(txtKode);
        form.add(new JLabel("Judul"));        form.add(txtJudul);
        form.add(new JLabel("Penulis"));      form.add(txtPenulis);
        form.add(new JLabel("Tahun Terbit")); form.add(txtTahun);
        form.add(new JLabel("Stok"));         form.add(txtStok);

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT));
        aksi.add(btnSimpan); aksi.add(btnUbah); aksi.add(btnHapus); aksi.add(btnReset);
        aksi.add(new JLabel("   Cari:")); aksi.add(txtCari); aksi.add(btnCari); aksi.add(btnMuat);

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(form, BorderLayout.CENTER);
        atas.add(aksi, BorderLayout.SOUTH);

        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(lblStatus, BorderLayout.SOUTH);

        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        pasangAksi();
        muatData("");
    }

    private void pasangAksi() {
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int baris = tabel.getSelectedRow();
            if (baris >= 0 && baris < dataTampil.size()) isiForm(dataTampil.get(baris));
        });

        btnSimpan.addActionListener(e -> {
            Buku b = bacaForm();
            if (b == null) return;
            kerjakan("Menyimpan data...", () -> {
                Thread.sleep(500);
                dao.tambah(b);
            }, () -> { resetForm(); muatData(""); });
        });

        btnUbah.addActionListener(e -> {
            if (idTerpilih < 0) { peringatan("Pilih baris di tabel terlebih dahulu."); return; }
            Buku b = bacaForm();
            if (b == null) return;
            kerjakan("Mengubah data...", () -> dao.ubah(b),
                    () -> { resetForm(); muatData(""); });
        });

        btnHapus.addActionListener(e -> {
            if (idTerpilih < 0) { peringatan("Pilih baris di tabel terlebih dahulu."); return; }
            int ok = JOptionPane.showConfirmDialog(this, "Yakin menghapus buku ini?",
                    "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (ok != JOptionPane.YES_OPTION) return;
            final int id = idTerpilih;
            kerjakan("Menghapus data...", () -> dao.hapus(id),
                    () -> { resetForm(); muatData(""); });
        });

        btnReset.addActionListener(e -> resetForm());
        btnCari.addActionListener(e -> muatData(txtCari.getText().trim()));
        txtCari.addActionListener(e -> muatData(txtCari.getText().trim()));
        btnMuat.addActionListener(e -> { txtCari.setText(""); muatData(""); });
    }

    // ---------- Threading ----------

    private void kerjakan(String pesan, Tugas tugas, Runnable setelahSukses) {
        setSibuk(true, pesan);
        new Thread(() -> {
            try {
                tugas.jalankan();
                SwingUtilities.invokeLater(() -> {
                    setSibuk(false, "Berhasil.");
                    setelahSukses.run();
                });
            } catch (Exception ex) {
                tampilError(ex);
            }
        }).start();
    }

    private void muatData(String kata) {
        setSibuk(true, "Memuat data...");
        new Thread(() -> {
            try {
                List<Buku> hasil = dao.cari(kata);
                SwingUtilities.invokeLater(() -> {
                    isiTabel(hasil);
                    setSibuk(false, "Menampilkan " + hasil.size() + " buku.");
                });
            } catch (SQLException ex) {
                tampilError(ex);
            }
        }).start();
    }

    private void tampilError(Exception ex) {
        SwingUtilities.invokeLater(() -> {
            setSibuk(false, "Terjadi kesalahan.");
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        });
    }

    private void setSibuk(boolean sibuk, String status) {
        for (JButton b : semuaTombol) b.setEnabled(!sibuk);
        lblStatus.setText(status);
    }

    // ---------- Helper UI ----------

    private void isiTabel(List<Buku> data) {
        dataTampil = data;
        model.setRowCount(0);
        for (Buku b : data) {
            model.addRow(new Object[]{b.getKode(), b.getJudul(), b.getPenulis(), b.getTahun(), b.getStok()});
        }
    }

    private void isiForm(Buku b) {
        idTerpilih = b.getId();
        txtKode.setText(b.getKode());
        txtJudul.setText(b.getJudul());
        txtPenulis.setText(b.getPenulis());
        txtTahun.setText(String.valueOf(b.getTahun()));
        txtStok.setText(String.valueOf(b.getStok()));
    }

    private void resetForm() {
        idTerpilih = -1;
        txtKode.setText(""); txtJudul.setText(""); txtPenulis.setText("");
        txtTahun.setText(""); txtStok.setText("");
        tabel.clearSelection();
    }

    private Buku bacaForm() {
        String kode = txtKode.getText().trim();
        String judul = txtJudul.getText().trim();
        String penulis = txtPenulis.getText().trim();

        if (kode.isEmpty() || judul.isEmpty() || penulis.isEmpty()
                || txtTahun.getText().trim().isEmpty() || txtStok.getText().trim().isEmpty()) {
            peringatan("Semua field wajib diisi.");
            return null;
        }
        try {
            int tahun = Integer.parseInt(txtTahun.getText().trim());
            int stok = Integer.parseInt(txtStok.getText().trim());
            if (tahun < 1000 || tahun > Year.now().getValue()) {
                peringatan("Tahun terbit harus antara 1000 dan " + Year.now().getValue() + ".");
                return null;
            }
            if (stok < 0) {
                peringatan("Stok tidak boleh negatif.");
                return null;
            }
            return new Buku(idTerpilih, kode, judul, penulis, tahun, stok);
        } catch (NumberFormatException ex) {
            peringatan("Tahun dan stok harus berupa angka bulat.");
            return null;
        }
    }

    private void peringatan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BukuFrame().setVisible(true));
    }
}