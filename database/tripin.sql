-- Skrip database Tripin (MySQL 8). Jalankan seluruh berkas ini di HeidiSQL atau phpMyAdmin (Laragon).
-- Skrip dapat dijalankan ulang: tabel lama dihapus lalu dibuat kembali beserta data contoh.

CREATE DATABASE IF NOT EXISTS tripin
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE tripin;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS pembatalan_pemesanan;
DROP TABLE IF EXISTS detail_pemesanan;
DROP TABLE IF EXISTS pemesanan;
DROP TABLE IF EXISTS jadwal;
DROP TABLE IF EXISTS sopir;
DROP TABLE IF EXISTS armada;
DROP TABLE IF EXISTS rute;
DROP TABLE IF EXISTS pelanggan;
DROP TABLE IF EXISTS pengguna;
SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE pengguna (
    id_pengguna  INT AUTO_INCREMENT PRIMARY KEY,
    nama_lengkap VARCHAR(100) NOT NULL,
    username     VARCHAR(50)  NOT NULL,
    password     VARCHAR(255) NOT NULL,
    peran        VARCHAR(20)  NOT NULL,
    status_aktif BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT uq_pengguna_username UNIQUE (username),
    CONSTRAINT ck_pengguna_peran CHECK (peran IN ('ADMIN', 'PETUGAS', 'PEMILIK'))
) ENGINE = InnoDB;

CREATE TABLE pelanggan (
    id_pelanggan   INT AUTO_INCREMENT PRIMARY KEY,
    nama_pelanggan VARCHAR(100) NOT NULL,
    no_identitas   VARCHAR(30)  NOT NULL,
    no_telepon     VARCHAR(20),
    alamat         VARCHAR(255),
    CONSTRAINT uq_pelanggan_identitas UNIQUE (no_identitas)
) ENGINE = InnoDB;

-- Master 1: Rute
CREATE TABLE rute (
    id_rute      INT AUTO_INCREMENT PRIMARY KEY,
    kota_asal    VARCHAR(50)   NOT NULL,
    kota_tujuan  VARCHAR(50)   NOT NULL,
    jarak_km     DECIMAL(7, 2) NOT NULL,
    harga_tiket  DECIMAL(12, 2) NOT NULL,
    status_aktif BOOLEAN       NOT NULL DEFAULT TRUE,
    CONSTRAINT uq_rute_kota UNIQUE (kota_asal, kota_tujuan),
    CONSTRAINT ck_rute_harga CHECK (harga_tiket >= 0)
) ENGINE = InnoDB;

-- Master 2: Armada
CREATE TABLE armada (
    id_armada       INT AUTO_INCREMENT PRIMARY KEY,
    no_polisi       VARCHAR(15) NOT NULL,
    jenis_kendaraan VARCHAR(50) NOT NULL,
    kapasitas_kursi INT         NOT NULL,
    status_armada   VARCHAR(20) NOT NULL DEFAULT 'Aktif',
    CONSTRAINT uq_armada_nopol UNIQUE (no_polisi),
    CONSTRAINT ck_armada_kursi CHECK (kapasitas_kursi > 0)
) ENGINE = InnoDB;

CREATE TABLE sopir (
    id_sopir     INT AUTO_INCREMENT PRIMARY KEY,
    nama_sopir   VARCHAR(100) NOT NULL,
    no_telepon   VARCHAR(20),
    no_sim       VARCHAR(30)  NOT NULL,
    status_aktif BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT uq_sopir_sim UNIQUE (no_sim)
) ENGINE = InnoDB;

CREATE TABLE jadwal (
    id_jadwal         INT AUTO_INCREMENT PRIMARY KEY,
    id_rute           INT         NOT NULL,
    id_armada         INT         NOT NULL,
    id_sopir          INT         NOT NULL,
    tanggal_berangkat DATE        NOT NULL,
    waktu_berangkat   TIME        NOT NULL,
    status_jadwal     VARCHAR(20) NOT NULL DEFAULT 'Terjadwal',
    CONSTRAINT fk_jadwal_rute   FOREIGN KEY (id_rute)   REFERENCES rute (id_rute),
    CONSTRAINT fk_jadwal_armada FOREIGN KEY (id_armada) REFERENCES armada (id_armada),
    CONSTRAINT fk_jadwal_sopir  FOREIGN KEY (id_sopir)  REFERENCES sopir (id_sopir),
    CONSTRAINT uq_jadwal_armada UNIQUE (id_armada, tanggal_berangkat, waktu_berangkat)
) ENGINE = InnoDB;

CREATE TABLE pemesanan (
    id_pemesanan      INT AUTO_INCREMENT PRIMARY KEY,
    kode_pemesanan    VARCHAR(20)    NOT NULL,
    id_pelanggan      INT            NOT NULL,
    id_jadwal         INT            NOT NULL,
    id_petugas        INT            NOT NULL,
    tanggal_pemesanan DATE           NOT NULL,
    total_bayar       DECIMAL(12, 2) NOT NULL DEFAULT 0,
    status_pembayaran VARCHAR(20)    NOT NULL DEFAULT 'Belum Lunas',
    status_pemesanan  VARCHAR(20)    NOT NULL DEFAULT 'Aktif',
    CONSTRAINT uq_pemesanan_kode UNIQUE (kode_pemesanan),
    CONSTRAINT fk_pemesanan_pelanggan FOREIGN KEY (id_pelanggan) REFERENCES pelanggan (id_pelanggan),
    CONSTRAINT fk_pemesanan_jadwal    FOREIGN KEY (id_jadwal)    REFERENCES jadwal (id_jadwal),
    CONSTRAINT fk_pemesanan_petugas   FOREIGN KEY (id_petugas)   REFERENCES pengguna (id_pengguna)
) ENGINE = InnoDB;

-- id_jadwal dipertahankan di sini agar satu kursi tidak dapat dipesan dua kali pada jadwal yang sama.
CREATE TABLE detail_pemesanan (
    id_detail    INT AUTO_INCREMENT PRIMARY KEY,
    id_pemesanan INT            NOT NULL,
    id_jadwal    INT            NOT NULL,
    nomor_kursi  VARCHAR(5)     NOT NULL,
    harga_tiket  DECIMAL(12, 2) NOT NULL,
    CONSTRAINT fk_detail_pemesanan FOREIGN KEY (id_pemesanan) REFERENCES pemesanan (id_pemesanan) ON DELETE CASCADE,
    CONSTRAINT fk_detail_jadwal    FOREIGN KEY (id_jadwal)    REFERENCES jadwal (id_jadwal),
    CONSTRAINT uq_detail_kursi UNIQUE (id_jadwal, nomor_kursi)
) ENGINE = InnoDB;

CREATE TABLE pembatalan_pemesanan (
    id_pembatalan      INT AUTO_INCREMENT PRIMARY KEY,
    id_pemesanan       INT          NOT NULL,
    id_pengguna        INT          NOT NULL,
    tanggal_pembatalan DATE         NOT NULL,
    alasan             VARCHAR(255),
    CONSTRAINT uq_pembatalan_pemesanan UNIQUE (id_pemesanan),
    CONSTRAINT fk_pembatalan_pemesanan FOREIGN KEY (id_pemesanan) REFERENCES pemesanan (id_pemesanan),
    CONSTRAINT fk_pembatalan_pengguna  FOREIGN KEY (id_pengguna)  REFERENCES pengguna (id_pengguna)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------------
-- Data contoh
-- ---------------------------------------------------------------------------
-- Kata sandi contoh bukan kata sandi asli. Aplikasi belum memakai login pada checkpoint ini.
INSERT INTO pengguna (nama_lengkap, username, password, peran) VALUES
    ('Administrator Tripin', 'admin',   'contoh-hash-admin',   'ADMIN'),
    ('Petugas Loket',        'petugas', 'contoh-hash-petugas', 'PETUGAS'),
    ('Pemilik Tripin',       'pemilik', 'contoh-hash-pemilik', 'PEMILIK');

INSERT INTO pelanggan (nama_pelanggan, no_identitas, no_telepon, alamat) VALUES
    ('Rahmat Hidayat',  '6371010101900001', '081250001111', 'Banjarmasin'),
    ('Siti Aminah',     '6372020202920002', '081250002222', 'Banjarbaru'),
    ('Budi Santoso',    '6303030303880003', '081250003333', 'Martapura'),
    ('Norhayati',       '6304040404950004', '081250004444', 'Kandangan'),
    ('Muhammad Ridho',  '6305050505970005', '081250005555', 'Barabai');

-- Master 1: rute (6 baris)
INSERT INTO rute (kota_asal, kota_tujuan, jarak_km, harga_tiket, status_aktif) VALUES
    ('Banjarmasin', 'Banjarbaru',  35.00,  40000.00, TRUE),
    ('Banjarmasin', 'Martapura',   42.00,  45000.00, TRUE),
    ('Banjarmasin', 'Kandangan',  135.00, 100000.00, TRUE),
    ('Banjarmasin', 'Barabai',    165.00, 120000.00, TRUE),
    ('Banjarmasin', 'Tanjung',    220.00, 150000.00, TRUE),
    ('Banjarbaru',  'Kandangan',  100.00,  80000.00, FALSE);

-- Master 2: armada (6 baris)
INSERT INTO armada (no_polisi, jenis_kendaraan, kapasitas_kursi, status_armada) VALUES
    ('DA 1234 AB', 'Toyota Avanza',   7,  'Aktif'),
    ('DA 5678 CD', 'Toyota HiAce',    10, 'Aktif'),
    ('DA 9012 EF', 'Daihatsu Xenia',  7,  'Perbaikan'),
    ('DA 3456 GH', 'Toyota Innova',   7,  'Aktif'),
    ('DA 7890 IJ', 'Isuzu ELF',       14, 'Aktif'),
    ('DA 2468 KL', 'Mitsubishi L300', 12, 'Aktif');

INSERT INTO sopir (nama_sopir, no_telepon, no_sim) VALUES
    ('Hasanuddin', '081340001111', 'SIM-A-0001'),
    ('Yusuf Rahman', '081340002222', 'SIM-A-0002'),
    ('Agus Salim', '081340003333', 'SIM-A-0003'),
    ('Fahrul Razi', '081340004444', 'SIM-A-0004'),
    ('Noor Iman', '081340005555', 'SIM-A-0005');

-- Jadwal memakai rute 1 sampai 3 dan armada 1, 2, 4: rute dan armada tersebut tidak dapat dihapus
-- (dipakai untuk memperlihatkan pesan penolakan foreign key pada video demo).
-- Tanggal berangkat dihitung dari hari skrip dijalankan (besok dan lusa), karena jadwal yang sudah
-- lewat tidak dapat dipesan. Jalankan ulang skrip ini bila jadwal contoh sudah lewat.
INSERT INTO jadwal (id_rute, id_armada, id_sopir, tanggal_berangkat, waktu_berangkat, status_jadwal) VALUES
    (1, 1, 1, CURDATE() + INTERVAL 1 DAY, '07:00:00', 'Terjadwal'),
    (2, 2, 2, CURDATE() + INTERVAL 1 DAY, '09:00:00', 'Terjadwal'),
    (3, 4, 3, CURDATE() + INTERVAL 2 DAY, '08:00:00', 'Terjadwal'),
    (1, 2, 4, CURDATE() + INTERVAL 2 DAY, '13:00:00', 'Terjadwal');

INSERT INTO pemesanan (kode_pemesanan, id_pelanggan, id_jadwal, id_petugas, tanggal_pemesanan, total_bayar, status_pembayaran) VALUES
    ('TRP-20261213-001', 1, 1, 2, '2026-12-13', 80000.00, 'Lunas'),
    ('TRP-20261213-002', 2, 2, 2, '2026-12-13', 45000.00, 'Belum Lunas');

INSERT INTO detail_pemesanan (id_pemesanan, id_jadwal, nomor_kursi, harga_tiket) VALUES
    (1, 1, 'A1', 40000.00),
    (1, 1, 'A2', 40000.00),
    (2, 2, 'B1', 45000.00);
