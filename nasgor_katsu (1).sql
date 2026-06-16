-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Jun 16, 2026 at 10:47 PM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `nasgor_katsu`
--

-- --------------------------------------------------------

--
-- Table structure for table `bahan`
--

CREATE TABLE `bahan` (
  `id_bahan` varchar(10) NOT NULL,
  `nama_bahan` varchar(100) NOT NULL,
  `stok` double NOT NULL DEFAULT 0,
  `satuan` varchar(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `bahan`
--

INSERT INTO `bahan` (`id_bahan`, `nama_bahan`, `stok`, `satuan`) VALUES
('BHN-001', 'Tester', 200, 'Sendok Teh (sdt)'),
('BHN-002', 'Mie Kuning', 500, 'Gram (gr)'),
('BHN-003', 'Telur Ayam', 498, 'Gram (gr)'),
('BHN-004', 'Bawang Merah', 480, 'Gram (gr)'),
('BHN-005', 'Bawang Putih', 490, 'Gram (gr)'),
('BHN-006', 'Kecap Manis', 480, 'Mililiter (ml)'),
('BHN-007', 'Minyak Goreng', 470, 'Mililiter (ml)'),
('BHN-008', 'Udang Segar', 500, 'Gram (gr)'),
('BHN-009', 'Cumi-Cumi', 500, 'Gram (gr)'),
('BHN-010', 'Daging Kambing', 500, 'Gram (gr)'),
('BHN-011', 'Daging Ayam', 1, 'Gram (gr)'),
('BHN-012', 'Kol / Kubis', 500, 'Gram (gr)'),
('BHN-013', 'Wortel', 500, 'Gram (gr)'),
('BHN-014', 'Daun Bawang', 500, 'Gram (gr)'),
('BHN-015', 'Garam', 500, 'Gram (gr)'),
('BHN-016', 'Merica Bubuk', 500, 'Gram (gr)'),
('BHN-017', 'Teh Celup', 499, 'Pieces (pcs)'),
('BHN-018', 'Jeruk Peras', 500, 'Gram (gr)'),
('BHN-019', 'Gula Pasir', 485, 'Gram (gr)'),
('BHN-020', 'Tempe', 500, 'Gram (gr)'),
('BHN-021', 'Tahu Putih', 500, 'Gram (gr)'),
('BHN-022', 'Pisang', 500, 'Buah (bh)'),
('BHN-023', 'Pete', 500, 'Gram (gr)'),
('BHN-024', 'Kopi Bubuk', 500, 'Gram (gr)'),
('BHN-025', 'Susu Kental Manis', 500, 'Mililiter (ml)'),
('BHN-026', 'Lemon', 500, 'Gram (gr)'),
('BHN-027', 'tester2', 500, 'Gram (gr)');

-- --------------------------------------------------------

--
-- Table structure for table `detail_pembelian`
--

CREATE TABLE `detail_pembelian` (
  `id_detail_pembelian` varchar(30) NOT NULL,
  `id_pembelian` varchar(20) NOT NULL,
  `id_bahan` varchar(10) NOT NULL,
  `jumlah` double NOT NULL,
  `harga_beli` decimal(10,2) NOT NULL,
  `subtotal` decimal(10,2) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `detail_pembelian`
--

INSERT INTO `detail_pembelian` (`id_detail_pembelian`, `id_pembelian`, `id_bahan`, `jumlah`, `harga_beli`, `subtotal`) VALUES
('DTL-B-001', 'BELI-20260508-001', 'BHN-001', 20000, 10.00, 200000.00),
('DTL-B-002', 'BELI-20260508-001', 'BHN-003', 100, 500.00, 50000.00),
('DTL-B-003', 'BELI-20260508-001', 'BHN-012', 5000, 5.00, 25000.00),
('DTL-B-004', 'BELI-20260508-001', 'BHN-013', 3000, 8.00, 24000.00),
('DTL-B-005', 'BELI-20260508-001', 'BHN-014', 1000, 20.00, 20000.00),
('DTL-B-006', 'BELI-20260508-001', 'BHN-022', 50, 620.00, 31000.00),
('DTL-B-007', 'BELI-20260508-002', 'BHN-004', 3000, 25.00, 75000.00),
('DTL-B-008', 'BELI-20260508-002', 'BHN-005', 2000, 30.00, 60000.00),
('DTL-B-009', 'BELI-20260508-002', 'BHN-015', 2000, 10.00, 20000.00),
('DTL-B-010', 'BELI-20260508-002', 'BHN-016', 500, 50.00, 25000.00),
('DTL-B-011', 'BELI-20260509-003', 'BHN-007', 10000, 12.00, 120000.00),
('DTL-B-012', 'BELI-20260509-004', 'BHN-008', 3000, 80.00, 240000.00),
('DTL-B-013', 'BELI-20260509-004', 'BHN-009', 2000, 75.00, 150000.00),
('DTL-B-014', 'BELI-20260509-004', 'BHN-010', 600, 150.00, 90000.00),
('DTL-B-015', 'BELI-20260510-005', 'BHN-002', 8000, 15.00, 120000.00),
('DTL-B-016', 'BELI-20260510-005', 'BHN-006', 5000, 20.00, 100000.00),
('DTL-B-017', 'BELI-20260510-005', 'BHN-019', 5000, 8.00, 40000.00),
('DTL-B-018', 'BELI-20260510-005', 'BHN-017', 100, 150.00, 15000.00),
('DTL-B-019', 'BELI-20260511-006', 'BHN-011', 5000, 45.00, 225000.00),
('DTL-B-020', 'BELI-20260511-006', 'BHN-020', 5000, 15.00, 75000.00),
('DTL-B-021', 'BELI-20260511-006', 'BHN-021', 2000, 5.00, 10000.00),
('DTL-B-022', 'BELI-20260512-007', 'BHN-004', 2000, 25.00, 50000.00),
('DTL-B-023', 'BELI-20260512-007', 'BHN-024', 1000, 70.00, 70000.00),
('DTL-B-024', 'BELI-20260512-007', 'BHN-023', 1000, 30.00, 30000.00),
('DTL-B-025', 'BELI-20260513-008', 'BHN-008', 4000, 80.00, 320000.00),
('DTL-B-026', 'BELI-20260513-008', 'BHN-009', 2000, 75.00, 150000.00),
('DTL-B-027', 'BELI-20260513-008', 'BHN-010', 333, 150.00, 49950.00),
('DTL-B-028', 'BELI-20260514-009', 'BHN-007', 8000, 12.00, 96000.00),
('DTL-B-029', 'BELI-20260514-009', 'BHN-025', 500, 8.00, 4000.00),
('DTL-B-030', 'BELI-20260515-010', 'BHN-001', 15000, 10.00, 150000.00),
('DTL-B-031', 'BELI-20260515-010', 'BHN-003', 80, 500.00, 40000.00),
('DTL-B-032', 'BELI-20260515-010', 'BHN-018', 60, 350.00, 21000.00),
('DTL-B-033', 'BELI-20260515-010', 'BHN-014', 800, 23.75, 19000.00),
('DTL-B-034', 'BELI-20260615-001', 'BHN-001', 10, 10000.00, 100000.00),
('DTL-B-035', 'BELI-20260615-002', 'BHN-004', 1, 10.00, 10.00),
('DTL-B-036', 'BELI-20260615-003', 'BHN-001', 100000, 10.00, 1000000.00),
('DTL-B-037', 'BELI-20260615-003', 'BHN-026', 10000, 100.00, 1000000.00),
('DTL-B-038', 'BELI-20260615-004', 'BHN-005', 5, 10000.00, 50000.00),
('DTL-B-039', 'BELI-20260615-005', 'BHN-027', 100000, 10.00, 1000000.00),
('DTL-B-040', 'BELI-20260516-011', 'BHN-010', 2, 100000.00, 200000.00),
('DTL-B-041', 'BELI-20260516-011', 'BHN-015', 20, 10.00, 200.00),
('DTL-B-042', 'BELI-20260516-012', 'BHN-016', 2, 10000.00, 20000.00),
('DTL-B-043', 'BELI-20260516-013', 'BHN-004', 20, 10000.00, 200000.00),
('DTL-B-044', 'BELI-20260516-013', 'BHN-011', 10000, 10.00, 100000.00);

-- --------------------------------------------------------

--
-- Table structure for table `detail_transaksi`
--

CREATE TABLE `detail_transaksi` (
  `id_detail_transaksi` varchar(30) NOT NULL,
  `id_transaksi` varchar(20) NOT NULL,
  `id_menu` varchar(10) NOT NULL,
  `jumlah` int(11) NOT NULL,
  `harga_snapshot` decimal(10,2) NOT NULL,
  `subtotal` decimal(10,2) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `detail_transaksi`
--

INSERT INTO `detail_transaksi` (`id_detail_transaksi`, `id_transaksi`, `id_menu`, `jumlah`, `harga_snapshot`, `subtotal`) VALUES
('DTL-J-001', 'TRX-20260607-001', 'MN-016', 1, 15000.00, 15000.00),
('DTL-J-002', 'TRX-20260607-001', 'MN-015', 3, 18000.00, 54000.00),
('DTL-J-003', 'TRX-20260617-001', 'MN-009', 1, 5000.00, 5000.00),
('DTL-J-004', 'TRX-20260617-001', 'MN-010', 2, 4000.00, 8000.00),
('DTL-J-005', 'TRX-20260617-002', 'MN-002', 1, 20000.00, 20000.00),
('DTL-J-006', 'TRX-20260617-002', 'MN-010', 1, 4000.00, 4000.00);

-- --------------------------------------------------------

--
-- Table structure for table `kategori_menu`
--

CREATE TABLE `kategori_menu` (
  `id_kategori` varchar(10) NOT NULL,
  `nama_kategori` varchar(50) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `kategori_menu`
--

INSERT INTO `kategori_menu` (`id_kategori`, `nama_kategori`) VALUES
('KAT-001', 'Makanan'),
('KAT-002', 'Mie Goreng'),
('KAT-003', 'Minuman'),
('KAT-004', 'Lauk Tambahan'),
('KAT-005', 'Snack & Gorengan');

-- --------------------------------------------------------

--
-- Table structure for table `menu`
--

CREATE TABLE `menu` (
  `id_menu` varchar(10) NOT NULL,
  `id_kategori` varchar(10) NOT NULL,
  `nama_menu` varchar(100) NOT NULL,
  `harga` decimal(10,2) NOT NULL,
  `status_tersedia` enum('Habis','Tersedia') DEFAULT 'Tersedia'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `menu`
--

INSERT INTO `menu` (`id_menu`, `id_kategori`, `nama_menu`, `harga`, `status_tersedia`) VALUES
('MN-001', 'KAT-001', 'Nasi Goreng Biasa', 15000.00, 'Habis'),
('MN-002', 'KAT-001', 'Nasi Goreng Spesial', 20000.00, 'Habis'),
('MN-003', 'KAT-001', 'Nasi Goreng Seafood', 28000.00, 'Habis'),
('MN-004', 'KAT-001', 'Nasi Goreng Kambing', 30000.00, 'Habis'),
('MN-005', 'KAT-001', 'Nasi Goreng Pete', 18000.00, 'Habis'),
('MN-006', 'KAT-002', 'Mie Goreng Biasa', 15000.00, 'Habis'),
('MN-007', 'KAT-002', 'Mie Goreng Spesial', 20000.00, 'Habis'),
('MN-008', 'KAT-002', 'Mie Goreng Seafood', 28000.00, 'Habis'),
('MN-009', 'KAT-003', 'Es Teh Manis', 5000.00, 'Habis'),
('MN-010', 'KAT-003', 'Teh Panas', 4000.00, 'Habis'),
('MN-011', 'KAT-003', 'Es Jeruk', 8000.00, 'Habis'),
('MN-012', 'KAT-003', 'Kopi Hitam Panas', 7000.00, 'Habis'),
('MN-013', 'KAT-003', 'Es Kopi Susu', 12000.00, 'Habis'),
('MN-014', 'KAT-004', 'Telur Mata Sapi', 5000.00, 'Tersedia'),
('MN-015', 'KAT-004', 'Ayam Goreng', 18000.00, 'Tersedia'),
('MN-016', 'KAT-004', 'Sate Ayam (5 tusuk)', 15000.00, 'Tersedia'),
('MN-017', 'KAT-005', 'Kerupuk', 3000.00, 'Tersedia'),
('MN-018', 'KAT-005', 'Tempe Goreng', 5000.00, 'Habis'),
('MN-019', 'KAT-005', 'Tahu Goreng', 5000.00, 'Habis');

-- --------------------------------------------------------

--
-- Table structure for table `pembelian_bahan`
--

CREATE TABLE `pembelian_bahan` (
  `id_pembelian` varchar(20) NOT NULL,
  `id_user` varchar(10) NOT NULL,
  `id_supplier` varchar(10) NOT NULL,
  `tanggal_pembelian` datetime DEFAULT current_timestamp(),
  `total_beli` decimal(10,2) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `pembelian_bahan`
--

INSERT INTO `pembelian_bahan` (`id_pembelian`, `id_user`, `id_supplier`, `tanggal_pembelian`, `total_beli`) VALUES
('BELI-20260508-001', 'USR-001', 'SUP-001', '2026-05-08 08:30:00', 350000.00),
('BELI-20260508-002', 'USR-001', 'SUP-002', '2026-05-08 09:00:00', 180000.00),
('BELI-20260509-003', 'USR-001', 'SUP-003', '2026-05-09 08:00:00', 120000.00),
('BELI-20260509-004', 'USR-002', 'SUP-005', '2026-05-09 10:30:00', 480000.00),
('BELI-20260510-005', 'USR-001', 'SUP-004', '2026-05-10 08:15:00', 275000.00),
('BELI-20260511-006', 'USR-002', 'SUP-001', '2026-05-11 07:45:00', 310000.00),
('BELI-20260512-007', 'USR-001', 'SUP-002', '2026-05-12 09:30:00', 145000.00),
('BELI-20260513-008', 'USR-002', 'SUP-005', '2026-05-13 08:00:00', 520000.00),
('BELI-20260514-009', 'USR-001', 'SUP-003', '2026-05-14 08:30:00', 100000.00),
('BELI-20260515-010', 'USR-002', 'SUP-004', '2026-05-15 07:00:00', 230000.00),
('BELI-20260516-011', 'USR-001', 'SUP-002', '2026-05-16 06:44:17', 200200.00),
('BELI-20260516-012', 'USR-001', 'SUP-002', '2026-05-16 08:15:50', 20000.00),
('BELI-20260516-013', 'USR-001', 'SUP-002', '2026-05-16 08:28:24', 300000.00),
('BELI-20260615-001', 'USR-001', 'SUP-005', '2026-06-15 07:22:48', 100000.00),
('BELI-20260615-002', 'USR-001', 'SUP-005', '2026-06-15 07:30:46', 10.00),
('BELI-20260615-003', 'USR-001', 'SUP-003', '2026-06-15 07:31:08', 2000000.00),
('BELI-20260615-004', 'USR-001', 'SUP-005', '2026-06-15 07:42:36', 50000.00),
('BELI-20260615-005', 'USR-001', 'SUP-003', '2026-06-15 07:42:52', 1000000.00);

-- --------------------------------------------------------

--
-- Table structure for table `resep`
--

CREATE TABLE `resep` (
  `id_resep` varchar(10) NOT NULL,
  `id_menu` varchar(10) NOT NULL,
  `id_bahan` varchar(10) NOT NULL,
  `takaran` double NOT NULL,
  `satuan_takaran` varchar(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `resep`
--

INSERT INTO `resep` (`id_resep`, `id_menu`, `id_bahan`, `takaran`, `satuan_takaran`) VALUES
('RSP-001', 'MN-001', 'BHN-001', 300, 'Gram (gr)'),
('RSP-002', 'MN-001', 'BHN-003', 1, 'Butir (btr)'),
('RSP-003', 'MN-001', 'BHN-004', 20, 'Gram (gr)'),
('RSP-004', 'MN-001', 'BHN-005', 10, 'Gram (gr)'),
('RSP-005', 'MN-001', 'BHN-006', 15, 'Mililiter (ml)'),
('RSP-006', 'MN-001', 'BHN-007', 30, 'Mililiter (ml)'),
('RSP-007', 'MN-001', 'BHN-014', 10, 'Gram (gr)'),
('RSP-008', 'MN-001', 'BHN-015', 3, 'Gram (gr)'),
('RSP-009', 'MN-002', 'BHN-001', 300, 'Gram (gr)'),
('RSP-010', 'MN-002', 'BHN-003', 2, 'Butir (btr)'),
('RSP-011', 'MN-002', 'BHN-011', 60, 'Gram (gr)'),
('RSP-012', 'MN-002', 'BHN-004', 20, 'Gram (gr)'),
('RSP-013', 'MN-002', 'BHN-005', 10, 'Gram (gr)'),
('RSP-014', 'MN-002', 'BHN-006', 20, 'Mililiter (ml)'),
('RSP-015', 'MN-002', 'BHN-007', 30, 'Mililiter (ml)'),
('RSP-016', 'MN-003', 'BHN-001', 300, 'Gram (gr)'),
('RSP-017', 'MN-003', 'BHN-008', 80, 'Gram (gr)'),
('RSP-018', 'MN-003', 'BHN-009', 50, 'Gram (gr)'),
('RSP-019', 'MN-003', 'BHN-003', 1, 'Butir (btr)'),
('RSP-020', 'MN-003', 'BHN-004', 20, 'Gram (gr)'),
('RSP-021', 'MN-003', 'BHN-005', 10, 'Gram (gr)'),
('RSP-022', 'MN-003', 'BHN-007', 35, 'Mililiter (ml)'),
('RSP-023', 'MN-004', 'BHN-001', 300, 'Gram (gr)'),
('RSP-024', 'MN-004', 'BHN-010', 100, 'Gram (gr)'),
('RSP-025', 'MN-004', 'BHN-003', 1, 'Butir (btr)'),
('RSP-026', 'MN-004', 'BHN-004', 25, 'Gram (gr)'),
('RSP-027', 'MN-004', 'BHN-005', 15, 'Gram (gr)'),
('RSP-028', 'MN-004', 'BHN-007', 35, 'Mililiter (ml)'),
('RSP-029', 'MN-005', 'BHN-001', 300, 'Gram (gr)'),
('RSP-030', 'MN-005', 'BHN-023', 30, 'Gram (gr)'),
('RSP-031', 'MN-005', 'BHN-003', 1, 'Butir (btr)'),
('RSP-032', 'MN-005', 'BHN-004', 20, 'Gram (gr)'),
('RSP-033', 'MN-005', 'BHN-007', 30, 'Mililiter (ml)'),
('RSP-034', 'MN-006', 'BHN-002', 200, 'Gram (gr)'),
('RSP-035', 'MN-006', 'BHN-003', 1, 'Butir (btr)'),
('RSP-036', 'MN-006', 'BHN-004', 15, 'Gram (gr)'),
('RSP-037', 'MN-006', 'BHN-005', 8, 'Gram (gr)'),
('RSP-038', 'MN-006', 'BHN-006', 15, 'Mililiter (ml)'),
('RSP-039', 'MN-006', 'BHN-007', 25, 'Mililiter (ml)'),
('RSP-040', 'MN-006', 'BHN-012', 30, 'Gram (gr)'),
('RSP-041', 'MN-007', 'BHN-002', 200, 'Gram (gr)'),
('RSP-042', 'MN-007', 'BHN-003', 2, 'Butir (btr)'),
('RSP-043', 'MN-007', 'BHN-011', 60, 'Gram (gr)'),
('RSP-044', 'MN-007', 'BHN-004', 15, 'gram'),
('RSP-045', 'MN-007', 'BHN-007', 30, 'Mililiter (ml)'),
('RSP-046', 'MN-008', 'BHN-002', 200, 'Gram (gr)'),
('RSP-047', 'MN-008', 'BHN-008', 80, 'Gram (gr)'),
('RSP-048', 'MN-008', 'BHN-009', 50, 'Gram (gr)'),
('RSP-049', 'MN-008', 'BHN-003', 1, 'Butir (btr)'),
('RSP-050', 'MN-008', 'BHN-007', 35, 'Mililiter (ml)'),
('RSP-051', 'MN-009', 'BHN-017', 1, 'Bungkus (bks)'),
('RSP-053', 'MN-010', 'BHN-017', 1, 'Bungkus (bks)'),
('RSP-054', 'MN-010', 'BHN-019', 15, 'Gram (gr)'),
('RSP-055', 'MN-011', 'BHN-018', 2, 'Gram (gr)'),
('RSP-056', 'MN-011', 'BHN-019', 20, 'Gram (gr)'),
('RSP-057', 'MN-012', 'BHN-024', 10, 'Gram (gr)'),
('RSP-058', 'MN-012', 'BHN-019', 15, 'Gram (gr)'),
('RSP-059', 'MN-013', 'BHN-024', 10, 'Gram (gr)'),
('RSP-060', 'MN-013', 'BHN-025', 40, 'Mililiter (ml)'),
('RSP-061', 'MN-013', 'BHN-019', 10, 'Gram (gr)'),
('RSP-062', 'MN-018', 'BHN-020', 100, 'gram'),
('RSP-063', 'MN-018', 'BHN-007', 20, 'ml'),
('RSP-064', 'MN-018', 'BHN-015', 2, 'gram'),
('RSP-066', 'MN-019', 'BHN-007', 20, 'Mililiter (ml)');

-- --------------------------------------------------------

--
-- Table structure for table `supplier`
--

CREATE TABLE `supplier` (
  `id_supplier` varchar(10) NOT NULL,
  `nama_supplier` varchar(100) NOT NULL,
  `alamat` text DEFAULT NULL,
  `no_tlp` varchar(15) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `supplier`
--

INSERT INTO `supplier` (`id_supplier`, `nama_supplier`, `alamat`, `no_tlp`) VALUES
('SUP-001', 'Pasar Segar Jaya', 'Jl. Pasar Baru No. 12, Jakarta Pusat', '021-3456789'),
('SUP-002', 'CV Bumbu Nusantara', 'Jl. Rempah-Rempah No. 7, Tangerang', '0812-1111-2222'),
('SUP-003', 'UD Minyak Murni', 'Jl. Industri Raya Blok C No. 5, Bekasi', '0813-3333-4444'),
('SUP-004', 'Toko Bahan Pokok Makmur', 'Jl. Warung Buncit No. 88, Jakarta Selatan', '0857-5555-6666'),
('SUP-005', 'Distributor Seafood Segar', 'Jl. Muara Baru No. 3, Jakarta Utara', '021-6612345');

-- --------------------------------------------------------

--
-- Table structure for table `transaksi`
--

CREATE TABLE `transaksi` (
  `id_transaksi` varchar(20) NOT NULL,
  `id_user` varchar(10) NOT NULL,
  `tanggal` timestamp NOT NULL DEFAULT current_timestamp(),
  `total_harga` decimal(10,2) NOT NULL,
  `metode_bayar` enum('Tunai','QRIS','Transfer') NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `transaksi`
--

INSERT INTO `transaksi` (`id_transaksi`, `id_user`, `tanggal`, `total_harga`, `metode_bayar`) VALUES
('TRX-20260510-001', 'USR-003', '2026-05-10 04:05:00', 43000.00, 'Tunai'),
('TRX-20260510-002', 'USR-003', '2026-05-10 05:30:00', 62000.00, 'QRIS'),
('TRX-20260510-003', 'USR-004', '2026-05-10 06:15:00', 35000.00, 'Tunai'),
('TRX-20260510-004', 'USR-004', '2026-05-10 10:45:00', 76000.00, 'Transfer'),
('TRX-20260510-005', 'USR-003', '2026-05-10 12:00:00', 51000.00, 'Tunai'),
('TRX-20260511-001', 'USR-005', '2026-05-11 03:30:00', 48000.00, 'Tunai'),
('TRX-20260511-002', 'USR-003', '2026-05-11 04:45:00', 83000.00, 'QRIS'),
('TRX-20260511-003', 'USR-004', '2026-05-11 06:00:00', 33000.00, 'Tunai'),
('TRX-20260511-004', 'USR-005', '2026-05-11 08:20:00', 60000.00, 'Transfer'),
('TRX-20260511-005', 'USR-003', '2026-05-11 11:50:00', 56000.00, 'Tunai'),
('TRX-20260512-001', 'USR-004', '2026-05-12 02:15:00', 40000.00, 'Tunai'),
('TRX-20260512-002', 'USR-005', '2026-05-12 05:00:00', 71000.00, 'QRIS'),
('TRX-20260512-003', 'USR-003', '2026-05-12 07:30:00', 25000.00, 'Tunai'),
('TRX-20260512-004', 'USR-004', '2026-05-12 12:45:00', 96000.00, 'Transfer'),
('TRX-20260513-001', 'USR-003', '2026-05-13 03:00:00', 38000.00, 'Tunai'),
('TRX-20260513-002', 'USR-005', '2026-05-13 04:30:00', 91000.00, 'QRIS'),
('TRX-20260513-003', 'USR-003', '2026-05-13 06:45:00', 45000.00, 'Tunai'),
('TRX-20260513-004', 'USR-004', '2026-05-13 09:00:00', 30000.00, 'Transfer'),
('TRX-20260513-005', 'USR-005', '2026-05-13 13:15:00', 107000.00, 'QRIS'),
('TRX-20260514-001', 'USR-003', '2026-05-14 02:50:00', 55000.00, 'Tunai'),
('TRX-20260514-002', 'USR-004', '2026-05-14 04:10:00', 40000.00, 'QRIS'),
('TRX-20260514-003', 'USR-005', '2026-05-14 05:55:00', 73000.00, 'Transfer'),
('TRX-20260514-004', 'USR-003', '2026-05-14 08:30:00', 28000.00, 'Tunai'),
('TRX-20260514-005', 'USR-004', '2026-05-14 11:00:00', 120000.00, 'QRIS'),
('TRX-20260515-001', 'USR-005', '2026-05-15 03:05:00', 53000.00, 'Tunai'),
('TRX-20260515-002', 'USR-003', '2026-05-15 04:20:00', 68000.00, 'QRIS'),
('TRX-20260515-003', 'USR-004', '2026-05-15 05:40:00', 35000.00, 'Transfer'),
('TRX-20260607-001', 'USR-002', '2026-06-07 10:40:26', 69000.00, 'Tunai'),
('TRX-20260617-001', 'USR-007', '2026-06-16 19:53:08', 13000.00, 'Tunai'),
('TRX-20260617-002', 'USR-006', '2026-06-16 20:02:36', 24000.00, 'Tunai');

-- --------------------------------------------------------

--
-- Table structure for table `user`
--

CREATE TABLE `user` (
  `id_user` varchar(10) NOT NULL,
  `nama_user` varchar(100) NOT NULL,
  `username` varchar(50) NOT NULL,
  `password` varchar(255) NOT NULL,
  `role` enum('Admin','Kasir') NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `user`
--

INSERT INTO `user` (`id_user`, `nama_user`, `username`, `password`, `role`) VALUES
('USR-001', 'Muhammad Linggar', 'linggar', '$2a$12$9ji19i4fygrmSPh7rLmor.pLIY5t1udT3FvGKqWkgKppp164hAHMC', 'Admin'),
('USR-002', 'Erhard Raditya', 'erhard', '$2a$12$9ji19i4fygrmSPh7rLmor.pLIY5t1udT3FvGKqWkgKppp164hAHMC', 'Kasir'),
('USR-003', 'Afifah', 'afifah', '$2a$12$9ji19i4fygrmSPh7rLmor.pLIY5t1udT3FvGKqWkgKppp164hAHMC', 'Kasir'),
('USR-004', 'Arrafi Awaludin', 'arrafi', '$2a$12$9ji19i4fygrmSPh7rLmor.pLIY5t1udT3FvGKqWkgKppp164hAHMC', 'Kasir'),
('USR-005', 'Aldi Kurniawan', 'aldi', '$2a$12$9ji19i4fygrmSPh7rLmor.pLIY5t1udT3FvGKqWkgKppp164hAHMC', 'Kasir'),
('USR-006', 'Default Admin', 'admin', '$2a$12$cOlLjWodma.kmEU8KZCQJ.a8HKMpAcGU0D/PFRgTk.gBy90cpa/lK', 'Admin'),
('USR-007', 'Default Kasir', 'kasir', '$2a$12$bTwvlmkKV0YdP.lB5Aq1CuTIKGGgIYeNRES/dXRBEIO9j5jlBMA1G', 'Kasir');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `bahan`
--
ALTER TABLE `bahan`
  ADD PRIMARY KEY (`id_bahan`);

--
-- Indexes for table `detail_pembelian`
--
ALTER TABLE `detail_pembelian`
  ADD PRIMARY KEY (`id_detail_pembelian`),
  ADD KEY `fk_dtl_beli_header` (`id_pembelian`),
  ADD KEY `fk_dtl_beli_bahan` (`id_bahan`);

--
-- Indexes for table `detail_transaksi`
--
ALTER TABLE `detail_transaksi`
  ADD PRIMARY KEY (`id_detail_transaksi`),
  ADD KEY `fk_dtl_jual_header` (`id_transaksi`),
  ADD KEY `fk_dtl_jual_menu` (`id_menu`);

--
-- Indexes for table `kategori_menu`
--
ALTER TABLE `kategori_menu`
  ADD PRIMARY KEY (`id_kategori`);

--
-- Indexes for table `menu`
--
ALTER TABLE `menu`
  ADD PRIMARY KEY (`id_menu`),
  ADD KEY `fk_menu_kategori` (`id_kategori`);

--
-- Indexes for table `pembelian_bahan`
--
ALTER TABLE `pembelian_bahan`
  ADD PRIMARY KEY (`id_pembelian`),
  ADD KEY `fk_beli_user` (`id_user`),
  ADD KEY `fk_beli_supplier` (`id_supplier`);

--
-- Indexes for table `resep`
--
ALTER TABLE `resep`
  ADD PRIMARY KEY (`id_resep`),
  ADD KEY `fk_resep_menu` (`id_menu`),
  ADD KEY `fk_resep_bahan` (`id_bahan`);

--
-- Indexes for table `supplier`
--
ALTER TABLE `supplier`
  ADD PRIMARY KEY (`id_supplier`);

--
-- Indexes for table `transaksi`
--
ALTER TABLE `transaksi`
  ADD PRIMARY KEY (`id_transaksi`),
  ADD KEY `fk_transaksi_user` (`id_user`);

--
-- Indexes for table `user`
--
ALTER TABLE `user`
  ADD PRIMARY KEY (`id_user`),
  ADD UNIQUE KEY `username` (`username`);

--
-- Constraints for dumped tables
--

--
-- Constraints for table `detail_pembelian`
--
ALTER TABLE `detail_pembelian`
  ADD CONSTRAINT `fk_dtl_beli_bahan` FOREIGN KEY (`id_bahan`) REFERENCES `bahan` (`id_bahan`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_dtl_beli_header` FOREIGN KEY (`id_pembelian`) REFERENCES `pembelian_bahan` (`id_pembelian`) ON DELETE CASCADE ON UPDATE CASCADE;

--
-- Constraints for table `detail_transaksi`
--
ALTER TABLE `detail_transaksi`
  ADD CONSTRAINT `fk_dtl_jual_header` FOREIGN KEY (`id_transaksi`) REFERENCES `transaksi` (`id_transaksi`) ON DELETE CASCADE ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_dtl_jual_menu` FOREIGN KEY (`id_menu`) REFERENCES `menu` (`id_menu`) ON UPDATE CASCADE;

--
-- Constraints for table `menu`
--
ALTER TABLE `menu`
  ADD CONSTRAINT `fk_menu_kategori` FOREIGN KEY (`id_kategori`) REFERENCES `kategori_menu` (`id_kategori`) ON UPDATE CASCADE;

--
-- Constraints for table `pembelian_bahan`
--
ALTER TABLE `pembelian_bahan`
  ADD CONSTRAINT `fk_beli_supplier` FOREIGN KEY (`id_supplier`) REFERENCES `supplier` (`id_supplier`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_beli_user` FOREIGN KEY (`id_user`) REFERENCES `user` (`id_user`) ON UPDATE CASCADE;

--
-- Constraints for table `resep`
--
ALTER TABLE `resep`
  ADD CONSTRAINT `fk_resep_bahan` FOREIGN KEY (`id_bahan`) REFERENCES `bahan` (`id_bahan`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_resep_menu` FOREIGN KEY (`id_menu`) REFERENCES `menu` (`id_menu`) ON DELETE CASCADE ON UPDATE CASCADE;

--
-- Constraints for table `transaksi`
--
ALTER TABLE `transaksi`
  ADD CONSTRAINT `fk_transaksi_user` FOREIGN KEY (`id_user`) REFERENCES `user` (`id_user`) ON UPDATE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
