# TokoIkanHiasJDBC — Manajemen Data Toko Ikan Hias

Aplikasi desktop berbasis **Java Swing** untuk mengelola stok ikan hias di sebuah toko (CRUD, pencarian, dan ringkasan stok) yang terhubung ke database **MySQL** menggunakan **JDBC**. Proyek ini dibuat sebagai latihan penerapan pola arsitektur **DAO (Data Access Object)**, manajemen **transaksi SQL**, serta pemrosesan **asinkron menggunakan Java `Thread`** agar antarmuka pengguna tetap responsif.

---

## Fitur Utama

- **CRUD Data Ikan**: Tambah (`Tambah`), ubah (`Ubah`), hapus (`Hapus` dengan dialog konfirmasi), dan kosongkan form (`Bersihkan`).
- **Pencarian & Tampilkan Semua**: Cari berdasarkan `Kode`, `Nama Ikan`, atau `Jenis Air` lewat tombol `Cari` atau tombol `Enter`. Tombol `Tampilkan Semua` memuat ulang seluruh data.
- **Ringkasan Stok Otomatis**: Bagian bawah jendela menampilkan jumlah jenis ikan, total ekor, dan nilai stok (`harga x stok`) yang dihitung dengan query SQL agregat (`COUNT`, `SUM`).
- **Multithreading pada UI (Swing)**: Semua operasi database dijalankan di `Thread` terpisah lewat satu method generik `latar(...)`, sehingga Event Dispatch Thread (EDT) tidak membeku. Pembaruan komponen UI dikembalikan ke EDT melalui `SwingUtilities.invokeLater(...)`.
- **Penguncian Tombol & Indikator Status**: Selama proses berjalan, semua tombol dinonaktifkan sementara dan status proses ditampilkan di bagian bawah jendela.
- **Validasi Input**: Semua field wajib diisi, `Ukuran`, `Harga`, dan `Stok` harus angka bulat, ukuran 1–300 cm, harga lebih dari 0, dan stok tidak boleh negatif.
- **Pesan Error Ramah**: Kode ikan yang kembar (kolom `UNIQUE`) menampilkan pesan yang mudah dipahami.
- **Inisialisasi Database & Tabel Otomatis**: Database `db_ikan_hias` dan tabel `ikan` dibuat otomatis saat koneksi pertama berhasil.
- **Transaksi Manual JDBC**: `INSERT`, `UPDATE`, dan `DELETE` memakai `setAutoCommit(false)`, `commit()`, dan `rollback()` jika terjadi `SQLException`.
- **Aman dari SQL Injection**: Seluruh query memakai `PreparedStatement`.

---

## Arsitektur & Struktur Folder

```
TokoIkanHiasJDBC/
├── .vscode/
│   └── settings.json              # Konfigurasi source path, output path, dan library JAR
├── lib/                           # Library eksternal (MySQL Connector/J)
├── bin/                           # Hasil kompilasi file .class
├── sql/
│   └── db_ikan_hias.sql           # Skrip SQL untuk latihan manual
└── src/
    ├── config/
    │   └── Koneksi.java           # Koneksi JDBC MySQL & inisialisasi tabel ikan
    ├── model/
    │   └── Ikan.java              # Kelas model/entitas data ikan
    ├── dao/
    │   └── IkanDAO.java           # DAO: INSERT, SELECT, UPDATE, DELETE, ringkasan
    └── ui/
        └── IkanFrame.java         # Antarmuka Swing (JFrame), validasi, dan entry point (main)
```

### Alur Kerja Aplikasi

TokoIkanHiasJDBC/
├── .vscode/
│   └── settings.json              # Konfigurasi source path, output path, dan library JAR
├── lib/                           # Library eksternal (MySQL Connector/J)
├── bin/                           # Hasil kompilasi file .class
├── sql/
│   └── db_ikan_hias.sql           # Skrip SQL untuk latihan manual
└── src/
    ├── config/
    │   └── Koneksi.java           # Koneksi JDBC MySQL & inisialisasi tabel ikan
    ├── model/
    │   └── Ikan.java              # Kelas model/entitas data ikan
    ├── dao/
    │   └── IkanDAO.java           # DAO: INSERT, SELECT, UPDATE, DELETE, ringkasan
    └── ui/
        └── IkanFrame.java         # Antarmuka Swing (JFrame), validasi, dan entry point (main)

---

## Skema Database

Aplikasi memakai database **`db_ikan_hias`** dengan tabel **`ikan`** yang dibuat otomatis oleh `Koneksi.siapkanDatabase()`:

| Kolom       | Tipe Data      | Keterangan                                 |
| ----------- | -------------- | ------------------------------------------ |
| `id`        | `INT`          | `PRIMARY KEY`, `AUTO_INCREMENT`            |
| `kode`      | `VARCHAR(12)`  | `NOT NULL`, `UNIQUE`                       |
| `nama`      | `VARCHAR(100)` | `NOT NULL`                                 |
| `jenis`     | `VARCHAR(20)`  | `NOT NULL` (Air Tawar / Air Laut / Air Payau) |
| `ukuran_cm` | `INT`          | `NOT NULL`                                 |
| `harga`     | `INT`          | `NOT NULL` (rupiah)                        |
| `stok`      | `INT`          | `NOT NULL` (ekor)                          |

### Query yang Digunakan

| Fitur | Query SQL | Lokasi di kode |
| ----- | --------- | -------------- |
| Buat database | `CREATE DATABASE IF NOT EXISTS db_ikan_hias` | `Koneksi` |
| Buat tabel | `CREATE TABLE IF NOT EXISTS ikan (...)` | `Koneksi` |
| Tambah | `INSERT INTO ikan (kode, nama, jenis, ukuran_cm, harga, stok) VALUES (?,?,?,?,?,?)` | `IkanDAO.SQL_TAMBAH` |
| Ubah | `UPDATE ikan SET kode=?, nama=?, jenis=?, ukuran_cm=?, harga=?, stok=? WHERE id=?` | `IkanDAO.SQL_UBAH` |
| Hapus | `DELETE FROM ikan WHERE id=?` | `IkanDAO.SQL_HAPUS` |
| Cari / Tampilkan Semua | `SELECT ... FROM ikan WHERE kode LIKE ? OR nama LIKE ? OR jenis LIKE ? ORDER BY nama` | `IkanDAO.SQL_CARI` |
| Ringkasan stok | `SELECT COUNT(*), SUM(stok), SUM(harga * stok) FROM ikan` | `IkanDAO.SQL_RINGKASAN` |

Skrip SQL lengkap beserta data contoh ada di [`sql/db_ikan_hias.sql`](sql/db_ikan_hias.sql).

---

## Prasyarat

1. **Java Development Kit (JDK)** 8 atau lebih baru.
2. **MySQL Server** pada `localhost:3306` (bisa memakai [XAMPP](https://www.apachefriends.org)).
3. **MySQL Connector/J**, unduh dari [dev.mysql.com/downloads/connector/j](https://dev.mysql.com/downloads/connector/j/) dengan memilih *Platform Independent*.

---

## Konfigurasi Sebelum Menjalankan

### 1. Driver MySQL Connector/J

Letakkan file `mysql-connector-j-x.x.x.jar` ke folder `lib/`. Berkas `.vscode/settings.json` sudah membaca semua `.jar` di `lib/`:

```json
{
  "java.project.sourcePaths": ["src"],
  "java.project.outputPath": "bin",
  "java.project.referencedLibraries": ["lib/**/*.jar"]
}
```

### 2. Kredensial Database

Buka `src/config/Koneksi.java` dan sesuaikan dengan MySQL Anda:

```java
private static final String USER = "root";
private static final String PASSWORD = ""; // XAMPP: kosong. Isi jika MySQL Anda memakai password.
```

> **Catatan keamanan:** jangan meng-commit password asli ke repositori publik.

---

## Cara Menjalankan

Pastikan **MySQL** sudah aktif (di XAMPP klik **Start** pada MySQL) dan file driver `.jar` sudah ada di `lib/`.

### Melalui Visual Studio Code

1. Pasang ekstensi **Extension Pack for Java**.
2. Buka folder proyek lewat **File → Open Folder...**
3. Buka `src/ui/IkanFrame.java`.
4. Klik **Run** pada method `main`.

### Melalui Terminal

Jalankan dari folder utama proyek.

**Windows (CMD / PowerShell):**

```bash
javac -d bin -cp "lib/*" src/config/*.java src/model/*.java src/dao/*.java src/ui/*.java
java -cp "bin;lib/*" ui.IkanFrame
```

**Linux / macOS:**

```bash
javac -d bin -cp "lib/*" src/config/*.java src/model/*.java src/dao/*.java src/ui/*.java
java -cp "bin:lib/*" ui.IkanFrame
```

---

## Cara Penggunaan Singkat

1. **Tambah Data**: Isi `Kode Ikan`, `Nama Ikan`, pilih `Jenis Air`, isi `Ukuran`, `Harga`, dan `Stok` (contoh: `IK008`, `Cupang Plakat`, `Air Tawar`, `6`, `20000`, `30`), lalu klik **Tambah**.
2. **Ubah / Hapus Data**: Klik satu baris di tabel agar data masuk ke form, ubah lalu klik **Ubah**, atau klik **Hapus** dan konfirmasi.
3. **Bersihkan Form**: Klik **Bersihkan** untuk mengosongkan form dan membatalkan pilihan baris.
4. **Cari Data**: Ketik kata kunci (misalnya `laut` atau `koi`) pada kolom pencarian lalu klik **Cari** atau tekan `Enter`. Klik **Tampilkan Semua** untuk kembali ke seluruh data.

---

## Pemecahan Masalah

| Pesan error | Penyebab | Solusi |
| ----------- | -------- | ------ |
| `Communications link failure` | MySQL belum menyala atau port salah | Jalankan MySQL (XAMPP → Start), cek port 3306 |
| `No suitable driver` / `ClassNotFoundException: com.mysql...` | File `.jar` tidak ada di classpath | Pastikan `.jar` ada di `lib/` dan perintah memakai `-cp "lib/*"` |
| `Access denied for user 'root'` | Password salah | Sesuaikan `PASSWORD` di `Koneksi.java` |
| `package config does not exist` | Struktur folder atau `package` tidak cocok | File harus di `src/config/` dan berisi `package config;` |
| `Could not find or load main class ui.IkanFrame` | Dijalankan dari folder yang salah | Jalankan dari folder utama proyek (Windows memakai `;`, Linux/macOS `:`) |

---

## Konsep yang Dipelajari

| Konsep | Lokasi |
| ------ | ------ |
| Koneksi JDBC & inisialisasi tabel otomatis | `Koneksi` |
| Kelas model / entitas | `Ikan` |
| Pola DAO + `PreparedStatement` | `IkanDAO` |
| Query agregat (`COUNT`, `SUM`) | `IkanDAO.ringkasan` |
| Transaksi manual (`commit` / `rollback`) | `IkanDAO.jalankanUpdate` |
| `Thread` + generics (`Callable<T>`, `Consumer<T>`) | `IkanFrame.latar` |
| Pembaruan UI yang aman di EDT | `SwingUtilities.invokeLater` |
| Validasi input | `IkanFrame.bacaForm` |

---


## Hasil Percobaan

## Sebelum di Tambah Ikan
<img width="1128" height="712" alt="Tampilan Sebelum di Tambah Ikan Baru" src="https://github.com/user-attachments/assets/fa310eca-ab20-4119-b13f-4152e9fba21c" />

## Setelah di Tambah Ikan
<img width="1130" height="712" alt="Proses Menambah Ikan Berhasil" src="https://github.com/user-attachments/assets/9bbcea0d-169d-435b-902c-d34b067d41e6" />


<img width="1127" height="710" alt="Screenshot 2026-12-21 213850" src="https://github.com/user-attachments/assets/db2bfc5e-3cb2-46af-b8b8-8803abbb9c73" />

## Mengedit Stok Ikan
<img width="1130" height="711" alt="Screenshot 2026-12-21 213945" src="https://github.com/user-attachments/assets/0a11cb12-cd8a-4a0e-acaa-26a1d996ad49" />


<img width="1127" height="711" alt="Screenshot 2026-12-21 214025" src="https://github.com/user-attachments/assets/bd2188d4-b0dc-467d-9c0c-ae47cbc136ec" />

## Menghapus Data Ikan
<img width="1128" height="711" alt="Screenshot 2026-12-21 214113" src="https://github.com/user-attachments/assets/848c3c76-8dd9-4126-9582-056c8e8f7658" />


<img width="1128" height="712" alt="Tampilan Sebelum di Tambah Ikan Baru" src="https://github.com/user-attachments/assets/ac788eff-203a-48d1-be56-d4949002a88d" />

## Mencari Nama Ikan
<img width="1131" height="715" alt="Screenshot 2026-12-21 214229" src="https://github.com/user-attachments/assets/fcb2de7e-5a35-40c1-b7b6-8259d1cd0f41" />


## Teknologi

- Java (Swing, JDBC, Thread)
- MySQL
- MySQL Connector/J
- Visual Studio Code






# TokoIkanHiasJDBC — Manajemen Data Toko Ikan Hias

Aplikasi desktop berbasis **Java Swing** untuk mengelola stok ikan hias di sebuah toko (CRUD, pencarian, dan ringkasan stok) yang terhubung ke database **MySQL** menggunakan **JDBC**. Proyek ini dibuat sebagai latihan penerapan pola arsitektur **DAO (Data Access Object)**, manajemen **transaksi SQL**, serta pemrosesan **asinkron menggunakan Java `Thread`** agar antarmuka pengguna tetap responsif.

---

## Fitur Utama

- **CRUD Data Ikan**: Tambah (`Tambah`), ubah (`Ubah`), hapus (`Hapus` dengan dialog konfirmasi), dan kosongkan form (`Bersihkan`).
- **Pencarian & Tampilkan Semua**: Cari berdasarkan `Kode`, `Nama Ikan`, atau `Jenis Air` lewat tombol `Cari` atau tombol `Enter`. Tombol `Tampilkan Semua` memuat ulang seluruh data.
- **Ringkasan Stok Otomatis**: Bagian bawah jendela menampilkan jumlah jenis ikan, total ekor, dan nilai stok (`harga x stok`) yang dihitung dengan query SQL agregat (`COUNT`, `SUM`).
- **Multithreading pada UI (Swing)**: Semua operasi database dijalankan di `Thread` terpisah lewat satu method generik `latar(...)`, sehingga Event Dispatch Thread (EDT) tidak membeku. Pembaruan komponen UI dikembalikan ke EDT melalui `SwingUtilities.invokeLater(...)`.
- **Penguncian Tombol & Indikator Status**: Selama proses berjalan, semua tombol dinonaktifkan sementara dan status proses ditampilkan di bagian bawah jendela.
- **Validasi Input**: Semua field wajib diisi, `Ukuran`, `Harga`, dan `Stok` harus angka bulat, ukuran 1–300 cm, harga lebih dari 0, dan stok tidak boleh negatif.
- **Pesan Error Ramah**: Kode ikan yang kembar (kolom `UNIQUE`) menampilkan pesan yang mudah dipahami.
- **Inisialisasi Database & Tabel Otomatis**: Database `db_ikan_hias` dan tabel `ikan` dibuat otomatis saat koneksi pertama berhasil.
- **Transaksi Manual JDBC**: `INSERT`, `UPDATE`, dan `DELETE` memakai `setAutoCommit(false)`, `commit()`, dan `rollback()` jika terjadi `SQLException`.
- **Aman dari SQL Injection**: Seluruh query memakai `PreparedStatement`.

---

## Arsitektur & Struktur Folder

```
TokoIkanHiasJDBC/
├── .vscode/
│   └── settings.json              # Konfigurasi source path, output path, dan library JAR
├── lib/                           # Library eksternal (MySQL Connector/J)
├── bin/                           # Hasil kompilasi file .class
├── sql/
│   └── db_ikan_hias.sql           # Skrip SQL untuk latihan manual
└── src/
    ├── config/
    │   └── Koneksi.java           # Koneksi JDBC MySQL & inisialisasi tabel ikan
    ├── model/
    │   └── Ikan.java              # Kelas model/entitas data ikan
    ├── dao/
    │   └── IkanDAO.java           # DAO: INSERT, SELECT, UPDATE, DELETE, ringkasan
    └── ui/
        └── IkanFrame.java         # Antarmuka Swing (JFrame), validasi, dan entry point (main)
```

### Alur Kerja Aplikasi

```mermaid
flowchart LR
    UI["IkanFrame (UI / EDT)"] -->|"latar() menjalankan Thread baru"| DAO["IkanDAO (DAO)"]
    DAO -->|"ambil koneksi"| K["Koneksi"]
    K -->|"JDBC"| MySQL[("MySQL: db_ikan_hias.ikan")]
    DAO -->|"hasil query dan status"| Invoke["SwingUtilities.invokeLater()"]
    Invoke -->|"perbarui tabel, ringkasan, dan status"| UI
```

---

## Skema Database

Aplikasi memakai database **`db_ikan_hias`** dengan tabel **`ikan`** yang dibuat otomatis oleh `Koneksi.siapkanDatabase()`:

| Kolom       | Tipe Data      | Keterangan                                 |
| ----------- | -------------- | ------------------------------------------ |
| `id`        | `INT`          | `PRIMARY KEY`, `AUTO_INCREMENT`            |
| `kode`      | `VARCHAR(12)`  | `NOT NULL`, `UNIQUE`                       |
| `nama`      | `VARCHAR(100)` | `NOT NULL`                                 |
| `jenis`     | `VARCHAR(20)`  | `NOT NULL` (Air Tawar / Air Laut / Air Payau) |
| `ukuran_cm` | `INT`          | `NOT NULL`                                 |
| `harga`     | `INT`          | `NOT NULL` (rupiah)                        |
| `stok`      | `INT`          | `NOT NULL` (ekor)                          |

### Query yang Digunakan

| Fitur | Query SQL | Lokasi di kode |
| ----- | --------- | -------------- |
| Buat database | `CREATE DATABASE IF NOT EXISTS db_ikan_hias` | `Koneksi` |
| Buat tabel | `CREATE TABLE IF NOT EXISTS ikan (...)` | `Koneksi` |
| Tambah | `INSERT INTO ikan (kode, nama, jenis, ukuran_cm, harga, stok) VALUES (?,?,?,?,?,?)` | `IkanDAO.SQL_TAMBAH` |
| Ubah | `UPDATE ikan SET kode=?, nama=?, jenis=?, ukuran_cm=?, harga=?, stok=? WHERE id=?` | `IkanDAO.SQL_UBAH` |
| Hapus | `DELETE FROM ikan WHERE id=?` | `IkanDAO.SQL_HAPUS` |
| Cari / Tampilkan Semua | `SELECT ... FROM ikan WHERE kode LIKE ? OR nama LIKE ? OR jenis LIKE ? ORDER BY nama` | `IkanDAO.SQL_CARI` |
| Ringkasan stok | `SELECT COUNT(*), SUM(stok), SUM(harga * stok) FROM ikan` | `IkanDAO.SQL_RINGKASAN` |

Skrip SQL lengkap beserta data contoh ada di [`sql/db_ikan_hias.sql`](sql/db_ikan_hias.sql).

---

## Prasyarat

1. **Java Development Kit (JDK)** 8 atau lebih baru.
2. **MySQL Server** pada `localhost:3306` (bisa memakai [XAMPP](https://www.apachefriends.org)).
3. **MySQL Connector/J**, unduh dari [dev.mysql.com/downloads/connector/j](https://dev.mysql.com/downloads/connector/j/) dengan memilih *Platform Independent*.

---

## Konfigurasi Sebelum Menjalankan

### 1. Driver MySQL Connector/J

Letakkan file `mysql-connector-j-x.x.x.jar` ke folder `lib/`. Berkas `.vscode/settings.json` sudah membaca semua `.jar` di `lib/`:

```json
{
  "java.project.sourcePaths": ["src"],
  "java.project.outputPath": "bin",
  "java.project.referencedLibraries": ["lib/**/*.jar"]
}
```

### 2. Kredensial Database

Buka `src/config/Koneksi.java` dan sesuaikan dengan MySQL Anda:

```java
private static final String USER = "root";
private static final String PASSWORD = ""; // XAMPP: kosong. Isi jika MySQL Anda memakai password.
```

> **Catatan keamanan:** jangan meng-commit password asli ke repositori publik.

---

## Cara Menjalankan

Pastikan **MySQL** sudah aktif (di XAMPP klik **Start** pada MySQL) dan file driver `.jar` sudah ada di `lib/`.

### Melalui Visual Studio Code

1. Pasang ekstensi **Extension Pack for Java**.
2. Buka folder proyek lewat **File → Open Folder...**
3. Buka `src/ui/IkanFrame.java`.
4. Klik **Run** pada method `main`.

### Melalui Terminal

Jalankan dari folder utama proyek.

**Windows (CMD / PowerShell):**

```bash
javac -d bin -cp "lib/*" src/config/*.java src/model/*.java src/dao/*.java src/ui/*.java
java -cp "bin;lib/*" ui.IkanFrame
```

**Linux / macOS:**

```bash
javac -d bin -cp "lib/*" src/config/*.java src/model/*.java src/dao/*.java src/ui/*.java
java -cp "bin:lib/*" ui.IkanFrame
```

---

## Cara Penggunaan Singkat

1. **Tambah Data**: Isi `Kode Ikan`, `Nama Ikan`, pilih `Jenis Air`, isi `Ukuran`, `Harga`, dan `Stok` (contoh: `IK008`, `Cupang Plakat`, `Air Tawar`, `6`, `20000`, `30`), lalu klik **Tambah**.
2. **Ubah / Hapus Data**: Klik satu baris di tabel agar data masuk ke form, ubah lalu klik **Ubah**, atau klik **Hapus** dan konfirmasi.
3. **Bersihkan Form**: Klik **Bersihkan** untuk mengosongkan form dan membatalkan pilihan baris.
4. **Cari Data**: Ketik kata kunci (misalnya `laut` atau `koi`) pada kolom pencarian lalu klik **Cari** atau tekan `Enter`. Klik **Tampilkan Semua** untuk kembali ke seluruh data.

---

## Pemecahan Masalah

| Pesan error | Penyebab | Solusi |
| ----------- | -------- | ------ |
| `Communications link failure` | MySQL belum menyala atau port salah | Jalankan MySQL (XAMPP → Start), cek port 3306 |
| `No suitable driver` / `ClassNotFoundException: com.mysql...` | File `.jar` tidak ada di classpath | Pastikan `.jar` ada di `lib/` dan perintah memakai `-cp "lib/*"` |
| `Access denied for user 'root'` | Password salah | Sesuaikan `PASSWORD` di `Koneksi.java` |
| `package config does not exist` | Struktur folder atau `package` tidak cocok | File harus di `src/config/` dan berisi `package config;` |
| `Could not find or load main class ui.IkanFrame` | Dijalankan dari folder yang salah | Jalankan dari folder utama proyek (Windows memakai `;`, Linux/macOS `:`) |

---

## Konsep yang Dipelajari

| Konsep | Lokasi |
| ------ | ------ |
| Koneksi JDBC & inisialisasi tabel otomatis | `Koneksi` |
| Kelas model / entitas | `Ikan` |
| Pola DAO + `PreparedStatement` | `IkanDAO` |
| Query agregat (`COUNT`, `SUM`) | `IkanDAO.ringkasan` |
| Transaksi manual (`commit` / `rollback`) | `IkanDAO.jalankanUpdate` |
| `Thread` + generics (`Callable<T>`, `Consumer<T>`) | `IkanFrame.latar` |
| Pembaruan UI yang aman di EDT | `SwingUtilities.invokeLater` |
| Validasi input | `IkanFrame.bacaForm` |

---

## Teknologi

- Java (Swing, JDBC, Thread)
- MySQL
- MySQL Connector/J
- Visual Studio Code
