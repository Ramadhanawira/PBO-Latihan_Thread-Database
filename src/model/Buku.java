package model;

public class Buku {
    private final int id;
    private final String kode, judul, penulis;
    private final int tahun, stok;

    public Buku(int id, String kode, String judul, String penulis, int tahun, int stok) {
        this.id = id;
        this.kode = kode;
        this.judul = judul;
        this.penulis = penulis;
        this.tahun = tahun;
        this.stok = stok;
    }

    public int getId() { return id; }
    public String getKode() { return kode; }
    public String getJudul() { return judul; }
    public String getPenulis() { return penulis; }
    public int getTahun() { return tahun; }
    public int getStok() { return stok; }
}