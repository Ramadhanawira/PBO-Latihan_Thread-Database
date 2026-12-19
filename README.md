# LatihanBukuJDBC — Manajemen Data Buku Perpustakaan

Aplikasi desktop berbasis **Java Swing** untuk mengelola data buku perpustakaan (CRUD dan pencarian) yang terhubung ke database **MySQL** menggunakan **JDBC**. Proyek ini dibuat sebagai latihan penerapan pola arsitektur **DAO (Data Access Object)**, manajemen **transaksi SQL**, serta pemrosesan **asinkron menggunakan Java `Thread`** agar antarmuka pengguna tetap responsif.

---

## Fitur Utama

- **CRUD Data Buku**: Tambah (`Simpan`), ubah (`Ubah`), hapus (`Hapus` dengan dialog konfirmasi), dan bersihkan form (`Reset`).
- **Pencarian & Muat Ulang**: Cari berdasarkan `Kode`, `Judul`, atau `Penulis` menggunakan tombol `Cari` atau menekan `Enter`. Tombol `Muat Ulang` menampilkan semua data kembali.
- **Multithreading pada UI (Swing)**: Semua operasi database dijalankan di `Thread` terpisah agar Event Dispatch Thread (EDT) tidak membeku. Pembaruan komponen UI dikembalikan ke EDT melalui `SwingUtilities.invokeLater(...)`. Ada juga simulasi jeda proses latar belakang (`Thread.sleep(500)`) saat menyimpan data.
- **Indikator Status & Penguncian Tombol**: Selama proses database berjalan, semua tombol dinonaktifkan sementara dan status proses ditampilkan pada label di bagian bawah jendela.
- **Validasi Input**: Semua field wajib diisi, `Tahun` dan `Stok` harus berupa angka bulat, `Tahun` berada di rentang 1000 sampai tahun berjalan, dan `Stok` tidak boleh negatif.
- **Inisialisasi Database & Tabel Otomatis**: Database `db_perpustakaan` dan tabel `buku` dibuat otomatis saat koneksi pertama berhasil.
- **Transaksi Manual JDBC**: Operasi `INSERT`, `UPDATE`, dan `DELETE` memakai `setAutoCommit(false)`, `commit()`, dan `rollback()` jika terjadi `SQLException`.
- **Aman dari SQL Injection**: Seluruh query memakai `PreparedStatement`.

---

## Arsitektur & Struktur Folder

```
LatihanBukuJDBC/
├── .vscode/
│   └── settings.json                  # Konfigurasi source path, output path, dan library JAR
├── lib/                               # Library eksternal (MySQL Connector/J)
├── bin/                               # Hasil kompilasi file .class
├── sql/
│   └── db_perpustakaan.sql            # Skrip SQL untuk latihan manual
└── src/
    ├── config/
    │   └── DatabaseConnection.java    # Koneksi JDBC MySQL & inisialisasi tabel buku
    ├── model/
    │   └── Buku.java                  # Kelas model/entitas data buku
    ├── dao/
    │   └── BukuDAO.java               # DAO untuk operasi INSERT, SELECT, UPDATE, DELETE
    └── ui/
        └── BukuFrame.java             # Antarmuka Swing (JFrame), validasi, dan entry point (main)
```

### Alur Kerja Aplikasi

```mermaid
flowchart LR
    UI["BukuFrame (UI / EDT)"] -->|Jalankan di Thread baru| DAO["BukuDAO (DAO)"]
    DAO -->|Ambil koneksi| DBConn["DatabaseConnection"]
    DBConn -->|JDBC| MySQL[("MySQL: db_perpustakaan.buku")]
    DAO -->|Hasil query / status| Invoke["SwingUtilities.invokeLater()"]
    Invoke -->|Perbarui tabel & status| UI
```

---

## Skema Database

Aplikasi memakai database **`db_perpustakaan`** dengan tabel **`buku`** yang dibuat otomatis oleh `DatabaseConnection.siapkanDatabase()`:

| Kolom     | Tipe Data      | Keterangan                      |
| --------- | -------------- | ------------------------------- |
| `id`      | `INT`          | `PRIMARY KEY`, `AUTO_INCREMENT` |
| `kode`    | `VARCHAR(15)`  | `NOT NULL`, `UNIQUE`            |
| `judul`   | `VARCHAR(150)` | `NOT NULL`                      |
| `penulis` | `VARCHAR(100)` | `NOT NULL`                      |
| `tahun`   | `INT`          | `NOT NULL`                      |
| `stok`    | `INT`          | `NOT NULL`                      |

### Query yang Digunakan

| Fitur | Query SQL | Lokasi di kode |
| ----- | --------- | -------------- |
| Buat database | `CREATE DATABASE IF NOT EXISTS db_perpustakaan` | `DatabaseConnection` |
| Buat tabel | `CREATE TABLE IF NOT EXISTS buku (...)` | `DatabaseConnection` |
| Simpan | `INSERT INTO buku (kode, judul, penulis, tahun, stok) VALUES (?,?,?,?,?)` | `BukuDAO.SQL_INSERT` |
| Ubah | `UPDATE buku SET kode=?, judul=?, penulis=?, tahun=?, stok=? WHERE id=?` | `BukuDAO.SQL_UPDATE` |
| Hapus | `DELETE FROM buku WHERE id=?` | `BukuDAO.SQL_DELETE` |
| Cari / Muat Ulang | `SELECT ... FROM buku WHERE kode LIKE ? OR judul LIKE ? OR penulis LIKE ? ORDER BY judul` | `BukuDAO.SQL_CARI` |

Skrip SQL lengkap beserta data contoh ada di [`sql/db_perpustakaan.sql`](sql/db_perpustakaan.sql).

---

## Prasyarat

1. **Java Development Kit (JDK)** 8 atau lebih baru.
2. **MySQL Server** yang berjalan pada `localhost:3306` (bisa memakai [XAMPP](https://www.apachefriends.org)).
3. **MySQL Connector/J** (driver JDBC untuk MySQL), unduh dari [dev.mysql.com/downloads/connector/j](https://dev.mysql.com/downloads/connector/j/) dengan memilih *Platform Independent*.

---

## Konfigurasi Sebelum Menjalankan

### 1. Driver MySQL Connector/J

Letakkan file `mysql-connector-j-x.x.x.jar` ke dalam folder `lib/`. Berkas `.vscode/settings.json` sudah dikonfigurasi untuk membaca semua `.jar` di `lib/`:

```json
{
  "java.project.sourcePaths": ["src"],
  "java.project.outputPath": "bin",
  "java.project.referencedLibraries": ["lib/**/*.jar"]
}
```

### 2. Kredensial Database

Buka `src/config/DatabaseConnection.java` dan sesuaikan dengan konfigurasi MySQL Anda:

```java
private static final String USER = "root";
private static final String PASS = ""; // XAMPP: kosong. Isi jika MySQL Anda memakai password.
```

> **Catatan keamanan:** jangan meng-commit password asli ke repositori publik.

---

## Cara Menjalankan

Pastikan service **MySQL** sudah aktif (di XAMPP, klik **Start** pada MySQL) dan file driver `.jar` sudah ada di `lib/`.

### Melalui Visual Studio Code

1. Pasang ekstensi **Extension Pack for Java**.
2. Buka folder proyek lewat **File → Open Folder...**
3. Buka file `src/ui/BukuFrame.java`.
4. Klik **Run** pada method `main`.

### Melalui Terminal

Jalankan dari folder utama proyek.

**Windows (CMD / PowerShell):**

```bash
javac -d bin -cp "lib/*" src/config/*.java src/model/*.java src/dao/*.java src/ui/*.java
java -cp "bin;lib/*" ui.BukuFrame
```

**Linux / macOS:**

```bash
javac -d bin -cp "lib/*" src/config/*.java src/model/*.java src/dao/*.java src/ui/*.java
java -cp "bin:lib/*" ui.BukuFrame
```

---

## Cara Penggunaan Singkat

1. **Tambah Data**: Isi `Kode`, `Judul`, `Penulis`, `Tahun Terbit`, dan `Stok` (contoh: `B001`, `Laskar Pelangi`, `Andrea Hirata`, `2005`, `10`), lalu klik **Simpan**.
2. **Ubah / Hapus Data**: Klik salah satu baris pada tabel agar data termuat ke form, ubah datanya lalu klik **Ubah**, atau klik **Hapus** dan konfirmasi untuk menghapus.
3. **Reset Form**: Klik **Reset** untuk mengosongkan form dan membatalkan pilihan baris tabel.
4. **Cari Data**: Ketik kata kunci `Kode`, `Judul`, atau `Penulis` pada kolom pencarian, lalu klik **Cari** (atau tekan `Enter`). Klik **Muat Ulang** untuk menampilkan semua data kembali.

---

## Pemecahan Masalah

| Pesan error | Penyebab | Solusi |
| ----------- | -------- | ------ |
| `Communications link failure` | MySQL belum menyala atau port salah | Jalankan MySQL (XAMPP → Start) dan cek port 3306 |
| `No suitable driver` / `ClassNotFoundException: com.mysql...` | File `.jar` tidak ada di classpath | Pastikan `.jar` ada di `lib/` dan perintah memakai `-cp "lib/*"` |
| `Access denied for user 'root'` | Password salah | Sesuaikan `PASS` di `DatabaseConnection.java` |
| `package config does not exist` | Struktur folder atau `package` tidak cocok | Pastikan file berada di `src/config/` dan berisi `package config;` |
| `Could not find or load main class ui.BukuFrame` | Perintah dijalankan dari folder yang salah | Jalankan dari folder utama proyek (Windows memakai `;`, Linux/macOS memakai `:`) |

---

## Konsep yang Dipelajari

| Konsep | Lokasi |
| ------ | ------ |
| Koneksi JDBC & inisialisasi tabel otomatis | `DatabaseConnection` |
| Kelas model / entitas | `Buku` |
| Pola DAO + `PreparedStatement` | `BukuDAO` |
| Transaksi manual (`commit` / `rollback`) | `BukuDAO.eksekusi` |
| `Thread` untuk proses latar belakang | `BukuFrame.kerjakan` dan `BukuFrame.muatData` |
| Pembaruan UI yang aman di EDT | `SwingUtilities.invokeLater` |
| Validasi input | `BukuFrame.bacaForm` |

---
## Hasil Output

## Proses Penambahan Buku 
<img width="978" height="633" alt="Proses Menambahkan Buku Baru" src="https://github.com/user-attachments/assets/ffee16b6-80ad-4ec5-95cd-d81a11ab8170" />



## Penambahan Buku Berhasil di Tambahkan
<img width="982" height="640" alt="Proses Penambahan Berhasil" src="https://github.com/user-attachments/assets/0aab8ac2-8762-4798-9f3a-44e2466fd8f7" />


## Teknologi

- Java (Swing, JDBC, Thread)
- MySQL
- MySQL Connector/J
- Visual Studio Code
