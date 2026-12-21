package model;

public class Ikan {
    private final int id;
    private final String kode, nama, jenis;
    private final int ukuranCm, harga, stok;

    public Ikan(int id, String kode, String nama, String jenis, int ukuranCm, int harga, int stok) {
        this.id = id;
        this.kode = kode;
        this.nama = nama;
        this.jenis = jenis;
        this.ukuranCm = ukuranCm;
        this.harga = harga;
        this.stok = stok;
    }

    public int getId() { return id; }
    public String getKode() { return kode; }
    public String getNama() { return nama; }
    public String getJenis() { return jenis; }
    public int getUkuranCm() { return ukuranCm; }
    public int getHarga() { return harga; }
    public int getStok() { return stok; }
}
