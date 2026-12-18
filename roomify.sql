-- phpMyAdmin SQL Dump
-- version 5.2.3
-- https://www.phpmyadmin.net/
--
-- Host: localhost:3308
-- Generation Time: Dec 15, 2026 at 08:23 AM
-- Server version: 8.4.3
-- PHP Version: 8.3.30

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `roomify`
--

-- --------------------------------------------------------

--
-- Table structure for table `kamar`
--

CREATE TABLE `kamar` (
  `id` int NOT NULL,
  `nomor` varchar(10) NOT NULL,
  `tanggal` date NOT NULL,
  `tipe` varchar(30) NOT NULL,
  `harga` decimal(12,2) NOT NULL,
  `kapasitas` int NOT NULL,
  `aktif` tinyint(1) NOT NULL DEFAULT '1'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `kamar`
--

INSERT INTO `kamar` (`id`, `nomor`, `tanggal`, `tipe`, `harga`, `kapasitas`, `aktif`) VALUES
(1, '001', '2026-12-15', 'Regular', 200000.00, 2, 1);

-- --------------------------------------------------------

--
-- Table structure for table `meja_restoran`
--

CREATE TABLE `meja_restoran` (
  `id` int NOT NULL,
  `nomor` varchar(10) NOT NULL,
  `tanggal` date NOT NULL,
  `kapasitas` int NOT NULL,
  `biaya` decimal(12,2) NOT NULL,
  `aktif` tinyint(1) NOT NULL DEFAULT '1'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- --------------------------------------------------------

--
-- Table structure for table `reservasi`
--

CREATE TABLE `reservasi` (
  `id` int NOT NULL,
  `kode` varchar(20) NOT NULL,
  `user_id` int NOT NULL,
  `jenis` enum('KAMAR','RESTO','KOLAM') NOT NULL,
  `id_layanan` int NOT NULL,
  `tgl_mulai` date NOT NULL,
  `tgl_selesai` date NOT NULL,
  `jam` time DEFAULT NULL,
  `jumlah_orang` int NOT NULL,
  `harga_satuan` decimal(12,2) NOT NULL,
  `diskon_persen` decimal(4,2) NOT NULL,
  `total` decimal(12,2) NOT NULL,
  `metode` enum('QR','ON_SITE') NOT NULL,
  `status` enum('MENUNGGU','DIKONFIRMASI','CHECK_IN','CHECK_OUT','EXPIRED','BATAL') NOT NULL,
  `status_bayar` enum('BELUM_BAYAR','MENUNGGU_VERIFIKASI','LUNAS') NOT NULL,
  `expired_at` datetime DEFAULT NULL,
  `dibuat` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `reservasi`
--

INSERT INTO `reservasi` (`id`, `kode`, `user_id`, `jenis`, `id_layanan`, `tgl_mulai`, `tgl_selesai`, `jam`, `jumlah_orang`, `harga_satuan`, `diskon_persen`, `total`, `metode`, `status`, `status_bayar`, `expired_at`, `dibuat`) VALUES
(1, 'RF-9FB14C8A', 1, 'KAMAR', 1, '2026-12-15', '2026-12-16', NULL, 2, 200000.00, 0.15, 297500.00, 'QR', 'CHECK_OUT', 'LUNAS', NULL, '2026-12-15 08:20:45');

-- --------------------------------------------------------

--
-- Table structure for table `reservasi_addon`
--

CREATE TABLE `reservasi_addon` (
  `id` int NOT NULL,
  `reservasi_id` int NOT NULL,
  `nama` varchar(50) NOT NULL,
  `harga` decimal(12,2) NOT NULL,
  `jumlah` int NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `reservasi_addon`
--

INSERT INTO `reservasi_addon` (`id`, `reservasi_id`, `nama`, `harga`, `jumlah`) VALUES
(1, 1, 'Extra Bed', 150000.00, 1);

-- --------------------------------------------------------

--
-- Table structure for table `sesi_kolam`
--

CREATE TABLE `sesi_kolam` (
  `id` int NOT NULL,
  `nama` varchar(30) NOT NULL,
  `tanggal` date NOT NULL,
  `jam_mulai` time NOT NULL,
  `jam_selesai` time NOT NULL,
  `harga` decimal(12,2) NOT NULL,
  `kuota` int NOT NULL,
  `aktif` tinyint(1) NOT NULL DEFAULT '1'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

CREATE TABLE `users` (
  `id` int NOT NULL,
  `username` varchar(50) NOT NULL,
  `password` char(64) NOT NULL,
  `nama` varchar(100) NOT NULL,
  `no_hp` varchar(20) DEFAULT NULL,
  `role` enum('ADMIN','REGULER','MEMBER') NOT NULL DEFAULT 'REGULER'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `users`
--

INSERT INTO `users` (`id`, `username`, `password`, `nama`, `no_hp`, `role`) VALUES
(1, 'naiaero', '5e884898da28047151d0e56f8dc6292773603d0d6aabbdd62a11ef721d1542d8', 'Naila Fahdi', '08123456789', 'MEMBER'),
(2, 'admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'Administrator', '081234567890', 'ADMIN');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `kamar`
--
ALTER TABLE `kamar`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `nomor_tanggal` (`nomor`, `tanggal`);

--
-- Indexes for table `meja_restoran`
--
ALTER TABLE `meja_restoran`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `nomor_tanggal` (`nomor`, `tanggal`);

--
-- Indexes for table `reservasi`
--
ALTER TABLE `reservasi`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `kode` (`kode`),
  ADD KEY `user_id` (`user_id`);

--
-- Indexes for table `reservasi_addon`
--
ALTER TABLE `reservasi_addon`
  ADD PRIMARY KEY (`id`),
  ADD KEY `reservasi_id` (`reservasi_id`);

--
-- Indexes for table `sesi_kolam`
--
ALTER TABLE `sesi_kolam`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `username` (`username`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `kamar`
--
ALTER TABLE `kamar`
  MODIFY `id` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `meja_restoran`
--
ALTER TABLE `meja_restoran`
  MODIFY `id` int NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `reservasi`
--
ALTER TABLE `reservasi`
  MODIFY `id` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `reservasi_addon`
--
ALTER TABLE `reservasi_addon`
  MODIFY `id` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `sesi_kolam`
--
ALTER TABLE `sesi_kolam`
  MODIFY `id` int NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `users`
--
ALTER TABLE `users`
  MODIFY `id` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `reservasi`
--
ALTER TABLE `reservasi`
  ADD CONSTRAINT `reservasi_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`);

--
-- Constraints for table `reservasi_addon`
--
ALTER TABLE `reservasi_addon`
  ADD CONSTRAINT `reservasi_addon_ibfk_1` FOREIGN KEY (`reservasi_id`) REFERENCES `reservasi` (`id`) ON DELETE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
