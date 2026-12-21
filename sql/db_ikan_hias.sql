-- =====================================================
-- Skrip SQL manual untuk db_ikan_hias (Toko Ikan Hias)
-- Aplikasi membuat DB & tabel otomatis; skrip ini untuk
-- latihan lewat phpMyAdmin / MySQL Workbench / CLI.
-- =====================================================

-- 1. DDL: buat database dan tabel
CREATE DATABASE IF NOT EXISTS db_ikan_hias;
USE db_ikan_hias;

CREATE TABLE IF NOT EXISTS ikan (
    id         INT PRIMARY KEY AUTO_INCREMENT,
    kode       VARCHAR(12)  NOT NULL UNIQUE,
    nama       VARCHAR(100) NOT NULL,
    jenis      VARCHAR(20)  NOT NULL,
    ukuran_cm  INT          NOT NULL,
    harga      INT          NOT NULL,
    stok       INT          NOT NULL
);

-- 2. INSERT: data contoh (tombol Tambah)
INSERT INTO ikan (kode, nama, jenis, ukuran_cm, harga, stok) VALUES
 ('IK001', 'Cupang Halfmoon',        'Air Tawar',  6,   35000,  25),
 ('IK002', 'Koi Kohaku',             'Air Tawar', 25,  150000,  10),
 ('IK003', 'Arwana Super Red',       'Air Tawar', 30, 2500000,   2),
 ('IK004', 'Guppy Fancy',            'Air Tawar',  4,    5000, 100),
 ('IK005', 'Ikan Badut (Clownfish)', 'Air Laut',   7,   75000,  12),
 ('IK006', 'Blue Tang',              'Air Laut',  10,  250000,   5),
 ('IK007', 'Archerfish',             'Air Payau', 12,   40000,   9);

-- 3. SELECT semua (tombol Tampilkan Semua)
SELECT id, kode, nama, jenis, ukuran_cm, harga, stok FROM ikan ORDER BY nama;

-- 4. SELECT pencarian (tombol Cari)
SELECT id, kode, nama, jenis, ukuran_cm, harga, stok FROM ikan
WHERE kode LIKE '%laut%' OR nama LIKE '%laut%' OR jenis LIKE '%laut%'
ORDER BY nama;

-- 5. UPDATE (tombol Ubah)
UPDATE ikan
SET kode='IK003', nama='Arwana Super Red', jenis='Air Tawar', ukuran_cm=30, harga=2750000, stok=3
WHERE id = 3;

-- 6. DELETE (tombol Hapus)
DELETE FROM ikan WHERE id = 7;

-- 7. Ringkasan di bagian bawah aplikasi
SELECT COUNT(*) AS jenis_ikan, COALESCE(SUM(stok), 0) AS total_ekor,
       COALESCE(SUM(harga * stok), 0) AS nilai
FROM ikan;

-- 8. Query tambahan untuk latihan
SELECT * FROM ikan WHERE stok < 10;                                   -- stok menipis
SELECT jenis, COUNT(*) AS jenis_ikan, SUM(stok) AS total_ekor
FROM ikan GROUP BY jenis;                                             -- rekap per jenis air
SELECT * FROM ikan ORDER BY harga DESC LIMIT 3;                       -- 3 termahal
SELECT nama, harga * stok AS nilai_stok FROM ikan ORDER BY nilai_stok DESC;
SELECT * FROM ikan WHERE ukuran_cm BETWEEN 5 AND 15 ORDER BY ukuran_cm;
