-- ============================================
-- DATABASE: db_berkah_jaya_v2
-- Toko Berkah Jaya POS System
-- Import file ini ke phpMyAdmin
-- ============================================

DROP DATABASE IF EXISTS db_berkah_jaya_v2;
CREATE DATABASE db_berkah_jaya_v2;
USE db_berkah_jaya_v2;

-- ============================================
-- TABEL: tb_kategori
-- ============================================
CREATE TABLE tb_kategori (
    id_kategori INT AUTO_INCREMENT PRIMARY KEY,
    nama_kategori VARCHAR(50) NOT NULL
) ENGINE=InnoDB;

-- ============================================
-- TABEL: tb_barang
-- ============================================
CREATE TABLE tb_barang (
    id_barang VARCHAR(10) PRIMARY KEY,
    id_kategori INT NOT NULL,
    nama_barang VARCHAR(100) NOT NULL,
    satuan VARCHAR(20) NOT NULL,
    harga_jual DOUBLE NOT NULL,
    stok INT NOT NULL DEFAULT 0,
    FOREIGN KEY (id_kategori) REFERENCES tb_kategori(id_kategori)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- ============================================
-- TABEL: tb_customer
-- ============================================
CREATE TABLE tb_customer (
    id_customer VARCHAR(10) PRIMARY KEY,
    nama_customer VARCHAR(100) NOT NULL,
    alamat TEXT,
    telepon VARCHAR(15)
) ENGINE=InnoDB;

-- ============================================
-- TABEL: tb_user
-- ============================================
CREATE TABLE tb_user (
    id_user INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    nama_lengkap VARCHAR(100) NOT NULL,
    level ENUM('Admin', 'Petugas') NOT NULL DEFAULT 'Petugas'
) ENGINE=InnoDB;

-- ============================================
-- TABEL: tb_penjualan (HEADER TRANSAKSI)
-- ============================================
CREATE TABLE tb_penjualan (
    id_jual INT AUTO_INCREMENT PRIMARY KEY,
    no_faktur VARCHAR(20) NOT NULL UNIQUE,
    tgl_transaksi DATE NOT NULL,
    id_customer VARCHAR(10) NOT NULL,
    total_bayar DOUBLE NOT NULL DEFAULT 0,
    id_user INT NOT NULL,
    FOREIGN KEY (id_customer) REFERENCES tb_customer(id_customer)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    FOREIGN KEY (id_user) REFERENCES tb_user(id_user)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- ============================================
-- TABEL: tb_detail_penjualan (DETAIL ITEM)
-- ============================================
CREATE TABLE tb_detail_penjualan (
    id_detail INT AUTO_INCREMENT PRIMARY KEY,
    id_jual INT NOT NULL,
    id_barang VARCHAR(10) NOT NULL,
    harga_satuan DOUBLE NOT NULL,
    jumlah_beli INT NOT NULL,
    subtotal DOUBLE NOT NULL,
    FOREIGN KEY (id_jual) REFERENCES tb_penjualan(id_jual)
        ON UPDATE CASCADE ON DELETE CASCADE,
    FOREIGN KEY (id_barang) REFERENCES tb_barang(id_barang)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- ============================================
-- DATA SAMPLE
-- ============================================

-- Insert Kategori
INSERT INTO tb_kategori (nama_kategori) VALUES
('Makanan'),
('Minuman'),
('Snack'),
('Alat Tulis'),
('Peralatan Rumah Tangga');

-- Insert Barang
INSERT INTO tb_barang (id_barang, id_kategori, nama_barang, satuan, harga_jual, stok) VALUES
('BRG001', 1, 'Beras Premium 5kg', 'Karung', 75000, 50),
('BRG002', 1, 'Minyak Goreng 2L', 'Botol', 35000, 80),
('BRG003', 2, 'Aqua 600ml', 'Botol', 4000, 200),
('BRG004', 2, 'Teh Botol Sosro', 'Botol', 5000, 150),
('BRG005', 3, 'Chitato 68g', 'Bungkus', 12000, 100),
('BRG006', 3, 'Oreo 137g', 'Bungkus', 10000, 120),
('BRG007', 4, 'Pulpen Standard', 'Pcs', 3000, 200),
('BRG008', 4, 'Buku Tulis 58 Lembar', 'Pcs', 5000, 150),
('BRG009', 5, 'Sabun Cuci Piring', 'Botol', 8000, 75),
('BRG010', 5, 'Sapu Ijuk', 'Pcs', 25000, 30);

-- Insert Customer
INSERT INTO tb_customer (id_customer, nama_customer, alamat, telepon) VALUES
('CST001', 'Budi Santoso', 'Jl. Merdeka No. 10, Jakarta', '081234567890'),
('CST002', 'Siti Aisyah', 'Jl. Sudirman No. 25, Bandung', '082345678901'),
('CST003', 'Ahmad Fauzi', 'Jl. Gatot Subroto No. 5, Surabaya', '083456789012'),
('CST004', 'Dewi Lestari', 'Jl. Diponegoro No. 15, Yogyakarta', '084567890123'),
('CST005', 'Rina Wulandari', 'Jl. Pahlawan No. 8, Semarang', '085678901234');

-- Insert User (password: admin123 dan petugas123)
INSERT INTO tb_user (username, password, nama_lengkap, level) VALUES
('admin', 'admin123', 'Administrator', 'Admin'),
('petugas1', 'petugas123', 'Andi Pratama', 'Petugas'),
('petugas2', 'petugas123', 'Rina Susanti', 'Petugas');

-- Insert Sample Penjualan (Header)
INSERT INTO tb_penjualan (no_faktur, tgl_transaksi, id_customer, total_bayar, id_user) VALUES
('FKT-20260501-001', '2026-05-01', 'CST001', 170000, 1),
('FKT-20260501-002', '2026-05-01', 'CST002', 20000, 2),
('FKT-20260502-001', '2026-05-02', 'CST003', 36000, 1),
('FKT-20260503-001', '2026-05-03', 'CST001', 35000, 2),
('FKT-20260504-001', '2026-05-04', 'CST004', 30000, 1);

-- Insert Sample Detail Penjualan
INSERT INTO tb_detail_penjualan (id_jual, id_barang, harga_satuan, jumlah_beli, subtotal) VALUES
-- Faktur 1: Budi beli Beras 2 + Aqua 5
(1, 'BRG001', 75000, 2, 150000),
(1, 'BRG003', 4000, 5, 20000),
-- Faktur 2: Siti beli Aqua 5
(2, 'BRG003', 4000, 5, 20000),
-- Faktur 3: Ahmad beli Chitato 3
(3, 'BRG005', 12000, 3, 36000),
-- Faktur 4: Budi beli Minyak 1
(4, 'BRG002', 35000, 1, 35000),
-- Faktur 5: Dewi beli Pulpen 10
(5, 'BRG007', 3000, 10, 30000);
