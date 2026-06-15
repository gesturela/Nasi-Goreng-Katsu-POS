-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Jun 15, 2026 at 03:58 AM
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
-- Database: `nasgorkatsu_sample`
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
('BHN-001', 'Tester', 0, 'Sendok Teh (sdt)'),
('BHN-002', 'Mie Kuning', 50, 'Gram (gr)'),
('BHN-003', 'Telur Ayam', 0, 'Gram (gr)'),
('BHN-004', 'Bawang Merah', 31, 'Gram (gr)'),
('BHN-005', 'Bawang Putih', 5, 'Gram (gr)'),
('BHN-006', 'Kecap Manis', 50, 'Mililiter (ml)'),
('BHN-007', 'Minyak Goreng', 20, 'Mililiter (ml)'),
('BHN-008', 'Udang Segar', 50, 'Gram (gr)'),
('BHN-009', 'Cumi-Cumi', 50, 'Gram (gr)'),
('BHN-010', 'Daging Kambing', 50, 'Gram (gr)'),
('BHN-011', 'Daging Ayam', 50, 'Gram (gr)'),
('BHN-012', 'Kol / Kubis', 50, 'Gram (gr)'),
('BHN-013', 'Wortel', 50, 'Gram (gr)'),
('BHN-014', 'Daun Bawang', 50, 'Gram (gr)'),
('BHN-015', 'Garam', 50, 'Gram (gr)'),
('BHN-016', 'Merica Bubuk', 50, 'Gram (gr)'),
('BHN-017', 'Teh Celup', 50, 'Pieces (pcs)'),
('BHN-018', 'Jeruk Peras', 50, 'Gram (gr)'),
('BHN-019', 'Gula Pasir', 50, 'Gram (gr)'),
('BHN-020', 'Tempe', 50, 'Gram (gr)'),
('BHN-021', 'Tahu Putih', 50, 'Gram (gr)'),
('BHN-022', 'Pisang', 50, 'Buah (bh)'),
('BHN-023', 'Pete', 20, 'Gram (gr)'),
('BHN-024', 'Kopi Bubuk', 50, 'Gram (gr)'),
('BHN-025', 'Susu Kental Manis', 50, 'Mililiter (ml)'),
('BHN-026', 'Lemon', 10050, 'Gram (gr)'),
('BHN-027', 'tester2', 100000, 'Gram (gr)');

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
('DTL-B-0001', 'PBL-0001', 'BHN-001', 20000, 10.00, 200000.00),
('DTL-B-0002', 'PBL-0001', 'BHN-003', 100, 500.00, 50000.00),
('DTL-B-0003', 'PBL-0001', 'BHN-012', 5000, 5.00, 25000.00),
('DTL-B-0004', 'PBL-0001', 'BHN-013', 3000, 8.00, 24000.00),
('DTL-B-0005', 'PBL-0001', 'BHN-014', 1000, 20.00, 20000.00),
('DTL-B-0006', 'PBL-0001', 'BHN-022', 50, 620.00, 31000.00),
('DTL-B-0007', 'PBL-0002', 'BHN-004', 3000, 25.00, 75000.00),
('DTL-B-0008', 'PBL-0002', 'BHN-005', 2000, 30.00, 60000.00),
('DTL-B-0009', 'PBL-0002', 'BHN-015', 2000, 10.00, 20000.00),
('DTL-B-0010', 'PBL-0002', 'BHN-016', 500, 50.00, 25000.00),
('DTL-B-0011', 'PBL-0003', 'BHN-007', 10000, 12.00, 120000.00),
('DTL-B-0012', 'PBL-0004', 'BHN-008', 3000, 80.00, 240000.00),
('DTL-B-0013', 'PBL-0004', 'BHN-009', 2000, 75.00, 150000.00),
('DTL-B-0014', 'PBL-0004', 'BHN-010', 600, 150.00, 90000.00),
('DTL-B-0015', 'PBL-0005', 'BHN-002', 8000, 15.00, 120000.00),
('DTL-B-0016', 'PBL-0005', 'BHN-006', 5000, 20.00, 100000.00),
('DTL-B-0017', 'PBL-0005', 'BHN-019', 5000, 8.00, 40000.00),
('DTL-B-0018', 'PBL-0005', 'BHN-017', 100, 150.00, 15000.00),
('DTL-B-0019', 'PBL-0006', 'BHN-011', 5000, 45.00, 225000.00),
('DTL-B-0020', 'PBL-0006', 'BHN-020', 5000, 15.00, 75000.00),
('DTL-B-0021', 'PBL-0006', 'BHN-021', 2000, 5.00, 10000.00),
('DTL-B-0022', 'PBL-0007', 'BHN-004', 2000, 25.00, 50000.00),
('DTL-B-0023', 'PBL-0007', 'BHN-024', 1000, 70.00, 70000.00),
('DTL-B-0024', 'PBL-0007', 'BHN-023', 1000, 30.00, 30000.00),
('DTL-B-0025', 'PBL-0008', 'BHN-008', 4000, 80.00, 320000.00),
('DTL-B-0026', 'PBL-0008', 'BHN-009', 2000, 75.00, 150000.00),
('DTL-B-0027', 'PBL-0008', 'BHN-010', 333, 150.00, 49950.00),
('DTL-B-0028', 'PBL-0009', 'BHN-007', 8000, 12.00, 96000.00),
('DTL-B-0029', 'PBL-0009', 'BHN-025', 500, 8.00, 4000.00),
('DTL-B-0030', 'PBL-0010', 'BHN-001', 15000, 10.00, 150000.00),
('DTL-B-0031', 'PBL-0010', 'BHN-003', 80, 500.00, 40000.00),
('DTL-B-0032', 'PBL-0010', 'BHN-018', 60, 350.00, 21000.00),
('DTL-B-0033', 'PBL-0010', 'BHN-014', 800, 23.75, 19000.00),
('DTL-BBELI-20260615-001-00001', 'BELI-20260615-001', 'BHN-001', 10, 10000.00, 100000.00),
('DTL-BBELI-20260615-002-00001', 'BELI-20260615-002', 'BHN-004', 1, 10.00, 10.00),
('DTL-BBELI-20260615-003-00001', 'BELI-20260615-003', 'BHN-001', 100000, 10.00, 1000000.00),
('DTL-BBELI-20260615-003-00002', 'BELI-20260615-003', 'BHN-026', 10000, 100.00, 1000000.00),
('DTL-BBELI-20260615-004-00001', 'BELI-20260615-004', 'BHN-005', 5, 10000.00, 50000.00),
('DTL-BBELI-20260615-005-00001', 'BELI-20260615-005', 'BHN-027', 100000, 10.00, 1000000.00),
('DTL-PBL-0011-01', 'PBL-0011', 'BHN-010', 2, 100000.00, 200000.00),
('DTL-PBL-0011-02', 'PBL-0011', 'BHN-015', 20, 10.00, 200.00),
('DTL-PBL-0012-01', 'PBL-0012', 'BHN-016', 2, 10000.00, 20000.00),
('DTL-PBL-0013-01', 'PBL-0013', 'BHN-004', 20, 10000.00, 200000.00),
('DTL-PBL-0013-02', 'PBL-0013', 'BHN-011', 10000, 10.00, 100000.00);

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
('DTL-J-00001', 'TRX-20260520-005', 'MNU-006', 3, 15000.00, 45000.00),
('DTL-J-00002', 'TRX-20260520-006', 'MNU-005', 1, 18000.00, 18000.00),
('DTL-J-00003', 'TRX-20260520-006', 'MNU-013', 3, 12000.00, 36000.00),
('DTL-J-00004', 'TRX-20260520-006', 'MNU-017', 1, 3000.00, 3000.00),
('DTL-J-00005', 'TRX-20260605-001', 'MNU-014', 1, 5000.00, 5000.00),
('DTL-J-00006', 'TRX-20260605-002', 'MNU-014', 2, 5000.00, 10000.00),
('DTL-J-00007', 'TRX-20260605-003', 'MNU-014', 1, 5000.00, 5000.00),
('DTL-J-00008', 'TRX-20260605-004', 'MNU-016', 3, 15000.00, 45000.00),
('DTL-J-00009', 'TRX-20260605-004', 'MNU-015', 1, 18000.00, 18000.00),
('DTL-J-00010', 'TRX-20260605-005', 'MNU-014', 1, 5000.00, 5000.00),
('DTL-J-00011', 'TRX-20260605-005', 'MNU-015', 2, 18000.00, 36000.00),
('DTL-J-00012', 'TRX-20260605-006', 'MNU-015', 1, 18000.00, 18000.00),
('DTL-J-00013', 'TRX-20260605-006', 'MNU-017', 2, 3000.00, 6000.00),
('DTL-J-00014', 'TRX-20260605-007', 'MNU-016', 1, 15000.00, 15000.00),
('DTL-J-00015', 'TRX-20260605-008', 'MNU-015', 1, 18000.00, 18000.00),
('DTL-J-00016', 'TRX-20260605-009', 'MNU-015', 1, 18000.00, 18000.00),
('DTL-J-00017', 'TRX-20260605-010', 'MNU-017', 1, 3000.00, 3000.00),
('DTL-J-00018', 'TRX-20260605-011', 'MNU-015', 1, 18000.00, 18000.00),
('DTL-J-00019', 'TRX-20260606-001', 'MNU-015', 1, 18000.00, 18000.00),
('DTL-J-00020', 'TRX-20260606-002', 'MNU-016', 2, 15000.00, 30000.00),
('DTL-J-00021', 'TRX-20260606-002', 'MNU-014', 1, 5000.00, 5000.00),
('DTL-J-00022', 'TRX-20260606-003', 'MNU-014', 1, 5000.00, 5000.00),
('DTL-J-00023', 'TRX-20260606-004', 'MNU-016', 1, 15000.00, 15000.00),
('DTL-J-00024', 'TRX-20260606-005', 'MNU-014', 1, 5000.00, 5000.00),
('DTL-J-00103', 'TRX-20260615-001', 'MNU-005', 1, 18000.00, 18000.00),
('DTL-J-26060700101', 'TRX-20260607-001', 'MNU-016', 1, 15000.00, 15000.00),
('DTL-J-26060700102', 'TRX-20260607-001', 'MNU-015', 3, 18000.00, 54000.00);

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
('CAT-001', 'Makanan'),
('CAT-002', 'Mie Goreng'),
('CAT-003', 'Minuman'),
('CAT-004', 'Lauk Tambahan'),
('CAT-005', 'Snack & Gorengan');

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
('MNU-001', 'CAT-001', 'Nasi Goreng Biasa', 15000.00, 'Habis'),
('MNU-002', 'CAT-001', 'Nasi Goreng Spesial', 20000.00, 'Habis'),
('MNU-003', 'CAT-001', 'Nasi Goreng Seafood', 28000.00, 'Habis'),
('MNU-004', 'CAT-001', 'Nasi Goreng Kambing', 30000.00, 'Habis'),
('MNU-005', 'CAT-001', 'Nasi Goreng Pete', 18000.00, 'Habis'),
('MNU-006', 'CAT-002', 'Mie Goreng Biasa', 15000.00, 'Habis'),
('MNU-007', 'CAT-002', 'Mie Goreng Spesial', 20000.00, 'Habis'),
('MNU-008', 'CAT-002', 'Mie Goreng Seafood', 28000.00, 'Habis'),
('MNU-009', 'CAT-003', 'Es Teh Manis', 5000.00, 'Habis'),
('MNU-010', 'CAT-003', 'Teh Panas', 4000.00, 'Habis'),
('MNU-011', 'CAT-003', 'Es Jeruk', 8000.00, 'Habis'),
('MNU-012', 'CAT-003', 'Kopi Hitam Panas', 7000.00, 'Habis'),
('MNU-013', 'CAT-003', 'Es Kopi Susu', 12000.00, 'Habis'),
('MNU-014', 'CAT-004', 'Telur Mata Sapi', 5000.00, 'Tersedia'),
('MNU-015', 'CAT-004', 'Ayam Goreng', 18000.00, 'Tersedia'),
('MNU-016', 'CAT-004', 'Sate Ayam (5 tusuk)', 15000.00, 'Tersedia'),
('MNU-017', 'CAT-005', 'Kerupuk', 3000.00, 'Tersedia'),
('MNU-018', 'CAT-005', 'Tempe Goreng', 5000.00, 'Habis'),
('MNU-019', 'CAT-005', 'Tahu Goreng', 5000.00, 'Habis');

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
('BELI-20260615-001', 'USR-001', 'SUP-005', '2026-06-15 07:22:48', 100000.00),
('BELI-20260615-002', 'USR-001', 'SUP-005', '2026-06-15 07:30:46', 10.00),
('BELI-20260615-003', 'USR-001', 'SUP-003', '2026-06-15 07:31:08', 2000000.00),
('BELI-20260615-004', 'USR-001', 'SUP-005', '2026-06-15 07:42:36', 50000.00),
('BELI-20260615-005', 'USR-001', 'SUP-003', '2026-06-15 07:42:52', 1000000.00),
('PBL-0001', 'USR-001', 'SUP-001', '2026-05-08 08:30:00', 350000.00),
('PBL-0002', 'USR-001', 'SUP-002', '2026-05-08 09:00:00', 180000.00),
('PBL-0003', 'USR-001', 'SUP-003', '2026-05-09 08:00:00', 120000.00),
('PBL-0004', 'USR-002', 'SUP-005', '2026-05-09 10:30:00', 480000.00),
('PBL-0005', 'USR-001', 'SUP-004', '2026-05-10 08:15:00', 275000.00),
('PBL-0006', 'USR-002', 'SUP-001', '2026-05-11 07:45:00', 310000.00),
('PBL-0007', 'USR-001', 'SUP-002', '2026-05-12 09:30:00', 145000.00),
('PBL-0008', 'USR-002', 'SUP-005', '2026-05-13 08:00:00', 520000.00),
('PBL-0009', 'USR-001', 'SUP-003', '2026-05-14 08:30:00', 100000.00),
('PBL-0010', 'USR-002', 'SUP-004', '2026-05-15 07:00:00', 230000.00),
('PBL-0011', 'USR-001', 'SUP-002', '2026-05-16 06:44:17', 200200.00),
('PBL-0012', 'USR-001', 'SUP-002', '2026-05-16 08:15:50', 20000.00),
('PBL-0013', 'USR-001', 'SUP-002', '2026-05-16 08:28:24', 300000.00);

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
('RSP-001', 'MNU-001', 'BHN-001', 300, 'Gram (gr)'),
('RSP-002', 'MNU-001', 'BHN-003', 1, 'Butir (btr)'),
('RSP-003', 'MNU-001', 'BHN-004', 20, 'Gram (gr)'),
('RSP-004', 'MNU-001', 'BHN-005', 10, 'Gram (gr)'),
('RSP-005', 'MNU-001', 'BHN-006', 15, 'Mililiter (ml)'),
('RSP-006', 'MNU-001', 'BHN-007', 30, 'Mililiter (ml)'),
('RSP-007', 'MNU-001', 'BHN-014', 10, 'Gram (gr)'),
('RSP-008', 'MNU-001', 'BHN-015', 3, 'Gram (gr)'),
('RSP-009', 'MNU-002', 'BHN-001', 300, 'Gram (gr)'),
('RSP-010', 'MNU-002', 'BHN-003', 2, 'Butir (btr)'),
('RSP-011', 'MNU-002', 'BHN-011', 60, 'Gram (gr)'),
('RSP-012', 'MNU-002', 'BHN-004', 20, 'Gram (gr)'),
('RSP-013', 'MNU-002', 'BHN-005', 10, 'Gram (gr)'),
('RSP-014', 'MNU-002', 'BHN-006', 20, 'Mililiter (ml)'),
('RSP-015', 'MNU-002', 'BHN-007', 30, 'Mililiter (ml)'),
('RSP-016', 'MNU-003', 'BHN-001', 300, 'Gram (gr)'),
('RSP-017', 'MNU-003', 'BHN-008', 80, 'Gram (gr)'),
('RSP-018', 'MNU-003', 'BHN-009', 50, 'Gram (gr)'),
('RSP-019', 'MNU-003', 'BHN-003', 1, 'Butir (btr)'),
('RSP-020', 'MNU-003', 'BHN-004', 20, 'Gram (gr)'),
('RSP-021', 'MNU-003', 'BHN-005', 10, 'Gram (gr)'),
('RSP-022', 'MNU-003', 'BHN-007', 35, 'Mililiter (ml)'),
('RSP-023', 'MNU-004', 'BHN-001', 300, 'Gram (gr)'),
('RSP-024', 'MNU-004', 'BHN-010', 100, 'Gram (gr)'),
('RSP-025', 'MNU-004', 'BHN-003', 1, 'Butir (btr)'),
('RSP-026', 'MNU-004', 'BHN-004', 25, 'Gram (gr)'),
('RSP-027', 'MNU-004', 'BHN-005', 15, 'Gram (gr)'),
('RSP-028', 'MNU-004', 'BHN-007', 35, 'Mililiter (ml)'),
('RSP-029', 'MNU-005', 'BHN-001', 300, 'Gram (gr)'),
('RSP-030', 'MNU-005', 'BHN-023', 30, 'Gram (gr)'),
('RSP-031', 'MNU-005', 'BHN-003', 1, 'Butir (btr)'),
('RSP-032', 'MNU-005', 'BHN-004', 20, 'Gram (gr)'),
('RSP-033', 'MNU-005', 'BHN-007', 30, 'Mililiter (ml)'),
('RSP-034', 'MNU-006', 'BHN-002', 200, 'Gram (gr)'),
('RSP-035', 'MNU-006', 'BHN-003', 1, 'Butir (btr)'),
('RSP-036', 'MNU-006', 'BHN-004', 15, 'Gram (gr)'),
('RSP-037', 'MNU-006', 'BHN-005', 8, 'Gram (gr)'),
('RSP-038', 'MNU-006', 'BHN-006', 15, 'Mililiter (ml)'),
('RSP-039', 'MNU-006', 'BHN-007', 25, 'Mililiter (ml)'),
('RSP-040', 'MNU-006', 'BHN-012', 30, 'Gram (gr)'),
('RSP-041', 'MNU-007', 'BHN-002', 200, 'Gram (gr)'),
('RSP-042', 'MNU-007', 'BHN-003', 2, 'Butir (btr)'),
('RSP-043', 'MNU-007', 'BHN-011', 60, 'Gram (gr)'),
('RSP-044', 'MNU-007', 'BHN-004', 15, 'gram'),
('RSP-045', 'MNU-007', 'BHN-007', 30, 'Mililiter (ml)'),
('RSP-046', 'MNU-008', 'BHN-002', 200, 'Gram (gr)'),
('RSP-047', 'MNU-008', 'BHN-008', 80, 'Gram (gr)'),
('RSP-048', 'MNU-008', 'BHN-009', 50, 'Gram (gr)'),
('RSP-049', 'MNU-008', 'BHN-003', 1, 'Butir (btr)'),
('RSP-050', 'MNU-008', 'BHN-007', 35, 'Mililiter (ml)'),
('RSP-051', 'MNU-009', 'BHN-017', 1, 'Bungkus (bks)'),
('RSP-053', 'MNU-010', 'BHN-017', 1, 'Bungkus (bks)'),
('RSP-054', 'MNU-010', 'BHN-019', 15, 'Gram (gr)'),
('RSP-055', 'MNU-011', 'BHN-018', 2, 'Gram (gr)'),
('RSP-056', 'MNU-011', 'BHN-019', 20, 'Gram (gr)'),
('RSP-057', 'MNU-012', 'BHN-024', 10, 'Gram (gr)'),
('RSP-058', 'MNU-012', 'BHN-019', 15, 'Gram (gr)'),
('RSP-059', 'MNU-013', 'BHN-024', 10, 'Gram (gr)'),
('RSP-060', 'MNU-013', 'BHN-025', 40, 'Mililiter (ml)'),
('RSP-061', 'MNU-013', 'BHN-019', 10, 'Gram (gr)'),
('RSP-062', 'MNU-018', 'BHN-020', 100, 'gram'),
('RSP-063', 'MNU-018', 'BHN-007', 20, 'ml'),
('RSP-064', 'MNU-018', 'BHN-015', 2, 'gram'),
('RSP-066', 'MNU-019', 'BHN-007', 20, 'Mililiter (ml)');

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
('TRX-20260516-001', 'USR-001', '2026-05-15 21:11:10', 15000.00, 'Tunai'),
('TRX-20260516-002', 'USR-001', '2026-05-15 21:18:12', 20000.00, 'Tunai'),
('TRX-20260516-003', 'USR-001', '2026-05-15 21:22:20', 20000.00, 'Tunai'),
('TRX-20260516-004', 'USR-001', '2026-05-15 21:27:40', 30000.00, 'Tunai'),
('TRX-20260516-005', 'USR-001', '2026-05-15 21:29:07', 20000.00, 'Tunai'),
('TRX-20260516-006', 'USR-001', '2026-05-15 21:30:07', 20000.00, 'Tunai'),
('TRX-20260516-007', 'USR-001', '2026-05-15 21:33:36', 15000.00, 'Tunai'),
('TRX-20260516-008', 'USR-001', '2026-05-15 21:36:46', 20000.00, 'Tunai'),
('TRX-20260516-009', 'USR-001', '2026-05-15 21:39:31', 28000.00, 'Tunai'),
('TRX-20260516-010', 'USR-001', '2026-05-15 21:42:09', 18000.00, 'Tunai'),
('TRX-20260516-011', 'USR-001', '2026-05-15 21:56:27', 28000.00, 'Tunai'),
('TRX-20260516-012', 'USR-001', '2026-05-15 22:00:03', 20000.00, 'Tunai'),
('TRX-20260516-013', 'USR-001', '2026-05-15 22:02:08', 15000.00, 'Tunai'),
('TRX-20260516-014', 'USR-001', '2026-05-15 22:08:26', 20000.00, 'Tunai'),
('TRX-20260516-015', 'USR-001', '2026-05-15 22:10:30', 30000.00, 'Tunai'),
('TRX-20260516-016', 'USR-001', '2026-05-15 22:13:24', 15000.00, 'Tunai'),
('TRX-20260516-017', 'USR-001', '2026-05-16 01:15:29', 15000.00, 'Tunai'),
('TRX-20260516-018', 'USR-001', '2026-05-16 01:26:36', 28000.00, 'Tunai'),
('TRX-20260516-019', 'USR-001', '2026-05-16 01:28:01', 45000.00, 'Tunai'),
('TRX-20260517-001', 'USR-001', '2026-05-16 19:52:30', 113000.00, 'Tunai'),
('TRX-20260517-002', 'USR-001', '2026-05-16 19:54:49', 188000.00, 'Tunai'),
('TRX-20260520-001', 'USR-001', '2026-05-19 17:39:28', 5000.00, 'Tunai'),
('TRX-20260520-002', 'USR-001', '2026-05-19 17:50:10', 40000.00, 'Tunai'),
('TRX-20260520-003', 'USR-001', '2026-05-19 17:52:17', 60000.00, 'Tunai'),
('TRX-20260520-004', 'USR-001', '2026-05-19 17:53:47', 45000.00, 'Tunai'),
('TRX-20260520-005', 'USR-001', '2026-05-19 18:01:04', 45000.00, 'Tunai'),
('TRX-20260520-006', 'USR-001', '2026-05-19 18:15:16', 57000.00, 'Tunai'),
('TRX-20260605-001', 'USR-001', '2026-06-05 15:11:09', 5000.00, 'Tunai'),
('TRX-20260605-002', 'USR-001', '2026-06-05 15:34:27', 10000.00, 'Tunai'),
('TRX-20260605-003', 'USR-001', '2026-06-05 15:36:57', 5000.00, 'QRIS'),
('TRX-20260605-004', 'USR-001', '2026-06-05 15:38:28', 63000.00, 'Tunai'),
('TRX-20260605-005', 'USR-001', '2026-06-05 15:44:26', 41000.00, 'Tunai'),
('TRX-20260605-006', 'USR-001', '2026-06-05 15:48:28', 24000.00, 'Tunai'),
('TRX-20260605-007', 'USR-001', '2026-06-05 15:58:40', 15000.00, 'Tunai'),
('TRX-20260605-008', 'USR-001', '2026-06-05 16:03:54', 18000.00, 'Tunai'),
('TRX-20260605-009', 'USR-001', '2026-06-05 16:04:58', 18000.00, 'Tunai'),
('TRX-20260605-010', 'USR-001', '2026-06-05 16:55:33', 3000.00, 'Tunai'),
('TRX-20260605-011', 'USR-001', '2026-06-05 16:57:56', 18000.00, 'Tunai'),
('TRX-20260606-001', 'USR-001', '2026-06-05 17:00:18', 18000.00, 'Tunai'),
('TRX-20260606-002', 'USR-001', '2026-06-05 17:02:41', 35000.00, 'Tunai'),
('TRX-20260606-003', 'USR-001', '2026-06-05 17:03:26', 5000.00, 'Tunai'),
('TRX-20260606-004', 'USR-001', '2026-06-05 17:16:59', 15000.00, 'Tunai'),
('TRX-20260606-005', 'USR-001', '2026-06-05 17:18:25', 5000.00, 'Tunai'),
('TRX-20260607-001', 'USR-002', '2026-06-07 10:40:26', 69000.00, 'Tunai'),
('TRX-20260615-001', 'USR-001', '2026-06-15 00:32:41', 18000.00, 'Tunai');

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
('USR-001', 'Mode Admin', 'admin', '$2a$12$9ji19i4fygrmSPh7rLmor.pLIY5t1udT3FvGKqWkgKppp164hAHMC', 'Admin'),
('USR-002', 'Mode Kasir', 'kasir', '$2a$12$9ji19i4fygrmSPh7rLmor.pLIY5t1udT3FvGKqWkgKppp164hAHMC', 'Kasir'),
('USR-003', 'Andi Prasetyo', 'andi.kasir', '$2a$10$examplehashkasir001xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx', 'Kasir'),
('USR-004', 'Siti Nurhaliza', 'siti.kasir', '$2a$10$examplehashkasir002xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx', 'Kasir'),
('USR-005', 'Rizky Firmansyah', 'rizky.kasir', '$2a$10$examplehashkasir003xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx', 'Kasir');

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
