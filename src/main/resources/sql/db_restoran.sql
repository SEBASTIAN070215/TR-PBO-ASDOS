CREATE DATABASE IF NOT EXISTS db_restoran;
USE db_restoran;

CREATE TABLE users (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nama VARCHAR(100) NOT NULL,
  username VARCHAR(50) UNIQUE NOT NULL,
  password VARCHAR(255) NOT NULL,
  email VARCHAR(100),
  no_hp VARCHAR(20),
  role ENUM('ADMIN','MEMBER') NOT NULL
);

CREATE TABLE menu (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nama VARCHAR(100) NOT NULL,
  jenis ENUM('MAKANAN','MINUMAN','PAKET') NOT NULL,
  harga DOUBLE NOT NULL,
  stok INT DEFAULT 0,
  diskon_persen DOUBLE DEFAULT 0
);

CREATE TABLE sesi_waktu (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nama_sesi VARCHAR(30) NOT NULL,
  jam_mulai TIME NOT NULL,
  jam_selesai TIME NOT NULL
);

CREATE TABLE meja (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nomor_meja INT UNIQUE NOT NULL,
  kapasitas INT NOT NULL,
  area ENUM('INDOOR','OUTDOOR','VIP') NOT NULL,
  biaya_tambahan DOUBLE DEFAULT 0
);

CREATE TABLE pengaturan_harga (
  id INT PRIMARY KEY DEFAULT 1,
  biaya_reservasi DOUBLE DEFAULT 0,
  service_persen DOUBLE DEFAULT 0,
  pajak_persen DOUBLE DEFAULT 10
);

CREATE TABLE reservasi (
  id INT AUTO_INCREMENT PRIMARY KEY,
  id_member INT NOT NULL,
  id_meja INT NOT NULL,
  id_sesi INT NOT NULL,
  tanggal DATE NOT NULL,
  status ENUM('AKTIF','BATAL','SELESAI') DEFAULT 'AKTIF',
  total_harga DOUBLE DEFAULT 0,
  FOREIGN KEY (id_member) REFERENCES users(id),
  FOREIGN KEY (id_meja) REFERENCES meja(id),
  FOREIGN KEY (id_sesi) REFERENCES sesi_waktu(id)
);

CREATE TABLE detail_reservasi (
  id INT AUTO_INCREMENT PRIMARY KEY,
  id_reservasi INT NOT NULL,
  id_menu INT NOT NULL,
  jumlah INT NOT NULL,
  subtotal DOUBLE NOT NULL,
  FOREIGN KEY (id_reservasi) REFERENCES reservasi(id),
  FOREIGN KEY (id_menu) REFERENCES menu(id)
);

CREATE TABLE transaksi (
  id INT AUTO_INCREMENT PRIMARY KEY,
  id_reservasi INT NOT NULL,
  tanggal_bayar DATETIME DEFAULT CURRENT_TIMESTAMP,
  total DOUBLE NOT NULL,
  status ENUM('LUNAS','BATAL') DEFAULT 'LUNAS',
  FOREIGN KEY (id_reservasi) REFERENCES reservasi(id)
);

-- Data awal
INSERT INTO pengaturan_harga (id) VALUES (1);
INSERT INTO sesi_waktu (nama_sesi, jam_mulai, jam_selesai) VALUES
  ('Siang','11:00:00','14:00:00'),
  ('Sore','14:00:00','17:00:00'),
  ('Malam','18:00:00','21:00:00');
-- Admin awal: username=admin, password=admin123 (SHA-256)
INSERT INTO users (nama, username, password, role) VALUES
  ('Administrator','admin','240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9','ADMIN');
