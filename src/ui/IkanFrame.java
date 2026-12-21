package ui;

import dao.IkanDAO;
import model.Ikan;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLIntegrityConstraintViolationException;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

public class IkanFrame extends JFrame {

    // Wadah hasil pemuatan data (daftar ikan + ringkasan)
    private static class DataTampil {
        List<Ikan> daftar;
        long jenisIkan;
        long totalEkor;
        long nilai;
    }

    private final IkanDAO dao = new IkanDAO();
    private final NumberFormat rupiah = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));

    private final JTextField txtKode = new JTextField();
    private final JTextField txtNama = new JTextField();
    private final JComboBox<String> cmbJenis = new JComboBox<>(
            new String[]{"Air Tawar", "Air Laut", "Air Payau"});
    private final JTextField txtUkuran = new JTextField();
    private final JTextField txtHarga = new JTextField();
    private final JTextField txtStok = new JTextField();
    private final JTextField txtCari = new JTextField(18);

    private final JButton btnTambah = new JButton("Tambah");
    private final JButton btnUbah = new JButton("Ubah");
    private final JButton btnHapus = new JButton("Hapus");
    private final JButton btnBersih = new JButton("Bersihkan");
    private final JButton btnCari = new JButton("Cari");
    private final JButton btnSemua = new JButton("Tampilkan Semua");
    private final JButton[] semuaTombol = {btnTambah, btnUbah, btnHapus, btnBersih, btnCari, btnSemua};

    private final JLabel lblStatus = new JLabel("Siap");
    private final JLabel lblRingkasan = new JLabel(" ");

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Kode", "Nama Ikan", "Jenis Air", "Ukuran (cm)", "Harga", "Stok (ekor)"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tabel = new JTable(model);

    private List<Ikan> dataTampil = new ArrayList<>();
    private int idTerpilih = -1;

    public IkanFrame() {
        super("Toko Ikan Hias");
        rupiah.setMaximumFractionDigits(0);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(920, 580);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        JPanel form = new JPanel(new GridLayout(6, 2, 6, 6));
        form.setBorder(BorderFactory.createTitledBorder("Data Ikan Hias"));
        form.add(new JLabel("Kode Ikan"));     form.add(txtKode);
        form.add(new JLabel("Nama Ikan"));     form.add(txtNama);
        form.add(new JLabel("Jenis Air"));     form.add(cmbJenis);
        form.add(new JLabel("Ukuran (cm)"));   form.add(txtUkuran);
        form.add(new JLabel("Harga (Rp)"));    form.add(txtHarga);
        form.add(new JLabel("Stok (ekor)"));   form.add(txtStok);

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT));
        aksi.add(btnTambah); aksi.add(btnUbah); aksi.add(btnHapus); aksi.add(btnBersih);
        aksi.add(new JLabel("   Cari:")); aksi.add(txtCari); aksi.add(btnCari); aksi.add(btnSemua);

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(form, BorderLayout.CENTER);
        atas.add(aksi, BorderLayout.SOUTH);

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setBorder(BorderFactory.createEmptyBorder(2, 8, 4, 8));
        bawah.add(lblStatus, BorderLayout.WEST);
        bawah.add(lblRingkasan, BorderLayout.EAST);

        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);

        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        pasangAksi();
        muat("");
    }

    private void pasangAksi() {
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int baris = tabel.getSelectedRow();
            if (baris >= 0 && baris < dataTampil.size()) isiForm(dataTampil.get(baris));
        });

        btnTambah.addActionListener(e -> {
            Ikan k = bacaForm();
            if (k == null) return;
            latar("Menyimpan data ikan...", () -> {
                Thread.sleep(400); // simulasi proses lama (boleh dihapus)
                dao.tambah(k);
                return null;
            }, hasil -> { bersihkanForm(); muat(""); });
        });

        btnUbah.addActionListener(e -> {
            if (idTerpilih < 0) { peringatan("Pilih ikan di tabel terlebih dahulu."); return; }
            Ikan k = bacaForm();
            if (k == null) return;
            latar("Mengubah data ikan...", () -> { dao.ubah(k); return null; },
                    hasil -> { bersihkanForm(); muat(""); });
        });

        btnHapus.addActionListener(e -> {
            if (idTerpilih < 0) { peringatan("Pilih ikan di tabel terlebih dahulu."); return; }
            int ok = JOptionPane.showConfirmDialog(this, "Hapus data ikan ini?",
                    "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (ok != JOptionPane.YES_OPTION) return;
            final int id = idTerpilih;
            latar("Menghapus data ikan...", () -> { dao.hapus(id); return null; },
                    hasil -> { bersihkanForm(); muat(""); });
        });

        btnBersih.addActionListener(e -> bersihkanForm());
        btnCari.addActionListener(e -> muat(txtCari.getText().trim()));
        txtCari.addActionListener(e -> muat(txtCari.getText().trim()));
        btnSemua.addActionListener(e -> { txtCari.setText(""); muat(""); });
    }

    // ---------- Threading ----------

    /**
     * Menjalankan 'kerja' di Thread terpisah (di luar EDT).
     * Jika sukses, 'setelahSukses' dijalankan kembali di EDT dengan hasil kerja tersebut.
     */
    private <T> void latar(String pesan, Callable<T> kerja, Consumer<T> setelahSukses) {
        setSibuk(true, pesan);
        Thread t = new Thread(() -> {
            try {
                T hasil = kerja.call();
                SwingUtilities.invokeLater(() -> {
                    setSibuk(false, "Selesai.");
                    setelahSukses.accept(hasil);
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    setSibuk(false, "Terjadi kesalahan.");
                    JOptionPane.showMessageDialog(this, pesanError(ex),
                            "Error", JOptionPane.ERROR_MESSAGE);
                });
            }
        });
        t.setDaemon(true);
        t.start();
    }

    private void muat(String kata) {
        latar("Memuat data...", () -> {
            DataTampil d = new DataTampil();
            d.daftar = dao.cari(kata);
            long[] r = dao.ringkasan();
            d.jenisIkan = r[0];
            d.totalEkor = r[1];
            d.nilai = r[2];
            return d;
        }, d -> {
            isiTabel(d.daftar);
            lblRingkasan.setText("Jenis ikan: " + d.jenisIkan
                    + "   |   Total: " + d.totalEkor + " ekor"
                    + "   |   Nilai stok: " + rupiah.format(d.nilai));
            lblStatus.setText("Menampilkan " + d.daftar.size() + " data ikan.");
        });
    }

    private String pesanError(Exception ex) {
        if (ex instanceof SQLIntegrityConstraintViolationException) {
            return "Kode ikan sudah digunakan. Gunakan kode lain.";
        }
        return ex.getMessage();
    }

    private void setSibuk(boolean sibuk, String status) {
        for (JButton b : semuaTombol) b.setEnabled(!sibuk);
        lblStatus.setText(status);
    }

    // ---------- Helper UI ----------

    private void isiTabel(List<Ikan> data) {
        dataTampil = data;
        model.setRowCount(0);
        for (Ikan k : data) {
            model.addRow(new Object[]{k.getKode(), k.getNama(), k.getJenis(),
                    k.getUkuranCm(), rupiah.format(k.getHarga()), k.getStok()});
        }
    }

    private void isiForm(Ikan k) {
        idTerpilih = k.getId();
        txtKode.setText(k.getKode());
        txtNama.setText(k.getNama());
        cmbJenis.setSelectedItem(k.getJenis());
        txtUkuran.setText(String.valueOf(k.getUkuranCm()));
        txtHarga.setText(String.valueOf(k.getHarga()));
        txtStok.setText(String.valueOf(k.getStok()));
    }

    private void bersihkanForm() {
        idTerpilih = -1;
        txtKode.setText(""); txtNama.setText("");
        cmbJenis.setSelectedIndex(0);
        txtUkuran.setText(""); txtHarga.setText(""); txtStok.setText("");
        tabel.clearSelection();
    }

    // Validasi input; mengembalikan null jika tidak valid
    private Ikan bacaForm() {
        String kode = txtKode.getText().trim();
        String nama = txtNama.getText().trim();
        String jenis = (String) cmbJenis.getSelectedItem();

        if (kode.isEmpty() || nama.isEmpty() || txtUkuran.getText().trim().isEmpty()
                || txtHarga.getText().trim().isEmpty() || txtStok.getText().trim().isEmpty()) {
            peringatan("Semua field wajib diisi.");
            return null;
        }
        try {
            int ukuran = Integer.parseInt(txtUkuran.getText().trim());
            int harga = Integer.parseInt(txtHarga.getText().trim());
            int stok = Integer.parseInt(txtStok.getText().trim());
            if (ukuran < 1 || ukuran > 300) {
                peringatan("Ukuran harus antara 1 dan 300 cm.");
                return null;
            }
            if (harga <= 0) {
                peringatan("Harga harus lebih dari 0.");
                return null;
            }
            if (stok < 0) {
                peringatan("Stok tidak boleh negatif.");
                return null;
            }
            return new Ikan(idTerpilih, kode, nama, jenis, ukuran, harga, stok);
        } catch (NumberFormatException ex) {
            peringatan("Ukuran, harga, dan stok harus berupa angka bulat (tanpa titik atau koma).");
            return null;
        }
    }

    private void peringatan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new IkanFrame().setVisible(true));
    }
}
