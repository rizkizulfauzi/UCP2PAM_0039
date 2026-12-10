-- =====================================================================
-- TernakKU - Skema + data awal database `ternak`
-- Aman dijalankan berulang kali (CREATE TABLE IF NOT EXISTS + INSERT IGNORE)
--   mysql -u root -p < schema_seed.sql
-- =====================================================================

CREATE DATABASE IF NOT EXISTS `ternak`
  DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE `ternak`;

-- Tabel user (credentials pengguna) -- model: Account.model.js
CREATE TABLE IF NOT EXISTS `accounts` (
  `id`        CHAR(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  `username`  VARCHAR(255) NOT NULL,
  `password`  VARCHAR(255) NOT NULL,
  `email`     VARCHAR(255) NOT NULL,
  `createdAt` DATETIME NOT NULL,
  `updatedAt` DATETIME NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `username` (`username`),
  UNIQUE KEY `email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Tabel katalog hewan ternak -- model: Hewan.model.js
CREATE TABLE IF NOT EXISTS `hewans` (
  `id`            INT NOT NULL AUTO_INCREMENT,
  `nama`          VARCHAR(255) NOT NULL,
  `jenis`         VARCHAR(255) NOT NULL,
  `tanggal_lahir` DATE DEFAULT NULL,
  `harga`         INT NOT NULL,
  `status`        ENUM('tersedia','terjual') DEFAULT 'tersedia',
  `createdAt`     DATETIME NOT NULL,
  `updatedAt`     DATETIME NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uniq_hewans_nama` (`nama`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Akun demo (password: Admin12345, hash bcrypt cost 10)
INSERT IGNORE INTO `accounts` (`id`, `username`, `password`, `email`, `createdAt`, `updatedAt`) VALUES
  ('1f05912f-89fe-4da4-adb5-595f1b872fd7', 'admin', '$2b$10$giGWcF1i.BGBkDsjwKhI6.5AhAUQ2EO6j33map6L8PEwMbg./tP5u', 'admin@ternakku.local', NOW(), NOW());

-- Data awal katalog hewan
INSERT IGNORE INTO `hewans` (`id`, `nama`, `jenis`, `tanggal_lahir`, `harga`, `status`, `createdAt`, `updatedAt`) VALUES
  (1, 'Sapi Limosin 01',  'Sapi',    '2023-04-12', 18500000, 'tersedia', NOW(), NOW()),
  (2, 'Kambing Etawa 02', 'Kambing', '2024-01-20',  3200000, 'tersedia', NOW(), NOW()),
  (3, 'Domba Garut 03',   'Domba',   '2023-11-05',  4100000, 'tersedia', NOW(), NOW()),
  (4, 'Ayam Kampung 04',  'Ayam',    '2025-06-15',    75000, 'tersedia', NOW(), NOW()),
  (5, 'Sapi Brahman 05',  'Sapi',    '2022-09-30', 21000000, 'tersedia', NOW(), NOW());
