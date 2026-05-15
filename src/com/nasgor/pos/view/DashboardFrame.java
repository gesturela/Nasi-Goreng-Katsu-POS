package com.nasgor.pos.view;

import com.formdev.flatlaf.ui.FlatListCellBorder.Default;
import com.nasgor.pos.config.DatabaseConfig;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

import javax.swing.RowFilter;
import javax.swing.table.TableRowSorter;

import com.nasgor.pos.util.CurrencyHelper;
import com.nasgor.pos.util.ReceiptUtil;
import com.nasgor.pos.util.UserSession;
import com.nasgor.pos.util.IdGenerator;

import java.time.LocalDate;

import javax.swing.JDialog;

// Chart Libraries
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */


/**
 *
 * @author aleew
 */
public class DashboardFrame extends javax.swing.JFrame {

    /**
     * Creates new form PanelTransaksi
     */

    public DashboardFrame() {
        initComponents();
    }

    public void setupLaporanPenjualanFrame() 
    {
        // 1. Inisialisasi UI & Reset State
        this.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));
        
        labelLaporanTotalOmzet.setText("Rp 0");
        labelLaporanTotalTransaksi.setText("0");
        labelLaporanMenuTerlaris.setText("-");
        labelLaporanRataRataTransaksi.setText("Rp 0");

        DefaultTableModel modelLog = (DefaultTableModel) tabelLaporanLogTransaksi.getModel();
        modelLog.setRowCount(0);
        
        DefaultTableModel modelDetail = (DefaultTableModel) tableLaporanDetailItem.getModel();
        modelDetail.setRowCount(0);

        // Dataset untuk Grafik
        DefaultCategoryDataset lineDataset = new DefaultCategoryDataset();
        DefaultPieDataset<String> pieDataset = new DefaultPieDataset<>();

        // 2. Operasi Database Terpadu (Independent Queries)
        try (Connection conn = DatabaseConfig.getConnection()) 
        {
            // QUERY A: Ringkasan Statistik (Cards)
            String sqlSummary = "SELECT " +
                                "IFNULL(SUM(total_harga), 0) AS omzet, " +
                                "COUNT(id_transaksi) AS total_trx, " +
                                "(SELECT m.nama_menu FROM detail_transaksi dt " +
                                " JOIN menu m ON dt.id_menu = m.id_menu " +
                                " GROUP BY dt.id_menu ORDER BY SUM(dt.jumlah) DESC LIMIT 1) AS terlaris " +
                                "FROM transaksi WHERE MONTH(tanggal) = MONTH(CURRENT_DATE) AND YEAR(tanggal) = YEAR(CURRENT_DATE)";

            try (PreparedStatement ps = conn.prepareStatement(sqlSummary);
                ResultSet rs = ps.executeQuery()) 
            {
                if (rs.next()) 
                {
                    double omzet = rs.getDouble("omzet");
                    int totalTrx = rs.getInt("total_trx");
                    double aov = totalTrx > 0 ? omzet / totalTrx : 0;

                    labelLaporanTotalOmzet.setText(CurrencyHelper.formatRupiah(omzet));
                    labelLaporanTotalTransaksi.setText(String.valueOf(totalTrx));
                    labelLaporanMenuTerlaris.setText(rs.getString("terlaris") != null ? rs.getString("terlaris") : "-");
                    labelLaporanRataRataTransaksi.setText(CurrencyHelper.formatRupiah(aov));
                }
            }

            // QUERY B: Log Transaksi (Table Master)
            // Pastikan JOIN dilakukan dengan benar untuk mendapatkan nama_user
            String sqlLog = "SELECT t.id_transaksi, u.nama_user, t.tanggal, t.total_harga, t.metode_bayar " +
                            "FROM transaksi t " +
                            "JOIN user u ON t.id_user = u.id_user " +
                            "ORDER BY t.tanggal DESC LIMIT 100";

            try (PreparedStatement ps = conn.prepareStatement(sqlLog);
                ResultSet rs = ps.executeQuery()) 
            {
                // Pastikan modelLog (DefaultTableModel) sudah di-reset sebelumnya
                while (rs.next()) 
                {
                    // Penyesuaian urutan berdasarkan permintaan:
                    // 1. ID Transaksi | 2. Nama Kasir | 3. Tanggal | 4. Total Harga | 5. Metode Bayar
                    modelLog.addRow(new Object[] 
                    {
                        rs.getString("id_transaksi"),                    // ID Transaksi
                        rs.getString("nama_user"),                       // Nama Kasir (Result dari JOIN)
                        rs.getTimestamp("tanggal"),                      // Tanggal (Object Timestamp)
                        CurrencyHelper.formatRupiah(rs.getDouble("total_harga")), // Total Harga (Formatted)
                        rs.getString("metode_bayar")                     // Metode Bayar
                    });
                }
            }
            catch (SQLException e) 
            {
                System.err.println("[Database Error] Gagal memuat log transaksi: " + e.getMessage());
            }

            // QUERY C: Data Line Chart (Tren Harian)
            String sqlLine = "SELECT DATE(tanggal) as tgl, SUM(total_harga) as total " +
                            "FROM transaksi WHERE MONTH(tanggal) = MONTH(CURRENT_DATE) " +
                            "GROUP BY tgl ORDER BY tgl ASC";

            try (PreparedStatement ps = conn.prepareStatement(sqlLine);
                ResultSet rs = ps.executeQuery()) 
            {
                boolean hasLineData = false;
                while (rs.next()) 
                {
                    lineDataset.addValue(rs.getDouble("total"), "Omzet", rs.getString("tgl"));
                    hasLineData = true;
                }
                if (!hasLineData) lineDataset.addValue(0, "Omzet", "No Data");
            }

            // QUERY D: Data Pie Chart (Kategori Distribusi)
            String sqlPie = "SELECT k.nama_kategori, SUM(dt.jumlah) as qty " +
                            "FROM detail_transaksi dt " +
                            "JOIN menu m ON dt.id_menu = m.id_menu " +
                            "JOIN kategori_menu k ON m.id_kategori = k.id_kategori " +
                            "GROUP BY k.nama_kategori";

            try (PreparedStatement ps = conn.prepareStatement(sqlPie);
                ResultSet rs = ps.executeQuery()) 
            {
                while (rs.next()) 
                {
                    pieDataset.setValue(rs.getString("nama_kategori"), rs.getDouble("qty"));
                }
            }

            // 3. Rendering Grafik ke UI (JFreeChart Integration)
            // Render Line Chart
            JFreeChart lineChart = ChartFactory.createLineChart(null, "Hari", "Omzet", lineDataset, PlotOrientation.VERTICAL, false, true, false);
            ChartPanel linePanel = new ChartPanel(lineChart);
            paneLineChartTrenPenjualan.removeAll();
            paneLineChartTrenPenjualan.setLayout(new java.awt.BorderLayout());
            paneLineChartTrenPenjualan.add(linePanel, java.awt.BorderLayout.CENTER);
            paneLineChartTrenPenjualan.revalidate();
            paneLineChartTrenPenjualan.repaint();

            // Render Pie Chart
            JFreeChart pieChart = ChartFactory.createPieChart(null, pieDataset, true, true, false);
            ChartPanel piePanel = new ChartPanel(pieChart);
            panelPieChartKategoriTerlari.removeAll();
            panelPieChartKategoriTerlari.setLayout(new java.awt.BorderLayout());
            panelPieChartKategoriTerlari.add(piePanel, java.awt.BorderLayout.CENTER);
            panelPieChartKategoriTerlari.revalidate();
            panelPieChartKategoriTerlari.repaint();

        } 
        catch (SQLException e) 
        {
            System.err.println("[Critical Error] Laporan Failure: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Gagal memuat data laporan keuangan.");
        } 
        finally 
        {
            this.setCursor(java.awt.Cursor.getDefaultCursor());
        }
    }

    /**
     * Memuat data bahan dan mengkalkulasi status stok secara langsung.
     * Diubah menjadi PUBLIC agar bisa diakses dari frame lain (JDialog).
     */
    public void setupMasterBahanFrame()
    {
        DefaultTableModel model = (DefaultTableModel) tableMasterBahan.getModel();
        
        // Proteksi: Pastikan model tidak null sebelum digunakan
        if (model == null) return;

        // Set cursor loading agar user tahu sistem sedang bekerja
        this.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));
        model.setRowCount(0);

        int countHabis = 0;
        int countMenipis = 0;
        String sql = "SELECT id_bahan, nama_bahan, stok, satuan FROM bahan ORDER BY id_bahan ASC";

        try (Connection conn = DatabaseConfig.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery())
        {
            while (rs.next())
            {
                // 1. Ekstraksi Data
                String id = rs.getString("id_bahan");
                String nama = rs.getString("nama_bahan");
                double stok = rs.getDouble("stok");
                String satuan = rs.getString("satuan");
                String status;

                // 2. Kalkulasi Stok Terpadu
                if (stok <= 0)
                {
                    status = "Habis";
                    countHabis++;
                }
                else
                {
                    double threshold;
                    switch (satuan)
                    {
                        case "Kg":
                        case "Liter":
                            threshold = 2.0;
                            break;
                        case "Butir":
                            threshold = 12.0;
                            break;
                        case "Pcs":
                        case "Pack":
                            threshold = 5.0;
                            break;
                        default:
                            threshold = 5.0;
                            break;
                    }

                    if (stok <= threshold)
                    {
                        status = "Menipis";
                        countMenipis++;
                    }
                    else
                    {
                        status = "Tersedia";
                    }
                }

                // 3. Masukkan ke Tabel
                model.addRow(new Object[] 
                { 
                    id, 
                    nama, 
                    stok, 
                    satuan, 
                    status 
                });
            }

            // 4. Update Label Ringkasan di Dashboard
            labelTotalBahan.setText(String.valueOf(model.getRowCount()));
            labelTotalStokHabis.setText(String.valueOf(countHabis));
            labelTotalStokMenipis.setText(String.valueOf(countMenipis));
        }
        catch (SQLException e)
        {
            System.err.println("[Database Error] Gagal sinkronisasi data: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Gagal memuat data: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        finally
        {
            // Kembalikan cursor ke normal
            this.setCursor(java.awt.Cursor.getDefaultCursor());
        }
    }
    
    /**
     * Memuat data kategori menu ke dalam tabel.
     * Menghitung jumlah menu per kategori menggunakan LEFT JOIN.
     */
    public void setupMasterKategoriFrame() 
    { 
        DefaultTableModel model = (DefaultTableModel) tableMasterKategori.getModel();
        if (model == null) 
        {
            return;
        }

        // Set cursor loading untuk indikasi proses
        this.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));
        model.setRowCount(0);

        // 2. Query SQL (LEFT JOIN agar kategori tanpa menu tetap muncul)
        String sql = "SELECT k.id_kategori, k.nama_kategori, COUNT(m.id_menu) AS jumlah_menu " +
                    "FROM kategori_menu k " +
                    "LEFT JOIN menu m ON k.id_kategori = m.id_kategori " +
                    "GROUP BY k.id_kategori, k.nama_kategori " +
                    "ORDER BY k.id_kategori ASC";

        try (Connection conn = DatabaseConfig.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery())
        {
            while (rs.next())
            {
                String id = rs.getString("id_kategori");
                String nama = rs.getString("nama_kategori");
                int jumlah = rs.getInt("jumlah_menu");

                // 3. Update Table Model
                model.addRow(new Object[] 
                { 
                    id, 
                    nama, 
                    jumlah 
                });
            }

            // 4. Sinkronisasi Label Ringkasan
            labelTotalKategori.setText(String.valueOf(model.getRowCount()));
        }
        catch (SQLException e)
        {
            System.err.println("[Database Error] Gagal memuat tabel kategori: " + e.getMessage());
            JOptionPane.showMessageDialog(this, 
                "Gagal mengambil data kategori dari database.\nDetail: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
        finally
        {
            // Pastikan cursor kembali ke default
            this.setCursor(java.awt.Cursor.getDefaultCursor());
        }
    }

    /**
     * Memuat data menu ke tabel dan memperbarui label ringkasan secara real-time.
     * Menghitung total menu, menu tersedia, dan menu tidak tersedia dalam satu iterasi.
     */
    public void setupMasterMenuFrame() 
    {
        DefaultTableModel model = (DefaultTableModel) tableMasterMenu.getModel();

        if (model == null) 
        {
            return;
        }

        // Inisialisasi cursor dan reset tabel
        this.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));
        model.setRowCount(0);

        // Variabel akumulator untuk label
        int totalMenu = 0;
        int tersediaCount = 0;
        int tidakTersediaCount = 0;

        String sql = "SELECT m.id_menu, m.nama_menu, k.nama_kategori, m.harga, m.status_tersedia " +
                    "FROM menu m " +
                    "JOIN kategori_menu k ON m.id_kategori = k.id_kategori " +
                    "ORDER BY m.id_menu ASC";

        try (Connection conn = DatabaseConfig.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery())
        {
            while (rs.next())
            {
                String id = rs.getString("id_menu");
                String nama = rs.getString("nama_menu");
                String kategori = rs.getString("nama_kategori");
                String harga = CurrencyHelper.formatRupiah(rs.getDouble("harga"));
                String status = rs.getString("status_tersedia");

                // Logika perhitungan statistik untuk label
                totalMenu++;
                
                if (status.equalsIgnoreCase("Tersedia"))
                {
                    tersediaCount++;
                }
                else
                {
                    tidakTersediaCount++;
                }

                model.addRow(new Object[] 
                { 
                    id, 
                    nama, 
                    kategori, 
                    harga, 
                    status 
                });
            }

            // Update Label UI
            labelTotalMenu.setText(String.valueOf(totalMenu));
            labelMenuTersedia.setText(String.valueOf(tersediaCount));
            labelMenuTidakTersedia.setText(String.valueOf(tidakTersediaCount));
        }
        catch (SQLException e)
        {
            System.err.println("[Database Error] Gagal sinkronisasi statistik menu: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Gagal memuat data menu: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        finally
        {
            this.setCursor(java.awt.Cursor.getDefaultCursor());
        }
    }

    public void setupMasterResepFrame() 
    {
        /**
         * Melakukan sinkronisasi data pada Panel Master Resep.
         * Mengupdate statistik label dan memuat data resep ke dalam tabel.
         */
        DefaultTableModel model = (DefaultTableModel) tableMasterResep.getModel();
        
        // Proteksi UI dan Reset State
        this.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));
        model.setRowCount(0);

        // Query Statistik untuk Label
        String sqlStats = "SELECT " +
                        "(SELECT COUNT(*) FROM resep) AS total_resep, " +
                        "(SELECT COUNT(*) FROM menu) AS total_menu, " +
                        "(SELECT COUNT(DISTINCT id_bahan) FROM resep) AS bahan_aktif";

        // Query Data untuk Table Master
        String sqlTable = "SELECT r.id_resep, m.nama_menu, b.nama_bahan, r.takaran, r.satuan_takaran " +
                        "FROM resep r " +
                        "JOIN menu m ON r.id_menu = m.id_menu " +
                        "JOIN bahan b ON r.id_bahan = b.id_bahan " +
                        "ORDER BY m.nama_menu ASC, b.nama_bahan ASC";

        try (Connection conn = DatabaseConfig.getConnection())
        {
            // 1. Eksekusi Update Label Statistik
            try (PreparedStatement psStats = conn.prepareStatement(sqlStats);
                ResultSet rsStats = psStats.executeQuery())
            {
                if (rsStats.next())
                {
                    labelTotalResep.setText(String.valueOf(rsStats.getInt("total_resep")));
                    labelMenuTerdaftar.setText(String.valueOf(rsStats.getInt("total_menu")));
                    labelBahanAktif.setText(String.valueOf(rsStats.getInt("bahan_aktif")));
                }
            }

            // 2. Eksekusi Pengisian TableMasterResep
            try (PreparedStatement psTable = conn.prepareStatement(sqlTable);
                ResultSet rsTable = psTable.executeQuery())
            {
                while (rsTable.next())
                {
                    model.addRow(new Object[]
                    {
                        rsTable.getString("id_resep"),
                        rsTable.getString("nama_menu"),
                        rsTable.getString("nama_bahan"),
                        rsTable.getDouble("takaran"),
                        rsTable.getString("satuan_takaran")
                    });
                }
            }
        }
        catch (SQLException e)
        {
            System.err.println("[Database Error] Gagal setup Master Resep: " + e.getMessage());
            JOptionPane.showMessageDialog(this, 
                "Gagal memuat data resep!\nDetail: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
        finally
        {
            this.setCursor(java.awt.Cursor.getDefaultCursor());
        }
    }

    public void setupMasterSupplierFrame() 
    {
        DefaultTableModel model = (DefaultTableModel) tableMasterSupplier.getModel();
        if (model == null) 
        {
            return;
        }

        this.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));
        model.setRowCount(0);

        // 1. Query Utama untuk Tabel (Menggunakan no_tlp sesuai schema)
        String sqlTable = "SELECT id_supplier, nama_supplier, no_tlp, alamat FROM supplier ORDER BY id_supplier ASC";
        
        // 2. Query untuk Statistik Dashboard
        String sqlStats = "SELECT " +
                        "(SELECT COUNT(*) FROM supplier) as total_supp, " +
                        "(SELECT COUNT(DISTINCT id_supplier) FROM pembelian_bahan " +
                        " WHERE MONTH(tanggal_pembelian) = MONTH(CURRENT_DATE()) " +
                        " AND YEAR(tanggal_pembelian) = YEAR(CURRENT_DATE())) as mitra_aktif, " +
                        "(SELECT SUM(total_beli) FROM pembelian_bahan " +
                        " WHERE MONTH(tanggal_pembelian) = MONTH(CURRENT_DATE()) " +
                        " AND YEAR(tanggal_pembelian) = YEAR(CURRENT_DATE())) as total_pengadaan, " +
                        "(SELECT s.nama_supplier FROM pembelian_bahan p " +
                        " JOIN supplier s ON p.id_supplier = s.id_supplier " +
                        " GROUP BY p.id_supplier ORDER BY COUNT(p.id_pembelian) DESC LIMIT 1) as top_supp";

        try (Connection conn = DatabaseConfig.getConnection())
        {
            // Isi Data Tabel
            try (PreparedStatement ps = conn.prepareStatement(sqlTable);
                ResultSet rs = ps.executeQuery())
            {
                while (rs.next())
                {
                    model.addRow(new Object[] 
                    { 
                        rs.getString("id_supplier"), 
                        rs.getString("nama_supplier"), 
                        rs.getString("alamat"), 
                        rs.getString("no_tlp")
                    });
                }
            }

            // Isi Data Label Statistik
            try (PreparedStatement psStats = conn.prepareStatement(sqlStats);
                ResultSet rsStats = psStats.executeQuery())
            {
                if (rsStats.next())
                {
                    double pengadaan = rsStats.getDouble("total_pengadaan");
                    String topVendor = rsStats.getString("top_supp");

                    labelTotalSupplier.setText(String.valueOf(rsStats.getInt("total_supp")));
                    labelMitraAktif.setText(String.valueOf(rsStats.getInt("mitra_aktif")));
                    labelTotalNilaiPengadaan.setText(CurrencyHelper.formatRupiah(pengadaan));
                    labelTopSuppplier.setText(topVendor != null ? topVendor : "-");
                }
            }
        }
        catch (SQLException e)
        {
            System.err.println("[Database Error] Gagal memuat data supplier: " + e.getMessage());
            javax.swing.JOptionPane.showMessageDialog(this, 
                "Gagal memuat data.\nDetail: " + e.getMessage(), 
                "Database Error", 
                javax.swing.JOptionPane.ERROR_MESSAGE);
        }
        finally
        {
            this.setCursor(java.awt.Cursor.getDefaultCursor());
        }
    }

    public void setupMasterUserFrame()
    {
        DefaultTableModel model = (DefaultTableModel) tableMasterUser.getModel();
        if (model == null) 
        {
            return;
        }

        this.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));
        model.setRowCount(0);

        String sql = "SELECT id_user, nama_user, username, role FROM user ORDER BY id_user ASC";

        try (Connection conn = DatabaseConfig.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery())
        {
            int adminCount = 0;
            int kasirCount = 0;

            while (rs.next())
            {
                String id = rs.getString("id_user");
                String nama = rs.getString("nama_user");
                String username = rs.getString("username");
                String role = rs.getString("role");

                if (role.equalsIgnoreCase("Admin"))
                {
                    adminCount++;
                }
                else if (role.equalsIgnoreCase("Kasir"))
                {
                    kasirCount++;
                }

                model.addRow(new Object[] 
                { 
                    id, 
                    nama, 
                    username,
                    role 
                });
            }

            labelTotalUser.setText(String.valueOf(model.getRowCount()));
            labelTotalRoleAdmin.setText(String.valueOf(adminCount));
            labelTotalRoleKasir.setText(String.valueOf(kasirCount));
        }
        catch (SQLException e)
        {
            System.err.println("[Database Error] Gagal memuat data user: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Gagal memuat data user: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        finally
        {
            this.setCursor(java.awt.Cursor.getDefaultCursor());
        }
    }

    /**
     * Melakukan inisialisasi mendalam untuk Panel Restock/Pembelian.
     * Mencakup sinkronisasi statistik, pengisian referensi data, dan reset form.
     */
    public void setupTransaksiRestockFrame() 
    {
        // 1. UI Reset & Identitas Transaksi
        // Menggunakan ID pembelian_bahan sesuai skema database
        labelRestockNoTransaksi.setText(IdGenerator.generatePembelianId());
        
        // Menggunakan nama_user dari tabel user
        labelRestockNamaAdmin.setText(UserSession.getNamaLengkap()); 
        inputRestockTanggalPembelian.setText(LocalDate.now().toString());
        
        // Reset Input Fields untuk kebersihan data
        inputRestockHargaBeliSatuan.setText("0");
        inputRestockJumlah.setText("");
        inputRestockSatuanBahan.setText("-");
        labelRestockTotalBayar.setText("Rp 0");

        // Reset Table Antrean (JTable)
        DefaultTableModel model = (DefaultTableModel) tableRestockTransaksi.getModel();
        model.setRowCount(0);

        // 2. Sinkronisasi Data Database (Independent Queries)
        this.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));
        
        try (Connection conn = DatabaseConfig.getConnection()) 
        {
            // QUERY 1: Statistik Ringkasan & Detail Bahan Kritis
            // Filter bulan DAN tahun berjalan untuk akurasi pengeluaran bulanan
            String sqlStats = "SELECT " +
                            "(SELECT COUNT(*) FROM bahan WHERE stok < 5) AS total_kritis, " +
                            "(SELECT GROUP_CONCAT(nama_bahan SEPARATOR ', ') FROM bahan WHERE stok < 5) AS nama_kritis, " +
                            "(SELECT SUM(total_beli) FROM pembelian_bahan " +
                            " WHERE MONTH(tanggal_pembelian) = MONTH(CURRENT_DATE) " +
                            " AND YEAR(tanggal_pembelian) = YEAR(CURRENT_DATE)) AS pengeluaran_bulan_ini, " +
                            "(SELECT COUNT(*) FROM supplier) AS jumlah_supplier";

            try (PreparedStatement ps = conn.prepareStatement(sqlStats);
                ResultSet rs = ps.executeQuery()) 
            {
                if (rs.next()) 
                {
                    int totalKritis = rs.getInt("total_kritis");
                    String daftarNamaKritis = rs.getString("nama_kritis");
                    
                    labelRestockDibawahMinimum.setText(String.valueOf(totalKritis));
                    // Tooltip informatif untuk membantu admin melihat daftar belanja cepat
                    labelRestockDibawahMinimum.setToolTipText(totalKritis > 0 ? "Bahan kritis: " + daftarNamaKritis : "Stok aman.");
                    
                    double pengeluaran = rs.getDouble("pengeluaran_bulan_ini");
                    labelRestockTotalPengeluaran.setText(CurrencyHelper.formatRupiah(pengeluaran));
                    
                    labelRestockSupplierAktif.setText(String.valueOf(rs.getInt("jumlah_supplier")));
                }
            }

            // QUERY 2: Load Data Bahan (Berdasarkan Tabel bahan)
            checkRestockPilihBahan.removeAllItems();
            String sqlBahan = "SELECT nama_bahan FROM bahan ORDER BY nama_bahan ASC";
            try (PreparedStatement ps = conn.prepareStatement(sqlBahan);
                ResultSet rs = ps.executeQuery()) 
            {
                while (rs.next()) 
                {
                    checkRestockPilihBahan.addItem(rs.getString("nama_bahan"));
                }
            }

            // QUERY 3: Load Data Supplier (Berdasarkan Tabel supplier)
            checkRestockSupplier.removeAllItems();
            String sqlSupplier = "SELECT nama_supplier FROM supplier ORDER BY nama_supplier ASC";
            try (PreparedStatement ps = conn.prepareStatement(sqlSupplier);
                ResultSet rs = ps.executeQuery()) 
            {
                while (rs.next()) 
                {
                    checkRestockSupplier.addItem(rs.getString("nama_supplier"));
                }
            }
            
            // 3. Inisialisasi Detail untuk Item Pertama yang Terpilih
            String selectedBahan = (String) checkRestockPilihBahan.getSelectedItem();
            if (selectedBahan != null) 
            {
                // Mengambil satuan dari tabel bahan dan harga terakhir dari detail_pembelian
                String sqlDetail = "SELECT b.satuan, " +
                                "(SELECT dp.harga_beli FROM detail_pembelian dp " +
                                " JOIN bahan b2 ON dp.id_bahan = b2.id_bahan " +
                                " WHERE b2.nama_bahan = ? " +
                                " ORDER BY dp.id_detail_pembelian DESC LIMIT 1) AS harga_terakhir " +
                                "FROM bahan b WHERE b.nama_bahan = ?";
                
                try (PreparedStatement psDetail = conn.prepareStatement(sqlDetail))
                {
                    psDetail.setString(1, selectedBahan);
                    psDetail.setString(2, selectedBahan);
                    
                    try (ResultSet rsDetail = psDetail.executeQuery())
                    {
                        if (rsDetail.next())
                        {
                            inputRestockSatuanBahan.setText(rsDetail.getString("satuan"));
                            double harga = rsDetail.getDouble("harga_terakhir");
                            
                            // Casting ke int untuk menghilangkan desimal pada input harga beli
                            inputRestockHargaBeliSatuan.setText(String.valueOf((int) harga));
                        }
                    }
                }
            }
        } 
        catch (SQLException e) 
        {
            System.err.println("[Database Error] Gagal setup Restock: " + e.getMessage());
            JOptionPane.showMessageDialog(this, 
                "Gagal melakukan sinkronisasi data restock!\n" + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
        finally 
        {
            this.setCursor(java.awt.Cursor.getDefaultCursor());
        }
    }
    /**
     * Mengambil id_menu dari database berdasarkan nama_menu.
     * @param nama Nama menu yang dicari.
     * @return String id_menu jika ditemukan, null jika tidak ditemukan.
     */
    private String getIdMenuByName(String nama) 
    {
        String idMenu = null;
        String sql = "SELECT id_menu FROM menu WHERE nama_menu = ?";

        try (Connection conn = DatabaseConfig.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) 
        {
            ps.setString(1, nama);
            
            try (ResultSet rs = ps.executeQuery()) 
            {
                if (rs.next()) 
                {
                    idMenu = rs.getString("id_menu");
                }
            }
        } 
        catch (SQLException e) 
        {
            System.err.println("[NASGORKATSU] Gagal Lookup ID Menu: " + e.getMessage());
        }

        return idMenu;
    }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        jTabbedPane1 = new javax.swing.JTabbedPane();
        NavigasiMaster = new javax.swing.JPanel();
        tabbedMaster = new javax.swing.JTabbedPane();
        BahanPanel = new javax.swing.JPanel();
        jPanel34 = new javax.swing.JPanel();
        jLabel58 = new javax.swing.JLabel();
        jLabel59 = new javax.swing.JLabel();
        button_editBahan = new javax.swing.JButton();
        button_hapusBahan = new javax.swing.JButton();
        button_tambahBahan = new javax.swing.JButton();
        jPanel35 = new javax.swing.JPanel();
        jLabel60 = new javax.swing.JLabel();
        labelTotalBahan = new javax.swing.JLabel();
        jPanel36 = new javax.swing.JPanel();
        jLabel61 = new javax.swing.JLabel();
        labelTotalStokHabis = new javax.swing.JLabel();
        jPanel37 = new javax.swing.JPanel();
        jLabel62 = new javax.swing.JLabel();
        labelTotalStokMenipis = new javax.swing.JLabel();
        jPanel39 = new javax.swing.JPanel();
        jScrollPane10 = new javax.swing.JScrollPane();
        tableMasterBahan = new javax.swing.JTable();
        jPanel1 = new javax.swing.JPanel();
        KategoriPanel = new javax.swing.JPanel();
        jPanel29 = new javax.swing.JPanel();
        jLabel20 = new javax.swing.JLabel();
        jLabel21 = new javax.swing.JLabel();
        buttonHapusKategori = new javax.swing.JButton();
        buttonTambahKategori = new javax.swing.JButton();
        buttonEditKategori = new javax.swing.JButton();
        jPanel30 = new javax.swing.JPanel();
        jLabel54 = new javax.swing.JLabel();
        labelTotalKategori = new javax.swing.JLabel();
        jPanel32 = new javax.swing.JPanel();
        jScrollPane5 = new javax.swing.JScrollPane();
        tableMasterKategori = new javax.swing.JTable();
        MenuPanel = new javax.swing.JPanel();
        jPanel23 = new javax.swing.JPanel();
        jLabel22 = new javax.swing.JLabel();
        jLabel23 = new javax.swing.JLabel();
        buttonHapusMenu = new javax.swing.JButton();
        buttonTambahMenu = new javax.swing.JButton();
        buttonEditMenu = new javax.swing.JButton();
        jPanel24 = new javax.swing.JPanel();
        jLabel24 = new javax.swing.JLabel();
        labelTotalMenu = new javax.swing.JLabel();
        jPanel26 = new javax.swing.JPanel();
        jLabel48 = new javax.swing.JLabel();
        labelMenuTersedia = new javax.swing.JLabel();
        jPanel27 = new javax.swing.JPanel();
        jLabel49 = new javax.swing.JLabel();
        labelMenuTidakTersedia = new javax.swing.JLabel();
        jPanel28 = new javax.swing.JPanel();
        jScrollPane6 = new javax.swing.JScrollPane();
        tableMasterMenu = new javax.swing.JTable();
        ResepPanel = new javax.swing.JPanel();
        jPanel18 = new javax.swing.JPanel();
        jLabel39 = new javax.swing.JLabel();
        jLabel40 = new javax.swing.JLabel();
        buttonEditResep = new javax.swing.JButton();
        buttonHapusResep = new javax.swing.JButton();
        buttonTambahResep = new javax.swing.JButton();
        jPanel19 = new javax.swing.JPanel();
        jScrollPane9 = new javax.swing.JScrollPane();
        tableMasterResep = new javax.swing.JTable();
        jPanel20 = new javax.swing.JPanel();
        jLabel41 = new javax.swing.JLabel();
        labelTotalResep = new javax.swing.JLabel();
        jPanel21 = new javax.swing.JPanel();
        jLabel42 = new javax.swing.JLabel();
        labelMenuTerdaftar = new javax.swing.JLabel();
        jPanel22 = new javax.swing.JPanel();
        jLabel43 = new javax.swing.JLabel();
        labelBahanAktif = new javax.swing.JLabel();
        SupplierPanel = new javax.swing.JPanel();
        jPanel8 = new javax.swing.JPanel();
        jLabel25 = new javax.swing.JLabel();
        jLabel26 = new javax.swing.JLabel();
        buttonEditSupplier = new javax.swing.JButton();
        buttonHapusSupplier = new javax.swing.JButton();
        buttonTambahSupplier = new javax.swing.JButton();
        jPanel10 = new javax.swing.JPanel();
        jLabel27 = new javax.swing.JLabel();
        labelTotalSupplier = new javax.swing.JLabel();
        jPanel11 = new javax.swing.JPanel();
        jLabel28 = new javax.swing.JLabel();
        labelMitraAktif = new javax.swing.JLabel();
        jPanel12 = new javax.swing.JPanel();
        jScrollPane7 = new javax.swing.JScrollPane();
        tableMasterSupplier = new javax.swing.JTable();
        jPanel25 = new javax.swing.JPanel();
        jLabel29 = new javax.swing.JLabel();
        labelTotalNilaiPengadaan = new javax.swing.JLabel();
        jPanel31 = new javax.swing.JPanel();
        jLabel30 = new javax.swing.JLabel();
        labelTopSuppplier = new javax.swing.JLabel();
        UserPanel = new javax.swing.JPanel();
        jPanel13 = new javax.swing.JPanel();
        jLabel31 = new javax.swing.JLabel();
        jLabel32 = new javax.swing.JLabel();
        buttonHapusUser = new javax.swing.JButton();
        buttonTambahUser = new javax.swing.JButton();
        buttonEditUser = new javax.swing.JButton();
        jPanel14 = new javax.swing.JPanel();
        jLabel33 = new javax.swing.JLabel();
        labelTotalUser = new javax.swing.JLabel();
        jPanel15 = new javax.swing.JPanel();
        jLabel34 = new javax.swing.JLabel();
        labelTotalRoleAdmin = new javax.swing.JLabel();
        jPanel16 = new javax.swing.JPanel();
        jLabel35 = new javax.swing.JLabel();
        labelTotalRoleKasir = new javax.swing.JLabel();
        jPanel17 = new javax.swing.JPanel();
        jScrollPane8 = new javax.swing.JScrollPane();
        tableMasterUser = new javax.swing.JTable();
        NavigasiTransaksi = new javax.swing.JPanel();
        tabbedTransaksi = new javax.swing.JTabbedPane();
        TransaksiPanel = new javax.swing.JPanel();
        jPanel9 = new javax.swing.JPanel();
        jLabel15 = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        tablePilihMenu = new javax.swing.JTable();
        buttonPilihMenu = new javax.swing.JButton();
        inputSearchPilihMenu = new javax.swing.JTextField();
        buttonClearPilihMenu = new javax.swing.JButton();
        ProsesOrderan = new javax.swing.JPanel();
        jLabel16 = new javax.swing.JLabel();
        buttonProsesKurangiJumlah = new javax.swing.JButton();
        buttonProsesTambahJumlah = new javax.swing.JButton();
        jLabel17 = new javax.swing.JLabel();
        jLabel18 = new javax.swing.JLabel();
        buttonBayarProsesOrderan = new javax.swing.JButton();
        toggleButtonTunai = new javax.swing.JToggleButton();
        toggleButtonQris = new javax.swing.JToggleButton();
        toggleButtonBank = new javax.swing.JToggleButton();
        jPanel38 = new javax.swing.JPanel();
        jScrollPane4 = new javax.swing.JScrollPane();
        tableProsesOrderan = new javax.swing.JTable();
        jLabel63 = new javax.swing.JLabel();
        jLabel64 = new javax.swing.JLabel();
        inputUangTunaiDiterima = new javax.swing.JTextField();
        inputProsesKembalian = new javax.swing.JTextField();
        jLabel65 = new javax.swing.JLabel();
        inputProsesTotalPembayaran = new javax.swing.JTextField();
        jPanel33 = new javax.swing.JPanel();
        jPanel75 = new javax.swing.JPanel();
        jLabel36 = new javax.swing.JLabel();
        labelRestockDibawahMinimum = new javax.swing.JLabel();
        jPanel76 = new javax.swing.JPanel();
        jLabel38 = new javax.swing.JLabel();
        labelRestockTotalPengeluaran = new javax.swing.JLabel();
        jPanel77 = new javax.swing.JPanel();
        jLabel45 = new javax.swing.JLabel();
        labelRestockSupplierAktif = new javax.swing.JLabel();
        jPanel69 = new javax.swing.JPanel();
        jLabel47 = new javax.swing.JLabel();
        jLabel51 = new javax.swing.JLabel();
        labelRestockNoTransaksi = new javax.swing.JTextField();
        jLabel52 = new javax.swing.JLabel();
        checkRestockSupplier = new javax.swing.JComboBox<>();
        jLabel53 = new javax.swing.JLabel();
        labelRestockNamaAdmin = new javax.swing.JTextField();
        jLabel55 = new javax.swing.JLabel();
        inputRestockTanggalPembelian = new javax.swing.JTextField();
        jPanel74 = new javax.swing.JPanel();
        jLabel50 = new javax.swing.JLabel();
        jLabel56 = new javax.swing.JLabel();
        jLabel57 = new javax.swing.JLabel();
        jLabel92 = new javax.swing.JLabel();
        jLabel93 = new javax.swing.JLabel();
        checkRestockPilihBahan = new javax.swing.JComboBox<>();
        inputRestockHargaBeliSatuan = new javax.swing.JTextField();
        inputRestockJumlah = new javax.swing.JTextField();
        inputRestockSatuanBahan = new javax.swing.JTextField();
        buttonRestockTambahBahan = new javax.swing.JButton();
        jScrollPane14 = new javax.swing.JScrollPane();
        tableRestockTransaksi = new javax.swing.JTable();
        jLabel94 = new javax.swing.JLabel();
        labelRestockTotalBayar = new javax.swing.JLabel();
        buttonRestockSimpanTransaksi = new javax.swing.JButton();
        NavigasiLaporan = new javax.swing.JPanel();
        tabbedLaporan = new javax.swing.JTabbedPane();
        jPanel40 = new javax.swing.JPanel();
        jPanel44 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        labelLaporanTotalOmzet = new javax.swing.JLabel();
        jPanel45 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        labelLaporanTotalTransaksi = new javax.swing.JLabel();
        jPanel46 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        labelLaporanMenuTerlaris = new javax.swing.JLabel();
        jPanel47 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        labelLaporanRataRataTransaksi = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jDateChooser1 = new com.toedter.calendar.JDateChooser();
        jButton1 = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        jLabel8 = new javax.swing.JLabel();
        paneLineChartTrenPenjualan = new javax.swing.JPanel();
        jPanel5 = new javax.swing.JPanel();
        jLabel9 = new javax.swing.JLabel();
        panelPieChartKategoriTerlari = new javax.swing.JPanel();
        jPanel6 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tabelLaporanLogTransaksi = new javax.swing.JTable();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tableLaporanDetailItem = new javax.swing.JTable();
        jPanel41 = new javax.swing.JPanel();
        jPanel7 = new javax.swing.JPanel();
        jLabel12 = new javax.swing.JLabel();
        jPanel48 = new javax.swing.JPanel();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jComboBox2 = new javax.swing.JComboBox<>();
        jLabel19 = new javax.swing.JLabel();
        jComboBox3 = new javax.swing.JComboBox<>();
        jButton2 = new javax.swing.JButton();
        jPanel49 = new javax.swing.JPanel();
        jPanel50 = new javax.swing.JPanel();
        jLabel66 = new javax.swing.JLabel();
        jLabel69 = new javax.swing.JLabel();
        jPanel51 = new javax.swing.JPanel();
        jLabel67 = new javax.swing.JLabel();
        jLabel70 = new javax.swing.JLabel();
        jPanel52 = new javax.swing.JPanel();
        jLabel68 = new javax.swing.JLabel();
        jLabel71 = new javax.swing.JLabel();
        jPanel53 = new javax.swing.JPanel();
        jPanel54 = new javax.swing.JPanel();
        jLabel72 = new javax.swing.JLabel();
        jPanel55 = new javax.swing.JPanel();
        jLabel73 = new javax.swing.JLabel();
        jPanel56 = new javax.swing.JPanel();
        jScrollPane11 = new javax.swing.JScrollPane();
        jTable3 = new javax.swing.JTable();
        jLabel74 = new javax.swing.JLabel();
        jPanel42 = new javax.swing.JPanel();
        jPanel57 = new javax.swing.JPanel();
        jLabel75 = new javax.swing.JLabel();
        jDateChooser2 = new com.toedter.calendar.JDateChooser();
        jComboBox4 = new javax.swing.JComboBox<>();
        jButton3 = new javax.swing.JButton();
        jPanel58 = new javax.swing.JPanel();
        jLabel76 = new javax.swing.JLabel();
        jPanel59 = new javax.swing.JPanel();
        jLabel77 = new javax.swing.JLabel();
        jPanel60 = new javax.swing.JPanel();
        jLabel78 = new javax.swing.JLabel();
        jPanel61 = new javax.swing.JPanel();
        jLabel79 = new javax.swing.JLabel();
        jPanel62 = new javax.swing.JPanel();
        jScrollPane12 = new javax.swing.JScrollPane();
        jTable9 = new javax.swing.JTable();
        jLabel80 = new javax.swing.JLabel();
        jPanel43 = new javax.swing.JPanel();
        jPanel66 = new javax.swing.JPanel();
        jLabel81 = new javax.swing.JLabel();
        jMonthChooser1 = new com.toedter.calendar.JMonthChooser();
        jYearChooser1 = new com.toedter.calendar.JYearChooser();
        jButton4 = new javax.swing.JButton();
        jPanel64 = new javax.swing.JPanel();
        jPanel70 = new javax.swing.JPanel();
        jLabel82 = new javax.swing.JLabel();
        jLabel89 = new javax.swing.JLabel();
        jPanel71 = new javax.swing.JPanel();
        jLabel83 = new javax.swing.JLabel();
        jLabel88 = new javax.swing.JLabel();
        jPanel72 = new javax.swing.JPanel();
        jLabel84 = new javax.swing.JLabel();
        jLabel87 = new javax.swing.JLabel();
        jPanel73 = new javax.swing.JPanel();
        jLabel85 = new javax.swing.JLabel();
        jLabel86 = new javax.swing.JLabel();
        jPanel65 = new javax.swing.JPanel();
        jPanel67 = new javax.swing.JPanel();
        jLabel90 = new javax.swing.JLabel();
        jPanel68 = new javax.swing.JPanel();
        jLabel91 = new javax.swing.JLabel();
        jPanel63 = new javax.swing.JPanel();
        jScrollPane13 = new javax.swing.JScrollPane();
        jTable10 = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new java.awt.GridBagLayout());

        jTabbedPane1.setTabPlacement(javax.swing.JTabbedPane.LEFT);
        jTabbedPane1.setFocusable(false);
        jTabbedPane1.setPreferredSize(new java.awt.Dimension(800, 600));

        NavigasiMaster.setLayout(new java.awt.GridBagLayout());

        tabbedMaster.setMaximumSize(new java.awt.Dimension(138, 32));
        tabbedMaster.setMinimumSize(new java.awt.Dimension(138, 32));
        tabbedMaster.setPreferredSize(new java.awt.Dimension(100, 50));
        tabbedMaster.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent evt) {
                tabbedMasterStateChanged(evt);
            }
        });

        BahanPanel.setLayout(new java.awt.GridBagLayout());

        jPanel34.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel34.setLayout(new java.awt.GridBagLayout());

        jLabel58.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel58.setText("MANAJEMEN BAHAN BAKU");
        jLabel58.setMaximumSize(new java.awt.Dimension(138, 32));
        jLabel58.setMinimumSize(new java.awt.Dimension(138, 32));
        jLabel58.setPreferredSize(new java.awt.Dimension(100, 50));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel34.add(jLabel58, gridBagConstraints);

        jLabel59.setText("Kelola ketersediaan stok bahan baku utama untuk menjamin kelancaran produksi harian.");
        jLabel59.setMaximumSize(new java.awt.Dimension(138, 32));
        jLabel59.setMinimumSize(new java.awt.Dimension(138, 32));
        jLabel59.setPreferredSize(new java.awt.Dimension(100, 50));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel34.add(jLabel59, gridBagConstraints);

        button_editBahan.setText("Edit Bahan");
        button_editBahan.setMaximumSize(new java.awt.Dimension(138, 32));
        button_editBahan.setMinimumSize(new java.awt.Dimension(138, 32));
        button_editBahan.setPreferredSize(new java.awt.Dimension(100, 50));
        button_editBahan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                button_editBahanActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel34.add(button_editBahan, gridBagConstraints);

        button_hapusBahan.setText("- Hapus Bahan");
        button_hapusBahan.setMaximumSize(new java.awt.Dimension(138, 32));
        button_hapusBahan.setMinimumSize(new java.awt.Dimension(138, 32));
        button_hapusBahan.setPreferredSize(new java.awt.Dimension(100, 50));
        button_hapusBahan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                button_hapusBahanActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel34.add(button_hapusBahan, gridBagConstraints);

        button_tambahBahan.setText("+ Tambah Bahan");
        button_tambahBahan.setMaximumSize(new java.awt.Dimension(138, 32));
        button_tambahBahan.setMinimumSize(new java.awt.Dimension(138, 32));
        button_tambahBahan.setPreferredSize(new java.awt.Dimension(100, 50));
        button_tambahBahan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                button_tambahBahanActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel34.add(button_tambahBahan, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridwidth = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        BahanPanel.add(jPanel34, gridBagConstraints);

        jPanel35.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel35.setLayout(new java.awt.GridBagLayout());

        jLabel60.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel60.setText("TOTAL ITEM BAHAN");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel35.add(jLabel60, gridBagConstraints);

        labelTotalBahan.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        labelTotalBahan.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelTotalBahan.setText("999");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel35.add(labelTotalBahan, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        BahanPanel.add(jPanel35, gridBagConstraints);

        jPanel36.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel36.setLayout(new java.awt.GridBagLayout());

        jLabel61.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel61.setText("STOK HABIS");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel36.add(jLabel61, gridBagConstraints);

        labelTotalStokHabis.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        labelTotalStokHabis.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelTotalStokHabis.setText("999");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel36.add(labelTotalStokHabis, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        BahanPanel.add(jPanel36, gridBagConstraints);

        jPanel37.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel37.setLayout(new java.awt.GridBagLayout());

        jLabel62.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel62.setText("STOK MENIPIS");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel37.add(jLabel62, gridBagConstraints);

        labelTotalStokMenipis.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        labelTotalStokMenipis.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelTotalStokMenipis.setText("999");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel37.add(labelTotalStokMenipis, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        BahanPanel.add(jPanel37, gridBagConstraints);

        jPanel39.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel39.setLayout(new java.awt.GridBagLayout());

        tableMasterBahan.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        tableMasterBahan.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID BAHAN", "NAMA BAHAN", "STOK", "SATUAN", "STATUS STOK"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tableMasterBahan.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        tableMasterBahan.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tableMasterBahan.getTableHeader().setResizingAllowed(false);
        tableMasterBahan.getTableHeader().setReorderingAllowed(false);
        jScrollPane10.setViewportView(tableMasterBahan);
        if (tableMasterBahan.getColumnModel().getColumnCount() > 0) {
            tableMasterBahan.getColumnModel().getColumn(0).setResizable(false);
            tableMasterBahan.getColumnModel().getColumn(1).setResizable(false);
            tableMasterBahan.getColumnModel().getColumn(2).setResizable(false);
            tableMasterBahan.getColumnModel().getColumn(3).setResizable(false);
            tableMasterBahan.getColumnModel().getColumn(4).setResizable(false);
        }

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel39.add(jScrollPane10, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        BahanPanel.add(jPanel39, gridBagConstraints);

        jPanel1.setBackground(new java.awt.Color(0, 204, 204));
        jPanel1.setLayout(new java.awt.GridBagLayout());
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 4;
        gridBagConstraints.gridwidth = java.awt.GridBagConstraints.REMAINDER;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        BahanPanel.add(jPanel1, gridBagConstraints);

        tabbedMaster.addTab("Bahan Baku", BahanPanel);

        KategoriPanel.setLayout(new java.awt.GridBagLayout());

        jPanel29.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel29.setLayout(new java.awt.GridBagLayout());

        jLabel20.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel20.setText("KATEGORI PRODUK");
        jLabel20.setMaximumSize(new java.awt.Dimension(138, 32));
        jLabel20.setMinimumSize(new java.awt.Dimension(138, 32));
        jLabel20.setPreferredSize(new java.awt.Dimension(100, 50));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel29.add(jLabel20, gridBagConstraints);

        jLabel21.setText("Atur pengelompokan menu untuk mempermudah navigasi transaksi dan pemetaan laporan penjualan.");
        jLabel21.setMaximumSize(new java.awt.Dimension(138, 32));
        jLabel21.setMinimumSize(new java.awt.Dimension(138, 32));
        jLabel21.setName(""); // NOI18N
        jLabel21.setPreferredSize(new java.awt.Dimension(100, 50));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel29.add(jLabel21, gridBagConstraints);

        buttonHapusKategori.setText("- Hapus Kategori");
        buttonHapusKategori.setMaximumSize(new java.awt.Dimension(138, 32));
        buttonHapusKategori.setMinimumSize(new java.awt.Dimension(138, 32));
        buttonHapusKategori.setPreferredSize(new java.awt.Dimension(100, 50));
        buttonHapusKategori.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonHapusKategoriActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel29.add(buttonHapusKategori, gridBagConstraints);

        buttonTambahKategori.setText("+ Tambah Kategori");
        buttonTambahKategori.setMaximumSize(new java.awt.Dimension(138, 32));
        buttonTambahKategori.setMinimumSize(new java.awt.Dimension(138, 32));
        buttonTambahKategori.setPreferredSize(new java.awt.Dimension(100, 50));
        buttonTambahKategori.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonTambahKategoriActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel29.add(buttonTambahKategori, gridBagConstraints);

        buttonEditKategori.setText("Edit Kategori");
        buttonEditKategori.setMaximumSize(new java.awt.Dimension(138, 32));
        buttonEditKategori.setMinimumSize(new java.awt.Dimension(138, 32));
        buttonEditKategori.setPreferredSize(new java.awt.Dimension(100, 50));
        buttonEditKategori.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonEditKategoriActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel29.add(buttonEditKategori, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        KategoriPanel.add(jPanel29, gridBagConstraints);

        jPanel30.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel30.setLayout(new java.awt.GridBagLayout());

        jLabel54.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel54.setText("TOTAL KATEGORI");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel30.add(jLabel54, gridBagConstraints);

        labelTotalKategori.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        labelTotalKategori.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelTotalKategori.setText("999");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel30.add(labelTotalKategori, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        KategoriPanel.add(jPanel30, gridBagConstraints);

        jPanel32.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel32.setLayout(new java.awt.GridBagLayout());

        tableMasterKategori.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "ID KATEGORI", "NAMA KATEGORI", "JUMLAH MENU"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tableMasterKategori.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tableMasterKategori.getTableHeader().setResizingAllowed(false);
        tableMasterKategori.getTableHeader().setReorderingAllowed(false);
        jScrollPane5.setViewportView(tableMasterKategori);
        if (tableMasterKategori.getColumnModel().getColumnCount() > 0) {
            tableMasterKategori.getColumnModel().getColumn(0).setResizable(false);
            tableMasterKategori.getColumnModel().getColumn(1).setResizable(false);
            tableMasterKategori.getColumnModel().getColumn(2).setResizable(false);
        }

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel32.add(jScrollPane5, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        KategoriPanel.add(jPanel32, gridBagConstraints);

        tabbedMaster.addTab("Kategori", KategoriPanel);

        MenuPanel.setLayout(new java.awt.GridBagLayout());

        jPanel23.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel23.setLayout(new java.awt.GridBagLayout());

        jLabel22.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel22.setText("DAFTAR MENU HIDANGAN");
        jLabel22.setMaximumSize(new java.awt.Dimension(138, 32));
        jLabel22.setMinimumSize(new java.awt.Dimension(138, 32));
        jLabel22.setPreferredSize(new java.awt.Dimension(100, 50));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel23.add(jLabel22, gridBagConstraints);

        jLabel23.setText("Manajemen katalog produk, penyesuaian harga jual, dan pengaturan status ketersediaan menu.");
        jLabel23.setMaximumSize(new java.awt.Dimension(138, 32));
        jLabel23.setMinimumSize(new java.awt.Dimension(138, 32));
        jLabel23.setPreferredSize(new java.awt.Dimension(100, 50));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel23.add(jLabel23, gridBagConstraints);

        buttonHapusMenu.setText("- Hapus Menu");
        buttonHapusMenu.setMaximumSize(new java.awt.Dimension(138, 32));
        buttonHapusMenu.setMinimumSize(new java.awt.Dimension(138, 32));
        buttonHapusMenu.setPreferredSize(new java.awt.Dimension(100, 50));
        buttonHapusMenu.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonHapusMenuActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel23.add(buttonHapusMenu, gridBagConstraints);

        buttonTambahMenu.setText("+ Tambah Menu");
        buttonTambahMenu.setMaximumSize(new java.awt.Dimension(138, 32));
        buttonTambahMenu.setMinimumSize(new java.awt.Dimension(138, 32));
        buttonTambahMenu.setPreferredSize(new java.awt.Dimension(100, 50));
        buttonTambahMenu.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonTambahMenuActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel23.add(buttonTambahMenu, gridBagConstraints);

        buttonEditMenu.setText("Edit Menu");
        buttonEditMenu.setMaximumSize(new java.awt.Dimension(138, 32));
        buttonEditMenu.setMinimumSize(new java.awt.Dimension(138, 32));
        buttonEditMenu.setPreferredSize(new java.awt.Dimension(100, 50));
        buttonEditMenu.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonEditMenuActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel23.add(buttonEditMenu, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridwidth = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        MenuPanel.add(jPanel23, gridBagConstraints);

        jPanel24.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel24.setLayout(new java.awt.GridBagLayout());

        jLabel24.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel24.setText("TOTAL MENU");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel24.add(jLabel24, gridBagConstraints);

        labelTotalMenu.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        labelTotalMenu.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelTotalMenu.setText("999");
        labelTotalMenu.setToolTipText("");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel24.add(labelTotalMenu, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        MenuPanel.add(jPanel24, gridBagConstraints);

        jPanel26.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel26.setLayout(new java.awt.GridBagLayout());

        jLabel48.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel48.setText("MENU TERSEDIA");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel26.add(jLabel48, gridBagConstraints);

        labelMenuTersedia.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        labelMenuTersedia.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelMenuTersedia.setText("999");
        labelMenuTersedia.setToolTipText("");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel26.add(labelMenuTersedia, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        MenuPanel.add(jPanel26, gridBagConstraints);

        jPanel27.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel27.setLayout(new java.awt.GridBagLayout());

        jLabel49.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel49.setText("MENU TIDAK TERSEDIA");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel27.add(jLabel49, gridBagConstraints);

        labelMenuTidakTersedia.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        labelMenuTidakTersedia.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelMenuTidakTersedia.setText("999");
        labelMenuTidakTersedia.setToolTipText("");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel27.add(labelMenuTidakTersedia, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        MenuPanel.add(jPanel27, gridBagConstraints);

        jPanel28.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel28.setLayout(new java.awt.GridBagLayout());

        tableMasterMenu.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "ID MENU", "NAMA MENU", "KATEGORI", "HARGA", "STATUS"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tableMasterMenu.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tableMasterMenu.getTableHeader().setResizingAllowed(false);
        tableMasterMenu.getTableHeader().setReorderingAllowed(false);
        jScrollPane6.setViewportView(tableMasterMenu);
        if (tableMasterMenu.getColumnModel().getColumnCount() > 0) {
            tableMasterMenu.getColumnModel().getColumn(0).setResizable(false);
            tableMasterMenu.getColumnModel().getColumn(1).setResizable(false);
            tableMasterMenu.getColumnModel().getColumn(2).setResizable(false);
            tableMasterMenu.getColumnModel().getColumn(3).setResizable(false);
            tableMasterMenu.getColumnModel().getColumn(4).setResizable(false);
        }

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel28.add(jScrollPane6, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        MenuPanel.add(jPanel28, gridBagConstraints);

        tabbedMaster.addTab("Menu", MenuPanel);

        ResepPanel.setLayout(new java.awt.GridBagLayout());

        jPanel18.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel18.setLayout(new java.awt.GridBagLayout());

        jLabel39.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel39.setText("FORMULA & RESEP MASAKAN");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel18.add(jLabel39, gridBagConstraints);

        jLabel40.setText("Definisikan komposisi bahan baku per menu untuk mendukung sistem pemotongan stok otomatis.");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel18.add(jLabel40, gridBagConstraints);

        buttonEditResep.setText("Edit Resep");
        buttonEditResep.setMaximumSize(new java.awt.Dimension(138, 32));
        buttonEditResep.setMinimumSize(new java.awt.Dimension(138, 32));
        buttonEditResep.setPreferredSize(new java.awt.Dimension(100, 50));
        buttonEditResep.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonEditResepActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel18.add(buttonEditResep, gridBagConstraints);

        buttonHapusResep.setText("- Hapus Resep");
        buttonHapusResep.setMaximumSize(new java.awt.Dimension(138, 32));
        buttonHapusResep.setMinimumSize(new java.awt.Dimension(138, 32));
        buttonHapusResep.setPreferredSize(new java.awt.Dimension(100, 50));
        buttonHapusResep.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonHapusResepActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel18.add(buttonHapusResep, gridBagConstraints);

        buttonTambahResep.setText("+ Tambah Resep");
        buttonTambahResep.setMaximumSize(new java.awt.Dimension(138, 32));
        buttonTambahResep.setMinimumSize(new java.awt.Dimension(138, 32));
        buttonTambahResep.setPreferredSize(new java.awt.Dimension(100, 50));
        buttonTambahResep.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonTambahResepActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel18.add(buttonTambahResep, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridwidth = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        ResepPanel.add(jPanel18, gridBagConstraints);

        jPanel19.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel19.setLayout(new java.awt.GridBagLayout());

        tableMasterResep.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "ID RESEP", "NAMA MENU", "NAMA BAHAN", "TAKARAN", "SATUAN TAKARAN"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tableMasterResep.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tableMasterResep.getTableHeader().setResizingAllowed(false);
        tableMasterResep.getTableHeader().setReorderingAllowed(false);
        jScrollPane9.setViewportView(tableMasterResep);
        if (tableMasterResep.getColumnModel().getColumnCount() > 0) {
            tableMasterResep.getColumnModel().getColumn(0).setResizable(false);
            tableMasterResep.getColumnModel().getColumn(1).setResizable(false);
            tableMasterResep.getColumnModel().getColumn(2).setResizable(false);
            tableMasterResep.getColumnModel().getColumn(3).setResizable(false);
            tableMasterResep.getColumnModel().getColumn(4).setResizable(false);
        }

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel19.add(jScrollPane9, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        ResepPanel.add(jPanel19, gridBagConstraints);

        jPanel20.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel20.setLayout(new java.awt.GridBagLayout());

        jLabel41.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel41.setText("TOTAL RESEP");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel20.add(jLabel41, gridBagConstraints);

        labelTotalResep.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        labelTotalResep.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelTotalResep.setText("999");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel20.add(labelTotalResep, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        ResepPanel.add(jPanel20, gridBagConstraints);

        jPanel21.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel21.setLayout(new java.awt.GridBagLayout());

        jLabel42.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel42.setText("MENU TERDAFTAR");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel21.add(jLabel42, gridBagConstraints);

        labelMenuTerdaftar.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        labelMenuTerdaftar.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelMenuTerdaftar.setText("999");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel21.add(labelMenuTerdaftar, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        ResepPanel.add(jPanel21, gridBagConstraints);

        jPanel22.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel22.setLayout(new java.awt.GridBagLayout());

        jLabel43.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel43.setText("BAHAN AKTIF");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel22.add(jLabel43, gridBagConstraints);

        labelBahanAktif.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        labelBahanAktif.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelBahanAktif.setText("999");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel22.add(labelBahanAktif, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        ResepPanel.add(jPanel22, gridBagConstraints);

        tabbedMaster.addTab("Resep", ResepPanel);

        SupplierPanel.setLayout(new java.awt.GridBagLayout());

        jPanel8.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel8.setLayout(new java.awt.GridBagLayout());

        jLabel25.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel25.setText("DATA MITRA SUPPLIER");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel8.add(jLabel25, gridBagConstraints);

        jLabel26.setText("Kelola informasi kontak pemasok dan histori pengadaan bahan baku untuk menjaga rantai pasok.");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel8.add(jLabel26, gridBagConstraints);

        buttonEditSupplier.setText("Edit Supplier");
        buttonEditSupplier.setMaximumSize(new java.awt.Dimension(138, 32));
        buttonEditSupplier.setMinimumSize(new java.awt.Dimension(138, 32));
        buttonEditSupplier.setPreferredSize(new java.awt.Dimension(100, 50));
        buttonEditSupplier.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonEditSupplierActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel8.add(buttonEditSupplier, gridBagConstraints);

        buttonHapusSupplier.setText("- Hapus Supplier");
        buttonHapusSupplier.setMaximumSize(new java.awt.Dimension(138, 32));
        buttonHapusSupplier.setMinimumSize(new java.awt.Dimension(138, 32));
        buttonHapusSupplier.setPreferredSize(new java.awt.Dimension(100, 50));
        buttonHapusSupplier.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonHapusSupplierActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel8.add(buttonHapusSupplier, gridBagConstraints);

        buttonTambahSupplier.setText("+ Tambah Supplier");
        buttonTambahSupplier.setMaximumSize(new java.awt.Dimension(138, 32));
        buttonTambahSupplier.setMinimumSize(new java.awt.Dimension(138, 32));
        buttonTambahSupplier.setPreferredSize(new java.awt.Dimension(100, 50));
        buttonTambahSupplier.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonTambahSupplierActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel8.add(buttonTambahSupplier, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridwidth = java.awt.GridBagConstraints.REMAINDER;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        SupplierPanel.add(jPanel8, gridBagConstraints);

        jPanel10.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel10.setLayout(new java.awt.GridBagLayout());

        jLabel27.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel27.setText("TOTAL SUPPLIER");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel10.add(jLabel27, gridBagConstraints);

        labelTotalSupplier.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        labelTotalSupplier.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelTotalSupplier.setText("999");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel10.add(labelTotalSupplier, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        SupplierPanel.add(jPanel10, gridBagConstraints);

        jPanel11.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel11.setLayout(new java.awt.GridBagLayout());

        jLabel28.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel28.setText("MITRA AKTIF (BULAN INI)");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel11.add(jLabel28, gridBagConstraints);

        labelMitraAktif.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        labelMitraAktif.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelMitraAktif.setText("999");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel11.add(labelMitraAktif, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        SupplierPanel.add(jPanel11, gridBagConstraints);

        jPanel12.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel12.setLayout(new java.awt.GridBagLayout());

        tableMasterSupplier.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "ID SUPPLIER", "NAMA SUPPLIER", "ALAMAT", "NOMOR TELEPON"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tableMasterSupplier.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tableMasterSupplier.getTableHeader().setResizingAllowed(false);
        tableMasterSupplier.getTableHeader().setReorderingAllowed(false);
        jScrollPane7.setViewportView(tableMasterSupplier);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 0;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel12.add(jScrollPane7, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = java.awt.GridBagConstraints.REMAINDER;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        SupplierPanel.add(jPanel12, gridBagConstraints);

        jPanel25.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel25.setLayout(new java.awt.GridBagLayout());

        jLabel29.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel29.setText("TOTAL NILAI PENGADAAN");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel25.add(jLabel29, gridBagConstraints);

        labelTotalNilaiPengadaan.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        labelTotalNilaiPengadaan.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelTotalNilaiPengadaan.setText("999");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel25.add(labelTotalNilaiPengadaan, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        SupplierPanel.add(jPanel25, gridBagConstraints);

        jPanel31.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel31.setLayout(new java.awt.GridBagLayout());

        jLabel30.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel30.setText("TOP SUPPLIER (TRANSAKSI)");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel31.add(jLabel30, gridBagConstraints);

        labelTopSuppplier.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        labelTopSuppplier.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelTopSuppplier.setText("999");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel31.add(labelTopSuppplier, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        SupplierPanel.add(jPanel31, gridBagConstraints);

        tabbedMaster.addTab("Supplier", SupplierPanel);

        UserPanel.setLayout(new java.awt.GridBagLayout());

        jPanel13.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel13.setLayout(new java.awt.GridBagLayout());

        jLabel31.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel31.setText("MANAJEMEN PENGGUNA");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel13.add(jLabel31, gridBagConstraints);

        jLabel32.setText("Pengaturan hak akses, akun operasional petugas kasir, dan kontrol keamanan sistem POS.");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel13.add(jLabel32, gridBagConstraints);

        buttonHapusUser.setText("- Hapus User");
        buttonHapusUser.setMaximumSize(new java.awt.Dimension(138, 32));
        buttonHapusUser.setMinimumSize(new java.awt.Dimension(138, 32));
        buttonHapusUser.setPreferredSize(new java.awt.Dimension(100, 50));
        buttonHapusUser.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonHapusUserActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel13.add(buttonHapusUser, gridBagConstraints);

        buttonTambahUser.setText("+ Tambah User");
        buttonTambahUser.setMaximumSize(new java.awt.Dimension(138, 32));
        buttonTambahUser.setMinimumSize(new java.awt.Dimension(138, 32));
        buttonTambahUser.setPreferredSize(new java.awt.Dimension(100, 50));
        buttonTambahUser.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonTambahUserActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel13.add(buttonTambahUser, gridBagConstraints);

        buttonEditUser.setText("Edit User");
        buttonEditUser.setMaximumSize(new java.awt.Dimension(138, 32));
        buttonEditUser.setMinimumSize(new java.awt.Dimension(138, 32));
        buttonEditUser.setPreferredSize(new java.awt.Dimension(100, 50));
        buttonEditUser.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonEditUserActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel13.add(buttonEditUser, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridwidth = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        UserPanel.add(jPanel13, gridBagConstraints);

        jPanel14.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel14.setLayout(new java.awt.GridBagLayout());

        jLabel33.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel33.setText("TOTAL USER");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel14.add(jLabel33, gridBagConstraints);

        labelTotalUser.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        labelTotalUser.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelTotalUser.setText("XXX");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel14.add(labelTotalUser, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        UserPanel.add(jPanel14, gridBagConstraints);

        jPanel15.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel15.setLayout(new java.awt.GridBagLayout());

        jLabel34.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel34.setText("ROLE ADMIN");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel15.add(jLabel34, gridBagConstraints);

        labelTotalRoleAdmin.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        labelTotalRoleAdmin.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelTotalRoleAdmin.setText("XXX");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel15.add(labelTotalRoleAdmin, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        UserPanel.add(jPanel15, gridBagConstraints);

        jPanel16.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel16.setLayout(new java.awt.GridBagLayout());

        jLabel35.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel35.setText("ROLE KASIR");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel16.add(jLabel35, gridBagConstraints);

        labelTotalRoleKasir.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        labelTotalRoleKasir.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelTotalRoleKasir.setText("XXX");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel16.add(labelTotalRoleKasir, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        UserPanel.add(jPanel16, gridBagConstraints);

        jPanel17.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel17.setLayout(new java.awt.GridBagLayout());

        tableMasterUser.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "ID USER", "NAMA USER", "USERNAME", "ROLE"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tableMasterUser.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tableMasterUser.getTableHeader().setResizingAllowed(false);
        tableMasterUser.getTableHeader().setReorderingAllowed(false);
        jScrollPane8.setViewportView(tableMasterUser);
        if (tableMasterUser.getColumnModel().getColumnCount() > 0) {
            tableMasterUser.getColumnModel().getColumn(0).setResizable(false);
            tableMasterUser.getColumnModel().getColumn(1).setResizable(false);
            tableMasterUser.getColumnModel().getColumn(2).setResizable(false);
            tableMasterUser.getColumnModel().getColumn(3).setResizable(false);
        }

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel17.add(jScrollPane8, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        UserPanel.add(jPanel17, gridBagConstraints);

        tabbedMaster.addTab("User", UserPanel);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        NavigasiMaster.add(tabbedMaster, gridBagConstraints);

        jTabbedPane1.addTab("Master Data", NavigasiMaster);

        NavigasiTransaksi.setLayout(new java.awt.GridBagLayout());

        tabbedTransaksi.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent evt) {
                tabbedTransaksiStateChanged(evt);
            }
        });

        TransaksiPanel.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        TransaksiPanel.setLayout(new java.awt.GridBagLayout());

        jPanel9.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel9.setLayout(new java.awt.GridBagLayout());

        jLabel15.setFont(new java.awt.Font("Times New Roman", 1, 14)); // NOI18N
        jLabel15.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel15.setText("PILIH MENU");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel9.add(jLabel15, gridBagConstraints);

        tablePilihMenu.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID Menu", "Nama Menu", "Harga", "Status"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tablePilihMenu.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tablePilihMenu.getTableHeader().setResizingAllowed(false);
        tablePilihMenu.getTableHeader().setReorderingAllowed(false);
        jScrollPane3.setViewportView(tablePilihMenu);
        if (tablePilihMenu.getColumnModel().getColumnCount() > 0) {
            tablePilihMenu.getColumnModel().getColumn(0).setResizable(false);
            tablePilihMenu.getColumnModel().getColumn(1).setResizable(false);
            tablePilihMenu.getColumnModel().getColumn(2).setResizable(false);
            tablePilihMenu.getColumnModel().getColumn(3).setResizable(false);
        }

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel9.add(jScrollPane3, gridBagConstraints);

        buttonPilihMenu.setText("Pilih Menu");
        buttonPilihMenu.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonPilihMenuActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 3;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel9.add(buttonPilihMenu, gridBagConstraints);

        inputSearchPilihMenu.setText("Cari nama menu/kategori...");
        inputSearchPilihMenu.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                inputSearchPilihMenuFocusGained(evt);
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                inputSearchPilihMenuFocusLost(evt);
            }
        });
        inputSearchPilihMenu.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                inputSearchPilihMenuKeyReleased(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.gridwidth = java.awt.GridBagConstraints.RELATIVE;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel9.add(inputSearchPilihMenu, gridBagConstraints);

        buttonClearPilihMenu.setText("Clear");
        buttonClearPilihMenu.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonClearPilihMenuActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.gridwidth = java.awt.GridBagConstraints.RELATIVE;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel9.add(buttonClearPilihMenu, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridwidth = java.awt.GridBagConstraints.RELATIVE;
        gridBagConstraints.gridheight = java.awt.GridBagConstraints.RELATIVE;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        TransaksiPanel.add(jPanel9, gridBagConstraints);

        ProsesOrderan.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        ProsesOrderan.setLayout(new java.awt.GridBagLayout());

        jLabel16.setFont(new java.awt.Font("Times New Roman", 1, 14)); // NOI18N
        jLabel16.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel16.setText("PROSES ORDERAN");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridwidth = java.awt.GridBagConstraints.REMAINDER;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        ProsesOrderan.add(jLabel16, gridBagConstraints);

        buttonProsesKurangiJumlah.setText("- Kurangi Jumlah");
        buttonProsesKurangiJumlah.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonProsesKurangiJumlahActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        ProsesOrderan.add(buttonProsesKurangiJumlah, gridBagConstraints);

        buttonProsesTambahJumlah.setText("+ Tambah Jumlah");
        buttonProsesTambahJumlah.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonProsesTambahJumlahActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        ProsesOrderan.add(buttonProsesTambahJumlah, gridBagConstraints);

        jLabel17.setFont(new java.awt.Font("Times New Roman", 1, 14)); // NOI18N
        jLabel17.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel17.setText("Metode Pembayaran:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 4;
        gridBagConstraints.gridwidth = java.awt.GridBagConstraints.REMAINDER;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        ProsesOrderan.add(jLabel17, gridBagConstraints);

        jLabel18.setFont(new java.awt.Font("Times New Roman", 1, 14)); // NOI18N
        jLabel18.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel18.setText("Atur Jumlah:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = java.awt.GridBagConstraints.REMAINDER;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        ProsesOrderan.add(jLabel18, gridBagConstraints);

        buttonBayarProsesOrderan.setText("Bayar");
        buttonBayarProsesOrderan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonBayarProsesOrderanActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 6;
        gridBagConstraints.gridwidth = java.awt.GridBagConstraints.REMAINDER;
        gridBagConstraints.gridheight = java.awt.GridBagConstraints.RELATIVE;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        ProsesOrderan.add(buttonBayarProsesOrderan, gridBagConstraints);

        toggleButtonTunai.setBackground(new java.awt.Color(204, 204, 204));
        toggleButtonTunai.setText("Tunai");
        toggleButtonTunai.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                toggleButtonTunaiActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 5;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        ProsesOrderan.add(toggleButtonTunai, gridBagConstraints);

        toggleButtonQris.setBackground(new java.awt.Color(204, 204, 204));
        toggleButtonQris.setText("QRIS");
        toggleButtonQris.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                toggleButtonQrisActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 5;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        ProsesOrderan.add(toggleButtonQris, gridBagConstraints);

        toggleButtonBank.setBackground(new java.awt.Color(204, 204, 204));
        toggleButtonBank.setText("Bank Transfer");
        toggleButtonBank.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                toggleButtonBankActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 5;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        ProsesOrderan.add(toggleButtonBank, gridBagConstraints);

        jPanel38.setLayout(new java.awt.GridBagLayout());

        tableProsesOrderan.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Nama Menu", "Harga", "Jumlah", "Subtotal"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tableProsesOrderan.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tableProsesOrderan.getTableHeader().setResizingAllowed(false);
        tableProsesOrderan.getTableHeader().setReorderingAllowed(false);
        jScrollPane4.setViewportView(tableProsesOrderan);
        if (tableProsesOrderan.getColumnModel().getColumnCount() > 0) {
            tableProsesOrderan.getColumnModel().getColumn(0).setResizable(false);
            tableProsesOrderan.getColumnModel().getColumn(1).setResizable(false);
            tableProsesOrderan.getColumnModel().getColumn(2).setResizable(false);
            tableProsesOrderan.getColumnModel().getColumn(3).setResizable(false);
        }

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 0;
        gridBagConstraints.gridwidth = java.awt.GridBagConstraints.REMAINDER;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 0, 10);
        jPanel38.add(jScrollPane4, gridBagConstraints);

        jLabel63.setBackground(new java.awt.Color(255, 255, 255));
        jLabel63.setText("Uang Tunai Diterima");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel38.add(jLabel63, gridBagConstraints);

        jLabel64.setBackground(new java.awt.Color(255, 255, 255));
        jLabel64.setText("Kembalian");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel38.add(jLabel64, gridBagConstraints);

        inputUangTunaiDiterima.setText("Rp 0");
        inputUangTunaiDiterima.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                inputUangTunaiDiterimaFocusGained(evt);
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                inputUangTunaiDiterimaFocusLost(evt);
            }
        });
        inputUangTunaiDiterima.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                inputUangTunaiDiterimaKeyReleased(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel38.add(inputUangTunaiDiterima, gridBagConstraints);

        inputProsesKembalian.setBackground(new java.awt.Color(204, 204, 204));
        inputProsesKembalian.setText("Rp 0");
        inputProsesKembalian.setFocusable(false);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel38.add(inputProsesKembalian, gridBagConstraints);

        jLabel65.setText("Total Pembayaran");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel38.add(jLabel65, gridBagConstraints);

        inputProsesTotalPembayaran.setBackground(new java.awt.Color(204, 204, 204));
        inputProsesTotalPembayaran.setText("Rp 0");
        inputProsesTotalPembayaran.setFocusable(false);
        inputProsesTotalPembayaran.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                inputProsesTotalPembayaranKeyReleased(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel38.add(inputProsesTotalPembayaran, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.gridwidth = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        ProsesOrderan.add(jPanel38, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridwidth = java.awt.GridBagConstraints.RELATIVE;
        gridBagConstraints.gridheight = java.awt.GridBagConstraints.RELATIVE;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        TransaksiPanel.add(ProsesOrderan, gridBagConstraints);

        tabbedTransaksi.addTab("Kasir (Sales)", TransaksiPanel);

        jPanel33.setLayout(new java.awt.GridBagLayout());

        jPanel75.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel75.setLayout(new java.awt.GridBagLayout());

        jLabel36.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel36.setText("Bahan Dibawah Stok Minimum");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel75.add(jLabel36, gridBagConstraints);

        labelRestockDibawahMinimum.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        labelRestockDibawahMinimum.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelRestockDibawahMinimum.setText("999");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel75.add(labelRestockDibawahMinimum, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel33.add(jPanel75, gridBagConstraints);

        jPanel76.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel76.setLayout(new java.awt.GridBagLayout());

        jLabel38.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel38.setText("Total Pengeluaran Bulan Ini");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel76.add(jLabel38, gridBagConstraints);

        labelRestockTotalPengeluaran.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        labelRestockTotalPengeluaran.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelRestockTotalPengeluaran.setText("999");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel76.add(labelRestockTotalPengeluaran, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel33.add(jPanel76, gridBagConstraints);

        jPanel77.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel77.setLayout(new java.awt.GridBagLayout());

        jLabel45.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel45.setText("Supplier Aktif");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel77.add(jLabel45, gridBagConstraints);

        labelRestockSupplierAktif.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        labelRestockSupplierAktif.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelRestockSupplierAktif.setText("999");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel77.add(labelRestockSupplierAktif, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel33.add(jPanel77, gridBagConstraints);

        jPanel69.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel69.setLayout(new java.awt.GridBagLayout());

        jLabel47.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel47.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel47.setText("Restock Purchase Management Dashboard");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridwidth = java.awt.GridBagConstraints.REMAINDER;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel69.add(jLabel47, gridBagConstraints);

        jLabel51.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel51.setText("No. Transaksi");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel69.add(jLabel51, gridBagConstraints);

        labelRestockNoTransaksi.setEditable(false);
        labelRestockNoTransaksi.setBackground(new java.awt.Color(204, 204, 204));
        labelRestockNoTransaksi.setFocusable(false);
        labelRestockNoTransaksi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                labelRestockNoTransaksiActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel69.add(labelRestockNoTransaksi, gridBagConstraints);

        jLabel52.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel52.setText("Supplier");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel69.add(jLabel52, gridBagConstraints);

        checkRestockSupplier.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel69.add(checkRestockSupplier, gridBagConstraints);

        jLabel53.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel53.setText("Admin");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel69.add(jLabel53, gridBagConstraints);

        labelRestockNamaAdmin.setEditable(false);
        labelRestockNamaAdmin.setBackground(new java.awt.Color(204, 204, 204));
        labelRestockNamaAdmin.setFocusable(false);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel69.add(labelRestockNamaAdmin, gridBagConstraints);

        jLabel55.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel55.setText("Tanggal Pembelian");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel69.add(jLabel55, gridBagConstraints);

        inputRestockTanggalPembelian.setEditable(false);
        inputRestockTanggalPembelian.setBackground(new java.awt.Color(204, 204, 204));
        inputRestockTanggalPembelian.setFocusable(false);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel69.add(inputRestockTanggalPembelian, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.gridwidth = java.awt.GridBagConstraints.REMAINDER;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel33.add(jPanel69, gridBagConstraints);

        jPanel74.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel74.setLayout(new java.awt.GridBagLayout());

        jLabel50.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel50.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel50.setText("Input Detail Bahan");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridwidth = java.awt.GridBagConstraints.REMAINDER;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel74.add(jLabel50, gridBagConstraints);

        jLabel56.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel56.setText("Pilih Bahan");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel74.add(jLabel56, gridBagConstraints);

        jLabel57.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel57.setText("Harga Beli Satuan");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel74.add(jLabel57, gridBagConstraints);

        jLabel92.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel92.setText("Jumlah (Quantity)");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel74.add(jLabel92, gridBagConstraints);

        jLabel93.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel93.setText("Satuan");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel74.add(jLabel93, gridBagConstraints);

        checkRestockPilihBahan.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel74.add(checkRestockPilihBahan, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel74.add(inputRestockHargaBeliSatuan, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel74.add(inputRestockJumlah, gridBagConstraints);

        inputRestockSatuanBahan.setEditable(false);
        inputRestockSatuanBahan.setBackground(new java.awt.Color(204, 204, 204));
        inputRestockSatuanBahan.setFocusable(false);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel74.add(inputRestockSatuanBahan, gridBagConstraints);

        buttonRestockTambahBahan.setText("Tambah Ke Table");
        buttonRestockTambahBahan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonRestockTambahBahanActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel74.add(buttonRestockTambahBahan, gridBagConstraints);

        tableRestockTransaksi.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "No", "Nama Bahan", "Jumlah", "Satuan", "Harga Beli", "Subtotal"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tableRestockTransaksi.setFocusable(false);
        tableRestockTransaksi.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tableRestockTransaksi.getTableHeader().setResizingAllowed(false);
        tableRestockTransaksi.getTableHeader().setReorderingAllowed(false);
        jScrollPane14.setViewportView(tableRestockTransaksi);
        if (tableRestockTransaksi.getColumnModel().getColumnCount() > 0) {
            tableRestockTransaksi.getColumnModel().getColumn(0).setResizable(false);
            tableRestockTransaksi.getColumnModel().getColumn(1).setResizable(false);
            tableRestockTransaksi.getColumnModel().getColumn(2).setResizable(false);
            tableRestockTransaksi.getColumnModel().getColumn(3).setResizable(false);
            tableRestockTransaksi.getColumnModel().getColumn(4).setResizable(false);
            tableRestockTransaksi.getColumnModel().getColumn(5).setResizable(false);
        }

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 3;
        gridBagConstraints.gridwidth = java.awt.GridBagConstraints.REMAINDER;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel74.add(jScrollPane14, gridBagConstraints);

        jLabel94.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel94.setText("Total Bayar");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel74.add(jLabel94, gridBagConstraints);

        labelRestockTotalBayar.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        labelRestockTotalBayar.setText("Rp999");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel74.add(labelRestockTotalBayar, gridBagConstraints);

        buttonRestockSimpanTransaksi.setText("Simpan Transaksi");
        buttonRestockSimpanTransaksi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonRestockSimpanTransaksiActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel74.add(buttonRestockSimpanTransaksi, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = java.awt.GridBagConstraints.REMAINDER;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel33.add(jPanel74, gridBagConstraints);

        tabbedTransaksi.addTab("Restock (Purchase)", jPanel33);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        NavigasiTransaksi.add(tabbedTransaksi, gridBagConstraints);

        jTabbedPane1.addTab("Transaksi", NavigasiTransaksi);

        NavigasiLaporan.setLayout(new java.awt.GridBagLayout());

        tabbedLaporan.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent evt) {
                tabbedLaporanStateChanged(evt);
            }
        });

        jPanel40.setLayout(new java.awt.GridBagLayout());

        jPanel44.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel44.setLayout(new java.awt.GridBagLayout());

        jLabel1.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel1.setText("TOTAL OMZET (PENDAPATAN)");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel44.add(jLabel1, gridBagConstraints);

        labelLaporanTotalOmzet.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        labelLaporanTotalOmzet.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        labelLaporanTotalOmzet.setText("999");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel44.add(labelLaporanTotalOmzet, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel40.add(jPanel44, gridBagConstraints);

        jPanel45.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel45.setLayout(new java.awt.GridBagLayout());

        jLabel2.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel2.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel2.setText("TOTAL TRANSAKSI");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel45.add(jLabel2, gridBagConstraints);

        labelLaporanTotalTransaksi.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        labelLaporanTotalTransaksi.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        labelLaporanTotalTransaksi.setText("999");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel45.add(labelLaporanTotalTransaksi, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel40.add(jPanel45, gridBagConstraints);

        jPanel46.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel46.setLayout(new java.awt.GridBagLayout());

        jLabel3.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel3.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel3.setText("MENU TERLARIS");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel46.add(jLabel3, gridBagConstraints);

        labelLaporanMenuTerlaris.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        labelLaporanMenuTerlaris.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        labelLaporanMenuTerlaris.setText("999");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel46.add(labelLaporanMenuTerlaris, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel40.add(jPanel46, gridBagConstraints);

        jPanel47.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel47.setLayout(new java.awt.GridBagLayout());

        jLabel4.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel4.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel4.setText("RATA-RATA TRANSAKSI (AOV)");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel47.add(jLabel4, gridBagConstraints);

        labelLaporanRataRataTransaksi.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        labelLaporanRataRataTransaksi.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        labelLaporanRataRataTransaksi.setText("999");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel47.add(labelLaporanRataRataTransaksi, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel40.add(jPanel47, gridBagConstraints);

        jPanel2.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel2.setLayout(new java.awt.GridBagLayout());

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel5.setText("LAPORAN PENJUALAN");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel2.add(jLabel5, gridBagConstraints);

        jLabel6.setText("jLabel6");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel2.add(jLabel6, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel2.add(jDateChooser1, gridBagConstraints);

        jButton1.setText("Export PDF");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.gridwidth = java.awt.GridBagConstraints.REMAINDER;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel2.add(jButton1, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridwidth = java.awt.GridBagConstraints.REMAINDER;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel40.add(jPanel2, gridBagConstraints);

        jPanel3.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel3.setLayout(new java.awt.GridBagLayout());

        jLabel7.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel7.setText("VISUALISASI DATA");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridwidth = java.awt.GridBagConstraints.REMAINDER;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel3.add(jLabel7, gridBagConstraints);

        jPanel4.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel4.setLayout(new java.awt.GridBagLayout());

        jLabel8.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel8.setText("Line Chart (Tren Penjualan)");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel4.add(jLabel8, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel4.add(paneLineChartTrenPenjualan, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel3.add(jPanel4, gridBagConstraints);

        jPanel5.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel5.setLayout(new java.awt.GridBagLayout());

        jLabel9.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel9.setText("Pie Chart (Kategori Terlaris)");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel5.add(jLabel9, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel5.add(panelPieChartKategoriTerlari, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel3.add(jPanel5, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = java.awt.GridBagConstraints.REMAINDER;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel40.add(jPanel3, gridBagConstraints);

        jPanel6.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel6.setLayout(new java.awt.GridBagLayout());

        tabelLaporanLogTransaksi.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "ID Transaksi", "Kasir (Nama)", "Tanggal", "Total Harga", "Metode Bayar"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tabelLaporanLogTransaksi.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tabelLaporanLogTransaksi.getTableHeader().setResizingAllowed(false);
        tabelLaporanLogTransaksi.getTableHeader().setReorderingAllowed(false);
        tabelLaporanLogTransaksi.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tabelLaporanLogTransaksiMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tabelLaporanLogTransaksi);
        if (tabelLaporanLogTransaksi.getColumnModel().getColumnCount() > 0) {
            tabelLaporanLogTransaksi.getColumnModel().getColumn(0).setResizable(false);
            tabelLaporanLogTransaksi.getColumnModel().getColumn(1).setResizable(false);
            tabelLaporanLogTransaksi.getColumnModel().getColumn(2).setResizable(false);
            tabelLaporanLogTransaksi.getColumnModel().getColumn(3).setResizable(false);
            tabelLaporanLogTransaksi.getColumnModel().getColumn(4).setResizable(false);
        }

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel6.add(jScrollPane1, gridBagConstraints);

        jLabel10.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel10.setText("Log Transaksi:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel6.add(jLabel10, gridBagConstraints);

        jLabel11.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel11.setText("Detail Items:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel6.add(jLabel11, gridBagConstraints);

        tableLaporanDetailItem.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "ID Detail Transaksi", "ID Transaksi", "Nama Menu", "Jumlah", "Harga Snapshot", "Subtotal"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tableLaporanDetailItem.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tableLaporanDetailItem.getTableHeader().setResizingAllowed(false);
        tableLaporanDetailItem.getTableHeader().setReorderingAllowed(false);
        jScrollPane2.setViewportView(tableLaporanDetailItem);
        if (tableLaporanDetailItem.getColumnModel().getColumnCount() > 0) {
            tableLaporanDetailItem.getColumnModel().getColumn(0).setResizable(false);
            tableLaporanDetailItem.getColumnModel().getColumn(1).setResizable(false);
            tableLaporanDetailItem.getColumnModel().getColumn(2).setResizable(false);
            tableLaporanDetailItem.getColumnModel().getColumn(3).setResizable(false);
            tableLaporanDetailItem.getColumnModel().getColumn(4).setResizable(false);
            tableLaporanDetailItem.getColumnModel().getColumn(5).setResizable(false);
        }

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel6.add(jScrollPane2, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridwidth = java.awt.GridBagConstraints.REMAINDER;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel40.add(jPanel6, gridBagConstraints);

        tabbedLaporan.addTab("Laporan Penjualan", jPanel40);

        jPanel41.setLayout(new java.awt.GridBagLayout());

        jPanel7.setBackground(new java.awt.Color(255, 0, 51));
        jPanel7.setLayout(new java.awt.GridBagLayout());

        jLabel12.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel12.setText("Laporan Inventaris & Bahan Baku");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel7.add(jLabel12, gridBagConstraints);

        jPanel48.setBackground(new java.awt.Color(255, 255, 0));
        jPanel48.setLayout(new java.awt.GridBagLayout());

        jLabel13.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel13.setText("INFORMASI & KONTROL");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel48.add(jLabel13, gridBagConstraints);

        jLabel14.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel14.setText("Filter Kategori :");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel48.add(jLabel14, gridBagConstraints);

        jComboBox2.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Semua", "Bahan Utama", "Bumbu", "Toping", "Minuman" }));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel48.add(jComboBox2, gridBagConstraints);

        jLabel19.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel19.setText("Filter Status");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel48.add(jLabel19, gridBagConstraints);

        jComboBox3.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Semua", "Stok Aman", "Stok Menipis/Low", "Habis" }));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel48.add(jComboBox3, gridBagConstraints);

        jButton2.setText("Cetak Laporan");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 3;
        gridBagConstraints.gridwidth = java.awt.GridBagConstraints.REMAINDER;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel48.add(jButton2, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel7.add(jPanel48, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        jPanel41.add(jPanel7, gridBagConstraints);

        jPanel49.setBackground(new java.awt.Color(255, 255, 0));
        jPanel49.setLayout(new java.awt.GridBagLayout());

        jPanel50.setBackground(new java.awt.Color(0, 255, 0));
        jPanel50.setLayout(new java.awt.GridBagLayout());

        jLabel66.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel66.setText("TOTAL ITEM BAHAN");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel50.add(jLabel66, gridBagConstraints);

        jLabel69.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel69.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel69.setText("999");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel50.add(jLabel69, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel49.add(jPanel50, gridBagConstraints);

        jPanel51.setBackground(new java.awt.Color(0, 255, 0));
        jPanel51.setLayout(new java.awt.GridBagLayout());

        jLabel67.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel67.setText("STATUS KRITIS");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel51.add(jLabel67, gridBagConstraints);

        jLabel70.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel70.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel70.setText("999");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel51.add(jLabel70, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel49.add(jPanel51, gridBagConstraints);

        jPanel52.setBackground(new java.awt.Color(0, 255, 0));
        jPanel52.setLayout(new java.awt.GridBagLayout());

        jLabel68.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel68.setText("ESTIMASI NILAI STOK");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel52.add(jLabel68, gridBagConstraints);

        jLabel71.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel71.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel71.setText("999");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel52.add(jLabel71, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel49.add(jPanel52, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        jPanel41.add(jPanel49, gridBagConstraints);

        jPanel53.setBackground(new java.awt.Color(0, 255, 0));
        jPanel53.setLayout(new java.awt.GridBagLayout());

        jPanel54.setBackground(new java.awt.Color(0, 255, 204));

        jLabel72.setText("Bar Chart (JFreeChart):");
        jPanel54.add(jLabel72);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel53.add(jPanel54, gridBagConstraints);

        jPanel55.setBackground(new java.awt.Color(0, 255, 204));

        jLabel73.setText("Pie Chart:");
        jPanel55.add(jLabel73);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel53.add(jPanel55, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        jPanel41.add(jPanel53, gridBagConstraints);

        jPanel56.setBackground(new java.awt.Color(153, 51, 255));
        jPanel56.setLayout(new java.awt.GridBagLayout());

        jTable3.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "ID Bahan", "Nama Bahan", "Stok Saat Ini", "Satuan", "Stok Minimum", "Status"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jTable3.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        jTable3.getTableHeader().setResizingAllowed(false);
        jTable3.getTableHeader().setReorderingAllowed(false);
        jScrollPane11.setViewportView(jTable3);
        if (jTable3.getColumnModel().getColumnCount() > 0) {
            jTable3.getColumnModel().getColumn(0).setResizable(false);
            jTable3.getColumnModel().getColumn(1).setResizable(false);
            jTable3.getColumnModel().getColumn(2).setResizable(false);
            jTable3.getColumnModel().getColumn(3).setResizable(false);
            jTable3.getColumnModel().getColumn(4).setResizable(false);
            jTable3.getColumnModel().getColumn(5).setResizable(false);
        }

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel56.add(jScrollPane11, gridBagConstraints);

        jLabel74.setText("Data mentah yang menampilkan kondisi detail per item bahan baku.");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel56.add(jLabel74, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        jPanel41.add(jPanel56, gridBagConstraints);

        tabbedLaporan.addTab("Laporan Stok & Inventaris", jPanel41);

        jPanel42.setLayout(new java.awt.GridBagLayout());

        jPanel57.setBackground(new java.awt.Color(255, 0, 0));
        jPanel57.setLayout(new java.awt.GridBagLayout());

        jLabel75.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel75.setText("Laporan Pembelian & Restock Bahan");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel57.add(jLabel75, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel57.add(jDateChooser2, gridBagConstraints);

        jComboBox4.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Semua Supplier", "Supplier Spesifik" }));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel57.add(jComboBox4, gridBagConstraints);

        jButton3.setText("Cetak PDF");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = java.awt.GridBagConstraints.REMAINDER;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel57.add(jButton3, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 0;
        gridBagConstraints.gridwidth = java.awt.GridBagConstraints.REMAINDER;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel42.add(jPanel57, gridBagConstraints);

        jPanel58.setBackground(new java.awt.Color(255, 255, 0));
        jPanel58.setLayout(new java.awt.GridBagLayout());

        jLabel76.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel76.setText("Total Pengeluaran");
        jPanel58.add(jLabel76, new java.awt.GridBagConstraints());

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel42.add(jPanel58, gridBagConstraints);

        jPanel59.setBackground(new java.awt.Color(255, 255, 0));
        jPanel59.setLayout(new java.awt.GridBagLayout());

        jLabel77.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel77.setText("Frekuensi Restock");
        jPanel59.add(jLabel77, new java.awt.GridBagConstraints());

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel42.add(jPanel59, gridBagConstraints);

        jPanel60.setBackground(new java.awt.Color(255, 255, 0));
        jPanel60.setLayout(new java.awt.GridBagLayout());

        jLabel78.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel78.setText("Supplier Teraktif");
        jPanel60.add(jLabel78, new java.awt.GridBagConstraints());

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel42.add(jPanel60, gridBagConstraints);

        jPanel61.setBackground(new java.awt.Color(0, 255, 0));
        jPanel61.setLayout(new java.awt.GridBagLayout());

        jLabel79.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel79.setText("Bar Chart (JFreeChart)");
        jPanel61.add(jLabel79, new java.awt.GridBagConstraints());

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = java.awt.GridBagConstraints.REMAINDER;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel42.add(jPanel61, gridBagConstraints);

        jPanel62.setBackground(new java.awt.Color(0, 204, 204));
        jPanel62.setLayout(new java.awt.GridBagLayout());

        jTable9.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "ID Pembelian", "Tanggal", "Nama Supplier", "Total Bayar", "Admin/User"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jTable9.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        jTable9.getTableHeader().setResizingAllowed(false);
        jTable9.getTableHeader().setReorderingAllowed(false);
        jScrollPane12.setViewportView(jTable9);
        if (jTable9.getColumnModel().getColumnCount() > 0) {
            jTable9.getColumnModel().getColumn(0).setResizable(false);
            jTable9.getColumnModel().getColumn(1).setResizable(false);
            jTable9.getColumnModel().getColumn(2).setResizable(false);
            jTable9.getColumnModel().getColumn(3).setResizable(false);
            jTable9.getColumnModel().getColumn(4).setResizable(false);
        }

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel62.add(jScrollPane12, gridBagConstraints);

        jLabel80.setText("Data mentah untuk kebutuhan audit dan pencocokan nota fisik dari supplier.");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel62.add(jLabel80, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 3;
        gridBagConstraints.gridwidth = java.awt.GridBagConstraints.REMAINDER;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel42.add(jPanel62, gridBagConstraints);

        tabbedLaporan.addTab("Laporan Pembelian", jPanel42);

        jPanel43.setLayout(new java.awt.GridBagLayout());

        jPanel66.setBackground(new java.awt.Color(255, 51, 51));
        jPanel66.setLayout(new java.awt.GridBagLayout());

        jLabel81.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel81.setText("Analisis Performa Keuangan & Audit Sistem");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel66.add(jLabel81, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel66.add(jMonthChooser1, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel66.add(jYearChooser1, gridBagConstraints);

        jButton4.setText("Export PDF");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.gridwidth = java.awt.GridBagConstraints.REMAINDER;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel66.add(jButton4, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel43.add(jPanel66, gridBagConstraints);

        jPanel64.setBackground(new java.awt.Color(255, 255, 0));
        jPanel64.setLayout(new java.awt.GridBagLayout());

        jPanel70.setBackground(new java.awt.Color(51, 255, 0));
        jPanel70.setLayout(new java.awt.GridBagLayout());

        jLabel82.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel82.setText("Laba Kotor (Gross Profit)");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel70.add(jLabel82, gridBagConstraints);

        jLabel89.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel89.setHorizontalAlignment(javax.swing.SwingConstants.TRAILING);
        jLabel89.setText("999");
        jLabel89.setToolTipText("");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel70.add(jLabel89, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel64.add(jPanel70, gridBagConstraints);

        jPanel71.setBackground(new java.awt.Color(51, 255, 0));
        jPanel71.setLayout(new java.awt.GridBagLayout());

        jLabel83.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel83.setText("Total Operasional");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel71.add(jLabel83, gridBagConstraints);

        jLabel88.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel88.setHorizontalAlignment(javax.swing.SwingConstants.TRAILING);
        jLabel88.setText("999");
        jLabel88.setToolTipText("");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel71.add(jLabel88, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel64.add(jPanel71, gridBagConstraints);

        jPanel72.setBackground(new java.awt.Color(51, 255, 0));
        jPanel72.setLayout(new java.awt.GridBagLayout());

        jLabel84.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel84.setText("Laba Bersih (Net Profit)");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel72.add(jLabel84, gridBagConstraints);

        jLabel87.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel87.setHorizontalAlignment(javax.swing.SwingConstants.TRAILING);
        jLabel87.setText("999");
        jLabel87.setToolTipText("");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel72.add(jLabel87, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel64.add(jPanel72, gridBagConstraints);

        jPanel73.setBackground(new java.awt.Color(51, 255, 0));
        jPanel73.setLayout(new java.awt.GridBagLayout());

        jLabel85.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel85.setText("Void Rate");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel73.add(jLabel85, gridBagConstraints);

        jLabel86.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel86.setHorizontalAlignment(javax.swing.SwingConstants.TRAILING);
        jLabel86.setText("999");
        jLabel86.setToolTipText("");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel73.add(jLabel86, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel64.add(jPanel73, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        jPanel43.add(jPanel64, gridBagConstraints);

        jPanel65.setBackground(new java.awt.Color(51, 255, 0));
        jPanel65.setLayout(new java.awt.GridBagLayout());

        jPanel67.setBackground(new java.awt.Color(0, 204, 204));
        jPanel67.setLayout(new java.awt.GridBagLayout());

        jLabel90.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel90.setText("Bar Chart (Revenue vs Expense)");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel67.add(jLabel90, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel65.add(jPanel67, gridBagConstraints);

        jPanel68.setBackground(new java.awt.Color(0, 204, 204));
        jPanel68.setLayout(new java.awt.GridBagLayout());

        jLabel91.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel91.setText("Pie Chart (Expense Breakdown)");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel68.add(jLabel91, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel65.add(jPanel68, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel43.add(jPanel65, gridBagConstraints);

        jPanel63.setBackground(new java.awt.Color(0, 204, 204));
        jPanel63.setLayout(new java.awt.GridBagLayout());

        jTable10.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Timestamp", "User", "Aksi", "Keterangan"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, true, true, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jTable10.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        jTable10.getTableHeader().setResizingAllowed(false);
        jTable10.getTableHeader().setReorderingAllowed(false);
        jScrollPane13.setViewportView(jTable10);
        if (jTable10.getColumnModel().getColumnCount() > 0) {
            jTable10.getColumnModel().getColumn(0).setResizable(false);
            jTable10.getColumnModel().getColumn(1).setResizable(false);
            jTable10.getColumnModel().getColumn(2).setResizable(false);
            jTable10.getColumnModel().getColumn(3).setResizable(false);
        }

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel63.add(jScrollPane13, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel43.add(jPanel63, gridBagConstraints);

        tabbedLaporan.addTab("Analisis Keuangan & Audit", jPanel43);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        NavigasiLaporan.add(tabbedLaporan, gridBagConstraints);

        jTabbedPane1.addTab("Laporan", NavigasiLaporan);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        getContentPane().add(jTabbedPane1, gridBagConstraints);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void tabbedMasterStateChanged(javax.swing.event.ChangeEvent evt) {//GEN-FIRST:event_tabbedMasterStateChanged
        // TODO add your handling code here:
        
        int tabIndex = tabbedMaster.getSelectedIndex();
        
        System.out.println("[DEBUG] Tab index: " + tabIndex);
        
        switch(tabIndex)
        {
            case 0: // Tab Bahan
            {
                System.out.println("[DEBUG] Tab index: " + tabIndex + " - Bahan");
                
                setupMasterBahanFrame(); // Memuat data bahan saat tab Bahan dipilih
                break;
            }
            case 1: //Kategori
            {
                System.out.println("[DEBUG] Tab index: " + tabIndex + " - Kategori");

                setupMasterKategoriFrame(); // Memuat data kategori saat tab Kategori dipilih
                break;
            }
            case 2: //Menu
            {
                System.out.println("[DEBUG] Tab index: " + tabIndex + " - Menu");
                setupMasterMenuFrame(); // Memuat data menu saat tab Menu dipilih
                break;
            }
            case 3: //Resep
            {
                System.out.println("[DEBUG] Tab index: " + tabIndex + " - Resep");
                setupMasterResepFrame(); // Memuat data resep saat tab Resep dipilih
                break;
            }
            case 4: //Supplier
            {
                System.out.println("[DEBUG] Tab index: " + tabIndex + " - Supplier");
                setupMasterSupplierFrame(); // Memuat data supplier saat tab Supplier dipilih
                break;
            }
            case 5: //User
            {
                System.out.println("[DEBUG] Tab index: " + tabIndex + " - User");
                setupMasterUserFrame(); // Memuat data user saat tab User dipilih   
                break;
            }
        }
    }//GEN-LAST:event_tabbedMasterStateChanged

    private void button_hapusBahanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_button_hapusBahanActionPerformed
        // TODO add your handling code here:

        int selectedRow = tableMasterBahan.getSelectedRow();

        if (selectedRow == -1) 
        {
            JOptionPane.showMessageDialog(this, "Pilih bahan yang ingin dihapus.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String idBahan = tableMasterBahan.getValueAt(selectedRow, 0).toString();
        String namaBahan = tableMasterBahan.getValueAt(selectedRow, 1).toString();

        int confirm = JOptionPane.showConfirmDialog(this, 
            "Apakah Anda yakin ingin menghapus bahan " + namaBahan + " (" + idBahan + ")?", 
            "Konfirmasi Hapus Bahan", 
            JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) 
        {
            String updateQuery = "DELETE FROM bahan WHERE id_bahan = ?";

            try (Connection conn = DatabaseConfig.getConnection(); 
                PreparedStatement ps = conn.prepareStatement(updateQuery))
            {
                ps.setString(1, idBahan);
                int rowsAffected = ps.executeUpdate();

                if (rowsAffected > 0) {
                    JOptionPane.showMessageDialog(this, "Bahan " + namaBahan + " (" + idBahan + ") berhasil dihapus.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                    ((DefaultTableModel) tableMasterBahan.getModel()).removeRow(selectedRow);
                } else {
                    JOptionPane.showMessageDialog(this, "Gagal menghapus bahan " + namaBahan + " (" + idBahan + ").", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
            catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Terjadi kesalahan sistem: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }//GEN-LAST:event_button_hapusBahanActionPerformed

    private void button_editBahanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_button_editBahanActionPerformed
        // TODO add your handling code here:
        int selectedRow = tableMasterBahan.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih bahan yang ingin diedit.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        EditBahanFrame editBahanFrame = new EditBahanFrame(this, true);
        
        editBahanFrame.setupEditBahanFrame(
            tableMasterBahan.getValueAt(selectedRow, 0).toString(), // ID Bahan
            tableMasterBahan.getValueAt(selectedRow, 1).toString(), // Nama Bahan
            tableMasterBahan.getValueAt(selectedRow, 2).toString()  // Stok Bahan
        );

        editBahanFrame.setLocationRelativeTo(this);
        editBahanFrame.setVisible(true);
        editBahanFrame.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
    }//GEN-LAST:event_button_editBahanActionPerformed

    private void button_tambahBahanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_button_tambahBahanActionPerformed
        // TODO add your handling code here:

        TambahBahanFrame tambahBahanFrame = new TambahBahanFrame(this, true);
        tambahBahanFrame.setLocationRelativeTo(this);
        tambahBahanFrame.setVisible(true);
        tambahBahanFrame.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
    }//GEN-LAST:event_button_tambahBahanActionPerformed

    private void tabbedTransaksiStateChanged(javax.swing.event.ChangeEvent evt) {//GEN-FIRST:event_tabbedTransaksiStateChanged
        // TODO add your handling code here:

        int tabIndex = tabbedTransaksi.getSelectedIndex();
        System.out.println("[DEBUG] Tab index: " + tabIndex);
        switch(tabIndex)
        {
            case 0: // Kasir (Sales)
            {
                System.out.println("[DEBUG] Tab index: " + tabIndex + " - Kasir (Sales)");

                /* Query menggunakan relasi antara tabel 'menu', 'resep', dan 'bahan'.
                Status ditentukan 'Habis' jika ada salah satu bahan di tabel 'resep' 
                yang stoknya di tabel 'bahan' lebih kecil dari takaran kebutuhan.
                */
                String queryMenu = "SELECT m.id_menu, m.nama_menu, m.harga, " +
                                "CASE " +
                                "  WHEN EXISTS ( " +
                                "    SELECT 1 FROM resep r " +
                                "    JOIN bahan b ON r.id_bahan = b.id_bahan " +
                                "    WHERE r.id_menu = m.id_menu AND b.stok < r.takaran " +
                                "  ) THEN 'Habis' " +
                                "  ELSE 'Tersedia' " +
                                "END AS status_realtime " +
                                "FROM menu m";

                try (Connection conn = com.nasgor.pos.config.DatabaseConfig.getConnection(); 
                    PreparedStatement ps = conn.prepareStatement(queryMenu);
                    ResultSet rs = ps.executeQuery())
                {
                    DefaultTableModel modelMenu = (DefaultTableModel) tablePilihMenu.getModel();
                    modelMenu.setRowCount(0);

                    while (rs.next())
                    {
                        // Mengambil data sesuai nama kolom di database nasgorkatsu
                        String idMenu = rs.getString("id_menu"); //
                        String namaMenu = rs.getString("nama_menu"); //
                        String hargaMenu = CurrencyHelper.formatRupiah(rs.getDouble("harga")); //
                        String statusMenu = rs.getString("status_realtime");

                        // Menambahkan data ke Grid/Table
                        modelMenu.addRow(new Object[] 
                        {
                            idMenu,
                            namaMenu,
                            hargaMenu,
                            statusMenu
                        });
                    }
                }
                catch (SQLException e)
                {
                    JOptionPane.showMessageDialog(this, 
                        "Kesalahan Database: " + e.getMessage(), 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                }
                

                DefaultTableModel modelMenu = (DefaultTableModel) tableProsesOrderan.getModel();
                modelMenu.setRowCount(0); // Clear existing data
                break;
            }
            case 1: // Transaksi Kasir & Restock
            {
                System.out.println("[DEBUG] Tab index: " + tabIndex + " - Pembelian (Purchasing)");
                // Tambahkan kode untuk memuat data pembelian jika diperlukan
                setupTransaksiRestockFrame(); // Memuat data pembelian saat tab Pembelian dipilih
                break;
            }
        }
    }//GEN-LAST:event_tabbedTransaksiStateChanged

    private void buttonPilihMenuActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonPilihMenuActionPerformed
        // TODO add your handling code here:

        int selectedRow = tablePilihMenu.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih menu yang ingin ditambahkan ke order.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String namaMenu = tablePilihMenu.getValueAt(selectedRow, 1).toString();
        String statusMenu = tablePilihMenu.getValueAt(selectedRow, 3).toString();
        
        if(statusMenu.equals("Habis"))
        {
            JOptionPane.showMessageDialog(this, "Menu " + namaMenu + " tidak tersedia karena stok bahan habis. Silakan pilih menu lain.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        DefaultTableModel modelProsesOrderan = (DefaultTableModel) tableProsesOrderan.getModel();

        // Cek apakah menu sudah ada di tabel proses orderan
        for (int i = 0; i < modelProsesOrderan.getRowCount(); i++) {
            if (namaMenu.equals(modelProsesOrderan.getValueAt(i, 0).toString())) {
                JOptionPane.showMessageDialog(this, "Menu sudah ada di proses orderan. Silakan tambahkan jumlah di proses orderan.", "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }

        String hargaMenu = tablePilihMenu.getValueAt(selectedRow, 2).toString();
        int jumlahMenu = 1; // Default jumlah

        // Masukkan ke tabel proses orderan
        modelProsesOrderan.addRow(new Object[]{
            namaMenu,
            hargaMenu,
            jumlahMenu,
            hargaMenu // Total harga awal (harga menu * jumlah)
        });
        
        // Update total pembayaran di inputProsesTotalPembayaran
        double totalPembayaran = CurrencyHelper.parseRupiah(inputProsesTotalPembayaran.getText());
        totalPembayaran += CurrencyHelper.parseRupiah(hargaMenu) * jumlahMenu;
        inputProsesTotalPembayaran.setText(CurrencyHelper.formatRupiah(totalPembayaran));

        double uangTunaiDiterima = CurrencyHelper.parseRupiah(inputUangTunaiDiterima.getText());
        double kembalian = uangTunaiDiterima - totalPembayaran;
        inputProsesKembalian.setText(CurrencyHelper.formatRupiah(kembalian));
    }//GEN-LAST:event_buttonPilihMenuActionPerformed

    private void buttonProsesKurangiJumlahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonProsesKurangiJumlahActionPerformed
        // TODO add your handling code here:

        int rowCount = tableProsesOrderan.getRowCount(); // Cek apakah ada menu di proses orderan
        int selectedRow = tableProsesOrderan.getSelectedRow(); // Cek apakah ada menu yang dipilih untuk ditambahkan jumlahnya

        if (rowCount == 0) {
            JOptionPane.showMessageDialog(this, "Tidak ada menu di proses orderan. Silakan pilih menu terlebih dahulu.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (selectedRow == -1)
        {
            JOptionPane.showMessageDialog(this, "Pilih menu yang ingin dikurangi jumlahnya.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int jumlahMenu = Integer.parseInt(tableProsesOrderan.getValueAt(selectedRow, 2).toString());
        //Jumlah 0 delete saja
        if (jumlahMenu == 1) {
            int result = JOptionPane.showConfirmDialog(this, "Jumlah menu akan menjadi 0. Apakah Anda ingin menghapus menu ini dari order?", "Konfirmasi Hapus Menu", JOptionPane.YES_NO_OPTION);
            if (result == JOptionPane.YES_OPTION) {

                // Update total pembayaran sebelum menghapus menu dari tabel
                double hargaMenu = CurrencyHelper.parseRupiah(tableProsesOrderan.getValueAt(selectedRow, 1).toString());
                double totalPembayaran = CurrencyHelper.parseRupiah(inputProsesTotalPembayaran.getText());
                totalPembayaran -= hargaMenu; // Kurangi total pembayaran dengan harga menu yang dihapus
                inputProsesTotalPembayaran.setText(CurrencyHelper.formatRupiah(totalPembayaran));

                double uangTunaiDiterima = CurrencyHelper.parseRupiah(inputUangTunaiDiterima.getText());
                double kembalian = uangTunaiDiterima - totalPembayaran;
                inputProsesKembalian.setText(CurrencyHelper.formatRupiah(kembalian));

                DefaultTableModel modelProsesOrderan = (DefaultTableModel) tableProsesOrderan.getModel();
                modelProsesOrderan.removeRow(selectedRow);

                //Jika slot terakhir ubah inputproseskembalian
                if (modelProsesOrderan.getRowCount() == 0)
                {
                    inputUangTunaiDiterima.setText(CurrencyHelper.formatRupiah(0.0));
                    inputProsesKembalian.setText(CurrencyHelper.formatRupiah(0.0));
                }
            }
        }
        else {
            jumlahMenu--;

            tableProsesOrderan.setValueAt(jumlahMenu, selectedRow, 2); // Update jumlah di kolom 2 (Jumlah)

            // 1. Ambil harga satuan menggunakan helper (Otomatis menangani Rp, titik, dan koma)
            double hargaMenu = CurrencyHelper.parseRupiah(tableProsesOrderan.getValueAt(selectedRow, 1).toString());

            // 2. Update variabel totalPembayaran global (Logika pengurangan 1 porsi)
            double totalPembayaran = CurrencyHelper.parseRupiah(inputProsesTotalPembayaran.getText());
            totalPembayaran -= hargaMenu;
            inputProsesTotalPembayaran.setText(CurrencyHelper.formatRupiah(totalPembayaran));

            // 3. Hitung subtotal baru berdasarkan jumlahMenu yang telah di-update
            double subTotal = hargaMenu * jumlahMenu;

            // 4. Update tampilan subtotal di kolom 3 menggunakan formatRupiah
            tableProsesOrderan.setValueAt(CurrencyHelper.formatRupiah(subTotal), selectedRow, 3);
            
            // Update kembalian setelah mengurangi jumlah menu
            double uangTunaiDiterima = CurrencyHelper.parseRupiah(inputUangTunaiDiterima.getText());
            double kembalian = uangTunaiDiterima - totalPembayaran;
            inputProsesKembalian.setText(CurrencyHelper.formatRupiah(kembalian));

        }
    }//GEN-LAST:event_buttonProsesKurangiJumlahActionPerformed

    private void buttonProsesTambahJumlahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonProsesTambahJumlahActionPerformed
        // TODO add your handling code here:

        int rowCount = tableProsesOrderan.getRowCount(); // Cek apakah ada menu di proses orderan
        int selectedRow = tableProsesOrderan.getSelectedRow(); // Cek apakah ada menu yang dipilih untuk ditambahkan jumlahnya

        if (rowCount == 0) {
            JOptionPane.showMessageDialog(this, "Tidak ada menu di proses orderan. Silakan pilih menu terlebih dahulu.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (selectedRow == -1)
        {
            JOptionPane.showMessageDialog(this, "Pilih menu yang ingin ditambahkan jumlahnya.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        //Kurangin integer jumlah di kolom 2 (Jumlah) dengan 1
        int jumlahMenu = Integer.parseInt(tableProsesOrderan.getValueAt(selectedRow, 2).toString());
        jumlahMenu++;
        tableProsesOrderan.setValueAt(jumlahMenu, selectedRow, 2); // Update jumlah di kolom 2 (Jumlah)

        // 1. Ambil harga satuan menggunakan helper (Otomatis menangani Rp, titik, dan koma)
        double hargaMenu = CurrencyHelper.parseRupiah(tableProsesOrderan.getValueAt(selectedRow, 1).toString());

        // 2. Update variabel totalPembayaran global (Logika penambahan 1 porsi)
        double totalPembayaran = CurrencyHelper.parseRupiah(inputProsesTotalPembayaran.getText());
        totalPembayaran += hargaMenu;
        inputProsesTotalPembayaran.setText(CurrencyHelper.formatRupiah(totalPembayaran));
        
        // 3. Hitung subtotal baru berdasarkan jumlahMenu yang telah di-update
        double subTotal = hargaMenu * jumlahMenu;
        // 4. Update tampilan subtotal di kolom 3 menggunakan formatRupiah
        tableProsesOrderan.setValueAt(CurrencyHelper.formatRupiah(subTotal), selectedRow, 3);
        
        // Update kembalian setelah menambah jumlah menu
        double uangTunaiDiterima = CurrencyHelper.parseRupiah(inputUangTunaiDiterima.getText());
        double kembalian = uangTunaiDiterima - totalPembayaran;
        inputProsesKembalian.setText(CurrencyHelper.formatRupiah(kembalian));
    }//GEN-LAST:event_buttonProsesTambahJumlahActionPerformed

    private void toggleButtonTunaiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_toggleButtonTunaiActionPerformed
        // TODO add your handling code here:

        // Pastikan hanya satu toggle button yang aktif
        if (toggleButtonTunai.isSelected())
        {
            toggleButtonQris.setSelected(false);
            toggleButtonBank.setSelected(false);
        }
    }//GEN-LAST:event_toggleButtonTunaiActionPerformed

    private void toggleButtonQrisActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_toggleButtonQrisActionPerformed
        // TODO add your handling code here:
        if (toggleButtonQris.isSelected())
        {
            toggleButtonTunai.setSelected(false);
            toggleButtonBank.setSelected(false);
        }
    }//GEN-LAST:event_toggleButtonQrisActionPerformed

    private void toggleButtonBankActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_toggleButtonBankActionPerformed
        // TODO add your handling code here:
        if (toggleButtonBank.isSelected())
        {
            toggleButtonTunai.setSelected(false);
            toggleButtonQris.setSelected(false);
        }
    }//GEN-LAST:event_toggleButtonBankActionPerformed

    private void inputSearchPilihMenuKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_inputSearchPilihMenuKeyReleased
        // TODO add your handling code here:
        String keyword = inputSearchPilihMenu.getText().trim();
        TableRowSorter<DefaultTableModel> rowSorter = new TableRowSorter<>((DefaultTableModel) tablePilihMenu.getModel());
        tablePilihMenu.setRowSorter(rowSorter);
        if (keyword.isEmpty()) {
            rowSorter.setRowFilter(null);
        } else {
            rowSorter.setRowFilter(RowFilter.regexFilter("(?i)" + keyword, 1)); // Cari di kolom nama_menu (index 1)
        }
    }//GEN-LAST:event_inputSearchPilihMenuKeyReleased

    private void inputSearchPilihMenuFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_inputSearchPilihMenuFocusGained
        // TODO add your handling code here:
        if(inputSearchPilihMenu.getText().equals("Cari nama menu...")) {
            inputSearchPilihMenu.setText("");
        }
        //if (fieldSearchPilihMenu.getText().)
    }//GEN-LAST:event_inputSearchPilihMenuFocusGained

    private void inputSearchPilihMenuFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_inputSearchPilihMenuFocusLost
        // TODO add your handling code here:
        if(inputSearchPilihMenu.getText().isEmpty()) {
            inputSearchPilihMenu.setText("Cari nama menu...");
        }
    }//GEN-LAST:event_inputSearchPilihMenuFocusLost

    private void buttonClearPilihMenuActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonClearPilihMenuActionPerformed
        // TODO add your handling code here:
        inputSearchPilihMenu.setText("Cari nama menu...");
        TableRowSorter<DefaultTableModel> rowSorter = new TableRowSorter<>((DefaultTableModel) tablePilihMenu.getModel());
        tablePilihMenu.setRowSorter(rowSorter);
        rowSorter.setRowFilter(null);
    }//GEN-LAST:event_buttonClearPilihMenuActionPerformed

    private void inputUangTunaiDiterimaKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_inputUangTunaiDiterimaKeyReleased
        // TODO add your handling code here:

        // 1. Perbaikan Type Mismatch: parseRupiah mengembalikan double, bukan String
        double uangTunai = CurrencyHelper.parseRupiah(inputUangTunaiDiterima.getText());

        // 2. Ambil total yang harus dibayar
        // Tips: Lebih efisien mengambil dari field total daripada looping tabel ulang
        double totalBayar = CurrencyHelper.parseRupiah(inputProsesTotalPembayaran.getText());

        // 3. Hitung selisih kembalian
        double kembalian = uangTunai - totalBayar;

        // 4. Update tampilan kembalian menggunakan formatRupiah
        if (kembalian < 0) 
        {
            // Memberikan feedback jika uang yang dimasukkan masih kurang
            inputProsesKembalian.setText("Uang Kurang");
        } 
        else 
        {
            // Menggunakan helper untuk memformat angka double kembali ke Rp
            inputProsesKembalian.setText(CurrencyHelper.formatRupiah(kembalian));
        }

    }//GEN-LAST:event_inputUangTunaiDiterimaKeyReleased

    private void inputProsesTotalPembayaranKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_inputProsesTotalPembayaranKeyReleased
        // TODO add your handling code here:
        // 1. Gunakan double untuk menghindari kehilangan presisi pada angka besar/desimal
        double totalBayar = 0.0;
        DefaultTableModel model = (DefaultTableModel) tableProsesOrderan.getModel();

        try 
        {
            // 2. Iterasi tabel untuk menjumlahkan subtotal
            for (int i = 0; i < model.getRowCount(); i++) 
            {
                Object value = model.getValueAt(i, 3); // Indeks 3: Kolom Subtotal
                
                if (value != null) 
                {
                    // 3. Gunakan helper yang sudah kita buat (Clean & Robust)
                    totalBayar += CurrencyHelper.parseRupiah(value.toString());
                }
            }

            // 4. Tampilkan kembali ke field dengan format mata uang yang konsisten
            inputProsesTotalPembayaran.setText(CurrencyHelper.formatRupiah(totalBayar));
        } 
        catch (Exception e) 
        {
            System.err.println("[DEBUG] Error kalkulasi total: " + e.getMessage());
        }
    }//GEN-LAST:event_inputProsesTotalPembayaranKeyReleased

    private void inputUangTunaiDiterimaFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_inputUangTunaiDiterimaFocusGained
        // TODO add your handling code here:
        if (inputUangTunaiDiterima.getText().equals("Rp 0"))
        {
            inputUangTunaiDiterima.setText("");
        }
    }//GEN-LAST:event_inputUangTunaiDiterimaFocusGained

    private void inputUangTunaiDiterimaFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_inputUangTunaiDiterimaFocusLost
        // TODO add your handling code here:
        if (inputUangTunaiDiterima.getText().isEmpty())
        {
            inputUangTunaiDiterima.setText("Rp 0");
        }
    }//GEN-LAST:event_inputUangTunaiDiterimaFocusLost

    private void buttonBayarProsesOrderanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonBayarProsesOrderanActionPerformed
        // TODO add your handling code here:

        // 1. Inisialisasi & Validasi UI Dasar
        DefaultTableModel model = (DefaultTableModel) tableProsesOrderan.getModel();
        if (model.getRowCount() <= 0) 
        {
            JOptionPane.showMessageDialog(this, "Keranjang belanja kosong!", "Kesalahan", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try 
        {
            // 2. Persiapan & Parsing Data Numerik
            double totalTagihan = CurrencyHelper.parseRupiah(inputProsesTotalPembayaran.getText());
            String rawTunai = inputUangTunaiDiterima.getText().trim();
            
            if (rawTunai.isEmpty()) 
            {
                JOptionPane.showMessageDialog(this, "Masukkan jumlah uang tunai!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                inputUangTunaiDiterima.requestFocus();
                return;
            }

            double uangTunai = CurrencyHelper.parseRupiah(rawTunai);

            // 3. Validasi Kelogisan Pembayaran
            if (uangTunai < totalTagihan) 
            {
                double selisih = totalTagihan - uangTunai;
                JOptionPane.showMessageDialog(this, 
                    "Uang tunai tidak mencukupi.\nKekurangan: " + CurrencyHelper.formatRupiah(selisih), 
                    "Pembayaran Gagal", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 4. Penentuan Metode Pembayaran
            String metode = "Lainnya";
            if (toggleButtonTunai.isSelected()) metode = "Tunai";
            else if (toggleButtonQris.isSelected()) metode = "QRIS";
            else if (toggleButtonBank.isSelected()) metode = "Transfer";

            // 5. Konfirmasi User
            int konfirmasi = JOptionPane.showConfirmDialog(this, 
                "Konfirmasi pembayaran sebesar " + CurrencyHelper.formatRupiah(totalTagihan) + "?", 
                "Konfirmasi Transaksi", 
                JOptionPane.YES_NO_OPTION);
                
            if (konfirmasi != JOptionPane.YES_OPTION) return;

            // 6. Eksekusi Database (Transaction Mode)
            Connection conn = null;
            String idTransaksi = IdGenerator.generateTransactionId();
            String idUser = UserSession.getIdUser();

            try 
            {
                conn = DatabaseConfig.getConnection();
                conn.setAutoCommit(false); // START TRANSACTION

                // A. Simpan Header Transaksi
                String sqlHeader = "INSERT INTO transaksi (id_transaksi, id_user, total_harga, metode_bayar) VALUES (?, ?, ?, ?)";
                try (PreparedStatement psH = conn.prepareStatement(sqlHeader)) 
                {
                    psH.setString(1, idTransaksi);
                    psH.setString(2, idUser);
                    psH.setDouble(3, totalTagihan);
                    psH.setString(4, metode);
                    psH.executeUpdate();
                }

                // B. Simpan Detail Transaksi (Batch Mode)
                String sqlDetail = "INSERT INTO detail_transaksi (id_detail_transaksi, id_transaksi, id_menu, jumlah, harga_snapshot, subtotal) VALUES (?, ?, ?, ?, ?, ?)";
                try (PreparedStatement psD = conn.prepareStatement(sqlDetail)) 
                {
                    for (int i = 0; i < model.getRowCount(); i++) 
                    {
                        // Generate ID Detail unik dengan suffix index untuk menghindari tabrakan Primary Key dalam satu batch
                        String idDetailBase = IdGenerator.generateDetailId();
                        String idDetailUnik = idDetailBase + i; 
                        
                        String namaMenu = model.getValueAt(i, 0).toString();
                        double harga = CurrencyHelper.parseRupiah(model.getValueAt(i, 1).toString());
                        int qty = Integer.parseInt(model.getValueAt(i, 2).toString());
                        double sub = harga * qty;

                        String idMenu = getIdMenuByName(namaMenu);
                        if (idMenu == null) throw new Exception("Menu '" + namaMenu + "' tidak ditemukan di database!");

                        psD.setString(1, idDetailUnik);
                        psD.setString(2, idTransaksi);
                        psD.setString(3, idMenu);
                        psD.setInt(4, qty);
                        psD.setDouble(5, harga);
                        psD.setDouble(6, sub);
                        psD.addBatch();
                    }
                    psD.executeBatch();
                }

                // C. Commit jika semua proses insert berhasil
                conn.commit();

                // 7. Output: Struk & UI Reset
                // Kita gunakan Transaction ID sebagai referensi utama di struk
                String receiptHtml = ReceiptUtil.buildReceiptHtml(model, idTransaksi, "DET-", UserSession.getNamaLengkap(), metode, totalTagihan, uangTunai);
                ReceiptUtil.showReceiptPreview(receiptHtml);
                
                // Bersihkan Tabel & Input
                model.setRowCount(0);
                inputUangTunaiDiterima.setText("");
                inputProsesTotalPembayaran.setText("Rp 0");
                inputProsesKembalian.setText("Rp 0");

                JOptionPane.showMessageDialog(this, "Transaksi Berhasil!", "Sukses", JOptionPane.INFORMATION_MESSAGE);

            } 
            catch (Exception e) 
            {
                // D. Rollback: Jika satu saja gagal, batalkan semua (Header & Detail)
                if (conn != null) 
                {
                    try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
                }
                throw e; // Lemparkan ke catch blok terluar
            } 
            finally 
            {
                if (conn != null) 
                {
                    try 
                    { 
                        conn.setAutoCommit(true); 
                        conn.close(); 
                    } 
                    catch (SQLException e) { e.printStackTrace(); }
                }
            }
        } 
        catch (Exception e) 
        {
            JOptionPane.showMessageDialog(this, "Gagal Memproses Transaksi:\n" + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }//GEN-LAST:event_buttonBayarProsesOrderanActionPerformed

    private void buttonEditKategoriActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonEditKategoriActionPerformed
        // TODO add your handling code here:
        int selectedRow = tableMasterKategori.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih kategori yang ingin diedit.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        EditKategoriFrame editKategoriFrame = new EditKategoriFrame(this, true);
        editKategoriFrame.setupEditKategoriFrame(
            tableMasterKategori.getValueAt(selectedRow, 0).toString(), // ID Kategori
            tableMasterKategori.getValueAt(selectedRow, 1).toString()  // Nama Kategori
        );

        editKategoriFrame.setLocationRelativeTo(this);
        editKategoriFrame.setVisible(true);
        editKategoriFrame.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
    }//GEN-LAST:event_buttonEditKategoriActionPerformed

    private void buttonTambahKategoriActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonTambahKategoriActionPerformed
        // TODO add your handling code here:

        TambahKategoriFrame tambahKategoriFrame = new TambahKategoriFrame(this, true);
        tambahKategoriFrame.setIdKategori(IdGenerator.generatedKategoriId());
        tambahKategoriFrame.setLocationRelativeTo(this);
        tambahKategoriFrame.setVisible(true);
        tambahKategoriFrame.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
    }//GEN-LAST:event_buttonTambahKategoriActionPerformed

    private void buttonHapusKategoriActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonHapusKategoriActionPerformed
        // TODO add your handling code here:

        int selectedRow = tableMasterKategori.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih kategori yang ingin dihapus.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String idKategori = tableMasterKategori.getValueAt(selectedRow, 0).toString();
        String namaKategori = tableMasterKategori.getValueAt(selectedRow, 1).toString();
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Apakah Anda yakin ingin menghapus kategori " + namaKategori + " (" + idKategori + ")?", 
            "Konfirmasi Hapus Kategori", 
            JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) 
        {
            String updateQuery = "DELETE FROM kategori_menu WHERE id_kategori = ?";

            try (Connection conn = DatabaseConfig.getConnection(); 
                PreparedStatement ps = conn.prepareStatement(updateQuery))
            {
                ps.setString(1, idKategori);
                int rowsAffected = ps.executeUpdate();

                if (rowsAffected > 0) {
                    JOptionPane.showMessageDialog(this, "Kategori " + namaKategori + " (" + idKategori + ") berhasil dihapus.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                    ((DefaultTableModel) tableMasterKategori.getModel()).removeRow(selectedRow);
                } else {
                    JOptionPane.showMessageDialog(this, "Gagal menghapus kategori " + namaKategori + " (" + idKategori + ").", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
            catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Terjadi kesalahan sistem: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }//GEN-LAST:event_buttonHapusKategoriActionPerformed

    private void buttonEditMenuActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonEditMenuActionPerformed
        // TODO add your handling code here:
        int selectedRow = tableMasterMenu.getSelectedRow();
        
        if (selectedRow != -1) 
        {
            EditMenuFrame editMenuFrame = new EditMenuFrame(this, true);
            editMenuFrame.clearKategoriComboBox(); // Pastikan kosong sebelum diisi

            // 1. Load semua kategori ke ComboBox terlebih dahulu
            String sqlSelectKategori = "SELECT nama_kategori FROM kategori_menu ORDER BY nama_kategori ASC";
            
            try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement ps = conn.prepareStatement(sqlSelectKategori);
                ResultSet rs = ps.executeQuery()) 
            {
                while (rs.next()) 
                {
                    editMenuFrame.addKategoriToComboBox(rs.getString("nama_kategori"));
                }
            } 
            catch (SQLException e) 
            {
                System.err.println("[Database Error] Gagal memuat list kategori: " + e.getMessage());
            }

            // 2. Ambil data dari tabel untuk di-setup ke form
            // Urutan kolom: 0=ID, 1=Nama, 2=Kategori, 3=Harga (Sesuaikan dengan index JTable Anda)
            String idMenu = tableMasterMenu.getValueAt(selectedRow, 0).toString();
            String namaMenu = tableMasterMenu.getValueAt(selectedRow, 1).toString();
            String kategoriMenu = tableMasterMenu.getValueAt(selectedRow, 2).toString();
            double hargaMenu = CurrencyHelper.parseRupiah(tableMasterMenu.getValueAt(selectedRow, 3).toString());

            // 3. Setup data (ComboBox akan otomatis memilih kategoriVal karena list sudah terisi)
            editMenuFrame.setupEditMenuFrame(idMenu, namaMenu, kategoriMenu, hargaMenu);

            editMenuFrame.setLocationRelativeTo(this);
            editMenuFrame.setVisible(true);
            editMenuFrame.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        } 
        else 
        {
            JOptionPane.showMessageDialog(this, "Silakan pilih menu yang ingin diedit!");
        }
    }//GEN-LAST:event_buttonEditMenuActionPerformed

    private void buttonHapusMenuActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonHapusMenuActionPerformed
        // TODO add your handling code here:

        int selectedRow = tableMasterMenu.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih menu yang ingin dihapus.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String idMenu = tableMasterMenu.getValueAt(selectedRow, 0).toString();
        String namaMenu = tableMasterMenu.getValueAt(selectedRow, 1).toString();
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Apakah Anda yakin ingin menghapus menu " + namaMenu + " (" + idMenu + ")?", 
            "Konfirmasi Hapus Menu", 
            JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) 
        {
            String updateQuery = "DELETE FROM menu WHERE id_menu = ?";

            try (Connection conn = DatabaseConfig.getConnection(); 
                PreparedStatement ps = conn.prepareStatement(updateQuery))
            {
                ps.setString(1, idMenu);
                int rowsAffected = ps.executeUpdate();

                if (rowsAffected > 0) {
                    JOptionPane.showMessageDialog(this, "Menu " + namaMenu + " (" + idMenu + ") berhasil dihapus.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                    ((DefaultTableModel) tableMasterMenu.getModel()).removeRow(selectedRow);
                } else {
                    JOptionPane.showMessageDialog(this, "Gagal menghapus menu " + namaMenu + " (" + idMenu + ").", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
            catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Terjadi kesalahan sistem: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }//GEN-LAST:event_buttonHapusMenuActionPerformed

    private void buttonTambahMenuActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonTambahMenuActionPerformed
        // TODO add your handling code here:

        TambahMenuFrame tambahMenuFrame = new TambahMenuFrame(this, true);
        tambahMenuFrame.clearKategoriComboBox(); // Pastikan kosong sebelum diisi

        // 1. Load semua kategori ke ComboBox terlebih dahulu
        String sqlSelectKategori = "SELECT nama_kategori FROM kategori_menu ORDER BY nama_kategori ASC";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlSelectKategori);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                tambahMenuFrame.addKategoriToComboBox(rs.getString("nama_kategori"));
            }
        } catch (SQLException e) {
            System.err.println("[Database Error] Gagal memuat list kategori: " + e.getMessage());
        }

        // 2. Generate ID baru untuk menu
        String idMenu = IdGenerator.generatedMenuId();

        // 3. Setup frame tambah menu
        tambahMenuFrame.setupTambahMenuFrame(idMenu);

        // 4. Tampilkan frame
        tambahMenuFrame.setLocationRelativeTo(this);
        tambahMenuFrame.setVisible(true);
        tambahMenuFrame.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
    }//GEN-LAST:event_buttonTambahMenuActionPerformed

    private void buttonHapusResepActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonHapusResepActionPerformed
        // TODO add your handling code here:
        int selectedRow = tableMasterResep.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih resep yang ingin dihapus.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String idResep = tableMasterResep.getValueAt(selectedRow, 0).toString();
        String namaResep = tableMasterResep.getValueAt(selectedRow, 1).toString();
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Apakah Anda yakin ingin menghapus resep " + namaResep + " (" + idResep + ")?", 
            "Konfirmasi Hapus Resep", 
            JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            String deleteQuery = "DELETE FROM resep WHERE id_resep = ?";

            try (Connection conn = DatabaseConfig.getConnection(); 
                PreparedStatement ps = conn.prepareStatement(deleteQuery))
            {
                ps.setString(1, idResep);
                int rowsAffected = ps.executeUpdate();

                if (rowsAffected > 0) {
                    JOptionPane.showMessageDialog(this, "Resep " + namaResep + " (" + idResep + ") berhasil dihapus.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                    ((DefaultTableModel) tableMasterResep.getModel()).removeRow(selectedRow);
                } else {
                    JOptionPane.showMessageDialog(this, "Gagal menghapus resep " + namaResep + " (" + idResep + ").", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
            catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Terjadi kesalahan sistem: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }//GEN-LAST:event_buttonHapusResepActionPerformed

    private void buttonEditResepActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonEditResepActionPerformed
        // TODO add your handling code here:

        int selectedRow = tableMasterResep.getSelectedRow();
            
        // 1. Pengecekan awal baris terpilih
        if (selectedRow == -1) 
        {
            JOptionPane.showMessageDialog(this, 
                "Silakan pilih baris resep pada tabel terlebih dahulu!", 
                "Peringatan", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Indikasi Loading
        this.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));

        try (Connection conn = DatabaseConfig.getConnection()) 
        {
            EditResepFrame editResepFrame = new EditResepFrame(this, true);
            editResepFrame.clearComboBoxes();

            // 2. Load Data Referensi (Menu & Bahan)
            String sqlMenu = "SELECT nama_menu FROM menu ORDER BY nama_menu ASC";
            try (PreparedStatement ps = conn.prepareStatement(sqlMenu);
                ResultSet rs = ps.executeQuery()) 
            {
                while (rs.next()) 
                {
                    editResepFrame.addMenuToCombo(rs.getString("nama_menu"));
                }
            }

            String sqlBahan = "SELECT nama_bahan FROM bahan ORDER BY nama_bahan ASC";
            try (PreparedStatement ps = conn.prepareStatement(sqlBahan);
                ResultSet rs = ps.executeQuery()) 
            {
                while (rs.next()) 
                {
                    editResepFrame.addBahanToCombo(rs.getString("nama_bahan"));
                }
            }

            // 3. Load Daftar Satuan Standar (Hardcoded untuk konsistensi)
            String[] listSatuan = {
                "Gram (gr)", "Mililiter (ml)", "Butir (btr)", "Pieces (pcs)", "Buah (bh)", "Sendok Makan (sdm)", 
                "Sendok Teh (sdt)", "Siung (siung)", "Iris (iris)", "Lembar (lbr)", "Batang (btg)", "Bungkus (bks)", "Pack (pack)", "Ruas (ruas)", 
                "Jumput (jmpt)", "Kilogram (kg)", "Liter (l)"
            };
            
            for (String s : listSatuan)
            {
                editResepFrame.addSatuanToCombo(s);
            }

            // 4. Ekstraksi dan Validasi Data dari JTable (Deep Checking)
            // Gunakan fungsi helper untuk menghindari null string
            String idResep = tableMasterResep.getValueAt(selectedRow, 0) != null ? tableMasterResep.getValueAt(selectedRow, 0).toString() : "";
            String namaMenu = tableMasterResep.getValueAt(selectedRow, 1) != null ? tableMasterResep.getValueAt(selectedRow, 1).toString() : "";
            String namaBahan = tableMasterResep.getValueAt(selectedRow, 2) != null ? tableMasterResep.getValueAt(selectedRow, 2).toString() : "";
            String takaran = tableMasterResep.getValueAt(selectedRow, 3) != null ? tableMasterResep.getValueAt(selectedRow, 3).toString() : "";
            String satuan = tableMasterResep.getValueAt(selectedRow, 4) != null ? tableMasterResep.getValueAt(selectedRow, 4).toString() : "";

            // 5. Eksekusi JDialog
            editResepFrame.setupEditResepFrame(idResep, namaMenu, namaBahan, takaran, satuan);

            editResepFrame.setLocationRelativeTo(this);
            this.setCursor(java.awt.Cursor.getDefaultCursor()); // Reset cursor sebelum tampil
            editResepFrame.setVisible(true);
        } 
        catch (SQLException e) 
        {
            this.setCursor(java.awt.Cursor.getDefaultCursor());
            JOptionPane.showMessageDialog(this, "Kesalahan koneksi database: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_buttonEditResepActionPerformed

    private void buttonTambahResepActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonTambahResepActionPerformed
        // TODO add your handling code here:
        this.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));
        
        try (Connection conn = DatabaseConfig.getConnection()) 
        {
            TambahResepFrame tambahResepFrame = new TambahResepFrame(this, true);
            tambahResepFrame.clearComboBoxes();

            // 1. Refactor: Load Data Referensi (Modularisasi logika fetching)
            try (PreparedStatement psMenu = conn.prepareStatement("SELECT nama_menu FROM menu ORDER BY nama_menu ASC");
                ResultSet rsMenu = psMenu.executeQuery()) 
            {
                while (rsMenu.next()) 
                {
                    tambahResepFrame.addMenuToCombo(rsMenu.getString("nama_menu"));
                }
            }

            try (PreparedStatement psBahan = conn.prepareStatement("SELECT nama_bahan FROM bahan ORDER BY nama_bahan ASC");
                ResultSet rsBahan = psBahan.executeQuery()) 
            {
                while (rsBahan.next()) 
                {
                    tambahResepFrame.addBahanToCombo(rsBahan.getString("nama_bahan"));
                }
            }

            String[] LIST_SATUAN = {
                "Gram (gr)", "Mililiter (ml)", "Butir (btr)", "Pieces (pcs)", "Buah (bh)", "Sendok Makan (sdm)", 
                "Sendok Teh (sdt)", "Siung (siung)", "Iris (iris)", "Lembar (lbr)", "Batang (btg)", "Bungkus (bks)", "Pack (pack)", "Ruas (ruas)", 
                "Jumput (jmpt)", "Kilogram (kg)", "Liter (l)"
            };

            // 2. Load Daftar Satuan dari Konstanta
            for (String s : LIST_SATUAN)
            {
                tambahResepFrame.addSatuanToCombo(s);
            }

            // 3. Generate ID & Setup Frame
            // Jika IdGenerator membutuhkan koneksi database, lewatkan parameter 'conn' di sini untuk efisiensi
            String idResep = IdGenerator.generateResepId();
            tambahResepFrame.setupTambahResepFrame(idResep);

            // 4. Finalisasi UI State
            tambahResepFrame.setLocationRelativeTo(this);
            this.setCursor(java.awt.Cursor.getDefaultCursor());
            tambahResepFrame.setVisible(true);
        } 
        catch (SQLException e) 
        {
            javax.swing.JOptionPane.showMessageDialog(this, "Kesalahan database: " + e.getMessage(), "Database Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
        finally 
        {
            // Memastikan kursor kembali ke default meskipun terjadi RuntimeException
            this.setCursor(java.awt.Cursor.getDefaultCursor());
        }
    }//GEN-LAST:event_buttonTambahResepActionPerformed

    private void buttonHapusSupplierActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonHapusSupplierActionPerformed
        // TODO add your handling code here:

        int selectedRow = tableMasterSupplier.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih supplier yang ingin dihapus.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String idSupplier = tableMasterSupplier.getValueAt(selectedRow, 0).toString();
        String namaSupplier = tableMasterSupplier.getValueAt(selectedRow, 1).toString();
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Apakah Anda yakin ingin menghapus supplier " + namaSupplier + " (" + idSupplier + ")?", 
            "Konfirmasi Hapus Supplier", 
            JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            String deleteQuery = "DELETE FROM supplier WHERE id_supplier = ?";

            try (Connection conn = DatabaseConfig.getConnection(); 
                PreparedStatement ps = conn.prepareStatement(deleteQuery))
            {
                ps.setString(1, idSupplier);
                int rowsAffected = ps.executeUpdate();

                if (rowsAffected > 0) {
                    JOptionPane.showMessageDialog(this, "Supplier " + namaSupplier + " (" + idSupplier + ") berhasil dihapus.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                    ((DefaultTableModel) tableMasterSupplier.getModel()).removeRow(selectedRow);
                } else {
                    JOptionPane.showMessageDialog(this, "Gagal menghapus supplier " + namaSupplier + " (" + idSupplier + ").", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
            catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Terjadi kesalahan sistem: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }//GEN-LAST:event_buttonHapusSupplierActionPerformed

    private void buttonTambahSupplierActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonTambahSupplierActionPerformed
        // TODO add your handling code here:

        TambahSupplierFrame tambahSupplierFrame = new TambahSupplierFrame(this, true);
        tambahSupplierFrame.setupTambahSupplierFrame(IdGenerator.generateSupplierId());
        
        tambahSupplierFrame.setLocationRelativeTo(this);
        tambahSupplierFrame.setVisible(true);
        tambahSupplierFrame.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
    }//GEN-LAST:event_buttonTambahSupplierActionPerformed

    private void buttonEditSupplierActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonEditSupplierActionPerformed
        // TODO add your handling code here:
        int selectedRow = tableMasterSupplier.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih supplier yang ingin diedit.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        EditSupplierFrame editSupplierFrame = new EditSupplierFrame(this, true);
        editSupplierFrame.setupEditSupplierFrame(
            tableMasterSupplier.getValueAt(selectedRow, 0).toString(), // ID Supplier
            tableMasterSupplier.getValueAt(selectedRow, 1).toString(), // Nama Supplier
            tableMasterSupplier.getValueAt(selectedRow, 2).toString(), // Kontak Supplier
            tableMasterSupplier.getValueAt(selectedRow, 3).toString()  // Alamat Supplier
        );  

        editSupplierFrame.setLocationRelativeTo(this);
        editSupplierFrame.setVisible(true);
        editSupplierFrame.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
    }//GEN-LAST:event_buttonEditSupplierActionPerformed

    private void buttonHapusUserActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonHapusUserActionPerformed
        // TODO add your handling code here:

        int selectedRow = tableMasterUser.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih user yang ingin dihapus.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String idUser = tableMasterUser.getValueAt(selectedRow, 0).toString();
        String namaUser = tableMasterUser.getValueAt(selectedRow, 1).toString();
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Apakah Anda yakin ingin menghapus user " + namaUser + " (" + idUser + ")?", 
            "Konfirmasi Hapus User", 
            JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            String deleteQuery = "DELETE FROM user WHERE id_user = ?";

            try (Connection conn = DatabaseConfig.getConnection(); 
                PreparedStatement ps = conn.prepareStatement(deleteQuery))
            {
                ps.setString(1, idUser);
                int rowsAffected = ps.executeUpdate();

                if (rowsAffected > 0) {
                    JOptionPane.showMessageDialog(this, "User " + namaUser + " (" + idUser + ") berhasil dihapus.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                    ((DefaultTableModel) tableMasterUser.getModel()).removeRow(selectedRow);
                } else {
                    JOptionPane.showMessageDialog(this, "Gagal menghapus user " + namaUser + " (" + idUser + ").", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
            catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Terjadi kesalahan sistem: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }//GEN-LAST:event_buttonHapusUserActionPerformed

    private void buttonEditUserActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonEditUserActionPerformed
        // TODO add your handling code here:
        int selectedRow = tableMasterUser.getSelectedRow();

        if (selectedRow == -1)
        {
            JOptionPane.showMessageDialog(this, "Silakan pilih baris user!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        this.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));

        try
        {
            EditUserFrame editUserFrame = new EditUserFrame(this, true);

            // Ambil data dari kolom JTable (Pastikan indeks sesuai jumlah kolom di UI)
            String id = tableMasterUser.getValueAt(selectedRow, 0).toString();
            String nama = tableMasterUser.getValueAt(selectedRow, 1).toString();
            String username = tableMasterUser.getValueAt(selectedRow, 2).toString();

            // PERBAIKAN: Gunakan indeks 3 jika kolom password tidak ditampilkan di tabel UI
            String role = tableMasterUser.getValueAt(selectedRow, 3).toString();

            editUserFrame.setupEditUserFrame(id, nama, username, "Diamkan atau ketik '-' jika tidak ingin diubah", role);

            editUserFrame.setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
            editUserFrame.setLocationRelativeTo(this);
            
            this.setCursor(java.awt.Cursor.getDefaultCursor());
            editUserFrame.setVisible(true);
        }
        catch (Exception e)
        {
            this.setCursor(java.awt.Cursor.getDefaultCursor());
            // Error "4 >= 4" berasal dari sini karena akses indeks yang salah
            JOptionPane.showMessageDialog(this, "Gagal memuat form edit user: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_buttonEditUserActionPerformed

    private void buttonTambahUserActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonTambahUserActionPerformed
        // TODO add your handling code here:
        TambahUserFrame tambahUserFrame = new TambahUserFrame(this, true);
        tambahUserFrame.setupTambahUserFrame(IdGenerator.generatedUserId());

        tambahUserFrame.setLocationRelativeTo(this);
        tambahUserFrame.setVisible(true);
        tambahUserFrame.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
    }//GEN-LAST:event_buttonTambahUserActionPerformed

    private void labelRestockNoTransaksiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_labelRestockNoTransaksiActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_labelRestockNoTransaksiActionPerformed

    private void buttonRestockSimpanTransaksiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonRestockSimpanTransaksiActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_buttonRestockSimpanTransaksiActionPerformed

    private void tabbedLaporanStateChanged(javax.swing.event.ChangeEvent evt) {//GEN-FIRST:event_tabbedLaporanStateChanged
        // TODO add your handling code here:
        
        int tabIndex = tabbedMaster.getSelectedIndex();
        
        System.out.println("[DEBUG] Tab index: " + tabIndex);
        
        switch(tabIndex)
        {
            case 0:
                System.out.println("[DEBUG] Tab index: " + tabIndex + " - Laporan Penjualan");

                setupLaporanPenjualanFrame();
                break;
            default:
                System.out.println("[DEBUG] Tab index tidak dikenali: " + tabIndex);
        }
    }//GEN-LAST:event_tabbedLaporanStateChanged

    private void tabelLaporanLogTransaksiMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tabelLaporanLogTransaksiMouseClicked
        // TODO add your handling code here:
        
        // 1. Dapatkan baris yang dipilih dari tabel Master
        int selectedRow = tabelLaporanLogTransaksi.getSelectedRow();

        // Validasi jika tidak ada baris yang terpilih
        if (selectedRow == -1) 
        {
            return;
        }

        // 2. Ambil ID Transaksi dari kolom pertama (Indeks 0) tabel Log Transaksi
        String idTransaksi = tabelLaporanLogTransaksi.getValueAt(selectedRow, 0).toString();

        // 3. Siapkan Model Tabel Detail (tableLaporanDetailItem)
        DefaultTableModel modelDetail = (DefaultTableModel) tableLaporanDetailItem.getModel();
        modelDetail.setRowCount(0); // Reset data lama agar tidak menumpuk

        // 4. Jalankan Query Independent untuk mengambil detail lengkap
        // Menambahkan id_detail_transaksi dan id_transaksi ke dalam SELECT
        String sql = "SELECT dt.id_detail_transaksi, dt.id_transaksi, m.nama_menu, " +
                    "dt.jumlah, dt.harga_snapshot, dt.subtotal " +
                    "FROM detail_transaksi dt " +
                    "JOIN menu m ON dt.id_menu = m.id_menu " +
                    "WHERE dt.id_transaksi = ?";

        try (Connection conn = DatabaseConfig.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, idTransaksi);

            try (ResultSet rs = ps.executeQuery())
            {
                while (rs.next())
                {
                    // 5. Menambahkan data ke JTable Detail dengan urutan kolom spesifik:
                    // 1. ID Detail | 2. ID Transaksi | 3. Nama Menu | 4. Jumlah | 5. Harga | 6. Subtotal
                    modelDetail.addRow(new Object[]
                    {
                        rs.getString("id_detail_transaksi"),
                        rs.getString("id_transaksi"),
                        rs.getString("nama_menu"),
                        rs.getInt("jumlah"),
                        CurrencyHelper.formatRupiah(rs.getDouble("harga_snapshot")),
                        CurrencyHelper.formatRupiah(rs.getDouble("subtotal"))
                    });
                }
            }
        }
        catch (SQLException e)
        {
            System.err.println("[Database Error] Gagal memuat detail item: " + e.getMessage());
            JOptionPane.showMessageDialog(this, 
                "Gagal memuat detail item untuk transaksi: " + idTransaksi, 
                "Error Database", 
                JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_tabelLaporanLogTransaksiMouseClicked

    private void buttonRestockTambahBahanActionPerformed(java.awt.event.ActionEvent evt)
    {
        // 1. Ambil Data dari Input UI
        String namaBahan = (String) checkRestockPilihBahan.getSelectedItem();
        String hargaBeliStr = inputRestockHargaBeliSatuan.getText().trim();
        String jumlahStr = inputRestockJumlah.getText().trim();
        String satuan = inputRestockSatuanBahan.getText().trim();

        // 2. Validasi Input (Checking Ketat)
        if (namaBahan == null || hargaBeliStr.isEmpty() || jumlahStr.isEmpty() || satuan.equals("-"))
        {
            JOptionPane.showMessageDialog(this, 
                "Lengkapi data bahan, harga, dan jumlah sebelum menambahkan ke antrean!", 
                "Peringatan", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        try
        {
            // Konversi dan Validasi Angka
            double hargaBeli = Double.parseDouble(hargaBeliStr);
            double jumlah = Double.parseDouble(jumlahStr);
            double subtotal = hargaBeli * jumlah;

            if (jumlah <= 0 || hargaBeli <= 0)
            {
                JOptionPane.showMessageDialog(this, 
                    "Jumlah dan Harga Beli harus lebih besar dari nol!", 
                    "Validasi Gagal", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 3. Ambil ID Bahan dari Database (Independent Query)
            // Memastikan id_bahan sesuai dengan yang terdaftar di tabel 'bahan'
            String idBahan = "";
            String sqlCek = "SELECT id_bahan FROM bahan WHERE nama_bahan = ?";

            try (Connection conn = DatabaseConfig.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sqlCek))
            {
                ps.setString(1, namaBahan);
                try (ResultSet rs = ps.executeQuery())
                {
                    if (rs.next())
                    {
                        idBahan = rs.getString("id_bahan");
                    }
                    else
                    {
                        JOptionPane.showMessageDialog(this, "Bahan tidak ditemukan di database!");
                        return;
                    }
                }
            }

            // 4. Proteksi Duplikasi di Tabel (Antrean)
            DefaultTableModel model = (DefaultTableModel) tableRestockTransaksi.getModel();
            for (int i = 0; i < model.getRowCount(); i++)
            {
                // Cek berdasarkan ID Bahan (Kolom 0)
                if (model.getValueAt(i, 0).toString().equals(idBahan))
                {
                    JOptionPane.showMessageDialog(this, 
                        "Bahan '" + namaBahan + "' sudah ada di daftar antrean restock. \n" +
                        "Silakan hapus baris tersebut jika ingin memperbarui jumlah/harga.", 
                        "Duplikasi Item", 
                        JOptionPane.WARNING_MESSAGE);
                    return;
                }
            }

            // 5. Tambahkan ke JTable (Master-Detail Queue)
            // Sesuai urutan kolom: No/ID, Nama Bahan, Jumlah, Satuan, Harga Beli, Subtotal
            model.addRow(new Object[]
            {
                idBahan,
                namaBahan,
                jumlah,
                satuan,
                CurrencyHelper.formatRupiah(hargaBeli),
                CurrencyHelper.formatRupiah(subtotal)
            });

            // 6. Update Label Total Bayar di Footer
            // BUG FIX: Menghitung total dari raw value (subtotal), bukan mem-parse string Rupiah di tabel
            double totalBayar = 0;
            for (int i = 0; i < model.getRowCount(); i++)
            {
                // Membersihkan format Rupiah (Rp, titik, dsb) agar bisa di-parse kembali menjadi Double
                String rawSubtotal = model.getValueAt(i, 5).toString()
                        .replaceAll("[^0-9]", ""); // Hanya menyisakan angka
                
                if (!rawSubtotal.isEmpty())
                {
                    totalBayar += Double.parseDouble(rawSubtotal);
                }
            }
            labelRestockTotalBayar.setText(CurrencyHelper.formatRupiah(totalBayar));

            // 7. Reset Input Fields (Hanya area input detail bahan)
            inputRestockJumlah.setText("");
            inputRestockHargaBeliSatuan.setText("0");
            checkRestockPilihBahan.requestFocus();

        }
        catch (NumberFormatException e)
        {
            JOptionPane.showMessageDialog(this, 
                "Format angka tidak valid! Gunakan angka tanpa pemisah ribuan.", 
                "Peringatan", 
                JOptionPane.WARNING_MESSAGE);
        }
        catch (SQLException e)
        {
            System.err.println("[Database Error] Gagal validasi bahan: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Kesalahan koneksi database!");
        }
    }

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(DashboardFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(DashboardFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(DashboardFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(DashboardFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new DashboardFrame().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel BahanPanel;
    private javax.swing.JPanel KategoriPanel;
    private javax.swing.JPanel MenuPanel;
    private javax.swing.JPanel NavigasiLaporan;
    private javax.swing.JPanel NavigasiMaster;
    private javax.swing.JPanel NavigasiTransaksi;
    private javax.swing.JPanel ProsesOrderan;
    private javax.swing.JPanel ResepPanel;
    private javax.swing.JPanel SupplierPanel;
    private javax.swing.JPanel TransaksiPanel;
    private javax.swing.JPanel UserPanel;
    private javax.swing.JButton buttonBayarProsesOrderan;
    private javax.swing.JButton buttonClearPilihMenu;
    private javax.swing.JButton buttonEditKategori;
    private javax.swing.JButton buttonEditMenu;
    private javax.swing.JButton buttonEditResep;
    private javax.swing.JButton buttonEditSupplier;
    private javax.swing.JButton buttonEditUser;
    private javax.swing.JButton buttonHapusKategori;
    private javax.swing.JButton buttonHapusMenu;
    private javax.swing.JButton buttonHapusResep;
    private javax.swing.JButton buttonHapusSupplier;
    private javax.swing.JButton buttonHapusUser;
    private javax.swing.JButton buttonPilihMenu;
    private javax.swing.JButton buttonProsesKurangiJumlah;
    private javax.swing.JButton buttonProsesTambahJumlah;
    private javax.swing.JButton buttonRestockSimpanTransaksi;
    private javax.swing.JButton buttonRestockTambahBahan;
    private javax.swing.JButton buttonTambahKategori;
    private javax.swing.JButton buttonTambahMenu;
    private javax.swing.JButton buttonTambahResep;
    private javax.swing.JButton buttonTambahSupplier;
    private javax.swing.JButton buttonTambahUser;
    private javax.swing.JButton button_editBahan;
    private javax.swing.JButton button_hapusBahan;
    private javax.swing.JButton button_tambahBahan;
    private javax.swing.JComboBox<String> checkRestockPilihBahan;
    private javax.swing.JComboBox<String> checkRestockSupplier;
    private javax.swing.JTextField inputProsesKembalian;
    private javax.swing.JTextField inputProsesTotalPembayaran;
    private javax.swing.JTextField inputRestockHargaBeliSatuan;
    private javax.swing.JTextField inputRestockJumlah;
    private javax.swing.JTextField inputRestockSatuanBahan;
    private javax.swing.JTextField inputRestockTanggalPembelian;
    private javax.swing.JTextField inputSearchPilihMenu;
    private javax.swing.JTextField inputUangTunaiDiterima;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JComboBox<String> jComboBox2;
    private javax.swing.JComboBox<String> jComboBox3;
    private javax.swing.JComboBox<String> jComboBox4;
    private com.toedter.calendar.JDateChooser jDateChooser1;
    private com.toedter.calendar.JDateChooser jDateChooser2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel27;
    private javax.swing.JLabel jLabel28;
    private javax.swing.JLabel jLabel29;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel30;
    private javax.swing.JLabel jLabel31;
    private javax.swing.JLabel jLabel32;
    private javax.swing.JLabel jLabel33;
    private javax.swing.JLabel jLabel34;
    private javax.swing.JLabel jLabel35;
    private javax.swing.JLabel jLabel36;
    private javax.swing.JLabel jLabel38;
    private javax.swing.JLabel jLabel39;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel40;
    private javax.swing.JLabel jLabel41;
    private javax.swing.JLabel jLabel42;
    private javax.swing.JLabel jLabel43;
    private javax.swing.JLabel jLabel45;
    private javax.swing.JLabel jLabel47;
    private javax.swing.JLabel jLabel48;
    private javax.swing.JLabel jLabel49;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel50;
    private javax.swing.JLabel jLabel51;
    private javax.swing.JLabel jLabel52;
    private javax.swing.JLabel jLabel53;
    private javax.swing.JLabel jLabel54;
    private javax.swing.JLabel jLabel55;
    private javax.swing.JLabel jLabel56;
    private javax.swing.JLabel jLabel57;
    private javax.swing.JLabel jLabel58;
    private javax.swing.JLabel jLabel59;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel60;
    private javax.swing.JLabel jLabel61;
    private javax.swing.JLabel jLabel62;
    private javax.swing.JLabel jLabel63;
    private javax.swing.JLabel jLabel64;
    private javax.swing.JLabel jLabel65;
    private javax.swing.JLabel jLabel66;
    private javax.swing.JLabel jLabel67;
    private javax.swing.JLabel jLabel68;
    private javax.swing.JLabel jLabel69;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel70;
    private javax.swing.JLabel jLabel71;
    private javax.swing.JLabel jLabel72;
    private javax.swing.JLabel jLabel73;
    private javax.swing.JLabel jLabel74;
    private javax.swing.JLabel jLabel75;
    private javax.swing.JLabel jLabel76;
    private javax.swing.JLabel jLabel77;
    private javax.swing.JLabel jLabel78;
    private javax.swing.JLabel jLabel79;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel80;
    private javax.swing.JLabel jLabel81;
    private javax.swing.JLabel jLabel82;
    private javax.swing.JLabel jLabel83;
    private javax.swing.JLabel jLabel84;
    private javax.swing.JLabel jLabel85;
    private javax.swing.JLabel jLabel86;
    private javax.swing.JLabel jLabel87;
    private javax.swing.JLabel jLabel88;
    private javax.swing.JLabel jLabel89;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JLabel jLabel90;
    private javax.swing.JLabel jLabel91;
    private javax.swing.JLabel jLabel92;
    private javax.swing.JLabel jLabel93;
    private javax.swing.JLabel jLabel94;
    private com.toedter.calendar.JMonthChooser jMonthChooser1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel12;
    private javax.swing.JPanel jPanel13;
    private javax.swing.JPanel jPanel14;
    private javax.swing.JPanel jPanel15;
    private javax.swing.JPanel jPanel16;
    private javax.swing.JPanel jPanel17;
    private javax.swing.JPanel jPanel18;
    private javax.swing.JPanel jPanel19;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel20;
    private javax.swing.JPanel jPanel21;
    private javax.swing.JPanel jPanel22;
    private javax.swing.JPanel jPanel23;
    private javax.swing.JPanel jPanel24;
    private javax.swing.JPanel jPanel25;
    private javax.swing.JPanel jPanel26;
    private javax.swing.JPanel jPanel27;
    private javax.swing.JPanel jPanel28;
    private javax.swing.JPanel jPanel29;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel30;
    private javax.swing.JPanel jPanel31;
    private javax.swing.JPanel jPanel32;
    private javax.swing.JPanel jPanel33;
    private javax.swing.JPanel jPanel34;
    private javax.swing.JPanel jPanel35;
    private javax.swing.JPanel jPanel36;
    private javax.swing.JPanel jPanel37;
    private javax.swing.JPanel jPanel38;
    private javax.swing.JPanel jPanel39;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel40;
    private javax.swing.JPanel jPanel41;
    private javax.swing.JPanel jPanel42;
    private javax.swing.JPanel jPanel43;
    private javax.swing.JPanel jPanel44;
    private javax.swing.JPanel jPanel45;
    private javax.swing.JPanel jPanel46;
    private javax.swing.JPanel jPanel47;
    private javax.swing.JPanel jPanel48;
    private javax.swing.JPanel jPanel49;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel50;
    private javax.swing.JPanel jPanel51;
    private javax.swing.JPanel jPanel52;
    private javax.swing.JPanel jPanel53;
    private javax.swing.JPanel jPanel54;
    private javax.swing.JPanel jPanel55;
    private javax.swing.JPanel jPanel56;
    private javax.swing.JPanel jPanel57;
    private javax.swing.JPanel jPanel58;
    private javax.swing.JPanel jPanel59;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel60;
    private javax.swing.JPanel jPanel61;
    private javax.swing.JPanel jPanel62;
    private javax.swing.JPanel jPanel63;
    private javax.swing.JPanel jPanel64;
    private javax.swing.JPanel jPanel65;
    private javax.swing.JPanel jPanel66;
    private javax.swing.JPanel jPanel67;
    private javax.swing.JPanel jPanel68;
    private javax.swing.JPanel jPanel69;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel70;
    private javax.swing.JPanel jPanel71;
    private javax.swing.JPanel jPanel72;
    private javax.swing.JPanel jPanel73;
    private javax.swing.JPanel jPanel74;
    private javax.swing.JPanel jPanel75;
    private javax.swing.JPanel jPanel76;
    private javax.swing.JPanel jPanel77;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane10;
    private javax.swing.JScrollPane jScrollPane11;
    private javax.swing.JScrollPane jScrollPane12;
    private javax.swing.JScrollPane jScrollPane13;
    private javax.swing.JScrollPane jScrollPane14;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JScrollPane jScrollPane6;
    private javax.swing.JScrollPane jScrollPane7;
    private javax.swing.JScrollPane jScrollPane8;
    private javax.swing.JScrollPane jScrollPane9;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JTable jTable10;
    private javax.swing.JTable jTable3;
    private javax.swing.JTable jTable9;
    private com.toedter.calendar.JYearChooser jYearChooser1;
    private javax.swing.JLabel labelBahanAktif;
    private javax.swing.JLabel labelLaporanMenuTerlaris;
    private javax.swing.JLabel labelLaporanRataRataTransaksi;
    private javax.swing.JLabel labelLaporanTotalOmzet;
    private javax.swing.JLabel labelLaporanTotalTransaksi;
    private javax.swing.JLabel labelMenuTerdaftar;
    private javax.swing.JLabel labelMenuTersedia;
    private javax.swing.JLabel labelMenuTidakTersedia;
    private javax.swing.JLabel labelMitraAktif;
    private javax.swing.JLabel labelRestockDibawahMinimum;
    private javax.swing.JTextField labelRestockNamaAdmin;
    private javax.swing.JTextField labelRestockNoTransaksi;
    private javax.swing.JLabel labelRestockSupplierAktif;
    private javax.swing.JLabel labelRestockTotalBayar;
    private javax.swing.JLabel labelRestockTotalPengeluaran;
    private javax.swing.JLabel labelTopSuppplier;
    private javax.swing.JLabel labelTotalBahan;
    private javax.swing.JLabel labelTotalKategori;
    private javax.swing.JLabel labelTotalMenu;
    private javax.swing.JLabel labelTotalNilaiPengadaan;
    private javax.swing.JLabel labelTotalResep;
    private javax.swing.JLabel labelTotalRoleAdmin;
    private javax.swing.JLabel labelTotalRoleKasir;
    private javax.swing.JLabel labelTotalStokHabis;
    private javax.swing.JLabel labelTotalStokMenipis;
    private javax.swing.JLabel labelTotalSupplier;
    private javax.swing.JLabel labelTotalUser;
    private javax.swing.JPanel paneLineChartTrenPenjualan;
    private javax.swing.JPanel panelPieChartKategoriTerlari;
    private javax.swing.JTabbedPane tabbedLaporan;
    private javax.swing.JTabbedPane tabbedMaster;
    private javax.swing.JTabbedPane tabbedTransaksi;
    private javax.swing.JTable tabelLaporanLogTransaksi;
    private javax.swing.JTable tableLaporanDetailItem;
    private javax.swing.JTable tableMasterBahan;
    private javax.swing.JTable tableMasterKategori;
    private javax.swing.JTable tableMasterMenu;
    private javax.swing.JTable tableMasterResep;
    private javax.swing.JTable tableMasterSupplier;
    private javax.swing.JTable tableMasterUser;
    private javax.swing.JTable tablePilihMenu;
    private javax.swing.JTable tableProsesOrderan;
    private javax.swing.JTable tableRestockTransaksi;
    private javax.swing.JToggleButton toggleButtonBank;
    private javax.swing.JToggleButton toggleButtonQris;
    private javax.swing.JToggleButton toggleButtonTunai;
    // End of variables declaration//GEN-END:variables
}
