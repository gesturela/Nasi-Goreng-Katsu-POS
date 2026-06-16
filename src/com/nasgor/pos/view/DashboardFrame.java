package com.nasgor.pos.view;

import java.awt.Color;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.awt.Cursor;

import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.RowFilter;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

import com.nasgor.pos.config.DatabaseConfig;

import com.nasgor.pos.model.BahanModel;
import com.nasgor.pos.model.DetailTransaksiModel;
import com.nasgor.pos.model.KategoriModel;
import com.nasgor.pos.model.MenuModel;
import com.nasgor.pos.model.PesananModel;
import com.nasgor.pos.model.TransaksiModel;

import com.nasgor.pos.controller.BahanController;
import com.nasgor.pos.controller.KasirController;
import com.nasgor.pos.controller.KategoriController;
import com.nasgor.pos.controller.LoginController;
import com.nasgor.pos.controller.MenuController;
import com.nasgor.pos.controller.ResepController;
import com.nasgor.pos.controller.RestockController;
import com.nasgor.pos.controller.UserController;

import com.nasgor.pos.utils.CurrencyHelper;
import com.nasgor.pos.utils.IdGenerator;
import com.nasgor.pos.utils.UserSession;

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

        labelUsername.setText(UserSession.getNamaLengkap());
        labelUserRole.setText("Role " + UserSession.getRole());
    }

    public void configureAccessByRole(String role) {
        boolean isAdmin = role != null && role.equalsIgnoreCase("Admin");

        if (!isAdmin) {
            if (jTabbedPane1.indexOfComponent(NavigasiDashboardAdmin) != -1) {
                jTabbedPane1.remove(NavigasiDashboardAdmin);
            }
            if (jTabbedPane1.indexOfComponent(NavigasiMaster) != -1) {
                jTabbedPane1.remove(NavigasiMaster);
            }
            if (jTabbedPane1.indexOfComponent(NavigasiTransaksi) != -1) 
            {
                if (tabbedTransaksi.indexOfComponent(RestockPanel) != -1) 
                {
                    tabbedTransaksi.remove(RestockPanel);
                }
                if (tabbedTransaksi.indexOfComponent(KasirPanel) == -1) 
                {
                    tabbedTransaksi.insertTab("Kasir / Penjualan", null, KasirPanel, null, 0);
                }
            }
            if (jTabbedPane1.indexOfComponent(NavigasiLaporan) != -1) {
                jTabbedPane1.remove(NavigasiLaporan);
            }
        } else {
            if (jTabbedPane1.indexOfComponent(NavigasiDashboardAdmin) == -1) {
                jTabbedPane1.insertTab("Dashboard", null, NavigasiDashboardAdmin, null, 0);
            }
            if (jTabbedPane1.indexOfComponent(NavigasiMaster) == -1) {
                jTabbedPane1.insertTab("Master Data", null, NavigasiMaster, null, 1);
            }
            if (jTabbedPane1.indexOfComponent(NavigasiTransaksi) != -1) 
            {
                /* 
                if (tabbedTransaksi.indexOfComponent(KasirPanel) != -1) 
                {
                    tabbedTransaksi.remove(KasirPanel);
                }
                    */
                if (tabbedTransaksi.indexOfComponent(RestockPanel) == -1) 
                {
                    tabbedTransaksi.insertTab("Restock Bahan", null, RestockPanel, null, 0);
                }
            }
            if (jTabbedPane1.indexOfComponent(NavigasiLaporan) == -1) {
                jTabbedPane1.insertTab("Laporan Keuangan/Analisis", null, NavigasiLaporan, null, jTabbedPane1.getTabCount());
            }
        }

        jTabbedPane1.revalidate();
        jTabbedPane1.repaint();
        tabbedTransaksi.revalidate();
        tabbedTransaksi.repaint();
    }

    public void setupDashboardAdminFrame()
    {
        java.text.DecimalFormat formatterMataUang = new java.text.DecimalFormat("Rp #,##0");
        java.text.DecimalFormat formatterAngka = new java.text.DecimalFormat("#,##0");
        java.text.SimpleDateFormat formatJam = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm");
        java.text.SimpleDateFormat formatTglChart = new java.text.SimpleDateFormat("dd/MM");

        // Membuka koneksi otomatis terisolasi untuk mencegah connection leak
        try (java.sql.Connection conn = DatabaseConfig.getConnection()) {
            
            if (conn == null) {
                System.err.println("[Dashboard Error] Koneksi ke database kosong atau gagal.");
                return;
            }

            // ====================================================================
            // 1. POPULASI DATA METRIK / KPI CARDS (Combined Query)
            // ====================================================================
            String sqlMetrics = "SELECT COALESCE(SUM(total_harga), 0) AS omset, COUNT(*) AS total_trx " +
                                "FROM transaksi " +
                                "WHERE tanggal >= CURDATE() AND tanggal < DATE_ADD(CURDATE(), INTERVAL 1 DAY)";
            try (java.sql.PreparedStatement ps = conn.prepareStatement(sqlMetrics); 
                 java.sql.ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    labelTotalPendapatanHariIni.setText(formatterMataUang.format(rs.getDouble("omset")));
                    labelTotalTransaksiSelesai.setText(formatterAngka.format(rs.getInt("total_trx")) + " Transaksi");
                }
            }

            String sqlBahanKritis = "SELECT COUNT(*) FROM bahan WHERE stok <= 5";
            try (java.sql.PreparedStatement ps = conn.prepareStatement(sqlBahanKritis); 
                 java.sql.ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    labelTotalBahanKritis.setText(formatterAngka.format(rs.getInt(1)) + " Bahan");
                }
            }

            String sqlMenuReady = "SELECT COUNT(*) FROM menu WHERE status_tersedia = 'Tersedia'";
            try (java.sql.PreparedStatement ps = conn.prepareStatement(sqlMenuReady); 
                 java.sql.ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    labelTotalMenuSiapJual.setText(formatterAngka.format(rs.getInt(1)) + " Menu");
                }
            }

            // ====================================================================
            // 2. RENDERING PANEL GRAPHIC JFREECHART (Fix Chronological Flow)
            // ====================================================================
            // Subquery memastikan data terurut maju (kronologis) dari kiri ke kanan
            org.jfree.data.category.DefaultCategoryDataset barDataset = new org.jfree.data.category.DefaultCategoryDataset();
            String sqlBarChart = "SELECT tgl, total FROM (" +
                                 "  SELECT DATE(tanggal) AS tgl, SUM(total_harga) AS total " +
                                 "  FROM transaksi GROUP BY DATE(tanggal) ORDER BY tgl DESC LIMIT 7" +
                                 ") AS sub ORDER BY tgl ASC";
            try (java.sql.PreparedStatement ps = conn.prepareStatement(sqlBarChart); 
                 java.sql.ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    barDataset.addValue(rs.getDouble("total"), "Omset", formatTglChart.format(rs.getDate("tgl")));
                }
            }
            org.jfree.chart.JFreeChart barChart = org.jfree.chart.ChartFactory.createBarChart(
                "Tren Omset 7 Hari Terakhir", "Tanggal", "Total (Rp)", 
                barDataset, org.jfree.chart.plot.PlotOrientation.VERTICAL, false, true, false
            );
            barChart.setBackgroundPaint(javax.swing.UIManager.getColor("Component.background"));
            panelBarChartGrafikTrenPenjualan7Hari.removeAll();
            panelBarChartGrafikTrenPenjualan7Hari.setLayout(new java.awt.BorderLayout());
            panelBarChartGrafikTrenPenjualan7Hari.add(new org.jfree.chart.ChartPanel(barChart), java.awt.BorderLayout.CENTER);
            panelBarChartGrafikTrenPenjualan7Hari.revalidate();

            org.jfree.data.general.DefaultPieDataset<String> pieDataset = new org.jfree.data.general.DefaultPieDataset<>();
            String sqlPieChart = "SELECT metode_bayar, COUNT(*) AS jumlah FROM transaksi GROUP BY metode_bayar";
            try (java.sql.PreparedStatement ps = conn.prepareStatement(sqlPieChart); 
                java.sql.ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String metode = rs.getString("metode_bayar");
                    pieDataset.setValue(metode != null ? metode.toUpperCase() : "TUNAI", rs.getInt("jumlah"));
                }
            }

            org.jfree.chart.JFreeChart pieChart = org.jfree.chart.ChartFactory.createPieChart("Persentase Metode Pembayaran", pieDataset, true, true, false);
            pieChart.setBackgroundPaint(javax.swing.UIManager.getColor("Component.background"));
            PanelPieChartGrafikMetodePembayaran.removeAll();
            PanelPieChartGrafikMetodePembayaran.setLayout(new java.awt.BorderLayout());
            PanelPieChartGrafikMetodePembayaran.add(new org.jfree.chart.ChartPanel(pieChart), java.awt.BorderLayout.CENTER);
            PanelPieChartGrafikMetodePembayaran.revalidate();

            // ====================================================================
            // 3. POPULASI DATA JTABLE AKTIVITAS & PERINGATAN (Sanitized)
            // ====================================================================
            javax.swing.table.DefaultTableModel modelTransaksi = (javax.swing.table.DefaultTableModel) tableAktivitasTransaksiTerakhir.getModel();
            modelTransaksi.setRowCount(0);
            String sqlTableTrx = "SELECT t.id_transaksi, u.nama_user, t.total_harga, t.metode_bayar, t.tanggal " +
                                 "FROM transaksi t JOIN user u ON t.id_user = u.id_user " +
                                 "ORDER BY t.tanggal DESC LIMIT 10";
            try (java.sql.PreparedStatement ps = conn.prepareStatement(sqlTableTrx); 
                 java.sql.ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    modelTransaksi.addRow(new Object[]{
                        rs.getString("id_transaksi"),
                        rs.getString("nama_user"),
                        formatterMataUang.format(rs.getDouble("total_harga")),
                        rs.getString("metode_bayar"),
                        formatJam.format(rs.getTimestamp("tanggal"))
                    });
                }
            }

            javax.swing.table.DefaultTableModel modelBahan = (javax.swing.table.DefaultTableModel) tablePeringatanStokBahan.getModel();
            modelBahan.setRowCount(0);
            String sqlTableBahan = "SELECT id_bahan, nama_bahan, stok, satuan FROM bahan WHERE stok <= 5 ORDER BY stok ASC";
            try (java.sql.PreparedStatement ps = conn.prepareStatement(sqlTableBahan); 
                 java.sql.ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    modelBahan.addRow(new Object[]{
                        rs.getString("id_bahan"),
                        rs.getString("nama_bahan"),
                        rs.getDouble("stok") + " " + rs.getString("satuan")
                    });
                }
            }

        } catch (java.sql.SQLException e) {
            System.err.println("[Critical DB Error on Dashboard]: " + e.getMessage());
            e.printStackTrace();
        }

        // Memaksa komponen form melakukan pengecatan ulang visual
        this.repaint();
    }
    
    public void setupAnalisisKeuanganFrame()
    {
        // ========================================================================
        // 1. INITIALIZATION & UX PROTECTIVE STATE (Event Dispatch Thread)
        // ========================================================================
        // Mengubah kursor menjadi loading untuk memberikan indikasi responsif ke pengguna
        this.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));

        // Reset nilai ringkasan finansial ke state dasar
        labelTotalOmzetRevenue.setText("Rp 0");
        labelTotalPengeluaranExpense.setText("Rp 0");
        labelLabaKotorGrossProfit.setText("Rp 0");

        // Ekstraksi model tabel utama
        javax.swing.table.DefaultTableModel modelHPP = (javax.swing.table.DefaultTableModel) tableAnalisisHPPandProfitabilitas.getModel();
        javax.swing.table.DefaultTableModel modelKas = (javax.swing.table.DefaultTableModel) tableBukuKasTerpadu.getModel();
        
        // Pembersihan baris data secara atomic sebelum penarikan data baru dimulai
        modelHPP.setRowCount(0);
        modelKas.setRowCount(0);

        // Menghapus komponen grafik lama dari layout container untuk menghindari tumpang tindih rendering
        panelPieChartMarginKeuntungan.removeAll();
        panelChartIncomeVsExpense.removeAll();
        chartPenjualanKasirBulanIni.removeAll();
        panelChartMetodePembayaranTren.removeAll();

        // Format penanggalan untuk mutasi buku kas terpadu
        java.text.SimpleDateFormat dateFormat = new java.text.SimpleDateFormat("dd-MM-yyyy HH:mm:ss");
        
        // Inisialisasi Kontainer Dataset JFreeChart
        org.jfree.data.general.DefaultPieDataset<String> datasetMargin = new org.jfree.data.general.DefaultPieDataset<>();
        org.jfree.data.category.DefaultCategoryDataset datasetIE = new org.jfree.data.category.DefaultCategoryDataset();
        org.jfree.data.category.DefaultCategoryDataset datasetKasir = new org.jfree.data.category.DefaultCategoryDataset();
        org.jfree.data.general.DefaultPieDataset<String> datasetMetode = new org.jfree.data.general.DefaultPieDataset<>();

        // List kontainer pembantu untuk menampung baris data dari thread background
        java.util.List<Object[]> listHPPData = new java.util.ArrayList<>();
        java.util.List<Object[]> listKasData = new java.util.ArrayList<>();

        // ========================================================================
        // 2. BACKGROUND THREAD PROCESSING LAYER (Mencegah Aplikasi Hang / Freeze)
        // ========================================================================
        new Thread(() -> 
        {
            // Variabel lokal penampung metrik keuangan makro
            double totalOmzet = 0.0;
            double totalPengeluaran = 0.0;
            double labaKotor = 0.0;
            double marginLabaPersen = 0.0;
            double porsiBebanPersen = 0.0;
            boolean isKondisiUntung = true;
            boolean adaDataMargin = false;

            // Kumpulan query SQL teroptimasi
            String sqlKPI = "SELECT " +
                            "  (SELECT IFNULL(SUM(total_harga), 0) FROM transaksi WHERE MONTH(tanggal) = MONTH(CURRENT_DATE) AND YEAR(tanggal) = YEAR(CURRENT_DATE)) AS omzet, " +
                            "  (SELECT IFNULL(SUM(total_beli), 0) FROM pembelian_bahan WHERE MONTH(tanggal_pembelian) = MONTH(CURRENT_DATE) AND YEAR(tanggal_pembelian) = YEAR(CURRENT_DATE)) AS expense";

            String sqlIE = "SELECT tgl, SUM(income) AS total_income, SUM(expense) AS total_expense " +
                           "FROM (" +
                           "  SELECT DATE(tanggal) AS tgl, total_harga AS income, 0 AS expense FROM transaksi " +
                           "  WHERE MONTH(tanggal) = MONTH(CURRENT_DATE) AND YEAR(tanggal) = YEAR(CURRENT_DATE) " +
                           "  UNION ALL " +
                           "  SELECT DATE(tanggal_pembelian) AS tgl, 0 AS income, total_beli AS expense FROM pembelian_bahan " +
                           "  WHERE MONTH(tanggal_pembelian) = MONTH(CURRENT_DATE) AND YEAR(tanggal_pembelian) = YEAR(CURRENT_DATE) " +
                           ") combined " +
                           "GROUP BY tgl ORDER BY tgl ASC";

            String sqlHPP = "SELECT m.nama_menu, m.harga AS harga_jual, " +
                            "COALESCE((SELECT SUM(r.takaran * COALESCE(" +
                            "    (SELECT dp.harga_beli FROM detail_pembelian dp " +
                            "     WHERE dp.id_bahan = r.id_bahan " +
                            "     ORDER BY dp.id_detail_pembelian DESC LIMIT 1), 0)) " +
                            " FROM resep r WHERE r.id_menu = m.id_menu), 0) AS estimasi_hpp " +
                            "FROM menu m ORDER BY m.nama_menu ASC";

            String sqlBukuKas = "SELECT waktu, tipe, ref_id, deskripsi, jumlah FROM (" +
                                "  SELECT t.tanggal AS waktu, 'MASUK' AS tipe, t.id_transaksi AS ref_id, " +
                                "         CONCAT(u.nama_user, ' (Kasir): Penjualan Restoran') AS deskripsi, " +
                                "         t.total_harga AS jumlah " +
                                "  FROM transaksi t JOIN user u ON t.id_user = u.id_user " +
                                "  UNION ALL " +
                                "  SELECT p.tanggal_pembelian AS waktu, 'KELUAR' AS tipe, p.id_pembelian AS ref_id, " +
                                "         CONCAT(u.nama_user, ' (Admin): Restock Bahan ke ', s.nama_supplier) AS deskripsi, " +
                                "         p.total_beli AS jumlah " +
                                "  FROM pembelian_bahan p JOIN user u ON p.id_user = u.id_user " +
                                "  JOIN supplier s ON p.id_supplier = s.id_supplier " +
                                ") AS buku_kas " +
                                "ORDER BY waktu DESC LIMIT 150";

            String sqlKasir = "SELECT u.nama_user, SUM(t.total_harga) AS total_omzet " +
                              "FROM transaksi t JOIN user u ON t.id_user = u.id_user " +
                              "WHERE MONTH(t.tanggal) = MONTH(CURRENT_DATE) AND YEAR(t.tanggal) = YEAR(CURRENT_DATE) " +
                              "GROUP BY u.nama_user ORDER BY total_omzet DESC";

            String sqlMetode = "SELECT metode_bayar, COUNT(*) AS jumlah_trx " +
                               "FROM transaksi " +
                               "WHERE MONTH(tanggal) = MONTH(CURRENT_DATE) AND YEAR(tanggal) = YEAR(CURRENT_DATE) " +
                               "GROUP BY metode_bayar";

            try (java.sql.Connection conn = com.nasgor.pos.config.DatabaseConfig.getConnection())
            {
                if (conn == null) throw new java.sql.SQLException("Koneksi database terputus / gagal dialokasikan.");

                // A. PROSES PARSING KARTU KPI UTAMA
                try (java.sql.PreparedStatement ps = conn.prepareStatement(sqlKPI);
                     java.sql.ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        totalOmzet = rs.getDouble("omzet");
                        totalPengeluaran = rs.getDouble("expense");
                        labaKotor = totalOmzet - totalPengeluaran;
                        isKondisiUntung = labaKotor >= 0;

                        if (totalOmzet > 0) {
                            adaDataMargin = true;
                            if (isKondisiUntung) {
                                marginLabaPersen = (labaKotor / totalOmzet) * 100.0;
                                porsiBebanPersen = 100.0 - marginLabaPersen;
                            } else {
                                marginLabaPersen = (Math.abs(labaKotor) / totalOmzet) * 100.0;
                                porsiBebanPersen = 100.0; // Porsi pengeluaran menggerus omzet total
                            }
                        } else if (totalOmzet == 0 && totalPengeluaran > 0) {
                            adaDataMargin = true;
                            marginLabaPersen = 100.0;
                            porsiBebanPersen = 100.0;
                        }
                    }
                }

                // DATA SEEDING UNTUK PIE CHART MARGIN KEUNTUNGAN
                if (!adaDataMargin) {
                    datasetMargin.setValue("Belum Ada Data", 100.0);
                } else if (isKondisiUntung) {
                    datasetMargin.setValue("Laba Bersih (" + String.format("%.1f", marginLabaPersen) + "%)", marginLabaPersen);
                    datasetMargin.setValue("Beban Modal (" + String.format("%.1f", porsiBebanPersen) + "%)", porsiBebanPersen);
                } else {
                    datasetMargin.setValue("Defisit/Rugi (" + String.format("%.1f", marginLabaPersen) + "%)", marginLabaPersen);
                    datasetMargin.setValue("Omzet Tergerus (" + String.format("%.1f", porsiBebanPersen) + "%)", porsiBebanPersen);
                }

                // B. PROSES SEEDING GRAFIK INCOME VS EXPENSE (LINE CHART)
                try (java.sql.PreparedStatement ps = conn.prepareStatement(sqlIE);
                     java.sql.ResultSet rs = ps.executeQuery()) {
                    boolean dataDitemukan = false;
                    while (rs.next()) {
                        dataDitemukan = true;
                        String tanggal = rs.getString("tgl");
                        datasetIE.addValue(rs.getDouble("total_income"), "Pendapatan", tanggal);
                        datasetIE.addValue(rs.getDouble("total_expense"), "Pengeluaran", tanggal);
                    }
                    if (!dataDitemukan) {
                        datasetIE.addValue(0.0, "Pendapatan", "No Data");
                        datasetIE.addValue(0.0, "Pengeluaran", "No Data");
                    }
                }

                // C. PROSES PENYUSUNAN DATA TABEL ESTIMASI HPP
                try (java.sql.PreparedStatement ps = conn.prepareStatement(sqlHPP);
                     java.sql.ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String namaMenu = rs.getString("nama_menu");
                        double hargaJual = rs.getDouble("harga_jual");
                        double hpp = rs.getDouble("estimasi_hpp");
                        double profitNominal = hargaJual - hpp;
                        double profitMargin = (hargaJual > 0) ? (profitNominal / hargaJual) * 100.0 : 0.0;

                        listHPPData.add(new Object[]{
                            namaMenu,
                            com.nasgor.pos.utils.CurrencyHelper.formatRupiah(hpp),
                            com.nasgor.pos.utils.CurrencyHelper.formatRupiah(hargaJual),
                            String.format("%.2f%%", profitMargin)
                        });
                    }
                }

                // D. PROSES PENYUSUNAN DATA TABEL BUKU KAS TERPADU
                try (java.sql.PreparedStatement ps = conn.prepareStatement(sqlBukuKas);
                     java.sql.ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        java.sql.Timestamp ts = rs.getTimestamp("waktu");
                        String waktuFormatted = (ts != null) ? dateFormat.format(ts) : "-";
                        listKasData.add(new Object[]{
                            waktuFormatted,
                            rs.getString("tipe"),
                            rs.getString("ref_id"),
                            rs.getString("deskripsi"),
                            com.nasgor.pos.utils.CurrencyHelper.formatRupiah(rs.getDouble("jumlah"))
                        });
                    }
                }

                // E. PROSES SEEDING GRAFIK OMZET STAF KASIR (BAR CHART)
                try (java.sql.PreparedStatement ps = conn.prepareStatement(sqlKasir);
                     java.sql.ResultSet rs = ps.executeQuery()) {
                    boolean adaTransaksi = false;
                    while (rs.next()) {
                        adaTransaksi = true;
                        datasetKasir.addValue(rs.getDouble("total_omzet"), "Omzet", rs.getString("nama_user"));
                    }
                    if (!adaTransaksi) {
                        datasetKasir.addValue(0.0, "Omzet", "Tidak Ada Data");
                    }
                }

                // F. PROSES SEEDING GRAFIK METODE PEMBAYARAN TRADING (PIE CHART)
                try (java.sql.PreparedStatement ps = conn.prepareStatement(sqlMetode);
                     java.sql.ResultSet rs = ps.executeQuery()) {
                    boolean dataTersedia = false;
                    while (rs.next()) {
                        dataTersedia = true;
                        String metode = rs.getString("metode_bayar");
                        datasetMetode.setValue(metode != null ? metode.toUpperCase() : "TUNAI", rs.getInt("jumlah_trx"));
                    }
                    if (!dataTersedia) {
                        datasetMetode.setValue("Belum Ada Transaksi", 1.0);
                    }
                }
            }
            catch (java.sql.SQLException e) {
                System.err.println("[Critical Core DB Backend Error]: " + e.getMessage());
            }

            // ========================================================================
            // 3. UI RENDERING LAYER (Event Dispatch Thread Safety Integration)
            // ========================================================================
            final double finalTotalOmzet = totalOmzet;
            final double finalTotalPengeluaran = totalPengeluaran;
            final double finalLabaKotor = labaKotor;
            final boolean finalKondisiUntung = isKondisiUntung;
            final boolean finalAdaDataMargin = adaDataMargin;

            java.awt.Color colorGreen = new java.awt.Color(46, 204, 113); // Flat Green
            java.awt.Color colorRed = new java.awt.Color(231, 76, 60);   // Flat Red

            javax.swing.SwingUtilities.invokeLater(() -> 
            {
                try 
                {
                    // Update Teks Kartu Ringkasan Finansial KPI
                    labelTotalOmzetRevenue.setText(com.nasgor.pos.utils.CurrencyHelper.formatRupiah(finalTotalOmzet));
                    labelTotalPengeluaranExpense.setText(com.nasgor.pos.utils.CurrencyHelper.formatRupiah(finalTotalPengeluaran));
                    
                    if (finalKondisiUntung) {
                        labelLabaKotorGrossProfit.setText(com.nasgor.pos.utils.CurrencyHelper.formatRupiah(finalLabaKotor));
                        labelLabaKotorGrossProfit.setForeground(colorGreen);
                    } else {
                        labelLabaKotorGrossProfit.setText("-" + com.nasgor.pos.utils.CurrencyHelper.formatRupiah(Math.abs(finalLabaKotor)));
                        labelLabaKotorGrossProfit.setForeground(colorRed);
                    }

                    // Bulk Injeksi Baris ke Dalam JTable
                    for (Object[] rowHPP : listHPPData) {
                        modelHPP.addRow(rowHPP);
                    }
                    for (Object[] rowKas : listKasData) {
                        modelKas.addRow(rowKas);
                    }

                    // ----------------------------------------------------------------
                    // RENDER GRAFIK 1: PIE CHART MARGIN KEUNTUNGAN (CONVERTED FROM RING)
                    // ----------------------------------------------------------------
                    org.jfree.chart.JFreeChart pieChartMargin = org.jfree.chart.ChartFactory.createPieChart(null, datasetMargin, true, true, false);
                    pieChartMargin.setAntiAlias(true);
                    pieChartMargin.setBackgroundPaint(java.awt.Color.WHITE);

                    org.jfree.chart.plot.PiePlot<String> plotMargin = (org.jfree.chart.plot.PiePlot<String>) pieChartMargin.getPlot();
                    plotMargin.setBackgroundPaint(java.awt.Color.WHITE);
                    plotMargin.setOutlineVisible(false);
                    plotMargin.setShadowPaint(null);
                    plotMargin.setLabelGenerator(new org.jfree.chart.labels.StandardPieSectionLabelGenerator("{0}"));
                    plotMargin.setLabelBackgroundPaint(new java.awt.Color(245, 245, 245));

                    if (!finalAdaDataMargin) {
                        plotMargin.setSectionPaint("Belum Ada Data", new java.awt.Color(189, 195, 199));
                    } else if (finalKondisiUntung) {
                        plotMargin.setSectionPaint(datasetMargin.getKey(0), colorGreen);
                        plotMargin.setSectionPaint(datasetMargin.getKey(1), new java.awt.Color(241, 242, 246));
                    } else {
                        plotMargin.setSectionPaint(datasetMargin.getKey(0), colorRed);
                        plotMargin.setSectionPaint(datasetMargin.getKey(1), new java.awt.Color(149, 165, 166));
                    }

                    org.jfree.chart.ChartPanel cpMargin = new org.jfree.chart.ChartPanel(pieChartMargin);
                    panelPieChartMarginKeuntungan.setLayout(new java.awt.BorderLayout());
                    panelPieChartMarginKeuntungan.add(cpMargin, java.awt.BorderLayout.CENTER);

                    // ----------------------------------------------------------------
                    // RENDER GRAFIK 2: LINE CHART INCOME VS EXPENSE TREN
                    // ----------------------------------------------------------------
                    org.jfree.chart.JFreeChart lineChart = org.jfree.chart.ChartFactory.createLineChart(null, "Tanggal", "Rupiah", datasetIE, org.jfree.chart.plot.PlotOrientation.VERTICAL, true, true, false);
                    lineChart.setBackgroundPaint(java.awt.Color.WHITE);
                    
                    org.jfree.chart.plot.CategoryPlot plotIE = lineChart.getCategoryPlot();
                    plotIE.setBackgroundPaint(java.awt.Color.WHITE);
                    plotIE.setRangeGridlinePaint(new java.awt.Color(230, 230, 230));
                    plotIE.setDomainGridlinePaint(new java.awt.Color(230, 230, 230));

                    org.jfree.chart.renderer.category.LineAndShapeRenderer rendererIE = new org.jfree.chart.renderer.category.LineAndShapeRenderer();
                    rendererIE.setSeriesPaint(0, colorGreen);
                    rendererIE.setSeriesStroke(0, new java.awt.BasicStroke(3.0f));
                    rendererIE.setSeriesPaint(1, colorRed);
                    rendererIE.setSeriesStroke(1, new java.awt.BasicStroke(3.0f));
                    rendererIE.setDefaultShapesVisible(true);
                    plotIE.setRenderer(rendererIE);

                    org.jfree.chart.ChartPanel cpIE = new org.jfree.chart.ChartPanel(lineChart);
                    panelChartIncomeVsExpense.setLayout(new java.awt.BorderLayout());
                    panelChartIncomeVsExpense.add(cpIE, java.awt.BorderLayout.CENTER);

                    // ----------------------------------------------------------------
                    // RENDER GRAFIK 3: HORIZONTAL BAR CHART OMZET KASIR
                    // ----------------------------------------------------------------
                    org.jfree.chart.JFreeChart barChart = org.jfree.chart.ChartFactory.createBarChart(null, "Staf Kasir", "Total Pendapatan", datasetKasir, org.jfree.chart.plot.PlotOrientation.HORIZONTAL, false, true, false);
                    barChart.setBackgroundPaint(java.awt.Color.WHITE);
                    
                    org.jfree.chart.plot.CategoryPlot plotKasir = barChart.getCategoryPlot();
                    plotKasir.setBackgroundPaint(java.awt.Color.WHITE);
                    plotKasir.setRangeGridlinePaint(new java.awt.Color(230, 230, 230));

                    org.jfree.chart.renderer.category.BarRenderer rendererKasir = (org.jfree.chart.renderer.category.BarRenderer) plotKasir.getRenderer();
                    rendererKasir.setSeriesPaint(0, new java.awt.Color(52, 152, 219)); // Flat Blue
                    rendererKasir.setItemMargin(0.1);

                    org.jfree.chart.ChartPanel cpKasir = new org.jfree.chart.ChartPanel(barChart);
                    chartPenjualanKasirBulanIni.setLayout(new java.awt.BorderLayout());
                    chartPenjualanKasirBulanIni.add(cpKasir, java.awt.BorderLayout.CENTER);

                    // ----------------------------------------------------------------
                    // RENDER GRAFIK 4: PIE CHART METODE PEMBAYARAN FAVOURITE
                    // ----------------------------------------------------------------
                    org.jfree.chart.JFreeChart donutMetode = org.jfree.chart.ChartFactory.createPieChart(null, datasetMetode, true, true, false);
                    donutMetode.setBackgroundPaint(java.awt.Color.WHITE);
                    
                    org.jfree.chart.plot.PiePlot<String> plotMetode = (org.jfree.chart.plot.PiePlot<String>) donutMetode.getPlot();
                    plotMetode.setOutlineVisible(false);
                    plotMetode.setBackgroundPaint(java.awt.Color.WHITE);
                    plotMetode.setShadowPaint(null);
                    plotMetode.setLabelGenerator(new org.jfree.chart.labels.StandardPieSectionLabelGenerator("{0} ({2})"));
                    plotMetode.setLabelBackgroundPaint(new java.awt.Color(248, 249, 250));

                    plotMetode.setSectionPaint("TUNAI", colorGreen);
                    plotMetode.setSectionPaint("QRIS", new java.awt.Color(52, 152, 219));
                    plotMetode.setSectionPaint("TRANSFER", new java.awt.Color(230, 126, 34));

                    org.jfree.chart.ChartPanel cpMetode = new org.jfree.chart.ChartPanel(donutMetode);
                    panelChartMetodePembayaranTren.setLayout(new java.awt.BorderLayout());
                    panelChartMetodePembayaranTren.add(cpMetode, java.awt.BorderLayout.CENTER);
                }
                finally 
                {
                    // Refresh rendering tata letak grafis JComponent Swing
                    panelPieChartMarginKeuntungan.revalidate();
                    panelPieChartMarginKeuntungan.repaint();
                    panelChartIncomeVsExpense.revalidate();
                    panelChartIncomeVsExpense.repaint();
                    chartPenjualanKasirBulanIni.revalidate();
                    chartPenjualanKasirBulanIni.repaint();
                    panelChartMetodePembayaranTren.revalidate();
                    panelChartMetodePembayaranTren.repaint();
                    
                    // GARANSI VISUAL: Kursor mouse wajib dikembalikan ke mode default dalam kondisi apa pun
                    this.setCursor(java.awt.Cursor.getDefaultCursor());
                }
            });
        }).start();
    }
    
    public void setupLaporanPembelianFrame() {
        // Set cursor loading untuk memberikan feedback visual ke user
        this.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));

        // 1. Reset UI & Inisialisasi State
        labelTotalPengeluaranBulanIni.setText("Rp 0");
        labelTotalTransaksiRestok.setText("0");
        labelSupplierUtama.setText("-");
        labelBahanPalingBanyakDibeli.setText("-");

        javax.swing.table.DefaultTableModel modelLog = (javax.swing.table.DefaultTableModel) tableLogPembelian.getModel();
        modelLog.setRowCount(0);

        javax.swing.table.DefaultTableModel modelDetail = (javax.swing.table.DefaultTableModel) tableDetailItemPembelian.getModel();
        modelDetail.setRowCount(0);

        // Format tanggal untuk tampilan tabel
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm");

        // Dataset Visualisasi
        org.jfree.data.category.DefaultCategoryDataset areaDataset = new org.jfree.data.category.DefaultCategoryDataset();
        org.jfree.data.general.DefaultPieDataset<String> pieDataset = new org.jfree.data.general.DefaultPieDataset<>();

        try (java.sql.Connection conn = DatabaseConfig.getConnection()) {
            if (conn == null) throw new java.sql.SQLException("Koneksi database tidak tersedia.");

            // QUERY A: Ringkasan Statistik
            String sqlSummary = "SELECT " +
                                "IFNULL(SUM(total_beli), 0) AS pengeluaran, " +
                                "COUNT(id_pembelian) AS total_trx, " +
                                "(SELECT s.nama_supplier FROM pembelian_bahan pb JOIN supplier s ON pb.id_supplier = s.id_supplier " +
                                " GROUP BY s.id_supplier ORDER BY SUM(pb.total_beli) DESC LIMIT 1) AS top_vendor, " +
                                "(SELECT b.nama_bahan FROM detail_pembelian dp JOIN bahan b ON dp.id_bahan = b.id_bahan " +
                                " GROUP BY b.id_bahan ORDER BY SUM(dp.jumlah) DESC LIMIT 1) AS top_bahan " +
                                "FROM pembelian_bahan WHERE MONTH(tanggal_pembelian) = MONTH(CURRENT_DATE) AND YEAR(tanggal_pembelian) = YEAR(CURRENT_DATE)";

            try (java.sql.PreparedStatement ps = conn.prepareStatement(sqlSummary);
                java.sql.ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    labelTotalPengeluaranBulanIni.setText(CurrencyHelper.formatRupiah(rs.getDouble("pengeluaran")));
                    labelTotalTransaksiRestok.setText(String.valueOf(rs.getInt("total_trx")));
                    labelSupplierUtama.setText(rs.getString("top_vendor") != null ? rs.getString("top_vendor") : "-");
                    labelBahanPalingBanyakDibeli.setText(rs.getString("top_bahan") != null ? rs.getString("top_bahan") : "-");
                }
            }

            // QUERY B: Log Pembelian (Master)
            String sqlLog = "SELECT p.id_pembelian, s.nama_supplier, u.nama_user, p.tanggal_pembelian, p.total_beli " +
                            "FROM pembelian_bahan p " +
                            "JOIN supplier s ON p.id_supplier = s.id_supplier " +
                            "JOIN user u ON p.id_user = u.id_user " +
                            "ORDER BY p.tanggal_pembelian DESC LIMIT 100";

            try (java.sql.PreparedStatement ps = conn.prepareStatement(sqlLog);
                java.sql.ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    modelLog.addRow(new Object[] {
                        rs.getString("id_pembelian"),
                        rs.getString("nama_user"),
                        rs.getString("nama_supplier"),
                        sdf.format(rs.getTimestamp("tanggal_pembelian")), // Format tanggal rapi
                        CurrencyHelper.formatRupiah(rs.getDouble("total_beli"))
                    });
                }
            }

            // QUERY C & D: Data Grafik (Tren & Supplier)
            // [Optimasi: Anda bisa menggabungkan logika query jika dataset terlalu besar]
            
            // Tren Pengeluaran (Area Chart)
            String sqlArea = "SELECT WEEK(tanggal_pembelian) as minggu, SUM(total_beli) as total " +
                            "FROM pembelian_bahan WHERE MONTH(tanggal_pembelian) = MONTH(CURRENT_DATE) " +
                            "GROUP BY minggu ORDER BY minggu ASC";
            try (java.sql.PreparedStatement ps = conn.prepareStatement(sqlArea);
                java.sql.ResultSet rs = ps.executeQuery()) {
                int weekCounter = 1;
                while (rs.next()) {
                    areaDataset.addValue(rs.getDouble("total"), "Pengeluaran", "Mgg " + weekCounter++);
                }
            }

            // Pengeluaran per Supplier (Pie Chart)
            String sqlPie = "SELECT s.nama_supplier, SUM(p.total_beli) as total " +
                            "FROM pembelian_bahan p JOIN supplier s ON p.id_supplier = s.id_supplier " +
                            "GROUP BY s.nama_supplier";
            try (java.sql.PreparedStatement ps = conn.prepareStatement(sqlPie);
                java.sql.ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    pieDataset.setValue(rs.getString("nama_supplier"), rs.getDouble("total"));
                }
            }

            // Render Visualisasi
            // 1. Area Chart
            org.jfree.chart.JFreeChart areaChart = org.jfree.chart.ChartFactory.createAreaChart(null, "Minggu", "Rp", areaDataset, org.jfree.chart.plot.PlotOrientation.VERTICAL, false, true, false);
            org.jfree.chart.ChartPanel cpArea = new org.jfree.chart.ChartPanel(areaChart);
            panelChartTrenPengeluaran.removeAll();
            panelChartTrenPengeluaran.setLayout(new java.awt.BorderLayout());
            panelChartTrenPengeluaran.add(cpArea, java.awt.BorderLayout.CENTER);

            // 2. Pie Chart
            org.jfree.chart.JFreeChart pieChart = org.jfree.chart.ChartFactory.createPieChart(null, pieDataset, true, true, false);
            org.jfree.chart.ChartPanel cpPie = new org.jfree.chart.ChartPanel(pieChart);
            panelChartPengeluaranPersupplier.removeAll();
            panelChartPengeluaranPersupplier.setLayout(new java.awt.BorderLayout());
            panelChartPengeluaranPersupplier.add(cpPie, java.awt.BorderLayout.CENTER);

        } catch (java.sql.SQLException e) {
            System.err.println("[Critical Error] Laporan Pembelian: " + e.getMessage());
            javax.swing.JOptionPane.showMessageDialog(this, "Gagal memuat data laporan: " + e.getMessage());
        } finally {
            // Refresh UI
            panelChartTrenPengeluaran.revalidate();
            panelChartTrenPengeluaran.repaint();
            panelChartPengeluaranPersupplier.revalidate();
            panelChartPengeluaranPersupplier.repaint();
            this.setCursor(java.awt.Cursor.getDefaultCursor());
        }
    }
    
    public void setupLaporanInventarisFrame()
    {
        // ========================================================================
        // 1. INITIALIZATION & UX PROTECTIVE STATE
        // ========================================================================
        // Ubah kursor menjadi loading untuk memberikan sinyal visual yang responsif
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        DefaultTableModel modelRealTime = (DefaultTableModel) tableLaporanInventarisRealTime.getModel(); 
        DefaultTableModel modelMasuk = (DefaultTableModel) tableRiwayatStokMasuk.getModel();
        DefaultTableModel modelKeluar = (DefaultTableModel) tableRiwayatStokKeluar.getModel();
        
        // Reset seluruh model JTable secara atomic sebelum proses background threading dimulai
        modelRealTime.setRowCount(0);
        modelMasuk.setRowCount(0);
        modelKeluar.setRowCount(0);
        
        panelChartLaporan5StokRendah.removeAll();
        panelChartLaporanKomposisiSatuan.removeAll();

        // Set nilai default aman pada UI komponen teks
        labelLaporanTotalJenisBahan.setText("0 Items");
        labelLaporanBahanStokKritis.setText("0 Items");
        labelLaporanTotalNilaiAset.setText("Rp 0");
        labelLaporanBahanCepatHabis.setText("-");

        // ========================================================================
        // 2. BACKGROUND THREAD PROCESSING LAYER (Mencegah Aplikasi Hang)
        // ========================================================================
        // Memisahkan query database dari EDT agar antarmuka grafis tetap smooth
        new Thread(() -> 
        {
            // Penampung data dinamis hasil ekstraksi database
            int totalJenis = 0;
            int stokKritis = 0;
            double nilaiAset = 0.0;
            String bahanLaris = "Belum Ada Data";
            String firstIdBahan = ""; // Solusi penangkap ID Bahan otomatis untuk seeding riwayat

            // Definisikan kumpulan SQL Queries teroptimasi
            String sqlSummary = "SELECT " +
                                "(SELECT COUNT(*) FROM bahan) AS total_jenis, " +
                                "(SELECT COUNT(*) FROM bahan WHERE stok < 5) AS stok_kritis, " +
                                "(SELECT SUM(b.stok * COALESCE((SELECT dp.harga_beli FROM detail_pembelian dp WHERE dp.id_bahan = b.id_bahan ORDER BY dp.id_detail_pembelian DESC LIMIT 1), 0)) FROM bahan b) AS nilai_aset, " +
                                "(SELECT b.nama_bahan FROM resep r JOIN bahan b ON r.id_bahan = b.id_bahan JOIN detail_transaksi dt ON r.id_menu = dt.id_menu GROUP BY b.id_bahan ORDER BY SUM(dt.jumlah * r.takaran) DESC LIMIT 1) AS paling_laris";

            String sqlBahan = "SELECT id_bahan, nama_bahan, stok, satuan FROM bahan ORDER BY stok ASC";
            String sqlBar = "SELECT nama_bahan, stok FROM bahan ORDER BY stok ASC LIMIT 5";
            String sqlPie = "SELECT satuan, COUNT(*) as jumlah FROM bahan GROUP BY satuan";
            
            String sqlStokMasuk = "SELECT p.tanggal_pembelian, s.nama_supplier, dp.jumlah, dp.harga_beli " +
                                "FROM detail_pembelian dp " +
                                "JOIN pembelian_bahan p ON dp.id_pembelian = p.id_pembelian " +
                                "JOIN supplier s ON p.id_supplier = s.id_supplier " +
                                "WHERE dp.id_bahan = ? ORDER BY p.tanggal_pembelian DESC";

            // PERBAIKAN: Menambahkan JOIN ke tabel bahan untuk mengambil nama_bahan
            String sqlStokKeluar = "SELECT t.tanggal, t.id_transaksi, b.nama_bahan, (dt.jumlah * r.takaran) AS total_pakai " +
                                "FROM detail_transaksi dt " +
                                "JOIN transaksi t ON dt.id_transaksi = t.id_transaksi " +
                                "JOIN resep r ON dt.id_menu = r.id_menu " +
                                "JOIN bahan b ON r.id_bahan = b.id_bahan " +
                                "WHERE r.id_bahan = ? ORDER BY t.tanggal DESC";

            // Kontainer dataset grafis JFreeChart
            DefaultCategoryDataset barDataset = new DefaultCategoryDataset();
            DefaultPieDataset<String> pieDataset = new DefaultPieDataset<>();

            // List pembantu mutasi data
            java.util.List<Object[]> listRealTimeData = new java.util.ArrayList<>();
            java.util.List<Object[]> listStokMasukData = new java.util.ArrayList<>();
            java.util.List<Object[]> listStokKeluarData = new java.util.ArrayList<>();

            try (Connection conn = DatabaseConfig.getConnection())
            {
                // A. PROSES EKSEKUSI KARTU RINGKASAN FINANSIAL/STOK
                try (PreparedStatement psSummary = conn.prepareStatement(sqlSummary);
                    ResultSet rsSummary = psSummary.executeQuery())
                {
                    if (rsSummary.next())
                    {
                        totalJenis = rsSummary.getInt("total_jenis");
                        stokKritis = rsSummary.getInt("stok_kritis");
                        nilaiAset = rsSummary.getDouble("nilai_aset");
                        String laris = rsSummary.getString("paling_laris");
                        if (laris != null) 
                        {
                            bahanLaris = laris;
                        }
                    }
                }

                // B. PROSES AMBiL DATA TABEL UTAMA (REAL-TIME INVENTARIS)
                try (PreparedStatement psBahan = conn.prepareStatement(sqlBahan);
                    ResultSet rsBahan = psBahan.executeQuery())
                {
                    boolean isFirstRow = true;
                    while (rsBahan.next())
                    {
                        String id = rsBahan.getString("id_bahan");
                        String nama = rsBahan.getString("nama_bahan");
                        double stok = rsBahan.getDouble("stok");
                        String satuan = rsBahan.getString("satuan");
                        
                        // Seeding otomatis: Ambil ID bahan pertama (stok terendah) untuk mengisi riwayat mutasi awal
                        if (isFirstRow)
                        {
                            firstIdBahan = id;
                            isFirstRow = false;
                        }

                        String status = "Aman";
                        if (stok <= 0) 
                        {
                            status = "Habis";
                        }
                        else if (stok < 10) 
                        {
                            status = "Kritis";
                        }
                        else if (stok < 25) 
                        {
                            status = "Menipis";
                        }

                        listRealTimeData.add(new Object[]{id, nama, stok, satuan, status});
                    }
                }

                // C. PROSES BUAT DATASET GRAFIK HORIZONTAL BAR (TOP 5 STOK TERENDAH)
                try (PreparedStatement psBar = conn.prepareStatement(sqlBar);
                    ResultSet rsBar = psBar.executeQuery())
                {
                    boolean hasBarData = false;
                    while (rsBar.next())
                    {
                        hasBarData = true;
                        barDataset.addValue(rsBar.getDouble("stok"), "Stok Fisik", rsBar.getString("nama_bahan"));
                    }
                    if (!hasBarData)
                    {
                        barDataset.addValue(0, "Stok Fisik", "N/A");
                    }
                }

                // D. PROSES BUAT DATASET GRAFIK PIE COMPOSITION
                try (PreparedStatement psPie = conn.prepareStatement(sqlPie);
                    ResultSet rsPie = psPie.executeQuery())
                {
                    boolean hasPieData = false;
                    while (rsPie.next())
                    {
                        hasPieData = true;
                        pieDataset.setValue(rsPie.getString("satuan"), rsPie.getInt("jumlah"));
                    }
                    if (!hasPieData)
                    {
                        pieDataset.setValue("N/A", 1);
                    }
                }

                // E. PROSES EVALUASI RIWAYAT MUTASI MENGGUNAKAN SEED ID PERTAMA
                if (!firstIdBahan.isEmpty())
                {
                    try (PreparedStatement psMasuk = conn.prepareStatement(sqlStokMasuk))
                    {
                        psMasuk.setString(1, firstIdBahan);
                        try (ResultSet rsMasuk = psMasuk.executeQuery())
                        {
                            while (rsMasuk.next())
                            {
                                listStokMasukData.add(new Object[]{
                                    rsMasuk.getTimestamp("tanggal_pembelian"),
                                    rsMasuk.getString("nama_supplier"),
                                    rsMasuk.getDouble("jumlah"),
                                    CurrencyHelper.formatRupiah(rsMasuk.getDouble("harga_beli"))
                                });
                            }
                        }
                    }

                    try (PreparedStatement psKeluar = conn.prepareStatement(sqlStokKeluar))
                    {
                        psKeluar.setString(1, firstIdBahan);
                        try (ResultSet rsKeluar = psKeluar.executeQuery())
                        {
                            while (rsKeluar.next())
                            {
                                // PERBAIKAN: Menyesuaikan array agar pas dengan kolom baru JTable:
                                // Index: 0 = Tanggal, 1 = ID Transaksi, 2 = Nama Bahan, 3 = Jumlah Digunakan, 4 = Status
                                listStokKeluarData.add(new Object[]{
                                    rsKeluar.getTimestamp("tanggal"),
                                    rsKeluar.getString("id_transaksi"),
                                    rsKeluar.getString("nama_bahan"),      // Data baru hasil JOIN
                                    rsKeluar.getDouble("total_pakai"),     // Jumlah Digunakan
                                    "Berkurang (Penjualan)"                // Status Mutasi
                                });
                            }
                        }
                    }
                }
            }
            catch (SQLException e) {
                System.err.println("[Critical Inventaris Core Error] Kegagalan I/O Database: " + e.getMessage());
            }

            // ========================================================================
            // 3. UI RENDERING LAYER (Kembali ke Event Dispatch Thread)
            // ========================================================================
            final int finalTotalJenis = totalJenis;
            final int finalStokKritis = stokKritis;
            final double finalNilaiAset = nilaiAset;
            final String finalBahanLaris = bahanLaris;

            javax.swing.SwingUtilities.invokeLater(() -> 
            {
                try
                {
                    // Inject nilai kartu ringkasan statistika
                    labelLaporanTotalJenisBahan.setText(finalTotalJenis + " Items");
                    labelLaporanBahanStokKritis.setText(finalStokKritis + " Items");
                    labelLaporanTotalNilaiAset.setText(CurrencyHelper.formatRupiah(finalNilaiAset));
                    labelLaporanBahanCepatHabis.setText(finalBahanLaris);

                    // Isi data baris tabel real-time
                    for (Object[] row : listRealTimeData) {
                        modelRealTime.addRow(row);
                    }

                    // Isi data baris tabel riwayat masuk
                    for (Object[] rowMasuk : listStokMasukData) {
                        modelMasuk.addRow(rowMasuk);
                    }
                    
                    // Isi data baris tabel riwayat keluar (Sudah sinkron dengan 5 kolom baru)
                    for (Object[] rowKeluar : listStokKeluarData) {
                        modelKeluar.addRow(rowKeluar);
                    }

                    // BUILD GRAFIK HORIZONTAL BAR
                    JFreeChart barChart = ChartFactory.createBarChart(null, "Nama Bahan", "Jumlah Satuan", barDataset, 
                            org.jfree.chart.plot.PlotOrientation.HORIZONTAL, false, true, false);
                    org.jfree.chart.plot.CategoryPlot plotBar = barChart.getCategoryPlot();
                    plotBar.setBackgroundPaint(Color.WHITE);
                    plotBar.setRangeGridlinePaint(Color.LIGHT_GRAY);
                    org.jfree.chart.renderer.category.BarRenderer rendererBar = (org.jfree.chart.renderer.category.BarRenderer) plotBar.getRenderer();
                    rendererBar.setSeriesPaint(0, new Color(230, 126, 34)); 
                    
                    org.jfree.chart.ChartPanel barPanel = new org.jfree.chart.ChartPanel(barChart);
                    panelChartLaporan5StokRendah.setLayout(new java.awt.BorderLayout());
                    panelChartLaporan5StokRendah.add(barPanel, java.awt.BorderLayout.CENTER);

                    // BUILD GRAFIK PIE COMPOSITION
                    JFreeChart pieChart = ChartFactory.createPieChart(null, pieDataset, true, true, false);
                    org.jfree.chart.plot.PiePlot<?> plotPie = (org.jfree.chart.plot.PiePlot<?>) pieChart.getPlot();
                    plotPie.setBackgroundPaint(Color.WHITE);
                    plotPie.setOutlineVisible(false);
                    plotPie.setShadowPaint(null); 
                    plotPie.setLabelGenerator(new org.jfree.chart.labels.StandardPieSectionLabelGenerator("{0} ({1} Item)"));
                    plotPie.setLabelBackgroundPaint(new Color(245, 245, 245));

                    org.jfree.chart.ChartPanel piePanel = new org.jfree.chart.ChartPanel(pieChart);
                    panelChartLaporanKomposisiSatuan.setLayout(new java.awt.BorderLayout());
                    panelChartLaporanKomposisiSatuan.add(piePanel, java.awt.BorderLayout.CENTER);
                }
                finally
                {
                    // GARANSI KEAMANAN KURSOR: Mutlak wajib dieksekusi dalam kondisi apa pun
                    panelChartLaporan5StokRendah.revalidate();
                    panelChartLaporan5StokRendah.repaint();
                    panelChartLaporanKomposisiSatuan.revalidate();
                    panelChartLaporanKomposisiSatuan.repaint();
                    this.setCursor(Cursor.getDefaultCursor());
                }
            });
        }).start();
    }
    
    public void setupLaporanPenjualanFrame() 
    {
        this.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));

        labelLaporanTotalOmzet.setText("Rp 0");
        labelLaporanTotalTransaksi.setText("0");
        labelLaporanMenuTerlaris.setText("-");
        labelLaporanRataRataTransaksi.setText("Rp 0");

        javax.swing.table.DefaultTableModel modelLog = (javax.swing.table.DefaultTableModel) tabelLaporanLogTransaksi.getModel();
        modelLog.setRowCount(0);
        
        javax.swing.table.DefaultTableModel modelDetail = (javax.swing.table.DefaultTableModel) tableLaporanDetailItem.getModel();
        modelDetail.setRowCount(0);

        org.jfree.data.category.DefaultCategoryDataset lineDataset = new org.jfree.data.category.DefaultCategoryDataset();
        org.jfree.data.general.DefaultPieDataset<String> pieDataset = new org.jfree.data.general.DefaultPieDataset<>();

        java.text.SimpleDateFormat dateFormat = new java.text.SimpleDateFormat("dd-MM-yyyy HH:mm:ss");

        try (java.sql.Connection conn = com.nasgor.pos.config.DatabaseConfig.getConnection()) 
        {
            if (conn == null) 
            {
                javax.swing.JOptionPane.showMessageDialog(this, "Koneksi database tidak tersedia.", "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
                return;
            }

            String sqlSummary = "SELECT " +
                                "IFNULL(SUM(total_harga), 0) AS omzet, " +
                                "COUNT(id_transaksi) AS total_trx, " +
                                "(SELECT m.nama_menu FROM detail_transaksi dt " +
                                " JOIN menu m ON dt.id_menu = m.id_menu " +
                                " JOIN transaksi tx ON dt.id_transaksi = tx.id_transaksi " +
                                " WHERE MONTH(tx.tanggal) = MONTH(CURRENT_DATE) AND YEAR(tx.tanggal) = YEAR(CURRENT_DATE) " +
                                " GROUP BY dt.id_menu ORDER BY SUM(dt.jumlah) DESC LIMIT 1) AS terlaris " +
                                "FROM transaksi WHERE MONTH(tanggal) = MONTH(CURRENT_DATE) AND YEAR(tanggal) = YEAR(CURRENT_DATE)";

            try (java.sql.PreparedStatement ps = conn.prepareStatement(sqlSummary);
                 java.sql.ResultSet rs = ps.executeQuery()) 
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

            String sqlLog = "SELECT t.id_transaksi, u.nama_user, t.tanggal, t.total_harga, t.metode_bayar " +
                            "FROM transaksi t " +
                            "JOIN user u ON t.id_user = u.id_user " +
                            "ORDER BY t.tanggal DESC LIMIT 100";

            try (java.sql.PreparedStatement ps = conn.prepareStatement(sqlLog);
                 java.sql.ResultSet rs = ps.executeQuery()) 
            {
                while (rs.next()) 
                {
                    java.sql.Timestamp timestamp = rs.getTimestamp("tanggal");
                    String tanggalFormatted = (timestamp != null) ? dateFormat.format(timestamp) : "-";

                    modelLog.addRow(new Object[] 
                    {
                        rs.getString("id_transaksi"),
                        rs.getString("nama_user"),
                        tanggalFormatted,
                        CurrencyHelper.formatRupiah(rs.getDouble("total_harga")),
                        rs.getString("metode_bayar")
                    });
                }
            }

            String sqlLine = "SELECT DATE(tanggal) as tgl, SUM(total_harga) as total " +
                             "FROM transaksi WHERE MONTH(tanggal) = MONTH(CURRENT_DATE) " +
                             "GROUP BY tgl ORDER BY tgl ASC";

            try (java.sql.PreparedStatement ps = conn.prepareStatement(sqlLine);
                 java.sql.ResultSet rs = ps.executeQuery()) 
            {
                boolean hasLineData = false;
                while (rs.next()) 
                {
                    lineDataset.addValue(rs.getDouble("total"), "Omzet", rs.getString("tgl"));
                    hasLineData = true;
                }
                if (!hasLineData) 
                {
                    lineDataset.addValue(0, "Omzet", "No Data");
                }
            }

            String sqlPie = "SELECT k.nama_kategori, SUM(dt.jumlah) as qty " +
                            "FROM detail_transaksi dt " +
                            "JOIN menu m ON dt.id_menu = m.id_menu " +
                            "JOIN kategori_menu k ON m.id_kategori = k.id_kategori " +
                            "JOIN transaksi t ON dt.id_transaksi = t.id_transaksi " +
                            "WHERE MONTH(t.tanggal) = MONTH(CURRENT_DATE) AND YEAR(t.tanggal) = YEAR(CURRENT_DATE) " +
                            "GROUP BY k.nama_kategori";

            try (java.sql.PreparedStatement ps = conn.prepareStatement(sqlPie);
                 java.sql.ResultSet rs = ps.executeQuery()) 
            {
                while (rs.next()) 
                {
                    pieDataset.setValue(rs.getString("nama_kategori"), rs.getDouble("qty"));
                }
            }

            org.jfree.chart.JFreeChart lineChart = org.jfree.chart.ChartFactory.createLineChart(null, "Hari", "Omzet", lineDataset, org.jfree.chart.plot.PlotOrientation.VERTICAL, false, true, false);
            lineChart.setBackgroundPaint(java.awt.Color.WHITE);
            
            org.jfree.chart.plot.CategoryPlot linePlot = lineChart.getCategoryPlot();
            linePlot.setBackgroundPaint(java.awt.Color.WHITE);
            linePlot.setDomainGridlinePaint(new java.awt.Color(240, 240, 240));
            linePlot.setRangeGridlinePaint(new java.awt.Color(240, 240, 240));
            
            org.jfree.chart.ChartPanel linePanel = new org.jfree.chart.ChartPanel(lineChart);
            paneLineChartTrenPenjualan.removeAll();
            paneLineChartTrenPenjualan.setLayout(new java.awt.BorderLayout());
            paneLineChartTrenPenjualan.add(linePanel, java.awt.BorderLayout.CENTER);
            paneLineChartTrenPenjualan.revalidate();
            paneLineChartTrenPenjualan.repaint();

            org.jfree.chart.JFreeChart pieChart = org.jfree.chart.ChartFactory.createPieChart(null, pieDataset, true, true, false);
            pieChart.setBackgroundPaint(java.awt.Color.WHITE);
            
            org.jfree.chart.plot.PiePlot<String> piePlot = (org.jfree.chart.plot.PiePlot<String>) pieChart.getPlot();
            piePlot.setBackgroundPaint(java.awt.Color.WHITE);
            piePlot.setOutlineVisible(false);
            
            org.jfree.chart.ChartPanel piePanel = new org.jfree.chart.ChartPanel(pieChart);
            panelPieChartKategoriTerlari.removeAll();
            panelPieChartKategoriTerlari.setLayout(new java.awt.BorderLayout());
            panelPieChartKategoriTerlari.add(piePanel, java.awt.BorderLayout.CENTER);
            panelPieChartKategoriTerlari.revalidate();
            panelPieChartKategoriTerlari.repaint();

        } 
        catch (java.sql.SQLException e) 
        {
            System.err.println("[Critical Error] Laporan Failure: " + e.getMessage());
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(this, "Gagal memuat data laporan keuangan secara lengkap:\n" + e.getMessage(), "Database Error", javax.swing.JOptionPane.ERROR_MESSAGE);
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
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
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
            this.setCursor(Cursor.getDefaultCursor());
        }
    }
    
    /**
     * Memuat data kategori menu ke dalam tabel secara real-time.
     * Menghitung jumlah menu per kategori menggunakan LEFT JOIN dan memperbarui 
     * label total kategori dalam satu iterasi tunggal.
     */
    public void setupMasterKategoriFrame() 
    { 
        javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) tableMasterKategori.getModel();
        if (model == null) 
        {
            return;
        }

        // 1. Inisialisasi UI & State Loading (Mencegah interaksi spam klik selama I/O)
        this.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));
        model.setRowCount(0);

        // Variabel akumulator untuk menghitung total kategori master
        int totalKategori = 0;

        // 2. Query SQL Dinamis (Menggunakan LEFT JOIN agar kategori tanpa menu tidak tereliminasi dari baris tabel)
        String sql = "SELECT k.id_kategori, k.nama_kategori, COUNT(m.id_menu) AS jumlah_menu " +
                    "FROM kategori_menu k " +
                    "LEFT JOIN menu m ON k.id_kategori = m.id_kategori " +
                    "GROUP BY k.id_kategori, k.nama_kategori " +
                    "ORDER BY k.id_kategori ASC";

        try (java.sql.Connection conn = DatabaseConfig.getConnection();
             java.sql.PreparedStatement ps = conn.prepareStatement(sql);
             java.sql.ResultSet rs = ps.executeQuery())
        {
            java.text.DecimalFormat formatterAngka = new java.text.DecimalFormat("#,##0");

            while (rs.next())
            {
                totalKategori++; // Hitung akumulasi total seluruh kategori yang aktif
                
                String id = rs.getString("id_kategori");
                String nama = rs.getString("nama_kategori");
                int jumlahMenu = rs.getInt("jumlah_menu");

                // 3. Masukkan data ke JTable dengan format teks kolom yang informatif
                model.addRow(new Object[] 
                { 
                    id, 
                    nama, 
                    jumlahMenu + " Item Menu" // Visualisasi jumlah porsi menu per kategori
                });
            }

            // 4. Sinkronisasi Label Ringkasan Total Kategori secara Akurat & Real-Time
            labelTotalKategori.setText(formatterAngka.format(totalKategori) + " Kategori");
        }
        catch (java.sql.SQLException e)
        {
            System.err.println("[Database Error] Gagal memuat komponen master kategori: " + e.getMessage());
            javax.swing.JOptionPane.showMessageDialog(this, 
                "Gagal mengambil data kategori dari server database!\nDetail: " + e.getMessage(), 
                "Database Error", 
                javax.swing.JOptionPane.ERROR_MESSAGE);
        }
        finally
        {
            // 5. Kembalikan kondisi status kursor ke bentuk default semula
            this.setCursor(java.awt.Cursor.getDefaultCursor());
        }

        // Segarkan penampilan grafis komponen Frame secara bersih
        this.repaint();
    }
    /**
     * Memuat data menu ke tabel master dan memperbarui label ringkasan secara real-time.
     * Menghitung total menu, tersedia, habis, dan tanpa resep dalam satu kali iterasi data.
     */
    public void setupMasterMenuFrame() 
    {
        javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) tableMasterMenu.getModel();
        if (model == null) 
        {
            return;
        }

        // 1. Inisialisasi UI & State Loading (Mencegah interaksi spam klik selama proses I/O)
        this.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));
        model.setRowCount(0); // Reset baris data lama agar tidak terjadi duplikasi visual

        // Inisialisasi variabel akumulator statistik (Single Iteration Counter)
        int totalMenu = 0;
        int menuTersedia = 0;
        int menuHabis = 0;
        int menuTidakTersediaResep = 0;

        // 2. Query SQL Relasi Berantai Berbasis Indeks Aman (Menu -> Kategori -> Resep -> Bahan)
        String sql = "SELECT m.id_menu, m.nama_menu, m.harga, k.nama_kategori, " +
                     "  (SELECT COUNT(*) FROM resep r WHERE r.id_menu = m.id_menu) AS jml_resep, " +
                     "  (SELECT COUNT(*) FROM resep r JOIN bahan b ON r.id_bahan = b.id_bahan " +
                     "   WHERE r.id_menu = m.id_menu AND b.stok < r.takaran) AS bahan_kurang " +
                     "FROM menu m " +
                     "JOIN kategori_menu k ON m.id_kategori = k.id_kategori " +
                     "ORDER BY m.id_menu ASC";

        try (java.sql.Connection conn = DatabaseConfig.getConnection();
             java.sql.PreparedStatement ps = conn.prepareStatement(sql);
             java.sql.ResultSet rs = ps.executeQuery()) 
        {
            java.text.DecimalFormat formatterAngka = new java.text.DecimalFormat("#,##0");

            while (rs.next()) {
                totalMenu++; // Hitung akumulasi total seluruh produk menu di database
                
                int jmlResep = rs.getInt("jml_resep");
                int bahanKurang = rs.getInt("bahan_kurang");
                
                // 3. Alur Klasifikasi 3 Status Operasional Utama Restoran
                String statusMenu = "Tidak Tersedia (Belum Ada Resep)"; // Default status jika belum ada resep
                if (jmlResep == 0) {
                    menuTidakTersediaResep++; // Menu belum diisi resepnya oleh Admin
                } else if (bahanKurang > 0) {
                    statusMenu = "Habis";     
                    menuHabis++;              // Resep ada tapi bahan baku di gudang menipis
                } else {
                    statusMenu = "Tersedia";  
                    menuTersedia++;           // Resep lengkap dan bahan baku mencukupi porsi ideal
                }

                // 4. Injeksi Baris Data Secara Presisi ke JTable Master Menu
                model.addRow(new Object[] {
                    rs.getString("id_menu"),
                    rs.getString("nama_menu"),
                    rs.getString("nama_kategori"), 
                    CurrencyHelper.formatRupiah(rs.getDouble("harga")), // Penyeragaman format mata uang rupiah
                    statusMenu
                });
            }

            // 5. Perbarui Teks Visual Seluruh Komponen Label Indikator Ringkasan (KPI Card)
            labelTotalMenu.setText(formatterAngka.format(totalMenu) + " Item");
            labelMenuTersedia.setText(formatterAngka.format(menuTersedia) + " Menu");
            labelMenuHabis.setText(formatterAngka.format(menuHabis) + " Menu");
            
            // Integrasi penuh labelMenuTanpaResep sesuai permintaan Anda
            labelMenuTanpaResep.setText(formatterAngka.format(menuTidakTersediaResep) + " Menu");

        } catch (java.sql.SQLException e) {
            System.err.println("[Critical Error] Master Menu gagal memuat data ke Frame: " + e.getMessage());
            e.printStackTrace();
            
            // Memberikan notifikasi visual darurat jika server basis data down/mati
            javax.swing.JOptionPane.showMessageDialog(this, 
                "Gagal memuat katalog master menu dari server!\nDetail Kesalahan: " + e.getMessage(), 
                "Database Error", 
                javax.swing.JOptionPane.ERROR_MESSAGE);
        } finally {
            // 6. Pastikan kondisi status kursor selalu dikembalikan ke bentuk default
            this.setCursor(java.awt.Cursor.getDefaultCursor());
        }

        // Segarkan penampilan grafis komponen Frame secara bersih
        this.repaint();
    }

/**
     * Memuat data seluruh komposisi resep ke dalam JTable secara real-time.
     * Menggabungkan data dari 3 tabel dan menghitung dua metrik sekaligus:
     * Total Menu Berresep (unik) dan Total Komposisi Bahan (baris data).
     */
    public void setupMasterResepFrame() 
    {
        javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) tableMasterResep.getModel();
        if (model == null) return;

        // 1. Proteksi UI & Reset Tabel
        this.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));
        model.setRowCount(0);

        int totalKomposisi = 0;
        // HashSet digunakan untuk mengeliminasi duplikasi nama menu secara otomatis
        java.util.HashSet<String> setMenuUnik = new java.util.HashSet<>();

        // 2. Query Relational Inner Join (Resep -> Menu -> Bahan)
        String sql = "SELECT r.id_resep, m.nama_menu, b.nama_bahan, r.takaran, b.satuan " +
                     "FROM resep r " +
                     "JOIN menu m ON r.id_menu = m.id_menu " +
                     "JOIN bahan b ON r.id_bahan = b.id_bahan " +
                     "ORDER BY m.nama_menu ASC, b.nama_bahan ASC";

        try (java.sql.Connection conn = DatabaseConfig.getConnection();
             java.sql.PreparedStatement ps = conn.prepareStatement(sql);
             java.sql.ResultSet rs = ps.executeQuery()) 
        {
            java.text.DecimalFormat formatterAngka = new java.text.DecimalFormat("#,##0.##");

            // 3. Iterasi Data & Pemrosesan Logika
            while (rs.next()) {
                totalKomposisi++;

                String idResep = rs.getString("id_resep");
                String namaMenu = rs.getString("nama_menu");
                String namaBahan = rs.getString("nama_bahan");
                double takaranNominal = rs.getDouble("takaran");
                String satuanBahan = rs.getString("satuan");

                // Rekam nama menu untuk menghitung jumlah total menu unik yang punya resep
                setMenuUnik.add(namaMenu);

                // Injeksi data ke JTable (Termasuk nomor urut di kolom pertama)
                model.addRow(new Object[] {
                    idResep,
                    namaMenu,
                    namaBahan,
                    formatterAngka.format(takaranNominal),
                    satuanBahan
                });
            }

            // 4. Sinkronisasi Dua Label Indikator Dashboard Secara Akurat
            labelTotalResep.setText(formatterAngka.format(setMenuUnik.size()) + " Menu Berresep");
            labelTotalKomposisi.setText(formatterAngka.format(totalKomposisi) + " Komposisi Bahan");

        } catch (java.sql.SQLException e) {
            System.err.println("[Master Resep Error]: " + e.getMessage());
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(this, 
                "Gagal mengambil data master resep dari server!\nDetail: " + e.getMessage(), 
                "Database Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        } finally {
            // 5. Kembalikan State Kursor ke Default
            this.setCursor(java.awt.Cursor.getDefaultCursor());
        }

        this.repaint();
    }
    public void setupMasterSupplierFrame() 
    {
        DefaultTableModel model = (DefaultTableModel) tableMasterSupplier.getModel();
        if (model == null) 
        {
            return;
        }

        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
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
            this.setCursor(Cursor.getDefaultCursor());
        }
    }

    public void setupMasterUserFrame()
    {
        DefaultTableModel model = (DefaultTableModel) tableMasterUser.getModel();
        if (model == null) 
        {
            return;
        }

        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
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
            this.setCursor(Cursor.getDefaultCursor());
        }
    }
    
    public void setupTransaksiPenjualanFrame() 
    {
        javax.swing.table.DefaultTableModel modelPilih = (javax.swing.table.DefaultTableModel) tablePilihMenu.getModel();
        javax.swing.table.DefaultTableModel modelOrder = (javax.swing.table.DefaultTableModel) tableProsesOrderan.getModel();
        
        modelPilih.setRowCount(0);
        modelOrder.setRowCount(0);

        java.awt.event.ItemListener[] itemListeners = comboKategoriMenu.getItemListeners();
        for (java.awt.event.ItemListener l : itemListeners) {
            comboKategoriMenu.removeItemListener(l);
        }

        comboKategoriMenu.removeAllItems();
        comboKategoriMenu.addItem("-- Semua Kategori --");

        try (java.sql.Connection conn = com.nasgor.pos.config.DatabaseConfig.getConnection()) {
            if (conn != null) {
                String sqlKategori = "SELECT nama_kategori FROM kategori_menu ORDER BY nama_kategori ASC";
                try (java.sql.PreparedStatement psK = conn.prepareStatement(sqlKategori);
                     java.sql.ResultSet rsK = psK.executeQuery()) {
                    while (rsK.next()) {
                        comboKategoriMenu.addItem(rsK.getString("nama_kategori"));
                    }
                }

                String sqlMenu = "SELECT m.id_menu, m.nama_menu, m.harga, k.nama_kategori, " +
                                 "  (SELECT COUNT(*) FROM resep r WHERE r.id_menu = m.id_menu) AS jml_resep, " +
                                 "  (SELECT COUNT(*) FROM resep r JOIN bahan b ON r.id_bahan = b.id_bahan " +
                                 "   WHERE r.id_menu = m.id_menu AND b.stok < r.takaran) AS bahan_kurang " +
                                 "FROM menu m " +
                                 "JOIN kategori_menu k ON m.id_kategori = k.id_kategori " +
                                 "ORDER BY m.id_menu ASC";

                try (java.sql.PreparedStatement psM = conn.prepareStatement(sqlMenu);
                     java.sql.ResultSet rsM = psM.executeQuery()) {
                    
                    boolean dataKosong = true;

                    while (rsM.next()) {
                        dataKosong = false;
                        int jmlResep = rsM.getInt("jml_resep");
                        int bahanKurang = rsM.getInt("bahan_kurang");
                        
                        String statusTersedia = "Tidak Tersedia (Belum Ada Resep)";
                        if (jmlResep > 0) {
                            statusTersedia = (bahanKurang == 0) ? "Tersedia" : "Habis";
                        }

                        modelPilih.addRow(new Object[] {
                            rsM.getString("id_menu"),
                            rsM.getString("nama_kategori"), 
                            rsM.getString("nama_menu"),
                            CurrencyHelper.formatRupiah(rsM.getDouble("harga")), 
                            statusTersedia
                        });
                    }

                    if (dataKosong) {
                        javax.swing.JOptionPane.showMessageDialog(this, 
                            "Katalog menu kosong. Periksa data master menu Anda!", 
                            "Peringatan Sistem", javax.swing.JOptionPane.WARNING_MESSAGE);
                    }
                }
            }
        } catch (java.sql.SQLException e) {
            System.err.println("[Critical Error] Gagal memuat frame transaksi penjualan: " + e.getMessage());
            e.printStackTrace();
        } finally {
            for (java.awt.event.ItemListener l : itemListeners) {
                comboKategoriMenu.addItemListener(l);
            }
        }
        
        this.repaint();
    }
    /** 
     * Melakukan setup awal untuk form transaksi pembelian bahan.
     * Melakukan reset UI, sinkronisasi data, dan inisialisasi komponen terkait.
     */
    public void setupTransaksiPembelianFrame() 
    {
        // ============================================================
        // 1. UI RESET & IDENTITAS TRANSAKSI
        // ============================================================
        labelRestockNoTransaksi.setText(IdGenerator.generatePembelianId());
        labelRestockNamaAdmin.setText(UserSession.getNamaLengkap()); 
        inputRestockTanggalPembelian.setText(LocalDate.now().toString());
        
        // Reset Input Fields (Harga disiapkan bersih untuk input manual)
        inputRestockHargaBeliSatuan.setText("Masukkan harga satuan...");
        inputRestockJumlah.setText("Masukkan jumlah satuan...");
        inputRestockSatuanBahan.setText("-");
        labelRestockTotalBayar.setText("Rp 0");

        // Reset Table Antrean (JTable)
        DefaultTableModel model = (DefaultTableModel) tableRestockTransaksi.getModel();
        model.setRowCount(0);

        // ============================================================
        // 2. SINKRONISASI DATA DATABASE (Optimized Batch Execution)
        // ============================================================
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        
        // Query Statistik menggunakan COALESCE mencegah NullPointerException jika data kosong
        String sqlStats = "SELECT " +
                        "(SELECT COUNT(*) FROM bahan WHERE stok < 5) AS total_kritis, " +
                        "(SELECT GROUP_CONCAT(nama_bahan SEPARATOR ', ') FROM bahan WHERE stok < 5) AS nama_kritis, " +
                        "(SELECT COALESCE(SUM(total_beli), 0) FROM pembelian_bahan " +
                        " WHERE MONTH(tanggal_pembelian) = MONTH(CURRENT_DATE) " +
                        " AND YEAR(tanggal_pembelian) = YEAR(CURRENT_DATE)) AS pengeluaran_bulan_ini, " +
                        "(SELECT COUNT(*) FROM supplier) AS jumlah_supplier";

        String sqlBahan = "SELECT nama_bahan FROM bahan ORDER BY nama_bahan ASC";
        String sqlSupplier = "SELECT nama_supplier FROM supplier ORDER BY nama_supplier ASC";

        // Menggabungkan statement dalam satu blok try-with-resources untuk mencegah memory leak
        try (Connection conn = DatabaseConfig.getConnection();
            PreparedStatement psStats = conn.prepareStatement(sqlStats);
            ResultSet rsStats = psStats.executeQuery();
            PreparedStatement psBahan = conn.prepareStatement(sqlBahan);
            ResultSet rsBahan = psBahan.executeQuery();
            PreparedStatement psSupplier = conn.prepareStatement(sqlSupplier);
            ResultSet rsSupplier = psSupplier.executeQuery()) 
        {
            // KELOMPOK 1: Load Data Statistik Ringkasan Dashboard Restock
            if (rsStats.next()) 
            {
                int totalKritis = rsStats.getInt("total_kritis");
                String daftarNamaKritis = rsStats.getString("nama_kritis");
                double pengeluaran = rsStats.getDouble("pengeluaran_bulan_ini");
                
                labelRestockDibawahMinimum.setText(String.valueOf(totalKritis));
                labelRestockDibawahMinimum.setToolTipText(totalKritis > 0 ? "Bahan kritis: " + daftarNamaKritis : "Stok aman.");
                labelRestockTotalPengeluaran.setText(CurrencyHelper.formatRupiah(pengeluaran));
                labelRestockSupplierAktif.setText(String.valueOf(rsStats.getInt("jumlah_supplier")));
            }

            // KELOMPOK 2: Populate ComboBox Komponen Bahan
            checkRestockPilihBahan.removeAllItems();

            checkRestockPilihBahan.addItem("--- Pilih Bahan ---"); // Placeholder default
            while (rsBahan.next()) 
            {
                checkRestockPilihBahan.addItem(rsBahan.getString("nama_bahan"));
            }

            // KELOMPOK 3: Populate ComboBox Komponen Supplier
            checkRestockSupplier.removeAllItems();
            checkRestockSupplier.addItem("--- Pilih Supplier ---"); // Placeholder default
            while (rsSupplier.next()) 
            {
                checkRestockSupplier.addItem(rsSupplier.getString("nama_supplier"));
            }
            
            // ============================================================
            // 3. INISIALISASI SATUAN (Bypass Harga Terakhir / Pure Manual Input)
            // ============================================================
            String selectedBahan = (String) checkRestockPilihBahan.getSelectedItem();
            if (selectedBahan != null) 
            {
                // Query disederhanakan murni hanya mengambil kolom satuan dari tabel bahan
                String sqlSatuan = "SELECT satuan FROM bahan WHERE nama_bahan = ?";
                
                try (PreparedStatement psSatuan = conn.prepareStatement(sqlSatuan))
                {
                    psSatuan.setString(1, selectedBahan);
                    
                    try (ResultSet rsSatuan = psSatuan.executeQuery())
                    {
                        if (rsSatuan.next())
                        {
                            inputRestockSatuanBahan.setText(rsSatuan.getString("satuan"));
                        }
                    }
                }
            }
        } 
        catch (SQLException e) 
        {
            System.err.println("[Database Error] Gagal melakukan inisialisasi form Restock: " + e.getMessage());
            JOptionPane.showMessageDialog(this, 
                "Gagal melakukan sinkronisasi data restock!\n" + e.getMessage(), 
                "Database Connectivity Error", 
                JOptionPane.ERROR_MESSAGE);
        }
        finally 
        {
            // Menjamin state cursor kembali normal meskipun terjadi SQL Exception
            this.setCursor(Cursor.getDefaultCursor());
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        jPanel67 = new javax.swing.JPanel();
        jLabel84 = new javax.swing.JLabel();
        jLabel86 = new javax.swing.JLabel();
        jLabel88 = new javax.swing.JLabel();
        labelUsername = new javax.swing.JLabel();
        buttonLogout = new javax.swing.JButton();
        labelUserRole = new javax.swing.JLabel();
        jLabel98 = new javax.swing.JLabel();
        jTabbedPane1 = new javax.swing.JTabbedPane();
        NavigasiDashboardAdmin = new javax.swing.JPanel();
        jPanel33 = new javax.swing.JPanel();
        jLabel99 = new javax.swing.JLabel();
        labelTotalPendapatanHariIni = new javax.swing.JLabel();
        jPanel68 = new javax.swing.JPanel();
        jLabel100 = new javax.swing.JLabel();
        labelTotalTransaksiSelesai = new javax.swing.JLabel();
        jPanel70 = new javax.swing.JPanel();
        jLabel101 = new javax.swing.JLabel();
        labelTotalBahanKritis = new javax.swing.JLabel();
        jPanel71 = new javax.swing.JPanel();
        jLabel102 = new javax.swing.JLabel();
        labelTotalMenuSiapJual = new javax.swing.JLabel();
        jPanel78 = new javax.swing.JPanel();
        jPanel73 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        panelBarChartGrafikTrenPenjualan7Hari = new javax.swing.JPanel();
        jPanel72 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        PanelPieChartGrafikMetodePembayaran = new javax.swing.JPanel();
        jLabel82 = new javax.swing.JLabel();
        jPanel81 = new javax.swing.JPanel();
        jLabel107 = new javax.swing.JLabel();
        jScrollPane18 = new javax.swing.JScrollPane();
        tableAktivitasTransaksiTerakhir = new javax.swing.JTable();
        jPanel82 = new javax.swing.JPanel();
        jLabel108 = new javax.swing.JLabel();
        jScrollPane20 = new javax.swing.JScrollPane();
        tablePeringatanStokBahan = new javax.swing.JTable();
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
        inputCariBahan = new javax.swing.JTextField();
        buttonClearCariBahan = new javax.swing.JButton();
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
        inputCariKategori = new javax.swing.JTextField();
        buttonClearCariKategori = new javax.swing.JButton();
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
        labelMenuHabis = new javax.swing.JLabel();
        jPanel28 = new javax.swing.JPanel();
        jScrollPane6 = new javax.swing.JScrollPane();
        tableMasterMenu = new javax.swing.JTable();
        buttonClearCariMenu = new javax.swing.JButton();
        inputCariMenu = new javax.swing.JTextField();
        jPanel2 = new javax.swing.JPanel();
        jLabel103 = new javax.swing.JLabel();
        labelMenuTanpaResep = new javax.swing.JLabel();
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
        buttonClearCariReset = new javax.swing.JButton();
        inputCariResep = new javax.swing.JTextField();
        jPanel20 = new javax.swing.JPanel();
        jLabel41 = new javax.swing.JLabel();
        labelTotalResep = new javax.swing.JLabel();
        jPanel21 = new javax.swing.JPanel();
        jLabel42 = new javax.swing.JLabel();
        labelTotalKomposisi = new javax.swing.JLabel();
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
        inputClearCariSupplier = new javax.swing.JButton();
        inputCariSupplier = new javax.swing.JTextField();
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
        buttonClearCariUsername = new javax.swing.JButton();
        inputCariUsername = new javax.swing.JTextField();
        NavigasiTransaksi = new javax.swing.JPanel();
        tabbedTransaksi = new javax.swing.JTabbedPane();
        KasirPanel = new javax.swing.JPanel();
        jPanel9 = new javax.swing.JPanel();
        jLabel15 = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        tablePilihMenu = new javax.swing.JTable();
        buttonPilihMenu = new javax.swing.JButton();
        inputSearchPilihMenu = new javax.swing.JTextField();
        buttonClearPilihMenu = new javax.swing.JButton();
        comboKategoriMenu = new javax.swing.JComboBox<>();
        ProsesOrderan = new javax.swing.JPanel();
        jLabel16 = new javax.swing.JLabel();
        buttonProsesKurangiJumlah = new javax.swing.JButton();
        buttonProsesTambahJumlah = new javax.swing.JButton();
        jLabel17 = new javax.swing.JLabel();
        jLabel18 = new javax.swing.JLabel();
        buttonKasirProsesPembayaran = new javax.swing.JButton();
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
        RestockPanel = new javax.swing.JPanel();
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
        buttonRestockHapusBahan = new javax.swing.JButton();
        NavigasiLaporan = new javax.swing.JPanel();
        tabbedLaporan = new javax.swing.JTabbedPane();
        LaporanPenjualan = new javax.swing.JPanel();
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
        inputCariLogTransaksi = new javax.swing.JTextField();
        buttonClearCariLogTransaksi = new javax.swing.JButton();
        jLabel73 = new javax.swing.JLabel();
        buttonCetakLaporanPenjualan = new javax.swing.JButton();
        LaporanStokInventaris = new javax.swing.JPanel();
        jPanel43 = new javax.swing.JPanel();
        jLabel12 = new javax.swing.JLabel();
        labelLaporanTotalJenisBahan = new javax.swing.JLabel();
        jPanel52 = new javax.swing.JPanel();
        jLabel14 = new javax.swing.JLabel();
        labelLaporanBahanStokKritis = new javax.swing.JLabel();
        jPanel53 = new javax.swing.JPanel();
        jLabel37 = new javax.swing.JLabel();
        labelLaporanTotalNilaiAset = new javax.swing.JLabel();
        jPanel54 = new javax.swing.JPanel();
        jLabel46 = new javax.swing.JLabel();
        labelLaporanBahanCepatHabis = new javax.swing.JLabel();
        jPanel7 = new javax.swing.JPanel();
        jLabel68 = new javax.swing.JLabel();
        jScrollPane11 = new javax.swing.JScrollPane();
        tableLaporanInventarisRealTime = new javax.swing.JTable();
        jPanel40 = new javax.swing.JPanel();
        jLabel69 = new javax.swing.JLabel();
        panelChartLaporan5StokRendah = new javax.swing.JPanel();
        jPanel41 = new javax.swing.JPanel();
        jLabel70 = new javax.swing.JLabel();
        panelChartLaporanKomposisiSatuan = new javax.swing.JPanel();
        jPanel42 = new javax.swing.JPanel();
        jLabel71 = new javax.swing.JLabel();
        jLabel72 = new javax.swing.JLabel();
        jScrollPane15 = new javax.swing.JScrollPane();
        tableRiwayatStokMasuk = new javax.swing.JTable();
        jScrollPane16 = new javax.swing.JScrollPane();
        tableRiwayatStokKeluar = new javax.swing.JTable();
        inputCariRiwayatStokMasuk = new javax.swing.JTextField();
        buttonClearCariRiwayatStokMasuk = new javax.swing.JButton();
        inputCariRiwayatStokKeluar = new javax.swing.JTextField();
        buttonClearCariRiwayatStokKeluar = new javax.swing.JButton();
        jLabel67 = new javax.swing.JLabel();
        buttonCetakLaporanInventaris = new javax.swing.JButton();
        LaporanPembelian = new javax.swing.JPanel();
        jPanel48 = new javax.swing.JPanel();
        jLabel44 = new javax.swing.JLabel();
        labelTotalPengeluaranBulanIni = new javax.swing.JLabel();
        jPanel49 = new javax.swing.JPanel();
        jLabel66 = new javax.swing.JLabel();
        labelTotalTransaksiRestok = new javax.swing.JLabel();
        jPanel50 = new javax.swing.JPanel();
        jLabel74 = new javax.swing.JLabel();
        labelSupplierUtama = new javax.swing.JLabel();
        jPanel51 = new javax.swing.JPanel();
        jLabel75 = new javax.swing.JLabel();
        labelBahanPalingBanyakDibeli = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jLabel19 = new javax.swing.JLabel();
        jPanel55 = new javax.swing.JPanel();
        jLabel76 = new javax.swing.JLabel();
        panelChartTrenPengeluaran = new javax.swing.JPanel();
        jPanel56 = new javax.swing.JPanel();
        jLabel77 = new javax.swing.JLabel();
        panelChartPengeluaranPersupplier = new javax.swing.JPanel();
        jPanel57 = new javax.swing.JPanel();
        jLabel78 = new javax.swing.JLabel();
        jScrollPane12 = new javax.swing.JScrollPane();
        tableLogPembelian = new javax.swing.JTable();
        inputCariLogPembelian = new javax.swing.JTextField();
        buttonClearCariLogPembelian = new javax.swing.JButton();
        jPanel58 = new javax.swing.JPanel();
        jLabel79 = new javax.swing.JLabel();
        jScrollPane17 = new javax.swing.JScrollPane();
        tableDetailItemPembelian = new javax.swing.JTable();
        buttonCetakLaporanPembelian = new javax.swing.JButton();
        LaporanAnalisisKeuangan = new javax.swing.JPanel();
        jLabel80 = new javax.swing.JLabel();
        jPanel59 = new javax.swing.JPanel();
        jLabel81 = new javax.swing.JLabel();
        labelTotalOmzetRevenue = new javax.swing.JLabel();
        jPanel60 = new javax.swing.JPanel();
        jLabel83 = new javax.swing.JLabel();
        labelTotalPengeluaranExpense = new javax.swing.JLabel();
        jPanel61 = new javax.swing.JPanel();
        jLabel85 = new javax.swing.JLabel();
        labelLabaKotorGrossProfit = new javax.swing.JLabel();
        jPanel62 = new javax.swing.JPanel();
        jLabel87 = new javax.swing.JLabel();
        panelPieChartMarginKeuntungan = new javax.swing.JPanel();
        jPanel63 = new javax.swing.JPanel();
        jLabel89 = new javax.swing.JLabel();
        panelChartIncomeVsExpense = new javax.swing.JPanel();
        jPanel64 = new javax.swing.JPanel();
        jLabel90 = new javax.swing.JLabel();
        jScrollPane13 = new javax.swing.JScrollPane();
        tableAnalisisHPPandProfitabilitas = new javax.swing.JTable();
        jPanel65 = new javax.swing.JPanel();
        jLabel91 = new javax.swing.JLabel();
        jScrollPane19 = new javax.swing.JScrollPane();
        tableBukuKasTerpadu = new javax.swing.JTable();
        inputCariBukuKas = new javax.swing.JTextField();
        buttonClearCariBukuKas = new javax.swing.JButton();
        jPanel66 = new javax.swing.JPanel();
        jLabel95 = new javax.swing.JLabel();
        chartPenjualanKasirBulanIni = new javax.swing.JPanel();
        panelChartMetodePembayaranTren = new javax.swing.JPanel();
        jLabel96 = new javax.swing.JLabel();
        jLabel97 = new javax.swing.JLabel();
        buttonCetakLaporanKeuangan = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new java.awt.GridBagLayout());

        jPanel67.setBackground(new java.awt.Color(192, 57, 43));
        jPanel67.setLayout(new java.awt.GridBagLayout());

        jLabel84.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/nasgor/pos/resources/icons/restaurant_24dp_E3E3E3_FILL0_wght400_GRAD0_opsz24.png"))); // NOI18N
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridheight = java.awt.GridBagConstraints.REMAINDER;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel67.add(jLabel84, gridBagConstraints);

        jLabel86.setBackground(new java.awt.Color(255, 255, 255));
        jLabel86.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel86.setForeground(new java.awt.Color(255, 255, 255));
        jLabel86.setText("NASI GORENG KATSU");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 0, 10);
        jPanel67.add(jLabel86, gridBagConstraints);

        jLabel88.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel88.setForeground(java.awt.Color.lightGray);
        jLabel88.setText("Point of Sale & Inventory Management System");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 10, 10, 10);
        jPanel67.add(jLabel88, gridBagConstraints);

        labelUsername.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        labelUsername.setForeground(new java.awt.Color(255, 255, 255));
        labelUsername.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        labelUsername.setText("Alee Wongka");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 4;
        gridBagConstraints.gridheight = java.awt.GridBagConstraints.RELATIVE;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.insets = new java.awt.Insets(10, 0, 0, 0);
        jPanel67.add(labelUsername, gridBagConstraints);

        buttonLogout.setBackground(new java.awt.Color(153, 0, 0));
        buttonLogout.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        buttonLogout.setText("Logout");
        buttonLogout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonLogoutActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 5;
        gridBagConstraints.gridheight = java.awt.GridBagConstraints.REMAINDER;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel67.add(buttonLogout, gridBagConstraints);

        labelUserRole.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        labelUserRole.setForeground(new java.awt.Color(255, 255, 255));
        labelUserRole.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        labelUserRole.setText("Role Admin");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 4;
        gridBagConstraints.gridheight = java.awt.GridBagConstraints.RELATIVE;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 10, 0);
        jPanel67.add(labelUserRole, gridBagConstraints);

        jLabel98.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel98.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel98.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/nasgor/pos/resources/icons/account_circle_24dp_E3E3E3_FILL0_wght400_GRAD0_opsz24.png"))); // NOI18N
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridheight = java.awt.GridBagConstraints.REMAINDER;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.insets = new java.awt.Insets(10, 0, 10, 10);
        jPanel67.add(jLabel98, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        getContentPane().add(jPanel67, gridBagConstraints);

        jTabbedPane1.setTabPlacement(javax.swing.JTabbedPane.LEFT);
        jTabbedPane1.setFocusable(false);
        jTabbedPane1.setPreferredSize(new java.awt.Dimension(800, 600));
        jTabbedPane1.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent evt) {
                jTabbedPane1StateChanged(evt);
            }
        });

        NavigasiDashboardAdmin.setLayout(new java.awt.GridBagLayout());

        jPanel33.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel33.setLayout(new java.awt.GridBagLayout());

        jLabel99.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel99.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel99.setText("TOTAL PENDAPATAN (HARI INI)");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel33.add(jLabel99, gridBagConstraints);

        labelTotalPendapatanHariIni.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        labelTotalPendapatanHariIni.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelTotalPendapatanHariIni.setText("999/999");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel33.add(labelTotalPendapatanHariIni, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        NavigasiDashboardAdmin.add(jPanel33, gridBagConstraints);

        jPanel68.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel68.setLayout(new java.awt.GridBagLayout());

        jLabel100.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel100.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel100.setText("TRANSAKSI SELESAI (HARI INI)");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel68.add(jLabel100, gridBagConstraints);

        labelTotalTransaksiSelesai.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        labelTotalTransaksiSelesai.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelTotalTransaksiSelesai.setText("999/999");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel68.add(labelTotalTransaksiSelesai, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        NavigasiDashboardAdmin.add(jPanel68, gridBagConstraints);

        jPanel70.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel70.setLayout(new java.awt.GridBagLayout());

        jLabel101.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel101.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel101.setText("BAHAN KRITIS (< 5 Kg/Pcs)");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel70.add(jLabel101, gridBagConstraints);

        labelTotalBahanKritis.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        labelTotalBahanKritis.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelTotalBahanKritis.setText("999/999");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel70.add(labelTotalBahanKritis, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        NavigasiDashboardAdmin.add(jPanel70, gridBagConstraints);

        jPanel71.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel71.setLayout(new java.awt.GridBagLayout());

        jLabel102.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel102.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel102.setText("MENU SIAP JUAL/TERSEDIA");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel71.add(jLabel102, gridBagConstraints);

        labelTotalMenuSiapJual.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        labelTotalMenuSiapJual.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelTotalMenuSiapJual.setText("999/999");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel71.add(labelTotalMenuSiapJual, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        NavigasiDashboardAdmin.add(jPanel71, gridBagConstraints);

        jPanel78.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel78.setLayout(new java.awt.GridBagLayout());

        jPanel73.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel73.setLayout(new java.awt.GridBagLayout());

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel6.setText("GRAFIK TREN PENJUALAN (7 HARI TERAKHIR)");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel73.add(jLabel6, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel73.add(panelBarChartGrafikTrenPenjualan7Hari, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel78.add(jPanel73, gridBagConstraints);

        jPanel72.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel72.setLayout(new java.awt.GridBagLayout());

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel5.setText("GRAFIK METODE PEMBAYARAN");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel72.add(jLabel5, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel72.add(PanelPieChartGrafikMetodePembayaran, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel78.add(jPanel72, gridBagConstraints);

        jLabel82.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel82.setText("Charts Analitik");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.gridwidth = java.awt.GridBagConstraints.REMAINDER;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel78.add(jLabel82, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.gridwidth = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        NavigasiDashboardAdmin.add(jPanel78, gridBagConstraints);

        jPanel81.setLayout(new java.awt.GridBagLayout());

        jLabel107.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel107.setText("Aktivitas Transaksi Terakhir ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel81.add(jLabel107, gridBagConstraints);

        tableAktivitasTransaksiTerakhir.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "ID Transaksi", "Nama Kasir", "Total Harga", "Metode Pembayaran", "Waktu Transaksi"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tableAktivitasTransaksiTerakhir.getTableHeader().setReorderingAllowed(false);
        jScrollPane18.setViewportView(tableAktivitasTransaksiTerakhir);
        if (tableAktivitasTransaksiTerakhir.getColumnModel().getColumnCount() > 0) {
            tableAktivitasTransaksiTerakhir.getColumnModel().getColumn(0).setResizable(false);
            tableAktivitasTransaksiTerakhir.getColumnModel().getColumn(1).setResizable(false);
            tableAktivitasTransaksiTerakhir.getColumnModel().getColumn(2).setResizable(false);
            tableAktivitasTransaksiTerakhir.getColumnModel().getColumn(3).setResizable(false);
            tableAktivitasTransaksiTerakhir.getColumnModel().getColumn(4).setResizable(false);
        }

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel81.add(jScrollPane18, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 3;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        NavigasiDashboardAdmin.add(jPanel81, gridBagConstraints);

        jPanel82.setLayout(new java.awt.GridBagLayout());

        jLabel108.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel108.setText("Peringatan Stok Bahan");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel82.add(jLabel108, gridBagConstraints);

        tablePeringatanStokBahan.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "ID Bahan", "Nama Bahan", "Stok Tersisa"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tablePeringatanStokBahan.getTableHeader().setReorderingAllowed(false);
        jScrollPane20.setViewportView(tablePeringatanStokBahan);
        if (tablePeringatanStokBahan.getColumnModel().getColumnCount() > 0) {
            tablePeringatanStokBahan.getColumnModel().getColumn(0).setResizable(false);
            tablePeringatanStokBahan.getColumnModel().getColumn(1).setResizable(false);
            tablePeringatanStokBahan.getColumnModel().getColumn(2).setResizable(false);
        }

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel82.add(jScrollPane20, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        NavigasiDashboardAdmin.add(jPanel82, gridBagConstraints);

        jTabbedPane1.addTab("Dashboard Admin", NavigasiDashboardAdmin);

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

        jLabel58.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel58.setText("MANAJEMEN BAHAN BAKU");
        jLabel58.setMaximumSize(new java.awt.Dimension(138, 32));
        jLabel58.setMinimumSize(new java.awt.Dimension(138, 32));
        jLabel58.setPreferredSize(new java.awt.Dimension(100, 50));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 0, 10);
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
        gridBagConstraints.insets = new java.awt.Insets(0, 10, 10, 10);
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
        jLabel60.setText("TOTAL BAHAN");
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
        gridBagConstraints.gridy = 1;
        gridBagConstraints.gridwidth = java.awt.GridBagConstraints.REMAINDER;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel39.add(jScrollPane10, gridBagConstraints);

        inputCariBahan.setForeground(java.awt.Color.gray);
        inputCariBahan.setText("Masukkan kata pencarian...");
        inputCariBahan.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                inputCariBahanFocusGained(evt);
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                inputCariBahanFocusLost(evt);
            }
        });
        inputCariBahan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                inputCariBahanKeyReleased(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.gridheight = java.awt.GridBagConstraints.RELATIVE;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 0.5;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel39.add(inputCariBahan, gridBagConstraints);

        buttonClearCariBahan.setText("Clear");
        buttonClearCariBahan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonClearCariBahanActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel39.add(buttonClearCariBahan, gridBagConstraints);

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

        jLabel20.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel20.setText("KATEGORI PRODUK");
        jLabel20.setMaximumSize(new java.awt.Dimension(138, 32));
        jLabel20.setMinimumSize(new java.awt.Dimension(138, 32));
        jLabel20.setPreferredSize(new java.awt.Dimension(100, 50));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 0, 10);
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
        gridBagConstraints.insets = new java.awt.Insets(0, 10, 10, 10);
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
        gridBagConstraints.gridy = 1;
        gridBagConstraints.gridwidth = java.awt.GridBagConstraints.REMAINDER;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel32.add(jScrollPane5, gridBagConstraints);

        inputCariKategori.setForeground(java.awt.Color.gray);
        inputCariKategori.setText("Masukkan kata pencarian...");
        inputCariKategori.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                inputCariKategoriFocusGained(evt);
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                inputCariKategoriFocusLost(evt);
            }
        });
        inputCariKategori.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                inputCariKategoriKeyReleased(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 0.5;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel32.add(inputCariKategori, gridBagConstraints);

        buttonClearCariKategori.setText("Clear");
        buttonClearCariKategori.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonClearCariKategoriActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel32.add(buttonClearCariKategori, gridBagConstraints);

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

        jLabel22.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel22.setText("DAFTAR MENU HIDANGAN");
        jLabel22.setMaximumSize(new java.awt.Dimension(138, 32));
        jLabel22.setMinimumSize(new java.awt.Dimension(138, 32));
        jLabel22.setPreferredSize(new java.awt.Dimension(100, 50));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 0, 10);
        jPanel23.add(jLabel22, gridBagConstraints);

        jLabel23.setText("Manajemen katalog produk, penyesuaian harga jual, dan pengaturan status ketersediaan menu.");
        jLabel23.setMaximumSize(new java.awt.Dimension(138, 32));
        jLabel23.setMinimumSize(new java.awt.Dimension(138, 32));
        jLabel23.setPreferredSize(new java.awt.Dimension(100, 50));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 10, 10, 10);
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
        jLabel49.setText("MENU HABIS");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel27.add(jLabel49, gridBagConstraints);

        labelMenuHabis.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        labelMenuHabis.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelMenuHabis.setText("999");
        labelMenuHabis.setToolTipText("");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel27.add(labelMenuHabis, gridBagConstraints);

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
        gridBagConstraints.gridy = 1;
        gridBagConstraints.gridwidth = java.awt.GridBagConstraints.REMAINDER;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel28.add(jScrollPane6, gridBagConstraints);

        buttonClearCariMenu.setText("Clear");
        buttonClearCariMenu.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonClearCariMenuActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel28.add(buttonClearCariMenu, gridBagConstraints);

        inputCariMenu.setForeground(java.awt.Color.gray);
        inputCariMenu.setText("Masukkan kata pencarian...");
        inputCariMenu.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                inputCariMenuFocusGained(evt);
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                inputCariMenuFocusLost(evt);
            }
        });
        inputCariMenu.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                inputCariMenuKeyReleased(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 0.5;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel28.add(inputCariMenu, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        MenuPanel.add(jPanel28, gridBagConstraints);

        jPanel2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel2.setLayout(new java.awt.GridBagLayout());

        jLabel103.setFont(new java.awt.Font("Times New Roman", 1, 12)); // NOI18N
        jLabel103.setText("MENU TANPA RESEP");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel2.add(jLabel103, gridBagConstraints);

        labelMenuTanpaResep.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        labelMenuTanpaResep.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelMenuTanpaResep.setText("999");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel2.add(labelMenuTanpaResep, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        MenuPanel.add(jPanel2, gridBagConstraints);

        tabbedMaster.addTab("Menu", MenuPanel);

        ResepPanel.setLayout(new java.awt.GridBagLayout());

        jPanel18.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel18.setLayout(new java.awt.GridBagLayout());

        jLabel39.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel39.setText("FORMULA & RESEP MASAKAN");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 0, 10);
        jPanel18.add(jLabel39, gridBagConstraints);

        jLabel40.setText("Definisikan komposisi bahan baku per menu untuk mendukung sistem pemotongan stok otomatis.");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 10, 10, 10);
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
        gridBagConstraints.gridy = 1;
        gridBagConstraints.gridwidth = java.awt.GridBagConstraints.REMAINDER;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel19.add(jScrollPane9, gridBagConstraints);

        buttonClearCariReset.setText("Clear");
        buttonClearCariReset.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonClearCariResetActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel19.add(buttonClearCariReset, gridBagConstraints);

        inputCariResep.setForeground(java.awt.Color.gray);
        inputCariResep.setText("Masukkan kata pencarian...");
        inputCariResep.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                inputCariResepFocusGained(evt);
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                inputCariResepFocusLost(evt);
            }
        });
        inputCariResep.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                inputCariResepKeyReleased(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 0.5;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel19.add(inputCariResep, gridBagConstraints);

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
        jLabel42.setText("TOTAL KOMPOSISI");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel21.add(jLabel42, gridBagConstraints);

        labelTotalKomposisi.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        labelTotalKomposisi.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelTotalKomposisi.setText("999");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel21.add(labelTotalKomposisi, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        ResepPanel.add(jPanel21, gridBagConstraints);

        tabbedMaster.addTab("Resep", ResepPanel);

        SupplierPanel.setLayout(new java.awt.GridBagLayout());

        jPanel8.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel8.setLayout(new java.awt.GridBagLayout());

        jLabel25.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel25.setText("DATA MITRA SUPPLIER");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 0, 10);
        jPanel8.add(jLabel25, gridBagConstraints);

        jLabel26.setText("Kelola informasi kontak pemasok dan histori pengadaan bahan baku untuk menjaga rantai pasok.");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 10, 10, 10);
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
        gridBagConstraints.gridy = 1;
        gridBagConstraints.gridwidth = java.awt.GridBagConstraints.REMAINDER;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel12.add(jScrollPane7, gridBagConstraints);

        inputClearCariSupplier.setText("Clear");
        inputClearCariSupplier.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                inputClearCariSupplierActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel12.add(inputClearCariSupplier, gridBagConstraints);

        inputCariSupplier.setForeground(java.awt.Color.gray);
        inputCariSupplier.setText("Masukkan kata pencarian...");
        inputCariSupplier.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                inputCariSupplierFocusGained(evt);
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                inputCariSupplierFocusLost(evt);
            }
        });
        inputCariSupplier.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                inputCariSupplierKeyReleased(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 0.5;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel12.add(inputCariSupplier, gridBagConstraints);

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

        jLabel31.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel31.setText("MANAJEMEN PENGGUNA");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 0, 10);
        jPanel13.add(jLabel31, gridBagConstraints);

        jLabel32.setText("Pengaturan hak akses, akun operasional petugas kasir, dan kontrol keamanan sistem POS.");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 10, 10, 10);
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
        gridBagConstraints.gridy = 1;
        gridBagConstraints.gridwidth = java.awt.GridBagConstraints.REMAINDER;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel17.add(jScrollPane8, gridBagConstraints);

        buttonClearCariUsername.setText("Clear");
        buttonClearCariUsername.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonClearCariUsernameActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel17.add(buttonClearCariUsername, gridBagConstraints);

        inputCariUsername.setForeground(java.awt.Color.gray);
        inputCariUsername.setText("Masukkan kata pencarian...");
        inputCariUsername.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                inputCariUsernameFocusGained(evt);
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                inputCariUsernameFocusLost(evt);
            }
        });
        inputCariUsername.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                inputCariUsernameKeyReleased(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 0.5;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel17.add(inputCariUsername, gridBagConstraints);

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
        gridBagConstraints.gridy = 1;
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

        KasirPanel.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        KasirPanel.setLayout(new java.awt.GridBagLayout());

        jPanel9.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel9.setLayout(new java.awt.GridBagLayout());

        jLabel15.setFont(new java.awt.Font("Times New Roman", 1, 14)); // NOI18N
        jLabel15.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel15.setText("PILIH MENU");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridwidth = java.awt.GridBagConstraints.REMAINDER;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel9.add(jLabel15, gridBagConstraints);

        tablePilihMenu.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID Menu", "Kategori", "Nama Menu", "Harga", "Status"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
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
            tablePilihMenu.getColumnModel().getColumn(4).setResizable(false);
        }

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 3;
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
        gridBagConstraints.gridy = 4;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel9.add(buttonPilihMenu, gridBagConstraints);

        inputSearchPilihMenu.setText("Cari nama menu...");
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

        comboKategoriMenu.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        comboKategoriMenu.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                comboKategoriMenuItemStateChanged(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel9.add(comboKategoriMenu, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridwidth = java.awt.GridBagConstraints.RELATIVE;
        gridBagConstraints.gridheight = java.awt.GridBagConstraints.RELATIVE;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        KasirPanel.add(jPanel9, gridBagConstraints);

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

        buttonKasirProsesPembayaran.setText("Bayar");
        buttonKasirProsesPembayaran.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonKasirProsesPembayaranActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 6;
        gridBagConstraints.gridwidth = java.awt.GridBagConstraints.REMAINDER;
        gridBagConstraints.gridheight = java.awt.GridBagConstraints.RELATIVE;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        ProsesOrderan.add(buttonKasirProsesPembayaran, gridBagConstraints);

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
                "ID Menu", "Nama Menu", "Harga", "Jumlah", "Subtotal"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tableProsesOrderan.setFocusable(false);
        tableProsesOrderan.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tableProsesOrderan.getTableHeader().setResizingAllowed(false);
        tableProsesOrderan.getTableHeader().setReorderingAllowed(false);
        jScrollPane4.setViewportView(tableProsesOrderan);
        if (tableProsesOrderan.getColumnModel().getColumnCount() > 0) {
            tableProsesOrderan.getColumnModel().getColumn(1).setResizable(false);
            tableProsesOrderan.getColumnModel().getColumn(2).setResizable(false);
            tableProsesOrderan.getColumnModel().getColumn(3).setResizable(false);
            tableProsesOrderan.getColumnModel().getColumn(4).setResizable(false);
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
        KasirPanel.add(ProsesOrderan, gridBagConstraints);

        tabbedTransaksi.addTab("Kasir (Sales)", KasirPanel);

        RestockPanel.setLayout(new java.awt.GridBagLayout());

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
        RestockPanel.add(jPanel75, gridBagConstraints);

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
        RestockPanel.add(jPanel76, gridBagConstraints);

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
        RestockPanel.add(jPanel77, gridBagConstraints);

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
        RestockPanel.add(jPanel69, gridBagConstraints);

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
        checkRestockPilihBahan.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                checkRestockPilihBahanItemStateChanged(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel74.add(checkRestockPilihBahan, gridBagConstraints);

        inputRestockHargaBeliSatuan.setForeground(java.awt.Color.gray);
        inputRestockHargaBeliSatuan.setText("Masukkan harga...");
        inputRestockHargaBeliSatuan.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                inputRestockHargaBeliSatuanFocusGained(evt);
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                inputRestockHargaBeliSatuanFocusLost(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel74.add(inputRestockHargaBeliSatuan, gridBagConstraints);

        inputRestockJumlah.setForeground(java.awt.Color.gray);
        inputRestockJumlah.setText("Masukkan jumlah...");
        inputRestockJumlah.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                inputRestockJumlahFocusGained(evt);
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                inputRestockJumlahFocusLost(evt);
            }
        });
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

        buttonRestockHapusBahan.setText("Hapus Dari Table");
        buttonRestockHapusBahan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonRestockHapusBahanActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel74.add(buttonRestockHapusBahan, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = java.awt.GridBagConstraints.REMAINDER;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        RestockPanel.add(jPanel74, gridBagConstraints);

        tabbedTransaksi.addTab("Restock (Purchase)", RestockPanel);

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

        LaporanPenjualan.setLayout(new java.awt.GridBagLayout());

        jPanel44.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel44.setLayout(new java.awt.GridBagLayout());

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel1.setText("TOTAL OMZET (PENDAPATAN)");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel44.add(jLabel1, gridBagConstraints);

        labelLaporanTotalOmzet.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        labelLaporanTotalOmzet.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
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
        LaporanPenjualan.add(jPanel44, gridBagConstraints);

        jPanel45.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel45.setLayout(new java.awt.GridBagLayout());

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel2.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel2.setText("TOTAL TRANSAKSI");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel45.add(jLabel2, gridBagConstraints);

        labelLaporanTotalTransaksi.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        labelLaporanTotalTransaksi.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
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
        LaporanPenjualan.add(jPanel45, gridBagConstraints);

        jPanel46.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel46.setLayout(new java.awt.GridBagLayout());

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel3.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel3.setText("MENU TERLARIS");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel46.add(jLabel3, gridBagConstraints);

        labelLaporanMenuTerlaris.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        labelLaporanMenuTerlaris.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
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
        LaporanPenjualan.add(jPanel46, gridBagConstraints);

        jPanel47.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel47.setLayout(new java.awt.GridBagLayout());

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel4.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel4.setText("RATA-RATA TRANSAKSI (AOV)");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel47.add(jLabel4, gridBagConstraints);

        labelLaporanRataRataTransaksi.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        labelLaporanRataRataTransaksi.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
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
        LaporanPenjualan.add(jPanel47, gridBagConstraints);

        jPanel3.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel3.setLayout(new java.awt.GridBagLayout());

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel7.setText("VISUALISASI DATA");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridwidth = java.awt.GridBagConstraints.REMAINDER;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel3.add(jLabel7, gridBagConstraints);

        jPanel4.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel4.setLayout(new java.awt.GridBagLayout());

        jLabel8.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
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

        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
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
        LaporanPenjualan.add(jPanel3, gridBagConstraints);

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
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel6.add(jScrollPane1, gridBagConstraints);

        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel10.setText("Log Transaksi:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel6.add(jLabel10, gridBagConstraints);

        jLabel11.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel11.setText("Detail Items:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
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
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel6.add(jScrollPane2, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 4;
        gridBagConstraints.gridwidth = java.awt.GridBagConstraints.REMAINDER;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        LaporanPenjualan.add(jPanel6, gridBagConstraints);

        inputCariLogTransaksi.setForeground(java.awt.Color.gray);
        inputCariLogTransaksi.setText("Masukkan kata pencarian...");
        inputCariLogTransaksi.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                inputCariLogTransaksiFocusGained(evt);
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                inputCariLogTransaksiFocusLost(evt);
            }
        });
        inputCariLogTransaksi.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                inputCariLogTransaksiKeyReleased(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 0.5;
        gridBagConstraints.insets = new java.awt.Insets(0, 10, 0, 0);
        LaporanPenjualan.add(inputCariLogTransaksi, gridBagConstraints);

        buttonClearCariLogTransaksi.setText("Clear");
        buttonClearCariLogTransaksi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonClearCariLogTransaksiActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 3;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 10, 0, 0);
        LaporanPenjualan.add(buttonClearCariLogTransaksi, gridBagConstraints);

        jLabel73.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel73.setText("Laporan Penjualan");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        LaporanPenjualan.add(jLabel73, gridBagConstraints);

        buttonCetakLaporanPenjualan.setText("Cetak Laporan");
        buttonCetakLaporanPenjualan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonCetakLaporanPenjualanActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        LaporanPenjualan.add(buttonCetakLaporanPenjualan, gridBagConstraints);

        tabbedLaporan.addTab("Laporan Penjualan", LaporanPenjualan);

        LaporanStokInventaris.setLayout(new java.awt.GridBagLayout());

        jPanel43.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel43.setLayout(new java.awt.GridBagLayout());

        jLabel12.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel12.setText("TOTAL JENIS BAHAN");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel43.add(jLabel12, gridBagConstraints);

        labelLaporanTotalJenisBahan.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        labelLaporanTotalJenisBahan.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelLaporanTotalJenisBahan.setText("999");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel43.add(labelLaporanTotalJenisBahan, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        LaporanStokInventaris.add(jPanel43, gridBagConstraints);

        jPanel52.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel52.setLayout(new java.awt.GridBagLayout());

        jLabel14.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel14.setText("BAHAN STOK KRITIS");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel52.add(jLabel14, gridBagConstraints);

        labelLaporanBahanStokKritis.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        labelLaporanBahanStokKritis.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelLaporanBahanStokKritis.setText("999");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel52.add(labelLaporanBahanStokKritis, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        LaporanStokInventaris.add(jPanel52, gridBagConstraints);

        jPanel53.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel53.setLayout(new java.awt.GridBagLayout());

        jLabel37.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel37.setText("TOTAL NILAI ASET");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel53.add(jLabel37, gridBagConstraints);

        labelLaporanTotalNilaiAset.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        labelLaporanTotalNilaiAset.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelLaporanTotalNilaiAset.setText("999");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel53.add(labelLaporanTotalNilaiAset, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        LaporanStokInventaris.add(jPanel53, gridBagConstraints);

        jPanel54.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel54.setLayout(new java.awt.GridBagLayout());

        jLabel46.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel46.setText("BAHAN PALING CEPAT HABIS");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel54.add(jLabel46, gridBagConstraints);

        labelLaporanBahanCepatHabis.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        labelLaporanBahanCepatHabis.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelLaporanBahanCepatHabis.setText("999");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel54.add(labelLaporanBahanCepatHabis, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        LaporanStokInventaris.add(jPanel54, gridBagConstraints);

        jPanel7.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel7.setLayout(new java.awt.GridBagLayout());

        jLabel68.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel68.setText("Tabel Inventaris Real-Time");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel7.add(jLabel68, gridBagConstraints);

        tableLaporanInventarisRealTime.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "ID Bahan", "Nama Bahan", "Stok Saat Ini", "Satuan", "Status"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tableLaporanInventarisRealTime.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tableLaporanInventarisRealTime.getTableHeader().setReorderingAllowed(false);
        jScrollPane11.setViewportView(tableLaporanInventarisRealTime);
        if (tableLaporanInventarisRealTime.getColumnModel().getColumnCount() > 0) {
            tableLaporanInventarisRealTime.getColumnModel().getColumn(0).setResizable(false);
            tableLaporanInventarisRealTime.getColumnModel().getColumn(1).setResizable(false);
            tableLaporanInventarisRealTime.getColumnModel().getColumn(2).setResizable(false);
            tableLaporanInventarisRealTime.getColumnModel().getColumn(3).setResizable(false);
            tableLaporanInventarisRealTime.getColumnModel().getColumn(4).setResizable(false);
        }

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel7.add(jScrollPane11, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        LaporanStokInventaris.add(jPanel7, gridBagConstraints);

        jPanel40.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel40.setLayout(new java.awt.GridBagLayout());

        jLabel69.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel69.setText("Top 5 Stok Terendah");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel40.add(jLabel69, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel40.add(panelChartLaporan5StokRendah, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        LaporanStokInventaris.add(jPanel40, gridBagConstraints);

        jPanel41.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel41.setLayout(new java.awt.GridBagLayout());

        jLabel70.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel70.setText("Komposisi Inventaris Persatuan");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel41.add(jLabel70, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel41.add(panelChartLaporanKomposisiSatuan, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        LaporanStokInventaris.add(jPanel41, gridBagConstraints);

        jPanel42.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel42.setLayout(new java.awt.GridBagLayout());

        jLabel71.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel71.setText("Riwayat Stok Masuk");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 0;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel42.add(jLabel71, gridBagConstraints);

        jLabel72.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel72.setText("Riwayat Stok Keluar");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 0;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel42.add(jLabel72, gridBagConstraints);

        tableRiwayatStokMasuk.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Tanggal", "Supplier", "Jumlah", "Harga/takaran"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tableRiwayatStokMasuk.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tableRiwayatStokMasuk.getTableHeader().setReorderingAllowed(false);
        jScrollPane15.setViewportView(tableRiwayatStokMasuk);
        if (tableRiwayatStokMasuk.getColumnModel().getColumnCount() > 0) {
            tableRiwayatStokMasuk.getColumnModel().getColumn(0).setResizable(false);
            tableRiwayatStokMasuk.getColumnModel().getColumn(1).setResizable(false);
            tableRiwayatStokMasuk.getColumnModel().getColumn(2).setResizable(false);
            tableRiwayatStokMasuk.getColumnModel().getColumn(3).setResizable(false);
        }

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 3;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel42.add(jScrollPane15, gridBagConstraints);

        tableRiwayatStokKeluar.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Tanggal", "ID Transaksi", "Nama Bahan", "Jumlah Digunakan", "Status"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tableRiwayatStokKeluar.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tableRiwayatStokKeluar.getTableHeader().setReorderingAllowed(false);
        jScrollPane16.setViewportView(tableRiwayatStokKeluar);
        if (tableRiwayatStokKeluar.getColumnModel().getColumnCount() > 0) {
            tableRiwayatStokKeluar.getColumnModel().getColumn(0).setResizable(false);
            tableRiwayatStokKeluar.getColumnModel().getColumn(1).setResizable(false);
            tableRiwayatStokKeluar.getColumnModel().getColumn(2).setResizable(false);
            tableRiwayatStokKeluar.getColumnModel().getColumn(3).setResizable(false);
            tableRiwayatStokKeluar.getColumnModel().getColumn(4).setResizable(false);
        }

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 3;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel42.add(jScrollPane16, gridBagConstraints);

        inputCariRiwayatStokMasuk.setForeground(java.awt.Color.gray);
        inputCariRiwayatStokMasuk.setText("Masukkan kata pencarian...");
        inputCariRiwayatStokMasuk.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                inputCariRiwayatStokMasukFocusGained(evt);
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                inputCariRiwayatStokMasukFocusLost(evt);
            }
        });
        inputCariRiwayatStokMasuk.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                inputCariRiwayatStokMasukKeyReleased(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 0.5;
        gridBagConstraints.insets = new java.awt.Insets(0, 10, 0, 0);
        jPanel42.add(inputCariRiwayatStokMasuk, gridBagConstraints);

        buttonClearCariRiwayatStokMasuk.setText("Clear");
        buttonClearCariRiwayatStokMasuk.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonClearCariRiwayatStokMasukActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 2;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 10, 0, 0);
        jPanel42.add(buttonClearCariRiwayatStokMasuk, gridBagConstraints);

        inputCariRiwayatStokKeluar.setForeground(java.awt.Color.gray);
        inputCariRiwayatStokKeluar.setText("Masukkan kata pencarian...");
        inputCariRiwayatStokKeluar.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                inputCariRiwayatStokKeluarFocusGained(evt);
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                inputCariRiwayatStokKeluarFocusLost(evt);
            }
        });
        inputCariRiwayatStokKeluar.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                inputCariRiwayatStokKeluarKeyReleased(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 0.5;
        gridBagConstraints.insets = new java.awt.Insets(0, 10, 0, 0);
        jPanel42.add(inputCariRiwayatStokKeluar, gridBagConstraints);

        buttonClearCariRiwayatStokKeluar.setText("Clear");
        buttonClearCariRiwayatStokKeluar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonClearCariRiwayatStokKeluarActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 2;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 10, 0, 0);
        jPanel42.add(buttonClearCariRiwayatStokKeluar, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 3;
        gridBagConstraints.gridwidth = java.awt.GridBagConstraints.REMAINDER;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        LaporanStokInventaris.add(jPanel42, gridBagConstraints);

        jLabel67.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel67.setText("Inventori & Stok Report Dashboard");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 0;
        gridBagConstraints.gridwidth = java.awt.GridBagConstraints.RELATIVE;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        LaporanStokInventaris.add(jLabel67, gridBagConstraints);

        buttonCetakLaporanInventaris.setText("Cetak Laporan");
        buttonCetakLaporanInventaris.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonCetakLaporanInventarisActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        LaporanStokInventaris.add(buttonCetakLaporanInventaris, gridBagConstraints);

        tabbedLaporan.addTab("Laporan Stok & Inventaris", LaporanStokInventaris);

        LaporanPembelian.setLayout(new java.awt.GridBagLayout());

        jPanel48.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel48.setLayout(new java.awt.GridBagLayout());

        jLabel44.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel44.setText("TOTAL PENGELUARAN (BULAN INI)");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel48.add(jLabel44, gridBagConstraints);

        labelTotalPengeluaranBulanIni.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        labelTotalPengeluaranBulanIni.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelTotalPengeluaranBulanIni.setText("999");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel48.add(labelTotalPengeluaranBulanIni, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        LaporanPembelian.add(jPanel48, gridBagConstraints);

        jPanel49.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel49.setLayout(new java.awt.GridBagLayout());

        jLabel66.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel66.setText("TOTAL TRANSAKSI RESTOK");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel49.add(jLabel66, gridBagConstraints);

        labelTotalTransaksiRestok.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        labelTotalTransaksiRestok.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelTotalTransaksiRestok.setText("999");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel49.add(labelTotalTransaksiRestok, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        LaporanPembelian.add(jPanel49, gridBagConstraints);

        jPanel50.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel50.setLayout(new java.awt.GridBagLayout());

        jLabel74.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel74.setText("SUPPLIER UTAMA");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel50.add(jLabel74, gridBagConstraints);

        labelSupplierUtama.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        labelSupplierUtama.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelSupplierUtama.setText("999");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel50.add(labelSupplierUtama, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        LaporanPembelian.add(jPanel50, gridBagConstraints);

        jPanel51.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel51.setLayout(new java.awt.GridBagLayout());

        jLabel75.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel75.setText("BAHAN PALING BANYAK DIBELI");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel51.add(jLabel75, gridBagConstraints);

        labelBahanPalingBanyakDibeli.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        labelBahanPalingBanyakDibeli.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelBahanPalingBanyakDibeli.setText("999");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel51.add(labelBahanPalingBanyakDibeli, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        LaporanPembelian.add(jPanel51, gridBagConstraints);

        jLabel13.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel13.setText("Laporan Pembelian & Restok");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 0;
        gridBagConstraints.gridwidth = java.awt.GridBagConstraints.RELATIVE;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        LaporanPembelian.add(jLabel13, gridBagConstraints);

        jLabel19.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel19.setText("Visualisasi Grafik");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = java.awt.GridBagConstraints.REMAINDER;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        LaporanPembelian.add(jLabel19, gridBagConstraints);

        jPanel55.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel55.setLayout(new java.awt.GridBagLayout());

        jLabel76.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel76.setText("Tren Pengeluaran");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel55.add(jLabel76, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel55.add(panelChartTrenPengeluaran, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 3;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        LaporanPembelian.add(jPanel55, gridBagConstraints);

        jPanel56.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel56.setLayout(new java.awt.GridBagLayout());

        jLabel77.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel77.setText("Pengeluaran per Supplier");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel56.add(jLabel77, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel56.add(panelChartPengeluaranPersupplier, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        LaporanPembelian.add(jPanel56, gridBagConstraints);

        jPanel57.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel57.setLayout(new java.awt.GridBagLayout());

        jLabel78.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel78.setText("Log Pembelian");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel57.add(jLabel78, gridBagConstraints);

        tableLogPembelian.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "ID PEMBELIAN", "NAMA USER", "NAMA SUPPLIER", "TANGGAL PEMBELIAN", "TOTAL BELI"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tableLogPembelian.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tableLogPembelian.getTableHeader().setResizingAllowed(false);
        tableLogPembelian.getTableHeader().setReorderingAllowed(false);
        tableLogPembelian.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tableLogPembelianMouseClicked(evt);
            }
        });
        jScrollPane12.setViewportView(tableLogPembelian);
        if (tableLogPembelian.getColumnModel().getColumnCount() > 0) {
            tableLogPembelian.getColumnModel().getColumn(0).setResizable(false);
            tableLogPembelian.getColumnModel().getColumn(1).setResizable(false);
            tableLogPembelian.getColumnModel().getColumn(2).setResizable(false);
            tableLogPembelian.getColumnModel().getColumn(3).setResizable(false);
            tableLogPembelian.getColumnModel().getColumn(4).setResizable(false);
        }

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = java.awt.GridBagConstraints.REMAINDER;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel57.add(jScrollPane12, gridBagConstraints);

        inputCariLogPembelian.setForeground(java.awt.Color.gray);
        inputCariLogPembelian.setText("Masukkan kata pencarian...");
        inputCariLogPembelian.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                inputCariLogPembelianFocusGained(evt);
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                inputCariLogPembelianFocusLost(evt);
            }
        });
        inputCariLogPembelian.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                inputCariLogPembelianKeyReleased(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 0.5;
        gridBagConstraints.insets = new java.awt.Insets(0, 10, 0, 0);
        jPanel57.add(inputCariLogPembelian, gridBagConstraints);

        buttonClearCariLogPembelian.setText("Clear");
        buttonClearCariLogPembelian.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonClearCariLogPembelianActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 10, 0, 0);
        jPanel57.add(buttonClearCariLogPembelian, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 5;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        LaporanPembelian.add(jPanel57, gridBagConstraints);

        jPanel58.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel58.setLayout(new java.awt.GridBagLayout());

        jLabel79.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel79.setText("Detail Item Pembelian");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel58.add(jLabel79, gridBagConstraints);

        tableDetailItemPembelian.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "ID DETAIL PEMBELIAN", "ID PEMBELIAN", "NAMA BAHAN", "JUMLAH", "HARGA BELI", "SUBTOTAL"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tableDetailItemPembelian.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tableDetailItemPembelian.getTableHeader().setResizingAllowed(false);
        tableDetailItemPembelian.getTableHeader().setReorderingAllowed(false);
        jScrollPane17.setViewportView(tableDetailItemPembelian);
        if (tableDetailItemPembelian.getColumnModel().getColumnCount() > 0) {
            tableDetailItemPembelian.getColumnModel().getColumn(0).setResizable(false);
            tableDetailItemPembelian.getColumnModel().getColumn(1).setResizable(false);
            tableDetailItemPembelian.getColumnModel().getColumn(2).setResizable(false);
            tableDetailItemPembelian.getColumnModel().getColumn(3).setResizable(false);
            tableDetailItemPembelian.getColumnModel().getColumn(4).setResizable(false);
            tableDetailItemPembelian.getColumnModel().getColumn(5).setResizable(false);
        }

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel58.add(jScrollPane17, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        LaporanPembelian.add(jPanel58, gridBagConstraints);

        buttonCetakLaporanPembelian.setText("Cetak Laporan");
        buttonCetakLaporanPembelian.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonCetakLaporanPembelianActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        LaporanPembelian.add(buttonCetakLaporanPembelian, gridBagConstraints);

        tabbedLaporan.addTab("Laporan Pembelian", LaporanPembelian);

        LaporanAnalisisKeuangan.setLayout(new java.awt.GridBagLayout());

        jLabel80.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel80.setText("Financial Audit & Cash Flow Dashboard");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridwidth = java.awt.GridBagConstraints.RELATIVE;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        LaporanAnalisisKeuangan.add(jLabel80, gridBagConstraints);

        jPanel59.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel59.setLayout(new java.awt.GridBagLayout());

        jLabel81.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel81.setText("TOTAL OMZET (REVENUE)");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel59.add(jLabel81, gridBagConstraints);

        labelTotalOmzetRevenue.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        labelTotalOmzetRevenue.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelTotalOmzetRevenue.setText("999");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel59.add(labelTotalOmzetRevenue, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        LaporanAnalisisKeuangan.add(jPanel59, gridBagConstraints);

        jPanel60.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel60.setLayout(new java.awt.GridBagLayout());

        jLabel83.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel83.setText("TOTAL PENGELUARAN (EXPENSE)");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel60.add(jLabel83, gridBagConstraints);

        labelTotalPengeluaranExpense.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        labelTotalPengeluaranExpense.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelTotalPengeluaranExpense.setText("999");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel60.add(labelTotalPengeluaranExpense, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        LaporanAnalisisKeuangan.add(jPanel60, gridBagConstraints);

        jPanel61.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel61.setLayout(new java.awt.GridBagLayout());

        jLabel85.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel85.setText("LABA KOTOR (GROSS PROFIT)");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel61.add(jLabel85, gridBagConstraints);

        labelLabaKotorGrossProfit.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        labelLabaKotorGrossProfit.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelLabaKotorGrossProfit.setText("999");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel61.add(labelLabaKotorGrossProfit, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        LaporanAnalisisKeuangan.add(jPanel61, gridBagConstraints);

        jPanel62.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel62.setLayout(new java.awt.GridBagLayout());

        jLabel87.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel87.setText("MARGIN KEUNTUNGAN (%)");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel62.add(jLabel87, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel62.add(panelPieChartMarginKeuntungan, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        LaporanAnalisisKeuangan.add(jPanel62, gridBagConstraints);

        jPanel63.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel63.setLayout(new java.awt.GridBagLayout());

        jLabel89.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel89.setText("Income vs Expense (Harian)");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel63.add(jLabel89, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel63.add(panelChartIncomeVsExpense, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        LaporanAnalisisKeuangan.add(jPanel63, gridBagConstraints);

        jPanel64.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel64.setLayout(new java.awt.GridBagLayout());

        jLabel90.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel90.setText("Analisis HPP & Profitabilitas Menu");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel64.add(jLabel90, gridBagConstraints);

        tableAnalisisHPPandProfitabilitas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Nama Menu", "Estimasi HPP", "Harga", "Profit Margin (%)"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tableAnalisisHPPandProfitabilitas.getTableHeader().setResizingAllowed(false);
        tableAnalisisHPPandProfitabilitas.getTableHeader().setReorderingAllowed(false);
        jScrollPane13.setViewportView(tableAnalisisHPPandProfitabilitas);
        if (tableAnalisisHPPandProfitabilitas.getColumnModel().getColumnCount() > 0) {
            tableAnalisisHPPandProfitabilitas.getColumnModel().getColumn(0).setResizable(false);
            tableAnalisisHPPandProfitabilitas.getColumnModel().getColumn(1).setResizable(false);
            tableAnalisisHPPandProfitabilitas.getColumnModel().getColumn(2).setResizable(false);
            tableAnalisisHPPandProfitabilitas.getColumnModel().getColumn(3).setResizable(false);
        }

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel64.add(jScrollPane13, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        LaporanAnalisisKeuangan.add(jPanel64, gridBagConstraints);

        jPanel65.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel65.setLayout(new java.awt.GridBagLayout());

        jLabel91.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel91.setText("Buku Kas Terpadu (General Ledger)");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel65.add(jLabel91, gridBagConstraints);

        tableBukuKasTerpadu.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Tanggal", "Tipe", "Referensi ID", "Deskripsi", "Jumlah"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tableBukuKasTerpadu.getTableHeader().setResizingAllowed(false);
        tableBukuKasTerpadu.getTableHeader().setReorderingAllowed(false);
        jScrollPane19.setViewportView(tableBukuKasTerpadu);
        if (tableBukuKasTerpadu.getColumnModel().getColumnCount() > 0) {
            tableBukuKasTerpadu.getColumnModel().getColumn(0).setResizable(false);
            tableBukuKasTerpadu.getColumnModel().getColumn(1).setResizable(false);
            tableBukuKasTerpadu.getColumnModel().getColumn(2).setResizable(false);
            tableBukuKasTerpadu.getColumnModel().getColumn(3).setResizable(false);
            tableBukuKasTerpadu.getColumnModel().getColumn(4).setResizable(false);
        }

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = java.awt.GridBagConstraints.REMAINDER;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel65.add(jScrollPane19, gridBagConstraints);

        inputCariBukuKas.setForeground(java.awt.Color.gray);
        inputCariBukuKas.setText("Masukkan kata pencarian...");
        inputCariBukuKas.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                inputCariBukuKasFocusGained(evt);
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                inputCariBukuKasFocusLost(evt);
            }
        });
        inputCariBukuKas.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                inputCariBukuKasKeyReleased(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 0.5;
        gridBagConstraints.insets = new java.awt.Insets(0, 10, 0, 0);
        jPanel65.add(inputCariBukuKas, gridBagConstraints);

        buttonClearCariBukuKas.setText("Clear");
        buttonClearCariBukuKas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonClearCariBukuKasActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 10, 0, 0);
        jPanel65.add(buttonClearCariBukuKas, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 3;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        LaporanAnalisisKeuangan.add(jPanel65, gridBagConstraints);

        jPanel66.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel66.setLayout(new java.awt.GridBagLayout());

        jLabel95.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel95.setText("Jejak Akuntabilitas Staff");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridwidth = java.awt.GridBagConstraints.REMAINDER;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel66.add(jLabel95, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel66.add(chartPenjualanKasirBulanIni, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel66.add(panelChartMetodePembayaranTren, gridBagConstraints);

        jLabel96.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel96.setText("Penjualan per Kasir (Bulan Ini)");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel66.add(jLabel96, gridBagConstraints);

        jLabel97.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel97.setText("Metode Pemayaran");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        jPanel66.add(jLabel97, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        LaporanAnalisisKeuangan.add(jPanel66, gridBagConstraints);

        buttonCetakLaporanKeuangan.setText("Cetak Laporan");
        buttonCetakLaporanKeuangan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonCetakLaporanKeuanganActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        LaporanAnalisisKeuangan.add(buttonCetakLaporanKeuangan, gridBagConstraints);

        tabbedLaporan.addTab("Analisis Keuangan & Audit", LaporanAnalisisKeuangan);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        NavigasiLaporan.add(tabbedLaporan, gridBagConstraints);

        jTabbedPane1.addTab("Laporan", NavigasiLaporan);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        getContentPane().add(jTabbedPane1, gridBagConstraints);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void tabbedMasterStateChanged(javax.swing.event.ChangeEvent evt) {//GEN-FIRST:event_tabbedMasterStateChanged
        
        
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

    private void button_hapusBahanActionPerformed(java.awt.event.ActionEvent evt)
    {//GEN-FIRST:event_button_hapusBahanActionPerformed
        int selectedRow = tableMasterBahan.getSelectedRow();

        if (selectedRow == -1) 
        {
            JOptionPane.showMessageDialog(this, 
                "Pilih bahan yang ingin dihapus terlebih dahulu.", 
                "Peringatan", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        String idBahan = tableMasterBahan.getValueAt(selectedRow, 0).toString();
        String namaBahan = tableMasterBahan.getValueAt(selectedRow, 1).toString();

        int confirm = JOptionPane.showConfirmDialog(this, 
            "Apakah Anda yakin ingin menghapus bahan " + namaBahan + " (" + idBahan + ")?", 
            "Konfirmasi Hapus Bahan", 
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) 
        {
            return;
        }

        BahanController controller = new BahanController();

        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        int statusCode = controller.hapusBahan(idBahan);
        this.setCursor(Cursor.getDefaultCursor());

        if (statusCode == 1)
        {
            JOptionPane.showMessageDialog(this, 
                "Bahan " + namaBahan + " (" + idBahan + ") berhasil dihapus.", 
                "Sukses", 
                JOptionPane.INFORMATION_MESSAGE);
                
            int modelRow = tableMasterBahan.convertRowIndexToModel(selectedRow);
            ((DefaultTableModel) tableMasterBahan.getModel()).removeRow(modelRow);
        }
        else if (statusCode == -1)
        {
            JOptionPane.showMessageDialog(this, 
                "Tidak dapat menghapus bahan " + namaBahan + " (" + idBahan + ") karena data telah terikat dalam resep atau detail pembelian.", 
                "Proteksi Integritas Data", 
                JOptionPane.ERROR_MESSAGE);
        }
        else if (statusCode == 0)
        {
            JOptionPane.showMessageDialog(this, 
                "Gagal menghapus bahan. Rekord data sudah tidak ditemukan di database.", 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
        else
        {
            JOptionPane.showMessageDialog(this, 
                "Terjadi kesalahan internal pada koneksi database server server.", 
                "Database Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_button_hapusBahanActionPerformed

    private void button_editBahanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_button_editBahanActionPerformed
        
        int selectedRow = tableMasterBahan.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih bahan yang ingin diedit.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        EditBahanFrame editBahanFrame = new EditBahanFrame(this, true);
        
        editBahanFrame.setupEditBahanFrame(
            tableMasterBahan.getValueAt(selectedRow, 0).toString(), // ID Bahan
            tableMasterBahan.getValueAt(selectedRow, 1).toString(), // Nama Bahan
            tableMasterBahan.getValueAt(selectedRow, 2).toString(), // Stok Bahan
            tableMasterBahan.getValueAt(selectedRow, 3).toString()  // Satuan Bahan
        );

        editBahanFrame.setLocationRelativeTo(this);
        editBahanFrame.setVisible(true);
        editBahanFrame.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
    }//GEN-LAST:event_button_editBahanActionPerformed

    private void button_tambahBahanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_button_tambahBahanActionPerformed
        TambahBahanFrame tambahBahanFrame = new TambahBahanFrame(this, true);
        tambahBahanFrame.setLocationRelativeTo(this);
        tambahBahanFrame.setVisible(true);
        tambahBahanFrame.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
    }//GEN-LAST:event_button_tambahBahanActionPerformed

    private void tabbedTransaksiStateChanged(javax.swing.event.ChangeEvent evt) {//GEN-FIRST:event_tabbedTransaksiStateChanged
        

        int tabIndex = tabbedTransaksi.getSelectedIndex();
        System.out.println("[DEBUG] Tab index: " + tabIndex);
        switch(tabIndex)
        {
            case 0: // Kasir (Sales)
            {
                System.out.println("[DEBUG] Tab index: " + tabIndex + " - Kasir (Sales)");
                // Tambahkan kode untuk memuat data penjualan jika diperlukan
                setupTransaksiPenjualanFrame(); // Memuat data penjualan saat tab Kasir dipilih
                break;
            }
            case 1: // Transaksi Kasir & Restock
            {
                System.out.println("[DEBUG] Tab index: " + tabIndex + " - Pembelian (Purchasing)");
                // Tambahkan kode untuk memuat data pembelian jika diperlukan
                setupTransaksiPembelianFrame(); // Memuat data pembelian saat tab Pembelian dipilih
                break;
            }
        }
    }//GEN-LAST:event_tabbedTransaksiStateChanged

    private void buttonPilihMenuActionPerformed(java.awt.event.ActionEvent evt) 
    {
        // 1. Validasi Seleksi Baris pada Katalog Menu
        int selectedRow = tablePilihMenu.getSelectedRow();
        if (selectedRow == -1) 
        {
            JOptionPane.showMessageDialog(this, 
                "Pilih menu yang ingin ditambahkan ke order.", 
                "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Antisipasi bug koordinat baris jika tabel JTable di-sortir/di-filter oleh user
        int modelRow = tablePilihMenu.convertRowIndexToModel(selectedRow);

        // 2. Ekstraksi Data Aman Melalui Model JTable
        String idMenu       = tablePilihMenu.getModel().getValueAt(modelRow, 0).toString();
        String namaMenu     = tablePilihMenu.getModel().getValueAt(modelRow, 2).toString();
        String hargaMenuStr = tablePilihMenu.getModel().getValueAt(modelRow, 3).toString();
        String statusMenu   = tablePilihMenu.getModel().getValueAt(modelRow, 4).toString();

        // 3. Validasi 3 Status Ketersediaan Operasional Restoran (Business Logic)
        if (statusMenu.equalsIgnoreCase("Tidak Tersedia (Belum Ada Resep)"))
        {
            JOptionPane.showMessageDialog(this, 
                "Menu [" + namaMenu + "] gagal dipilih karena belum memiliki formula racikan resep dari Admin.", 
                "Akses Ditolak", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (statusMenu.equalsIgnoreCase("Habis"))
        {
            JOptionPane.showMessageDialog(this, 
                "Menu [" + namaMenu + "] tidak dapat dipesan. Sisa stok bahan baku di gudang tidak mencukupi porsi ideal.", 
                "Stok Kosong", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 4. Implementasi Delegasi OOP & Append Item ke Keranjang Belanja
        KasirController kasir = new KasirController();
        PesananModel pesanan = kasir.inputPesanan();
        
        DefaultTableModel modelOrder = (DefaultTableModel) tableProsesOrderan.getModel();
        double hargaSatuan = CurrencyHelper.parseRupiah(hargaMenuStr);

        // Memasukkan data ke keranjang belanja (otomatis handling akumulasi qty jika item duplikat)
        pesanan.inputPesanan(modelOrder, idMenu, namaMenu, hargaSatuan);

        // 5. Kalkulasi Ulang Total Biaya Belanja Aktual
        double totalPembayaran = pesanan.hitungTotal(modelOrder);
        inputProsesTotalPembayaran.setText(CurrencyHelper.formatRupiah(totalPembayaran));

        // 6. Sinkronisasi UI Warna Indikator Kembalian Uang Tunai
        try
        {
            String uangTunaiStr = inputUangTunaiDiterima.getText().trim();
            double uangTunaiDiterima = uangTunaiStr.isEmpty() ? 0 : CurrencyHelper.parseRupiah(uangTunaiStr);
            double kembalian = uangTunaiDiterima - totalPembayaran;
            
            inputProsesKembalian.setText(CurrencyHelper.formatRupiah(kembalian));
            
            if (uangTunaiDiterima >= totalPembayaran)
            {
                inputProsesKembalian.setForeground(new Color(0, 153, 51)); // Hijau (Uang Cukup / Lebih)
            }
            else
            {
                inputProsesKembalian.setForeground(new Color(255, 0, 0)); // Merah (Uang Kurang)
            }
        }
        catch (Exception e)
        {
            inputProsesKembalian.setText("Rp 0");
            inputProsesKembalian.setForeground(UIManager.getColor("Label.foreground"));
        }
    }

    private void buttonProsesKurangiJumlahActionPerformed(java.awt.event.ActionEvent evt) 
    {
        DefaultTableModel modelOrder = (DefaultTableModel) tableProsesOrderan.getModel();
        int selectedRow = tableProsesOrderan.getSelectedRow();

        // 1. Validasi Seleksi
        if (modelOrder.getRowCount() == 0) 
        {
            JOptionPane.showMessageDialog(this, "Tidak ada menu di proses orderan.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (selectedRow == -1)
        {
            JOptionPane.showMessageDialog(this, "Pilih menu yang ingin dikurangi jumlahnya.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 2. Inisialisasi Model & Controller
        KasirController kasir = new KasirController();
        PesananModel pesanan = kasir.inputPesanan();

        // 3. Eksekusi Logika Kurangi Item
        // Method kurangiItem mengembalikan 'true' jika Qty = 1 (sinyal hapus)
        if (pesanan.kurangiItem(modelOrder, selectedRow))
        {
            int result = JOptionPane.showConfirmDialog(this, 
                "Jumlah menu akan menjadi 0. Hapus menu ini dari order?", 
                "Konfirmasi Hapus", 
                JOptionPane.YES_NO_OPTION);
                
            if (result == JOptionPane.YES_OPTION) 
            {
                pesanan.hapusItem(modelOrder, selectedRow);
            }
        }

        // 4. Update UI (Total & Kembalian)
        // Hitung ulang total dari model
        double total = pesanan.hitungTotal(modelOrder);
        inputProsesTotalPembayaran.setText(CurrencyHelper.formatRupiah(total));

        // Sinkronisasi Kembalian
        try
        {
            String uangTunaiStr = inputUangTunaiDiterima.getText().trim();
            double uangDiterima = uangTunaiStr.isEmpty() ? 0 : CurrencyHelper.parseRupiah(uangTunaiStr);
            double kembalian = uangDiterima - total;

            // Reset jika keranjang kosong
            if (modelOrder.getRowCount() == 0)
            {
                inputProsesTotalPembayaran.setText("Rp 0");
                inputProsesKembalian.setText("Rp 0");
                inputProsesKembalian.setForeground(Color.BLACK);
                return;
            }

            inputProsesKembalian.setText(CurrencyHelper.formatRupiah(kembalian));
            
            // Feedback Warna
            if (uangDiterima >= total)
            {
                inputProsesKembalian.setForeground(new Color(0, 153, 51)); // Hijau
            }
            else
            {
                inputProsesKembalian.setForeground(new Color(255, 0, 0)); // Merah
            }
        }
        catch (Exception e)
        {
            inputProsesKembalian.setText("Rp 0");
        }
    }

    private void buttonProsesTambahJumlahActionPerformed(java.awt.event.ActionEvent evt) 
    {
        DefaultTableModel modelOrder = (DefaultTableModel) tableProsesOrderan.getModel();
        int selectedRow = tableProsesOrderan.getSelectedRow();

        // 1. Validasi Seleksi
        if (modelOrder.getRowCount() == 0) 
        {
            JOptionPane.showMessageDialog(this, "Tidak ada menu di proses orderan.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (selectedRow == -1)
        {
            JOptionPane.showMessageDialog(this, "Pilih menu yang ingin ditambahkan jumlahnya.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 2. Inisialisasi Model & Controller
        KasirController kasir = new KasirController();
        PesananModel pesanan = kasir.inputPesanan();

        // 3. Eksekusi Logika Tambah Item
        pesanan.tambahItem(modelOrder, selectedRow);

        // 4. Update UI (Total & Kembalian)
        // Hitung ulang total dari model
        double total = pesanan.hitungTotal(modelOrder);
        inputProsesTotalPembayaran.setText(CurrencyHelper.formatRupiah(total));

        // Sinkronisasi Kembalian
        try
        {
            String uangTunaiStr = inputUangTunaiDiterima.getText().trim();
            double uangDiterima = uangTunaiStr.isEmpty() ? 0 : CurrencyHelper.parseRupiah(uangTunaiStr);
            double kembalian = uangDiterima - total;

            // Reset jika keranjang kosong
            if (modelOrder.getRowCount() == 0)
            {
                inputProsesTotalPembayaran.setText("Rp 0");
                inputProsesKembalian.setText("Rp 0");
                inputProsesKembalian.setForeground(Color.BLACK);
                return;
            }

            inputProsesKembalian.setText(CurrencyHelper.formatRupiah(kembalian));
            
            // Feedback Warna
            if (uangDiterima >= total)
            {
                inputProsesKembalian.setForeground(new Color(0, 153, 51)); // Hijau
            }
            else
            {
                inputProsesKembalian.setForeground(new Color(255, 0, 0)); // Merah
            }
        }
        catch (Exception e)
        {
            inputProsesKembalian.setText("Rp 0");
        }
    }

    private void toggleButtonTunaiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_toggleButtonTunaiActionPerformed
        

        // Pastikan hanya satu toggle button yang aktif
        if (toggleButtonTunai.isSelected())
        {
            toggleButtonQris.setSelected(false);
            toggleButtonBank.setSelected(false);
        }
    }//GEN-LAST:event_toggleButtonTunaiActionPerformed

    private void toggleButtonQrisActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_toggleButtonQrisActionPerformed
        
        if (toggleButtonQris.isSelected())
        {
            toggleButtonTunai.setSelected(false);
            toggleButtonBank.setSelected(false);
        }
    }//GEN-LAST:event_toggleButtonQrisActionPerformed

    private void toggleButtonBankActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_toggleButtonBankActionPerformed
        
        if (toggleButtonBank.isSelected())
        {
            toggleButtonTunai.setSelected(false);
            toggleButtonQris.setSelected(false);
        }
    }//GEN-LAST:event_toggleButtonBankActionPerformed

    private void inputSearchPilihMenuKeyReleased(java.awt.event.KeyEvent evt) 
    {
        // 1. Ambil Parameter Pencarian & Kategori
        String keyword = inputSearchPilihMenu.getText().trim();
        String selectedKategori = comboKategoriMenu.getSelectedItem().toString();

        // Abaikan pencarian jika masih berupa placeholder
        if (keyword.equals("Cari nama menu...")) 
        {
            keyword = "";
        }

        // 2. Inisialisasi UI & Reset Table
        DefaultTableModel model = (DefaultTableModel) tablePilihMenu.getModel();
        model.setRowCount(0);

        // 3. Query Sinkronisasi (Search + Category + Stock Audit)
        /* Query ini menyaring berdasarkan dua parameter sekaligus:
        - Nama Menu (LIKE %keyword%)
        - Nama Kategori (Filter ComboBox atau tampilkan semua) 
        */
        String sql = "SELECT m.id_menu, k.nama_kategori, m.nama_menu, m.harga, " +
                    "CASE " +
                    "  WHEN EXISTS ( " +
                    "    SELECT 1 FROM resep r " +
                    "    JOIN bahan b ON r.id_bahan = b.id_bahan " +
                    "    WHERE r.id_menu = m.id_menu AND b.stok < r.takaran " +
                    "  ) THEN 'Habis' " +
                    "  ELSE 'Tersedia' " +
                    "END AS status_realtime " +
                    "FROM menu m " +
                    "JOIN kategori_menu k ON m.id_kategori = k.id_kategori " +
                    "WHERE (m.nama_menu LIKE ?) " +
                    "AND (k.nama_kategori = ? OR ? = '-- Semua Kategori --')";

        try (Connection conn = com.nasgor.pos.config.DatabaseConfig.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, selectedKategori);
            ps.setString(3, selectedKategori);

            try (ResultSet rs = ps.executeQuery())
            {
                while (rs.next())
                {
                    model.addRow(new Object[] 
                    {
                        rs.getString("id_menu"),
                        rs.getString("nama_kategori"),
                        rs.getString("nama_menu"),
                        CurrencyHelper.formatRupiah(rs.getDouble("harga")),
                        rs.getString("status_realtime")
                    });
                }
            }
        }
        catch (SQLException e)
        {
            System.err.println("[Search Error] Gagal memfilter data: " + e.getMessage());
        }
    }

    private void inputSearchPilihMenuFocusGained(java.awt.event.FocusEvent evt) 
    {
        // Logika Placeholder Modern
        if (inputSearchPilihMenu.getText().equals("Cari nama menu...")) 
        {
            inputSearchPilihMenu.setText("");
            // Memberikan warna teks hitam saat mulai mengetik
            inputSearchPilihMenu.setForeground(java.awt.Color.BLACK);
        }
    }

    private void inputSearchPilihMenuFocusLost(java.awt.event.FocusEvent evt) 
    {
        // Mengembalikan Placeholder jika field kosong
        if (inputSearchPilihMenu.getText().trim().isEmpty()) 
        {
            inputSearchPilihMenu.setText("Cari nama menu...");
            // Memberikan warna teks abu-abu untuk kesan placeholder
            inputSearchPilihMenu.setForeground(java.awt.Color.GRAY);
        }
    }

    private void buttonClearPilihMenuActionPerformed(java.awt.event.ActionEvent evt) 
    {
        // 1. Reset Semua Filter UI
        inputSearchPilihMenu.setText("Cari nama menu...");
        inputSearchPilihMenu.setForeground(java.awt.Color.GRAY);
        comboKategoriMenu.setSelectedIndex(0); // Reset ke "-- Semua Kategori --"

        // 2. Muat Ulang Data Tanpa Filter (Real-time Reset)
        DefaultTableModel model = (DefaultTableModel) tablePilihMenu.getModel();
        model.setRowCount(0);

        String sqlReset = "SELECT m.id_menu, k.nama_kategori, m.nama_menu, m.harga, " +
                        "CASE " +
                        "  WHEN EXISTS ( " +
                        "    SELECT 1 FROM resep r " +
                        "    JOIN bahan b ON r.id_bahan = b.id_bahan " +
                        "    WHERE r.id_menu = m.id_menu AND b.stok < r.takaran " +
                        "  ) THEN 'Habis' " +
                        "  ELSE 'Tersedia' " +
                        "END AS status_realtime " +
                        "FROM menu m " +
                        "JOIN kategori_menu k ON m.id_kategori = k.id_kategori";

        try (Connection conn = com.nasgor.pos.config.DatabaseConfig.getConnection();
            PreparedStatement ps = conn.prepareStatement(sqlReset);
            ResultSet rs = ps.executeQuery())
        {
            while (rs.next())
            {
                model.addRow(new Object[] 
                {
                    rs.getString("id_menu"),
                    rs.getString("nama_kategori"),
                    rs.getString("nama_menu"),
                    CurrencyHelper.formatRupiah(rs.getDouble("harga")),
                    rs.getString("status_realtime")
                });
            }
        }
        catch (SQLException e)
        {
            System.err.println("[Reset Error] Gagal memuat ulang data: " + e.getMessage());
        }
    }

    private void inputUangTunaiDiterimaKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_inputUangTunaiDiterimaKeyReleased
        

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
            inputProsesKembalian.setForeground(new Color(255, 0, 0)); // Merah
        } 
        else 
        {
            // Menggunakan helper untuk memformat angka double kembali ke Rp
            inputProsesKembalian.setText(CurrencyHelper.formatRupiah(kembalian));
            inputProsesKembalian.setForeground(new Color(0, 153, 51)); // Hijau
        }

    }//GEN-LAST:event_inputUangTunaiDiterimaKeyReleased

    private void inputProsesTotalPembayaranKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_inputProsesTotalPembayaranKeyReleased
        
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
        
        if (inputUangTunaiDiterima.getText().equals("Rp 0"))
        {
            inputUangTunaiDiterima.setText("");
        }
    }//GEN-LAST:event_inputUangTunaiDiterimaFocusGained

    private void inputUangTunaiDiterimaFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_inputUangTunaiDiterimaFocusLost
        
        if (inputUangTunaiDiterima.getText().isEmpty())
        {
            inputUangTunaiDiterima.setText("Rp 0");
        }
    }//GEN-LAST:event_inputUangTunaiDiterimaFocusLost

    private void buttonKasirProsesPembayaranActionPerformed(java.awt.event.ActionEvent evt) 
    {
        javax.swing.table.DefaultTableModel modelOrder = (javax.swing.table.DefaultTableModel) tableProsesOrderan.getModel();
        
        if (modelOrder.getRowCount() <= 0) 
        {
            javax.swing.JOptionPane.showMessageDialog(this, "Keranjang kosong!", "Kesalahan", javax.swing.JOptionPane.ERROR_MESSAGE);
            return;
        }

        double totalTagihan = CurrencyHelper.parseRupiah(inputProsesTotalPembayaran.getText());
        String rawTunai = inputUangTunaiDiterima.getText().trim();

        if (rawTunai.isEmpty()) 
        {
            javax.swing.JOptionPane.showMessageDialog(this, "Masukkan nominal uang yang diterima!", "Peringatan", javax.swing.JOptionPane.WARNING_MESSAGE);
            inputUangTunaiDiterima.requestFocus();
            return;
        }

        double uangTunai = CurrencyHelper.parseRupiah(rawTunai);

        if (uangTunai < totalTagihan) 
        {
            double selisih = totalTagihan - uangTunai;
            javax.swing.JOptionPane.showMessageDialog(this, 
                "Uang pembayaran kurang: " + CurrencyHelper.formatRupiah(selisih), 
                "Pembayaran Gagal", javax.swing.JOptionPane.ERROR_MESSAGE);
            return;
        }

        int konfirmasi = javax.swing.JOptionPane.showConfirmDialog(this, 
            "Proses pembayaran sebesar " + CurrencyHelper.formatRupiah(totalTagihan) + "?", 
            "Konfirmasi Pembayaran", javax.swing.JOptionPane.YES_NO_OPTION);
            
        if (konfirmasi != javax.swing.JOptionPane.YES_OPTION) 
        {
            return;
        }

        String idTransaksi = IdGenerator.generateTransactionId(); // Asumsi Anda menggunakan utilitas eksternal
        String idUser = UserSession.getIdUser(); 
        String metode = toggleButtonQris.isSelected() ? "QRIS" : (toggleButtonBank.isSelected() ? "Transfer" : "Tunai");

        TransaksiModel headerTrx = new TransaksiModel();
        headerTrx.setIdTransaksi(idTransaksi);
        headerTrx.setIdUser(idUser);
        headerTrx.setTotalHarga(totalTagihan);
        headerTrx.setMetodeBayar(metode);

        java.util.List<DetailTransaksiModel> listKeranjang = new java.util.ArrayList<>();

        for (int i = 0; i < modelOrder.getRowCount(); i++) 
        {
            DetailTransaksiModel item = new DetailTransaksiModel();
            // Index kolom disesuaikan dengan arsitektur tabel JTable Anda
            item.setIdMenu(modelOrder.getValueAt(i, 0).toString()); 
            item.setHargaSnapshot(CurrencyHelper.parseRupiah(modelOrder.getValueAt(i, 2).toString()));
            item.setJumlah(Integer.parseInt(modelOrder.getValueAt(i, 3).toString()));
            item.setSubtotal(item.getHargaSnapshot() * item.getJumlah());
            
            listKeranjang.add(item);
        }

        KasirController kasirController = new KasirController();
        System.out.println("[DEBUG] Memproses Transaksi ID: " + idTransaksi);
        
        // Model dikirim secara murni, tidak ada komponen antarmuka yang dikirim ke backend
        boolean sukses = kasirController.prosesPembayaran(headerTrx, listKeranjang);

        // ============================================================
        // 6. POST-PROCESSING (Cetak Struk & Pembersihan Sesi UI)
        // ============================================================
        if (sukses) 
        {
            double nominalKembalian = uangTunai - totalTagihan;
            String formatBayar = CurrencyHelper.formatRupiah(uangTunai);
            String formatKembali = CurrencyHelper.formatRupiah(nominalKembalian);

            // Mapping parameter pelaporan (Disesuaikan dengan field parameter di file StrukKasir.jrxml)
            java.util.Map<String, Object> reportParams = new java.util.HashMap<>();
            reportParams.put("id_transaksi", idTransaksi);
            reportParams.put("nama_kasir", UserSession.getNamaLengkap()); // Lebih representatif jika menggunakan Nama Asli, bukan ID
            reportParams.put("tanggal", new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm").format(new java.util.Date()));
            reportParams.put("total_harga", CurrencyHelper.formatRupiah(totalTagihan));
            reportParams.put("metode_bayar", metode);
            reportParams.put("uang_bayar", formatBayar);
            reportParams.put("kembalian", formatKembali);

            // Eksekusi fungsi cetak terpadu yang telah diperbaiki pada KasirController
            try (java.sql.Connection conn = DatabaseConfig.getConnection())
            {
                kasirController.cetakStruk(idTransaksi, reportParams, conn);
            }
            catch (java.sql.SQLException ex)
            {
                System.err.println("[Print DB Error] Gagal melampirkan koneksi untuk laporan Jasper: " + ex.getMessage());
            }

            // Reset Antarmuka Transaksional
            modelOrder.setRowCount(0);
            inputUangTunaiDiterima.setText("");
            inputProsesTotalPembayaran.setText("Rp 0");
            inputProsesKembalian.setText("Rp 0");
            inputProsesKembalian.setForeground(java.awt.Color.BLACK);
            tableProsesOrderan.clearSelection();

            javax.swing.JOptionPane.showMessageDialog(this, "Transaksi Berhasil Disimpan!\nID: " + idTransaksi, "Sukses", javax.swing.JOptionPane.INFORMATION_MESSAGE);
        } 
        else 
        {
            javax.swing.JOptionPane.showMessageDialog(this, "Gagal memproses transaksi! Periksa log koneksi basis data.", "Error Transaksi", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }

    private void buttonEditKategoriActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonEditKategoriActionPerformed
        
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
        

        TambahKategoriFrame tambahKategoriFrame = new TambahKategoriFrame(this, true);
        tambahKategoriFrame.setIdKategori(IdGenerator.generatedKategoriId());
        tambahKategoriFrame.setLocationRelativeTo(this);
        tambahKategoriFrame.setVisible(true);
        tambahKategoriFrame.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
    }//GEN-LAST:event_buttonTambahKategoriActionPerformed

    private void buttonHapusKategoriActionPerformed(java.awt.event.ActionEvent evt)
    {//GEN-FIRST:event_buttonHapusKategoriActionPerformed
        int selectedRow = tableMasterKategori.getSelectedRow();

        if (selectedRow == -1) 
        {
            JOptionPane.showMessageDialog(this, 
                "Pilih kategori yang ingin dihapus.", 
                "Peringatan", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        String idKategori = tableMasterKategori.getValueAt(selectedRow, 0).toString();
        String namaKategori = tableMasterKategori.getValueAt(selectedRow, 1).toString();
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Apakah Anda yakin ingin menghapus kategori " + namaKategori + " (" + idKategori + ")?", 
            "Konfirmasi Hapus Kategori", 
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) 
        {
            return;
        }

        KategoriController controller = new KategoriController();
        
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        int statusCode = controller.hapusKategori(idKategori);
        this.setCursor(Cursor.getDefaultCursor());

        if (statusCode == 1)
        {
            JOptionPane.showMessageDialog(this, 
                "Kategori " + namaKategori + " (" + idKategori + ") berhasil dihapus.", 
                "Sukses", 
                JOptionPane.INFORMATION_MESSAGE);

            int modelRow = tableMasterKategori.convertRowIndexToModel(selectedRow);
            ((DefaultTableModel) tableMasterKategori.getModel()).removeRow(modelRow);
        }
        else if (statusCode == -1)
        {
            JOptionPane.showMessageDialog(this, 
                "Tidak dapat menghapus kategori " + namaKategori + " karena masih terkait dengan data menu.\n" +
                "Silakan hapus atau ubah kategori pada menu yang terkait terlebih dahulu.", 
                "Error Integritas Data", 
                JOptionPane.ERROR_MESSAGE);
        }
        else if (statusCode == 0)
        {
            JOptionPane.showMessageDialog(this, 
                "Gagal menghapus kategori. Data sudah tidak ditemukan di database.", 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
        else
        {
            JOptionPane.showMessageDialog(this, 
                "Terjadi kesalahan internal pada koneksi database server.", 
                "Database Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_buttonHapusKategoriActionPerformed

    private void buttonEditMenuActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonEditMenuActionPerformed
        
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

    private void buttonHapusMenuActionPerformed(java.awt.event.ActionEvent evt)
    {//GEN-FIRST:event_buttonHapusMenuActionPerformed
        int selectedRow = tableMasterMenu.getSelectedRow();
        if (selectedRow == -1) 
        {
            JOptionPane.showMessageDialog(this, 
                "Pilih menu yang ingin dihapus terlebih dahulu.", 
                "Peringatan", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        String idMenu = tableMasterMenu.getValueAt(selectedRow, 0).toString();
        String namaMenu = tableMasterMenu.getValueAt(selectedRow, 1).toString();
        
        // 2. CONFIRMATION DIALOG
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Apakah Anda yakin ingin menghapus menu " + namaMenu + " (" + idMenu + ")?", 
            "Konfirmasi Hapus Menu", 
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) 
        {
            return;
        }

        MenuController controller = new MenuController();
        
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        int statusCode = controller.hapusMenu(idMenu);
        this.setCursor(Cursor.getDefaultCursor());

        if (statusCode == 1)
        {
            JOptionPane.showMessageDialog(this, 
                "Menu " + namaMenu + " (" + idMenu + ") berhasil dihapus.", 
                "Sukses", 
                JOptionPane.INFORMATION_MESSAGE);
            
            // Sinkronisasi baris model tabel agar kebal dari bug filter/sorting pencarian
            int modelRow = tableMasterMenu.convertRowIndexToModel(selectedRow);
            ((DefaultTableModel) tableMasterMenu.getModel()).removeRow(modelRow);
        }
        else if (statusCode == -1)
        {
            JOptionPane.showMessageDialog(this, 
                "Tidak dapat menghapus menu '" + namaMenu + "' karena data telah terikat dengan riwayat transaksi atau resep dapur.", 
                "Proteksi Integritas Data", 
                JOptionPane.ERROR_MESSAGE);
        }
        else if (statusCode == 0)
        {
            JOptionPane.showMessageDialog(this, 
                "Gagal menghapus menu. Data sudah tidak ditemukan di database.", 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
        else
        {
            JOptionPane.showMessageDialog(this, 
                "Terjadi kesalahan internal pada koneksi database server.", 
                "Database Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_buttonHapusMenuActionPerformed

    private void buttonTambahMenuActionPerformed(java.awt.event.ActionEvent evt)
    {//GEN-FIRST:event_buttonTambahMenuActionPerformed

        TambahMenuFrame tambahMenuFrame = new TambahMenuFrame(this, true);
        tambahMenuFrame.clearKategoriComboBox(); 

        KategoriController kategoriController = new KategoriController();
        java.util.List<KategoriModel> daftarKategori = kategoriController.ambilSemuaKategori();

        for (KategoriModel kategori : daftarKategori) 
        {
            tambahMenuFrame.addKategoriToComboBox(kategori.getNamaKategori());
        }

        String idMenu = IdGenerator.generatedMenuId();

        tambahMenuFrame.setupTambahMenuFrame(idMenu);
        tambahMenuFrame.setLocationRelativeTo(this);
        
        tambahMenuFrame.setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        
        tambahMenuFrame.setVisible(true);
    }//GEN-LAST:event_buttonTambahMenuActionPerformed

    private void buttonHapusResepActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonHapusResepActionPerformed
        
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

        if(confirm != JOptionPane.YES_OPTION) 
        {
            return;
        }

        ResepController controller = new ResepController();
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        int statusCode = controller.hapusResep(idResep);
        this.setCursor(Cursor.getDefaultCursor());

        if (statusCode == 1) 
        {
            JOptionPane.showMessageDialog(this, 
                "Resep " + namaResep + " (" + idResep + ") berhasil dihapus.", 
                "Sukses", 
                JOptionPane.INFORMATION_MESSAGE);
            
            int modelRow = tableMasterResep.convertRowIndexToModel(selectedRow);
            ((DefaultTableModel) tableMasterResep.getModel()).removeRow(modelRow);
        } 
        else if (statusCode == 0) 
        {
            JOptionPane.showMessageDialog(this, 
                "Gagal menghapus resep. Data sudah tidak ditemukan di database.", 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        } 
        else 
        {
            JOptionPane.showMessageDialog(this, 
                "Terjadi kesalahan internal pada koneksi database server.", 
                "Database Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_buttonHapusResepActionPerformed

    private void buttonEditResepActionPerformed(java.awt.event.ActionEvent evt)
    {//GEN-FIRST:event_buttonEditResepActionPerformed
        int selectedRow = tableMasterResep.getSelectedRow();
            
        if (selectedRow == -1) 
        {
            JOptionPane.showMessageDialog(this, 
                "Silakan pilih baris resep pada tabel terlebih dahulu!", 
                "Peringatan", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        try 
        {
            EditResepFrame editResepFrame = new EditResepFrame(this, true);
            editResepFrame.clearComboBoxes();

            MenuController menuController = new MenuController();
            java.util.List<MenuModel> daftarMenu = menuController.ambilSemuaMenu();

            for (MenuModel menu : daftarMenu) 
            {
                editResepFrame.addMenuToCombo(menu.getNamaMenu());
            }

            BahanController bahanController = new BahanController();
            java.util.List<BahanModel> daftarBahan = bahanController.ambilSemuaBahan();
            
            for (BahanModel bahan : daftarBahan) 
            {
                editResepFrame.addBahanToCombo(bahan.getNamaBahan());
            }

            String[] listSatuan = {
                "Gram (gr)", "Mililiter (ml)", "Butir (btr)", "Pieces (pcs)", "Buah (bh)", "Sendok Makan (sdm)", 
                "Sendok Teh (sdt)", "Siung (siung)", "Iris (iris)", "Lembar (lbr)", "Batang (btg)", "Bungkus (bks)", "Pack (pack)", "Ruas (ruas)", 
                "Jumput (jmpt)", "Kilogram (kg)", "Liter (l)"
            };
            
            for (String s : listSatuan)
            {
                editResepFrame.addSatuanToCombo(s);
            }

            String idResep = tableMasterResep.getValueAt(selectedRow, 0) != null ? tableMasterResep.getValueAt(selectedRow, 0).toString() : "";
            String namaMenu = tableMasterResep.getValueAt(selectedRow, 1) != null ? tableMasterResep.getValueAt(selectedRow, 1).toString() : "";
            String namaBahan = tableMasterResep.getValueAt(selectedRow, 2) != null ? tableMasterResep.getValueAt(selectedRow, 2).toString() : "";
            String takaran = tableMasterResep.getValueAt(selectedRow, 3) != null ? tableMasterResep.getValueAt(selectedRow, 3).toString() : "";
            String satuan = tableMasterResep.getValueAt(selectedRow, 4) != null ? tableMasterResep.getValueAt(selectedRow, 4).toString() : "";

            editResepFrame.setupEditResepFrame(idResep, namaMenu, namaBahan, takaran, satuan);
            editResepFrame.setLocationRelativeTo(this);
            
            editResepFrame.setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
            editResepFrame.setVisible(true);
        } 
        catch (Exception e) 
        {
            System.err.println("[UI Error] Gagal menginisialisasi Form JDialog Edit Resep: " + e.getMessage());
            JOptionPane.showMessageDialog(this, 
                "Terjadi kegagalan sistem internal saat memuat data form:\n" + e.getMessage(), 
                "System Error", 
                JOptionPane.ERROR_MESSAGE
            );
        }
        finally
        {
            this.setCursor(Cursor.getDefaultCursor());
        }
    }//GEN-LAST:event_buttonEditResepActionPerformed

    private void buttonTambahResepActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonTambahResepActionPerformed
        
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        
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
            this.setCursor(Cursor.getDefaultCursor());
            tambahResepFrame.setVisible(true);
        } 
        catch (SQLException e) 
        {
            javax.swing.JOptionPane.showMessageDialog(this, "Kesalahan database: " + e.getMessage(), "Database Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
        finally 
        {
            // Memastikan kursor kembali ke default meskipun terjadi RuntimeException
            this.setCursor(Cursor.getDefaultCursor());
        }
    }//GEN-LAST:event_buttonTambahResepActionPerformed

    private void buttonHapusSupplierActionPerformed(java.awt.event.ActionEvent evt)
    {//GEN-FIRST:event_buttonHapusSupplierActionPerformed
        int selectedRow = tableMasterSupplier.getSelectedRow();

        // 1. DEFENSIVE UI VALIDATION
        if (selectedRow == -1) 
        {
            javax.swing.JOptionPane.showMessageDialog(this, 
                "Pilih supplier yang ingin dihapus terlebih dahulu.", 
                "Peringatan", 
                javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Ekstraksi data murni dari koordinat visual JTable
        String idSupplier = tableMasterSupplier.getValueAt(selectedRow, 0).toString();
        String namaSupplier = tableMasterSupplier.getValueAt(selectedRow, 1).toString();

        // 2. DOUBLE-CHECK CONFIRMATION DIALOG
        int confirm = javax.swing.JOptionPane.showConfirmDialog(this, 
            "Apakah Anda yakin ingin menghapus supplier " + namaSupplier + " (" + idSupplier + ")?", 
            "Konfirmasi Hapus Supplier", 
            javax.swing.JOptionPane.YES_NO_OPTION,
            javax.swing.JOptionPane.QUESTION_MESSAGE
        );

        if (confirm != javax.swing.JOptionPane.YES_OPTION) 
        {
            return;
        }

        // 3. MVC CONTROLLER DELEGATION LAYER
        // Mengonsumsi SupplierController untuk memproses state perubahan ke database
        com.nasgor.pos.controller.SupplierController controller = new com.nasgor.pos.controller.SupplierController();

        // Mengubah kursor menjadi WAIT_CURSOR sebagai respons visual proses I/O transaksional database
        this.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));
        int statusCode = controller.hapusSupplier(idSupplier);
        this.setCursor(java.awt.Cursor.getDefaultCursor());

        // 4. EVALUASI STATUS CODE UNTUK VISUAL FEEDBACK USER
        if (statusCode == 1)
        {
            javax.swing.JOptionPane.showMessageDialog(this, 
                "Supplier " + namaSupplier + " (" + idSupplier + ") berhasil dihapus.", 
                "Sukses", 
                javax.swing.JOptionPane.INFORMATION_MESSAGE);

            // PROTEKSI SHIFTING INDEX BUG: Konversi koordinat View ke Model untuk keamanan filter/sorting RowSorter
            int modelRow = tableMasterSupplier.convertRowIndexToModel(selectedRow);
            ((javax.swing.table.DefaultTableModel) tableMasterSupplier.getModel()).removeRow(modelRow);
        }
        else if (statusCode == -1)
        {
            javax.swing.JOptionPane.showMessageDialog(this, 
                "Tidak dapat menghapus supplier " + namaSupplier + " karena masih terkait dengan data riwayat transaksi pembelian bahan baku.", 
                "Error Integritas Data", 
                javax.swing.JOptionPane.ERROR_MESSAGE);
        }
        else if (statusCode == 0)
        {
            javax.swing.JOptionPane.showMessageDialog(this, 
                "Gagal menghapus supplier. Data sudah tidak ditemukan di database.", 
                "Error", 
                javax.swing.JOptionPane.ERROR_MESSAGE);
        }
        else
        {
            javax.swing.JOptionPane.showMessageDialog(this, 
                "Terjadi kesalahan internal fatal pada koneksi database server.", 
                "Database Error", 
                javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_buttonHapusSupplierActionPerformed

    private void buttonTambahSupplierActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonTambahSupplierActionPerformed
        

        TambahSupplierFrame tambahSupplierFrame = new TambahSupplierFrame(this, true);
        tambahSupplierFrame.setupTambahSupplierFrame(IdGenerator.generateSupplierId());
        
        tambahSupplierFrame.setLocationRelativeTo(this);
        tambahSupplierFrame.setVisible(true);
        tambahSupplierFrame.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
    }//GEN-LAST:event_buttonTambahSupplierActionPerformed

    private void buttonEditSupplierActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonEditSupplierActionPerformed
        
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

    private void buttonHapusUserActionPerformed(java.awt.event.ActionEvent evt)
    {//GEN-FIRST:event_buttonHapusUserActionPerformed
        int selectedRow = tableMasterUser.getSelectedRow();

        if (selectedRow == -1) 
        {
            JOptionPane.showMessageDialog(this, 
                "Pilih user yang ingin dihapus terlebih dahulu.", 
                "Peringatan", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        String idUser = tableMasterUser.getValueAt(selectedRow, 0).toString();
        String namaUser = tableMasterUser.getValueAt(selectedRow, 1).toString();

        int confirm = JOptionPane.showConfirmDialog(this, 
            "Apakah Anda yakin ingin menghapus user " + namaUser + " (" + idUser + ")?", 
            "Konfirmasi Hapus User", 
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) 
        {
            return;
        }

        UserController controller = new UserController();

        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        int statusCode = controller.hapusUser(idUser);
        this.setCursor(Cursor.getDefaultCursor());

        if (statusCode == 1)
        {
            JOptionPane.showMessageDialog(this, 
                "User " + namaUser + " (" + idUser + ") berhasil dihapus.", 
                "Sukses", 
                JOptionPane.INFORMATION_MESSAGE);

            int modelRow = tableMasterUser.convertRowIndexToModel(selectedRow);
            ((DefaultTableModel) tableMasterUser.getModel()).removeRow(modelRow);
        }
        else if (statusCode == -1)
        {
            JOptionPane.showMessageDialog(this, 
                "Tidak dapat menghapus user " + namaUser + " (" + idUser + ") karena data telah terikat dalam riwayat rekam jejak nota penjualan atau pembelian.", 
                "Error Integritas Data", 
                JOptionPane.ERROR_MESSAGE);
        }
        else if (statusCode == 0)
        {
            JOptionPane.showMessageDialog(this, 
                "Gagal menghapus user. Data sudah tidak ditemukan di database.", 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
        else
        {
            JOptionPane.showMessageDialog(this, 
                "Terjadi kesalahan internal fatal pada koneksi database server.", 
                "Database Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_buttonHapusUserActionPerformed

    private void buttonEditUserActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonEditUserActionPerformed
        
        int selectedRow = tableMasterUser.getSelectedRow();

        if (selectedRow == -1)
        {
            JOptionPane.showMessageDialog(this, "Silakan pilih baris user!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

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
            
            this.setCursor(Cursor.getDefaultCursor());
            editUserFrame.setVisible(true);
        }
        catch (Exception e)
        {
            this.setCursor(Cursor.getDefaultCursor());
            // Error "4 >= 4" berasal dari sini karena akses indeks yang salah
            JOptionPane.showMessageDialog(this, "Gagal memuat form edit user: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_buttonEditUserActionPerformed

    private void buttonTambahUserActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonTambahUserActionPerformed
        
        TambahUserFrame tambahUserFrame = new TambahUserFrame(this, true);
        tambahUserFrame.setupTambahUserFrame(IdGenerator.generatedUserId());

        tambahUserFrame.setLocationRelativeTo(this);
        tambahUserFrame.setVisible(true);
        tambahUserFrame.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
    }//GEN-LAST:event_buttonTambahUserActionPerformed

    private void labelRestockNoTransaksiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_labelRestockNoTransaksiActionPerformed
        
    }//GEN-LAST:event_labelRestockNoTransaksiActionPerformed

    private void buttonRestockSimpanTransaksiActionPerformed(java.awt.event.ActionEvent evt)
    {
        DefaultTableModel model = (DefaultTableModel) tableRestockTransaksi.getModel();
        
        // ============================================================
        // 1. DEFENSIVE UI VALIDATION LAYER
        // ============================================================
        // Mencegah eksekusi jika tabel antrean keranjang restock kosong
        if (model.getRowCount() == 0)
        {
            JOptionPane.showMessageDialog(this, 
                "Keranjang restock masih kosong! Silakan tambahkan item bahan baku terlebih dahulu.", 
                "Validasi Gagal", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        if(checkRestockSupplier.getSelectedItem().equals("--- Pilih Supplier ---"))
        {
            JOptionPane.showMessageDialog(this, 
                "Silakan pilih supplier yang ingin Anda beli bahan baku dari mereka!", 
                "Validasi Gagal", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        if(checkRestockPilihBahan.getSelectedItem().equals("--- Pilih Bahan ---"))
        {
            JOptionPane.showMessageDialog(this, 
                "Silakan pilih bahan baku yang ingin direstock terlebih dahulu!", 
                "Validasi Gagal", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        if(inputRestockHargaBeliSatuan.getText().equals("Masukkan harga...") || inputRestockHargaBeliSatuan.getText().trim().isEmpty())
        {
            JOptionPane.showMessageDialog(this, 
                "Pastikan kolom harga beli satuan sudah terisi dengan benar!", 
                "Validasi Gagal", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        if(inputRestockJumlah.getText().equals("Masukkan jumlah satuan...") || inputRestockJumlah.getText().trim().isEmpty())
        {
            JOptionPane.showMessageDialog(this, 
                "Pastikan kolom jumlah sudah terisi dengan benar!", 
                "Validasi Gagal", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Mekanisme konfirmasi ganda (Double-Check) untuk mencegah salah tekan tombol
        int konfirmasi = JOptionPane.showConfirmDialog(this, 
            "Apakah Anda yakin data restock sudah benar dan ingin memproses transaksi ini?", 
            "Konfirmasi Final Transaksi", 
            JOptionPane.YES_NO_OPTION, 
            JOptionPane.QUESTION_MESSAGE);
            
        if (konfirmasi != JOptionPane.YES_OPTION)        {
            return;
        }
        
        // ============================================================
        // 2. DATA EXTRACTION FROM COMPONENT METADATA
        // ============================================================
        String idPembelian = labelRestockNoTransaksi.getText().trim();
        String namaSupplier = (String) checkRestockSupplier.getSelectedItem();
        
        // Parsing string Rp ke double numerik murni menggunakan utilitas pembantu
        double totalBayar = CurrencyHelper.parseRupiah(labelRestockTotalBayar.getText());
        
        // ============================================================
        // 3. CONTROLLER DELEGATION & UX PROCESSING STATE
        // ============================================================
        RestockController controller = new RestockController();
        
        // Ubah kursor menjadi WAIT_CURSOR untuk menandakan proses I/O database sedang berlangsung
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        
        // Eksekusi ACID Transaction System di sisi Controller
        boolean isSukses = controller.simpanTransaksiRestock(idPembelian, namaSupplier, UserSession.getNamaLengkap(), totalBayar, model);
        
        // Kembalikan state kursor ke kondisi semula (DEFAULT_CURSOR)
        this.setCursor(Cursor.getDefaultCursor());
        
        // ============================================================
        // 4. POST-TRANSACTION WORKFLOW CONTROLLER
        // ============================================================
        if (isSukses)
        {
            // Notifikasi visual sukses ke pengguna
            JOptionPane.showMessageDialog(this, 
                "Transaksi restock '" + idPembelian + "' berhasil disimpan!\nStok gudang inventori telah diperbarui.", 
                "Transaksi Sukses", 
                JOptionPane.INFORMATION_MESSAGE);
                
            // Trigger pencetakan Invoice Full Screen Landscape secara otomatis melalui JasperReports Engine
            controller.cetakInvoice(idPembelian);
            
            // Membuka kembali kunci interaksi ComboBox Supplier untuk sesi transaksi berikutnya
            checkRestockSupplier.setEnabled(true);
            
            // Memanggil ulang method inisialisasi awal untuk mereset seluruh form UI & me-refresh statistik
            setupTransaksiPembelianFrame();;
        }
        else
        {
            // Penanganan jika transaksi digagalkan oleh database engine (Rollback state)
            // Data di JTable sengaja tidak di-clear agar admin tidak perlu menginput ulang jika ada gangguan jaringan
            JOptionPane.showMessageDialog(this, 
                "Gagal memproses transaksi restock.\nSilakan periksa konektivitas DBMS atau log sistem Anda.", 
                "Database Transaction Failure", 
                JOptionPane.ERROR_MESSAGE);
        }
    }                                                            

    private void tabbedLaporanStateChanged(javax.swing.event.ChangeEvent evt) {//GEN-FIRST:event_tabbedLaporanStateChanged
        
        
        int tabIndex = tabbedLaporan.getSelectedIndex();
        
        System.out.println("[DEBUG] Tab index: " + tabIndex);
        
        switch(tabIndex)
        {
            case 0:
            {
                System.out.println("[DEBUG] Tab index: " + tabIndex + " - Laporan Penjualan");

                setupLaporanPenjualanFrame();
                break;
            }
            case 1:
            {
                System.out.println("[DEBUG] Tab index: " + tabIndex + " - Laporan Inventaris");

                setupLaporanInventarisFrame();
                break;
            }
            case 2:
            {
                System.out.println("[DEBUG] Tab index: " + tabIndex + " - Laporan Pembelian");

                setupLaporanPembelianFrame();
                break;
            }
            case 3:
            {
                System.out.println("[DEBUG] Tab index: " + tabIndex + " - Laporan Restock");

                setupAnalisisKeuanganFrame();
                break;
            }
            default:
                System.out.println("[DEBUG] Tab index tidak dikenali: " + tabIndex);
        }
    }//GEN-LAST:event_tabbedLaporanStateChanged

    private void tabelLaporanLogTransaksiMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tabelLaporanLogTransaksiMouseClicked
        
        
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

    private void tableLogPembelianMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tableLogPembelianMouseClicked
        
        
        // 1. Validasi Seleksi Baris
        int selectedRow = tableLogPembelian.getSelectedRow();
        if (selectedRow == -1) 
        {
            return;
        }

        // 2. UI Feedback: Memberikan indikasi proses loading
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        // 3. Identifikasi Parameter Kunci
        // Mengambil ID Pembelian dari kolom pertama (Indeks 0)
        String idPembelian = tableLogPembelian.getValueAt(selectedRow, 0).toString();

        // 4. Inisialisasi Table Model Detail
        // Urutan Kolom: ID Detail | ID Pembelian | Nama Bahan | Jumlah | Harga Beli | Subtotal
        DefaultTableModel modelDetail = (DefaultTableModel) tableDetailItemPembelian.getModel();
        modelDetail.setRowCount(0); // Reset data lama agar tidak tumpang tindih

        // 5. Eksekusi Independent Query untuk Data Detail
        // Melakukan JOIN dengan tabel bahan untuk mendapatkan deskripsi nama bahan
        String sql = "SELECT dp.id_detail_pembelian, dp.id_pembelian, b.nama_bahan, " +
                    "dp.jumlah, dp.harga_beli, dp.subtotal " +
                    "FROM detail_pembelian dp " +
                    "JOIN bahan b ON dp.id_bahan = b.id_bahan " +
                    "WHERE dp.id_pembelian = ?";

        try (Connection conn = DatabaseConfig.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, idPembelian);

            try (ResultSet rs = ps.executeQuery())
            {
                boolean dataFound = false;
                while (rs.next())
                {
                    dataFound = true;
                    // Memasukkan data ke baris tabel detail
                    modelDetail.addRow(new Object[] 
                    {
                        rs.getString("id_detail_pembelian"),
                        rs.getString("id_pembelian"),
                        rs.getString("nama_bahan"),
                        rs.getDouble("jumlah"),
                        CurrencyHelper.formatRupiah(rs.getDouble("harga_beli")),
                        CurrencyHelper.formatRupiah(rs.getDouble("subtotal"))
                    });
                }

                if (!dataFound)
                {
                    System.out.println("[Warning] Transaksi " + idPembelian + " tidak memiliki data detail.");
                }
            }
        }
        catch (SQLException e)
        {
            System.err.println("[Critical Error] Gagal memuat detail pembelian: " + e.getMessage());
            JOptionPane.showMessageDialog(this, 
                "Terjadi kegagalan sistem saat mengambil detail item:\n" + e.getMessage(), 
                "Database Error", 
                JOptionPane.ERROR_MESSAGE);
        }
        finally
        {
            // 6. Restore Cursor State
            this.setCursor(Cursor.getDefaultCursor());
        }
    }//GEN-LAST:event_tableLogPembelianMouseClicked

    private void comboKategoriMenuItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_comboKategoriMenuItemStateChanged
        
        // 1. Amankan pemicu event hanya saat item dipilih murni oleh user
        if (evt.getStateChange() == java.awt.event.ItemEvent.SELECTED) 
        {
            if (comboKategoriMenu.getSelectedItem() == null) return;

            this.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));
            
            DefaultTableModel model = (DefaultTableModel) tablePilihMenu.getModel();
            model.setRowCount(0); 

            String selectedKategori = comboKategoriMenu.getSelectedItem().toString();

            // 2. Query Hubungan Berantai (Menu -> Resep -> Bahan) dengan Filter Kategori
            String sql = "SELECT m.id_menu, k.nama_kategori, m.nama_menu, m.harga, " +
                         "  (SELECT COUNT(*) FROM resep r WHERE r.id_menu = m.id_menu) AS jml_resep, " +
                         "  (SELECT COUNT(*) FROM resep r JOIN bahan b ON r.id_bahan = b.id_bahan " +
                         "   WHERE r.id_menu = m.id_menu AND b.stok < r.takaran) AS bahan_kurang " +
                         "FROM menu m " +
                         "JOIN kategori_menu k ON m.id_kategori = k.id_kategori " +
                         "WHERE k.nama_kategori = ? OR ? = '-- Semua Kategori --' " +
                         "ORDER BY m.id_menu ASC";

            try (Connection conn = com.nasgor.pos.config.DatabaseConfig.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql))
            {
                ps.setString(1, selectedKategori);
                ps.setString(2, selectedKategori);

                try (ResultSet rs = ps.executeQuery())
                {
                    while (rs.next())
                    {
                        int jmlResep = rs.getInt("jml_resep");
                        int bahanKurang = rs.getInt("bahan_kurang");
                        
                        // 3. Klasifikasi Akurasi 3 Status Utama Restoran
                        String statusTersedia = "Tidak Tersedia (Belum Ada Resep)";
                        if (jmlResep > 0) {
                            statusTersedia = (bahanKurang == 0) ? "Tersedia" : "Habis";
                        }

                        model.addRow(new Object[] 
                        {
                            rs.getString("id_menu"),
                            rs.getString("nama_kategori"),
                            rs.getString("nama_menu"),
                            CurrencyHelper.formatRupiah(rs.getDouble("harga")),
                            statusTersedia
                        });
                    }
                }
            }
            catch (SQLException e)
            {
                System.err.println("[Kasir Error] Filter kategori gagal: " + e.getMessage());
                javax.swing.JOptionPane.showMessageDialog(this, 
                    "Gagal memfilter menu: " + e.getMessage(), 
                    "Database Error", javax.swing.JOptionPane.ERROR_MESSAGE);
            }
            finally
            {
                this.setCursor(java.awt.Cursor.getDefaultCursor());
            }
        }
            
    }//GEN-LAST:event_comboKategoriMenuItemStateChanged

    private void inputRestockHargaBeliSatuanFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_inputRestockHargaBeliSatuanFocusGained
        
        if (inputRestockHargaBeliSatuan.getText().equals("Masukkan harga satuan..."))
        {
            inputRestockHargaBeliSatuan.setForeground(Color.BLACK);
            inputRestockHargaBeliSatuan.setText("");
        }
    }//GEN-LAST:event_inputRestockHargaBeliSatuanFocusGained

    private void inputRestockHargaBeliSatuanFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_inputRestockHargaBeliSatuanFocusLost
        
        if (inputRestockHargaBeliSatuan.getText().trim().isEmpty()) {
            inputRestockHargaBeliSatuan.setForeground(Color.GRAY);
            inputRestockHargaBeliSatuan.setText("Masukkan harga satuan...");
        }
    }//GEN-LAST:event_inputRestockHargaBeliSatuanFocusLost

    private void inputRestockJumlahFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_inputRestockJumlahFocusGained
        
        if (inputRestockJumlah.getText().equals("Masukkan jumlah satuan..."))
        {
            inputRestockJumlah.setForeground(Color.BLACK);
            inputRestockJumlah.setText("");
        }
    }//GEN-LAST:event_inputRestockJumlahFocusGained

    private void inputRestockJumlahFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_inputRestockJumlahFocusLost
        
        if (inputRestockJumlah.getText().trim().isEmpty()) {
            inputRestockJumlah.setForeground(Color.GRAY);
            inputRestockJumlah.setText("Masukkan jumlah satuan...");
        }
    }//GEN-LAST:event_inputRestockJumlahFocusLost

    private void checkRestockPilihBahanItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_checkRestockPilihBahanItemStateChanged
        

        String selectedBahan = (String) checkRestockPilihBahan.getSelectedItem();

        inputRestockHargaBeliSatuan.setText("Masukkan harga satuan...");
        inputRestockHargaBeliSatuan.setForeground(Color.GRAY);
        inputRestockJumlah.setText("Masukkan jumlah satuan...");
        inputRestockJumlah.setForeground(Color.GRAY);
        
        inputRestockSatuanBahan.setText("-");


        String sql = "SELECT satuan FROM bahan WHERE nama_bahan = ?";

        try (Connection conn = DatabaseConfig.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) 
        {
            ps.setString(1, selectedBahan);

            try (ResultSet rs = ps.executeQuery()) 
            {
                if (rs.next()) 
                {
                    String satuan = rs.getString("satuan");
                    
                    // Amankan data jika kolom satuan di database bernilai null atau kosong
                    if (satuan != null && !satuan.trim().isEmpty())
                    {
                        inputRestockSatuanBahan.setText(satuan);
                    }
                    else
                    {
                        inputRestockSatuanBahan.setText("-");
                    }
                } 
                else 
                {
                    inputRestockSatuanBahan.setText("-");
                }
            }
        } 
        catch (SQLException e) 
        {
            System.err.println("[Database Error] Gagal fetch metadata satuan bahan: " + e.getMessage());
            inputRestockSatuanBahan.setText("-");
            
            // Memberikan feedback visual yang informatif pada Event Dispatch Thread (EDT)
            JOptionPane.showMessageDialog(this, 
                "Gagal mengambil konektivitas data satuan dari database.\nDetail: " + e.getMessage(), 
                "Database Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_checkRestockPilihBahanItemStateChanged

    private void buttonLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonLogoutActionPerformed
        

        LoginController.logout();
        this.dispose(); // Menutup DashboardFrame saat logout
    }//GEN-LAST:event_buttonLogoutActionPerformed

    private void inputCariBahanFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_inputCariBahanFocusGained
        
        if (inputCariBahan.getText().equals("Masukkan kata pencarian...")) 
        {
            inputCariBahan.setForeground(Color.BLACK);
            inputCariBahan.setText("");
        }
    }//GEN-LAST:event_inputCariBahanFocusGained

    private void inputCariBahanFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_inputCariBahanFocusLost
        
        if (inputCariBahan.getText().isEmpty())
        {
            inputCariBahan.setForeground(Color.GRAY);
            inputCariBahan.setText("Masukkan kata pencarian...");
        }
    }//GEN-LAST:event_inputCariBahanFocusLost

    private void inputCariBahanKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_inputCariBahanKeyReleased
        
        
        String keyword = inputCariBahan.getText().trim();
        DefaultTableModel model = (DefaultTableModel) tableMasterBahan.getModel();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        
        // Solusi: Mengamankan meta-characters regex menggunakan Pattern.quote()
        // (?i) tetap dipertahankan di luar quote untuk memastikan pencarian Case-Insensitive
        String safeRegex = "(?i)" + java.util.regex.Pattern.quote(keyword);
        
        sorter.setRowFilter(RowFilter.regexFilter(safeRegex));
        tableMasterBahan.setRowSorter(sorter);
    }//GEN-LAST:event_inputCariBahanKeyReleased

    private void buttonClearCariBahanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonClearCariBahanActionPerformed
        

        inputCariBahan.setText("Masukkan kata pencarian...");
        inputCariBahan.setForeground(Color.GRAY);

        DefaultTableModel model = (DefaultTableModel) tableMasterBahan.getModel();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        tableMasterBahan.setRowSorter(sorter);
    }//GEN-LAST:event_buttonClearCariBahanActionPerformed

    private void inputCariKategoriFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_inputCariKategoriFocusGained
        

        if (inputCariKategori.getText().equals("Masukkan kata pencarian...")) 
        {
            inputCariKategori.setForeground(Color.BLACK);
            inputCariKategori.setText("");
        }
    }//GEN-LAST:event_inputCariKategoriFocusGained

    private void inputCariKategoriFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_inputCariKategoriFocusLost
        
        if (inputCariKategori.getText().isEmpty())
        {
            inputCariKategori.setForeground(Color.GRAY);
            inputCariKategori.setText("Masukkan kata pencarian...");
        }
    }//GEN-LAST:event_inputCariKategoriFocusLost

    private void inputCariKategoriKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_inputCariKategoriKeyReleased
        
        String keyword = inputCariKategori.getText().trim();
        DefaultTableModel model = (DefaultTableModel) tableMasterKategori.getModel();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        String safeRegex = "(?i)" + java.util.regex.Pattern.quote(keyword);
        sorter.setRowFilter(RowFilter.regexFilter(safeRegex));
        tableMasterKategori.setRowSorter(sorter);
    }//GEN-LAST:event_inputCariKategoriKeyReleased

    private void buttonClearCariKategoriActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonClearCariKategoriActionPerformed
        
        inputCariKategori.setText("Masukkan kata pencarian...");
        inputCariKategori.setForeground(Color.GRAY);

        DefaultTableModel model = (DefaultTableModel) tableMasterKategori.getModel();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        tableMasterKategori.setRowSorter(sorter);
    }//GEN-LAST:event_buttonClearCariKategoriActionPerformed

    private void inputCariMenuFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_inputCariMenuFocusGained
        
        if (inputCariMenu.getText().equals("Masukkan kata pencarian...")) 
        {
            inputCariMenu.setForeground(Color.BLACK);
            inputCariMenu.setText("");
        }
    }//GEN-LAST:event_inputCariMenuFocusGained

    private void inputCariMenuFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_inputCariMenuFocusLost
        
        if (inputCariMenu.getText().isEmpty())
        {
            inputCariMenu.setForeground(Color.GRAY);
            inputCariMenu.setText("Masukkan kata pencarian...");
        }
    }//GEN-LAST:event_inputCariMenuFocusLost

    private void inputCariMenuKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_inputCariMenuKeyReleased
        
        String keyword = inputCariMenu.getText().trim();
        DefaultTableModel model = (DefaultTableModel) tableMasterMenu.getModel();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        String safeRegex = "(?i)" + java.util.regex.Pattern.quote(keyword);
        sorter.setRowFilter(RowFilter.regexFilter(safeRegex));
        tableMasterMenu.setRowSorter(sorter);
    }//GEN-LAST:event_inputCariMenuKeyReleased

    private void buttonClearCariMenuActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonClearCariMenuActionPerformed
        
        inputCariMenu.setText("Masukkan kata pencarian...");
        inputCariMenu.setForeground(Color.GRAY);

        DefaultTableModel model = (DefaultTableModel) tableMasterMenu.getModel();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        tableMasterMenu.setRowSorter(sorter);
    }//GEN-LAST:event_buttonClearCariMenuActionPerformed

    private void inputCariResepFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_inputCariResepFocusGained
        
        if (inputCariResep.getText().equals("Masukkan kata pencarian...")) 
        {
            inputCariResep.setForeground(Color.BLACK);
            inputCariResep.setText("");
        }
    }//GEN-LAST:event_inputCariResepFocusGained

    private void inputCariResepFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_inputCariResepFocusLost
        
        if (inputCariResep.getText().isEmpty())
        {
            inputCariResep.setForeground(Color.GRAY);
            inputCariResep.setText("Masukkan kata pencarian...");
        }
    }//GEN-LAST:event_inputCariResepFocusLost

    private void inputCariResepKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_inputCariResepKeyReleased
        
        String keyword = inputCariResep.getText().trim();
        DefaultTableModel model = (DefaultTableModel) tableMasterResep.getModel();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        String safeRegex = "(?i)" + java.util.regex.Pattern.quote(keyword);
        sorter.setRowFilter(RowFilter.regexFilter(safeRegex));
        tableMasterResep.setRowSorter(sorter);
    }//GEN-LAST:event_inputCariResepKeyReleased

    private void buttonClearCariResetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonClearCariResetActionPerformed
        
        inputCariResep.setText("Masukkan kata pencarian...");
        inputCariResep.setForeground(Color.GRAY);
        DefaultTableModel model = (DefaultTableModel) tableMasterResep.getModel();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        tableMasterResep.setRowSorter(sorter);
    }//GEN-LAST:event_buttonClearCariResetActionPerformed

    private void inputCariSupplierFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_inputCariSupplierFocusGained
        
        if (inputCariSupplier.getText().equals("Masukkan kata pencarian...")) 
        {
            inputCariSupplier.setForeground(Color.BLACK);
            inputCariSupplier.setText("");
        }
    }//GEN-LAST:event_inputCariSupplierFocusGained

    private void inputCariSupplierFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_inputCariSupplierFocusLost
        
        if (inputCariSupplier.getText().isEmpty())
        {
            inputCariSupplier.setForeground(Color.GRAY);
            inputCariSupplier.setText("Masukkan kata pencarian...");
        }
    }//GEN-LAST:event_inputCariSupplierFocusLost

    private void inputCariSupplierKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_inputCariSupplierKeyReleased
        
        String keyword = inputCariSupplier.getText().trim();
        DefaultTableModel model = (DefaultTableModel) tableMasterSupplier.getModel();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        String safeRegex = "(?i)" + java.util.regex.Pattern.quote(keyword);
        sorter.setRowFilter(RowFilter.regexFilter(safeRegex));
        tableMasterSupplier.setRowSorter(sorter);
    }//GEN-LAST:event_inputCariSupplierKeyReleased

    private void inputClearCariSupplierActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_inputClearCariSupplierActionPerformed
        
        inputCariSupplier.setText("Masukkan kata pencarian...");
        inputCariSupplier.setForeground(Color.GRAY);
        DefaultTableModel model = (DefaultTableModel) tableMasterSupplier.getModel();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        tableMasterSupplier.setRowSorter(sorter);
    }//GEN-LAST:event_inputClearCariSupplierActionPerformed

    private void inputCariUsernameFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_inputCariUsernameFocusGained
        
        if (inputCariUsername.getText().equals("Masukkan kata pencarian...")) 
        {
            inputCariUsername.setForeground(Color.BLACK);
            inputCariUsername.setText("");
        }
    }//GEN-LAST:event_inputCariUsernameFocusGained

    private void inputCariUsernameFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_inputCariUsernameFocusLost
        
        if (inputCariUsername.getText().isEmpty())
        {
            inputCariUsername.setForeground(Color.GRAY);
            inputCariUsername.setText("Masukkan kata pencarian...");
        }
    }//GEN-LAST:event_inputCariUsernameFocusLost

    private void inputCariUsernameKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_inputCariUsernameKeyReleased
        
        String keyword = inputCariUsername.getText().trim();
        DefaultTableModel model = (DefaultTableModel) tableMasterUser.getModel();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        String safeRegex = "(?i)" + java.util.regex.Pattern.quote(keyword);
        sorter.setRowFilter(RowFilter.regexFilter(safeRegex));
        tableMasterUser.setRowSorter(sorter);
    }//GEN-LAST:event_inputCariUsernameKeyReleased

    private void buttonClearCariUsernameActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonClearCariUsernameActionPerformed
        
        inputCariUsername.setText("Masukkan kata pencarian...");
        inputCariUsername.setForeground(Color.GRAY);
        DefaultTableModel model = (DefaultTableModel) tableMasterUser.getModel();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        tableMasterUser.setRowSorter(sorter);
    }//GEN-LAST:event_buttonClearCariUsernameActionPerformed

    private void buttonRestockHapusBahanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonRestockHapusBahanActionPerformed
        

        int selectedRow = tableRestockTransaksi.getSelectedRow();
        if (selectedRow == -1) 
        {
            JOptionPane.showMessageDialog(this, 
                "Silakan pilih bahan yang ingin dihapus dari daftar restock.", 
                "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        DefaultTableModel model = (DefaultTableModel) tableRestockTransaksi.getModel();
        model.removeRow(selectedRow);

        // Re-sequence nomor urut setelah penghapusan
        for (int i = 0; i < model.getRowCount(); i++)
        {
            model.setValueAt(i + 1, i, 0); // Update nomor urut di kolom pertama
        }

        // Jika tabel kosong setelah penghapusan, aktifkan kembali ComboBox Supplier
        if (model.getRowCount() == 0)
        {
            checkRestockSupplier.setEnabled(true);
        }

        // Update total bayar setelah penghapusan item
        double totalBayar = 0.0;
        for (int i = 0; i < model.getRowCount(); i++)
        {
            String subtotalStr = model.getValueAt(i, 5).toString();
            totalBayar += CurrencyHelper.parseRupiah(subtotalStr);
        }   
        
        labelRestockTotalBayar.setText(CurrencyHelper.formatRupiah(totalBayar));

    }//GEN-LAST:event_buttonRestockHapusBahanActionPerformed

    private void inputCariLogTransaksiFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_inputCariLogTransaksiFocusGained
        
        
        if (inputCariLogTransaksi.getText().equals("Masukkan kata pencarian...")) 
        {
            inputCariLogTransaksi.setForeground(Color.BLACK);
            inputCariLogTransaksi.setText("");
        }
    }//GEN-LAST:event_inputCariLogTransaksiFocusGained

    private void inputCariLogTransaksiFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_inputCariLogTransaksiFocusLost
        
        if (inputCariLogTransaksi.getText().isEmpty())
        {
            inputCariLogTransaksi.setForeground(Color.GRAY);
            inputCariLogTransaksi.setText("Masukkan kata pencarian...");
        }
    }//GEN-LAST:event_inputCariLogTransaksiFocusLost

    private void inputCariLogTransaksiKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_inputCariLogTransaksiKeyReleased
        
        String keyword = inputCariLogTransaksi.getText().trim();
        DefaultTableModel model = (DefaultTableModel) tabelLaporanLogTransaksi.getModel();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        String safeRegex = "(?i)" + java.util.regex.Pattern.quote(keyword);
        sorter.setRowFilter(RowFilter.regexFilter(safeRegex));
        tabelLaporanLogTransaksi.setRowSorter(sorter);
    }//GEN-LAST:event_inputCariLogTransaksiKeyReleased

    private void buttonClearCariLogTransaksiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonClearCariLogTransaksiActionPerformed
        
        inputCariLogTransaksi.setText("Masukkan kata pencarian...");
        inputCariLogTransaksi.setForeground(Color.GRAY);
        DefaultTableModel model = (DefaultTableModel) tabelLaporanLogTransaksi.getModel();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        tabelLaporanLogTransaksi.setRowSorter(sorter);
    }//GEN-LAST:event_buttonClearCariLogTransaksiActionPerformed

    private void inputCariRiwayatStokMasukFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_inputCariRiwayatStokMasukFocusGained
        
        if (inputCariRiwayatStokMasuk.getText().equals("Masukkan kata pencarian...")) 
        {
            inputCariRiwayatStokMasuk.setForeground(Color.BLACK);
            inputCariRiwayatStokMasuk.setText("");
        }
    }//GEN-LAST:event_inputCariRiwayatStokMasukFocusGained

    private void inputCariRiwayatStokMasukFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_inputCariRiwayatStokMasukFocusLost
        
        if (inputCariRiwayatStokMasuk.getText().isEmpty())
        {
            inputCariRiwayatStokMasuk.setForeground(Color.GRAY);
            inputCariRiwayatStokMasuk.setText("Masukkan kata pencarian...");
        }
    }//GEN-LAST:event_inputCariRiwayatStokMasukFocusLost

    private void inputCariRiwayatStokMasukKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_inputCariRiwayatStokMasukKeyReleased
        
        String keyword = inputCariRiwayatStokMasuk.getText().trim();
        DefaultTableModel model = (DefaultTableModel) tableRiwayatStokMasuk.getModel();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        String safeRegex = "(?i)" + java.util.regex.Pattern.quote(keyword);
        sorter.setRowFilter(RowFilter.regexFilter(safeRegex));
        tableRiwayatStokMasuk.setRowSorter(sorter);
    }//GEN-LAST:event_inputCariRiwayatStokMasukKeyReleased

    private void buttonClearCariRiwayatStokMasukActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonClearCariRiwayatStokMasukActionPerformed
        
        inputCariRiwayatStokMasuk.setText("Masukkan kata pencarian...");
        inputCariRiwayatStokMasuk.setForeground(Color.GRAY);
        DefaultTableModel model = (DefaultTableModel) tableRiwayatStokMasuk.getModel();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        tableRiwayatStokMasuk.setRowSorter(sorter);
    }//GEN-LAST:event_buttonClearCariRiwayatStokMasukActionPerformed

    private void inputCariRiwayatStokKeluarFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_inputCariRiwayatStokKeluarFocusGained
        
        if (inputCariRiwayatStokKeluar.getText().equals("Masukkan kata pencarian...")) 
        {
            inputCariRiwayatStokKeluar.setForeground(Color.BLACK);
            inputCariRiwayatStokKeluar.setText("");
        }
    }//GEN-LAST:event_inputCariRiwayatStokKeluarFocusGained

    private void inputCariRiwayatStokKeluarFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_inputCariRiwayatStokKeluarFocusLost
        
        if (inputCariRiwayatStokKeluar.getText().isEmpty())
        {
            inputCariRiwayatStokKeluar.setForeground(Color.GRAY);
            inputCariRiwayatStokKeluar.setText("Masukkan kata pencarian...");
        }
    }//GEN-LAST:event_inputCariRiwayatStokKeluarFocusLost

    private void inputCariRiwayatStokKeluarKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_inputCariRiwayatStokKeluarKeyReleased
        
        String keyword = inputCariRiwayatStokKeluar.getText().trim();
        DefaultTableModel model = (DefaultTableModel) tableRiwayatStokKeluar.getModel();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        String safeRegex = "(?i)" + java.util.regex.Pattern.quote(keyword);
        sorter.setRowFilter(RowFilter.regexFilter(safeRegex));
        tableRiwayatStokKeluar.setRowSorter(sorter);
    }//GEN-LAST:event_inputCariRiwayatStokKeluarKeyReleased

    private void buttonClearCariRiwayatStokKeluarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonClearCariRiwayatStokKeluarActionPerformed
        
        inputCariRiwayatStokKeluar.setText("Masukkan kata pencarian...");
        inputCariRiwayatStokKeluar.setForeground(Color.GRAY);
        DefaultTableModel model = (DefaultTableModel) tableRiwayatStokKeluar.getModel();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        tableRiwayatStokKeluar.setRowSorter(sorter);
    }//GEN-LAST:event_buttonClearCariRiwayatStokKeluarActionPerformed

    private void inputCariLogPembelianFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_inputCariLogPembelianFocusGained
        
        if (inputCariLogPembelian.getText().equals("Masukkan kata pencarian...")) 
        {
            inputCariLogPembelian.setForeground(Color.BLACK);
            inputCariLogPembelian.setText("");
        }
    }//GEN-LAST:event_inputCariLogPembelianFocusGained

    private void inputCariLogPembelianFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_inputCariLogPembelianFocusLost
        
        if (inputCariLogPembelian.getText().isEmpty())
        {
            inputCariLogPembelian.setForeground(Color.GRAY);
            inputCariLogPembelian.setText("Masukkan kata pencarian...");
        }
    }//GEN-LAST:event_inputCariLogPembelianFocusLost

    private void inputCariLogPembelianKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_inputCariLogPembelianKeyReleased
        
        String keyword = inputCariLogPembelian.getText().trim();
        DefaultTableModel model = (DefaultTableModel) tableLogPembelian.getModel();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        String safeRegex = "(?i)" + java.util.regex.Pattern.quote(keyword);
        sorter.setRowFilter(RowFilter.regexFilter(safeRegex));
        tableLogPembelian.setRowSorter(sorter);
    }//GEN-LAST:event_inputCariLogPembelianKeyReleased

    private void buttonClearCariLogPembelianActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonClearCariLogPembelianActionPerformed
        
        inputCariLogPembelian.setText("Masukkan kata pencarian...");
        inputCariLogPembelian.setForeground(Color.GRAY);
        DefaultTableModel model = (DefaultTableModel) tableLogPembelian.getModel();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        tableLogPembelian.setRowSorter(sorter);
    }//GEN-LAST:event_buttonClearCariLogPembelianActionPerformed

    private void inputCariBukuKasFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_inputCariBukuKasFocusGained
        
        if (inputCariBukuKas.getText().equals("Masukkan kata pencarian...")) 
        {
            inputCariBukuKas.setForeground(Color.BLACK);
            inputCariBukuKas.setText("");
        }
    }//GEN-LAST:event_inputCariBukuKasFocusGained

    private void inputCariBukuKasFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_inputCariBukuKasFocusLost
        
        if (inputCariBukuKas.getText().isEmpty())
        {
            inputCariBukuKas.setForeground(Color.GRAY);
            inputCariBukuKas.setText("Masukkan kata pencarian...");
        }
    }//GEN-LAST:event_inputCariBukuKasFocusLost

    private void inputCariBukuKasKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_inputCariBukuKasKeyReleased
        
        String keyword = inputCariBukuKas.getText().trim();
        DefaultTableModel model = (DefaultTableModel) tableBukuKasTerpadu.getModel();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        String safeRegex = "(?i)" + java.util.regex.Pattern.quote(keyword);
        sorter.setRowFilter(RowFilter.regexFilter(safeRegex));
        tableBukuKasTerpadu.setRowSorter(sorter);
    }//GEN-LAST:event_inputCariBukuKasKeyReleased

    private void buttonClearCariBukuKasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonClearCariBukuKasActionPerformed
        
        inputCariBukuKas.setText("Masukkan kata pencarian...");
        inputCariBukuKas.setForeground(Color.GRAY);
        DefaultTableModel model = (DefaultTableModel) tableBukuKasTerpadu.getModel();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        tableBukuKasTerpadu.setRowSorter(sorter);
    }//GEN-LAST:event_buttonClearCariBukuKasActionPerformed

    private void jTabbedPane1StateChanged(javax.swing.event.ChangeEvent evt) {//GEN-FIRST:event_jTabbedPane1StateChanged
        

        int tabIndex = jTabbedPane1.getSelectedIndex();
        
        System.out.println("[DEBUG] Tab index: " + tabIndex);

        switch (tabIndex) 
        {
            case 0:
            {
                setupDashboardAdminFrame();
                System.out.println("Tab Index: 0 - Dashboard Admin");
                return;
            }
            case 1:
            {
                setupMasterBahanFrame();
                System.out.println("Tab Index: 1 - Master Bahan");
                return;
            }
            case 2:
            {
                setupTransaksiPenjualanFrame();
                setupTransaksiPembelianFrame();
                System.out.println("Tab Index: 2 - Transaksi Penjualan/Pembelian");
                return;
            }
            case 3:
            {
                setupLaporanPenjualanFrame();
                System.out.println("Tab Index: 3 - Laporan Penjualan");
                return;
            }
        }
    }//GEN-LAST:event_jTabbedPane1StateChanged

    private void buttonCetakLaporanPenjualanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonCetakLaporanPenjualanActionPerformed
        this.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));
        
        String sqlSummary = "SELECT " +
                            "IFNULL(SUM(total_harga), 0) AS omzet, " +
                            "COUNT(id_transaksi) AS total_trx, " +
                            "(SELECT m.nama_menu FROM detail_transaksi dt " +
                            " JOIN menu m ON dt.id_menu = m.id_menu " +
                            " JOIN transaksi tx ON dt.id_transaksi = tx.id_transaksi " +
                            " WHERE MONTH(tx.tanggal) = MONTH(CURRENT_DATE) AND YEAR(tx.tanggal) = YEAR(CURRENT_DATE) " +
                            " GROUP BY dt.id_menu ORDER BY SUM(dt.jumlah) DESC LIMIT 1) AS terlaris " +
                            "FROM transaksi WHERE MONTH(tanggal) = MONTH(CURRENT_DATE) AND YEAR(tanggal) = YEAR(CURRENT_DATE)";

        try (java.sql.Connection conn = com.nasgor.pos.config.DatabaseConfig.getConnection()) {
            if (conn == null) {
                javax.swing.JOptionPane.showMessageDialog(this, "Koneksi database tidak tersedia.", "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
                return;
            }

            java.util.HashMap<String, Object> parameters = new java.util.HashMap<>();
            
            try (java.sql.PreparedStatement ps = conn.prepareStatement(sqlSummary);
                 java.sql.ResultSet rs = ps.executeQuery()) {
                
                if (rs.next()) {
                    double omzet = rs.getDouble("omzet");
                    int totalTrx = rs.getInt("total_trx");
                    double aov = totalTrx > 0 ? omzet / totalTrx : 0;
                    String terlaris = rs.getString("terlaris") != null ? rs.getString("terlaris") : "-";

                    parameters.put("PARAM_OMZET", omzet);
                    parameters.put("PARAM_TOTAL_TRX", totalTrx);
                    parameters.put("PARAM_MENU_TERLARIS", terlaris);
                    parameters.put("PARAM_AOV", aov);
                }
            }

            java.io.InputStream reportStream = getClass().getResourceAsStream("/com/nasgor/pos/resources/reports/LaporanPenjualan.jrxml");
            
            if (reportStream == null) {
                reportStream = new java.io.FileInputStream(new java.io.File("src/com/nasgor/pos/resources/reports/LaporanPenjualan.jrxml"));
            }

            net.sf.jasperreports.engine.JasperReport jasperReport = net.sf.jasperreports.engine.JasperCompileManager.compileReport(reportStream);
            net.sf.jasperreports.engine.JasperPrint jasperPrint = net.sf.jasperreports.engine.JasperFillManager.fillReport(jasperReport, parameters, conn);
            
            net.sf.jasperreports.view.JasperViewer viewer = new net.sf.jasperreports.view.JasperViewer(jasperPrint, false);
            viewer.setTitle("Cetak Laporan Penjualan - NasgorKatsu");
            viewer.setLocationRelativeTo(null);
            viewer.setVisible(true);

        } catch (java.sql.SQLException e) {
            System.err.println("[SQL Error] Gagal mengambil data summary untuk report: " + e.getMessage());
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(this, "Gagal mengambil data finansial database:\n" + e.getMessage(), "Database Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        } catch (net.sf.jasperreports.engine.JRException e) {
            System.err.println("[Jasper Error] Gagal menyusun atau menampilkan report: " + e.getMessage());
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(this, "Gagal merender mesin cetak JasperReports:\n" + e.getMessage(), "Report Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        } catch (java.io.FileNotFoundException e) {
            System.err.println("[IO Error] File JRXML tidak ditemukan di sistem: " + e.getMessage());
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(this, "Berkas rancangan JRXML tidak ditemukan di direktori proyek.", "File Missing", javax.swing.JOptionPane.ERROR_MESSAGE);
        } finally {
            this.setCursor(java.awt.Cursor.getDefaultCursor());
        }
    }//GEN-LAST:event_buttonCetakLaporanPenjualanActionPerformed

    private void buttonCetakLaporanInventarisActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonCetakLaporanInventarisActionPerformed
        // 1. Ambil kendali visual UI (Ubah kursor menjadi mode memuat)
        this.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));
        
        // 2. Kumpulan query agregasi untuk mengisi parameter KPI pada header report
        String sqlSummary = "SELECT " +
                            "  (SELECT COUNT(*) FROM bahan) AS total_jenis, " +
                            "  (SELECT COUNT(*) FROM bahan WHERE stok < 5) AS stok_kritis, " +
                            "  (SELECT SUM(b.stok * COALESCE((SELECT dp.harga_beli FROM detail_pembelian dp WHERE dp.id_bahan = b.id_bahan ORDER BY dp.id_detail_pembelian DESC LIMIT 1), 0)) FROM bahan b) AS nilai_aset, " +
                            "  (SELECT b.nama_bahan FROM resep r JOIN bahan b ON r.id_bahan = b.id_bahan JOIN detail_transaksi dt ON r.id_menu = dt.id_menu GROUP BY b.id_bahan ORDER BY SUM(dt.jumlah * r.takaran) DESC LIMIT 1) AS paling_laris";

        try (java.sql.Connection conn = com.nasgor.pos.config.DatabaseConfig.getConnection()) {
            if (conn == null) {
                javax.swing.JOptionPane.showMessageDialog(this, "Koneksi database tidak tersedia.", "Koneksi Gagal", javax.swing.JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Wadah penampung parameter untuk dikirim ke JasperReports
            java.util.HashMap<String, Object> parameters = new java.util.HashMap<>();
            
            // 3. Ekstraksi data real-time dari database untuk parameter JRXML
            try (java.sql.PreparedStatement ps = conn.prepareStatement(sqlSummary);
                 java.sql.ResultSet rs = ps.executeQuery()) {
                
                if (rs.next()) {
                    int totalJenis = rs.getInt("total_jenis");
                    int stokKritis = rs.getInt("stok_kritis");
                    double nilaiAset = rs.getDouble("nilai_aset");
                    String bahanLaris = rs.getString("paling_laris") != null ? rs.getString("paling_laris") : "-";

                    // Mapping variabel ke ID parameter di dalam file JRXML
                    parameters.put("PARAM_TOTAL_JENIS", totalJenis);
                    parameters.put("PARAM_STOK_KRITIS", stokKritis);
                    parameters.put("PARAM_NILAI_ASET", nilaiAset);
                    parameters.put("PARAM_BAHAN_LARIS", bahanLaris);
                }
            }

            // 4. Strategi Ganda Membaca File JRXML (Mendukung mode IDE & setelah di-build jadi .JAR)
            java.io.InputStream reportStream = getClass().getResourceAsStream("/com/nasgor/pos/resources/reports/LaporanInventaris.jrxml");
            
            if (reportStream == null) {
                // Jalur cadangan jika dipanggil langsung dari direktori lokal pengembangan
                reportStream = new java.io.FileInputStream(new java.io.File("src/com/nasgor/pos/resources/reports/LaporanInventaris.jrxml"));
            }

            // 5. Kompilasi, pengisian data (filling), dan eksekusi rendering engine JasperReports
            net.sf.jasperreports.engine.JasperReport jasperReport = net.sf.jasperreports.engine.JasperCompileManager.compileReport(reportStream);
            net.sf.jasperreports.engine.JasperPrint jasperPrint = net.sf.jasperreports.engine.JasperFillManager.fillReport(jasperReport, parameters, conn);
            
            // 6. Tampilkan dokumen menggunakan JasperViewer secara terisolasi (false = tidak menutup aplikasi utama saat report di-close)
            net.sf.jasperreports.view.JasperViewer viewer = new net.sf.jasperreports.view.JasperViewer(jasperPrint, false);
            viewer.setTitle("Sistem Cetak Inventaris Bahan Baku - NasgorKatsu");
            viewer.setLocationRelativeTo(null); // Tepat di tengah layar monitor
            viewer.setVisible(true);

        } catch (java.sql.SQLException e) {
            System.err.println("[Database Error] Gagal merangkum parameter inventaris: " + e.getMessage());
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(this, "Gagal mengambil ringkasan data inventaris:\n" + e.getMessage(), "Database Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        } catch (net.sf.jasperreports.engine.JRException e) {
            System.err.println("[JasperReport Error] Kegagalan engine penyusunan laporan: " + e.getMessage());
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(this, "Mesin cetak gagal merender layout dokumen XML:\n" + e.getMessage(), "Report Engine Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        } catch (java.io.FileNotFoundException e) {
            System.err.println("[IO Missing Error] Berkas JRXML tidak ditemukan: " + e.getMessage());
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(this, "Berkas rancangan cetak 'LaporanInventaris.jrxml' hilang atau salah folder.", "File Missing", javax.swing.JOptionPane.ERROR_MESSAGE);
        } finally {
            // 7. Kembalikan kondisi kursor menjadi default (Wajib ditempatkan di finally)
            this.setCursor(java.awt.Cursor.getDefaultCursor());
        }
    }//GEN-LAST:event_buttonCetakLaporanInventarisActionPerformed

    private void buttonCetakLaporanPembelianActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonCetakLaporanPembelianActionPerformed
        // 1. Berikan umpan balik visual ke user (Ubah kursor menjadi mode loading)
        this.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));

        // 2. Query SQL Agregasi untuk merangkum ringkasan kartu statistik finansial pembelian
        String sqlSummary = "SELECT " +
                            "  IFNULL(SUM(total_beli), 0) AS pengeluaran, " +
                            "  COUNT(id_pembelian) AS total_trx, " +
                            "  (SELECT s.nama_supplier FROM pembelian_bahan pb " +
                            "   JOIN supplier s ON pb.id_supplier = s.id_supplier " +
                            "   GROUP BY s.id_supplier ORDER BY SUM(pb.total_beli) DESC LIMIT 1) AS top_vendor, " +
                            "  (SELECT b.nama_bahan FROM detail_pembelian dp " +
                            "   JOIN bahan b ON dp.id_bahan = b.id_bahan " +
                            "   GROUP BY b.id_bahan ORDER BY SUM(dp.jumlah) DESC LIMIT 1) AS top_bahan " +
                            "FROM pembelian_bahan " +
                            "WHERE MONTH(tanggal_pembelian) = MONTH(CURRENT_DATE) " +
                            "AND YEAR(tanggal_pembelian) = YEAR(CURRENT_DATE)";

        try (java.sql.Connection conn = com.nasgor.pos.config.DatabaseConfig.getConnection()) {
            if (conn == null) {
                javax.swing.JOptionPane.showMessageDialog(this, "Koneksi ke database tidak tersedia.", "Koneksi Gagal", javax.swing.JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Map penampung parameter untuk disuntikkan ke dalam JRXML JasperReports
            java.util.HashMap<String, Object> parameters = new java.util.HashMap<>();

            // 3. Ambil data kalkulasi ringkasan untuk mengisi block KPI laporan keuangan pembelian
            try (java.sql.PreparedStatement ps = conn.prepareStatement(sqlSummary);
                 java.sql.ResultSet rs = ps.executeQuery()) {
                
                if (rs.next()) {
                    double pengeluaran = rs.getDouble("pengeluaran");
                    int totalTrx = rs.getInt("total_trx");
                    String topVendor = rs.getString("top_vendor") != null ? rs.getString("top_vendor") : "-";
                    String topBahan = rs.getString("top_bahan") != null ? rs.getString("top_bahan") : "-";

                    // Sesuai dengan nama parameter di dalam file JRXML
                    parameters.put("PARAM_PENGELUARAN", pengeluaran);
                    parameters.put("PARAM_TOTAL_TRX", totalTrx);
                    parameters.put("PARAM_TOP_VENDOR", topVendor);
                    parameters.put("PARAM_TOP_BAHAN", topBahan);
                }
            }

            // 4. Strategi Ganda Membaca File JRXML (Mencegah NullPointerException saat build .JAR)
            java.io.InputStream reportStream = getClass().getResourceAsStream("/com/nasgor/pos/resources/reports/LaporanPembelian.jrxml");
            
            if (reportStream == null) {
                // Jalur alternatif jika dijalankan langsung dari direktori pengembangan lokal
                reportStream = new java.io.FileInputStream(new java.io.File("src/com/nasgor/pos/resources/reports/LaporanPembelian.jrxml"));
            }

            // 5. Kompilasi rancangan XML dan proses penyatuan data (Filling) dengan koneksi database
            net.sf.jasperreports.engine.JasperReport jasperReport = net.sf.jasperreports.engine.JasperCompileManager.compileReport(reportStream);
            net.sf.jasperreports.engine.JasperPrint jasperPrint = net.sf.jasperreports.engine.JasperFillManager.fillReport(jasperReport, parameters, conn);

            // 6. Tampilkan lembar laporan menggunakan JasperViewer
            // Parameter false memastikan frame utama aplikasi NasgorKatsu tidak ikut tertutup saat pratinjau disilang
            net.sf.jasperreports.view.JasperViewer viewer = new net.sf.jasperreports.view.JasperViewer(jasperPrint, false);
            viewer.setTitle("Pratinjau Cetak Laporan Pembelian & Restock - NasgorKatsu");
            viewer.setLocationRelativeTo(null); // Tampilkan di tengah layar
            viewer.setVisible(true);

        } catch (java.sql.SQLException e) {
            System.err.println("[SQL Error] Gagal mengekstrak data summary pembelian: " + e.getMessage());
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(this, "Gagal memuat ringkasan data pembelian dari database:\n" + e.getMessage(), "Database Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        } catch (net.sf.jasperreports.engine.JRException e) {
            System.err.println("[Jasper Error] Mesin kompilator laporan mengalami kegagalan: " + e.getMessage());
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(this, "Gagal memproses susunan mesin cetak JasperReports:\n" + e.getMessage(), "Report Engine Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        } catch (java.io.FileNotFoundException e) {
            System.err.println("[IO Error] File LaporanPembelian.jrxml tidak ditemukan: " + e.getMessage());
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(this, "Berkas rancangan 'LaporanPembelian.jrxml' tidak ditemukan pada direktori sistem.", "File Missing", javax.swing.JOptionPane.ERROR_MESSAGE);
        } finally {
            // 7. Kembalikan kondisi kursor menjadi default (Wajib ditaruh di dalam block finally)
            this.setCursor(java.awt.Cursor.getDefaultCursor());
        }
    }//GEN-LAST:event_buttonCetakLaporanPembelianActionPerformed

    private void buttonCetakLaporanKeuanganActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonCetakLaporanKeuanganActionPerformed
        // 1. Berikan indikator loading
        this.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));

        // 2. Query untuk mengambil nilai ringkasan (KPI) agar bisa ditampilkan di header laporan
        String sqlSummary = "SELECT " +
                            "(SELECT IFNULL(SUM(total_harga), 0) FROM transaksi WHERE MONTH(tanggal) = MONTH(CURRENT_DATE) AND YEAR(tanggal) = YEAR(CURRENT_DATE)) AS omzet, " +
                            "(SELECT IFNULL(SUM(total_beli), 0) FROM pembelian_bahan WHERE MONTH(tanggal_pembelian) = MONTH(CURRENT_DATE) AND YEAR(tanggal_pembelian) = YEAR(CURRENT_DATE)) AS expense";

        try (java.sql.Connection conn = com.nasgor.pos.config.DatabaseConfig.getConnection()) {
            if (conn == null) {
                javax.swing.JOptionPane.showMessageDialog(this, "Koneksi database tidak tersedia.", "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 3. Kalkulasi data ringkasan untuk Parameter Jasper
            double omzet = 0;
            double expense = 0;
            
            try (java.sql.PreparedStatement ps = conn.prepareStatement(sqlSummary);
                 java.sql.ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    omzet = rs.getDouble("omzet");
                    expense = rs.getDouble("expense");
                }
            }
            
            double labaKotor = omzet - expense;

            // Masukkan ke Map Parameter
            java.util.HashMap<String, Object> parameters = new java.util.HashMap<>();
            parameters.put("PARAM_OMZET", omzet);
            parameters.put("PARAM_PENGELUARAN", expense);
            parameters.put("PARAM_LABA_KOTOR", labaKotor);

            // 4. Load file JRXML (Gunakan lokasi yang sesuai dengan struktur project Anda)
            java.io.InputStream reportStream = getClass().getResourceAsStream("/com/nasgor/pos/resources/reports/LaporanAnalisisKeuangan.jrxml");
            
            if (reportStream == null) {
                // Fallback jika dijalankan di environment pengembangan lokal
                reportStream = new java.io.FileInputStream(new java.io.File("src/com/nasgor/pos/resources/reports/LaporanAnalisisKeuangan.jrxml"));
            }

            // 5. Kompilasi dan Isi Laporan
            net.sf.jasperreports.engine.JasperReport jasperReport = net.sf.jasperreports.engine.JasperCompileManager.compileReport(reportStream);
            net.sf.jasperreports.engine.JasperPrint jasperPrint = net.sf.jasperreports.engine.JasperFillManager.fillReport(jasperReport, parameters, conn);

            // 6. Tampilkan Viewer
            net.sf.jasperreports.view.JasperViewer viewer = new net.sf.jasperreports.view.JasperViewer(jasperPrint, false);
            viewer.setTitle("Laporan Analisis Keuangan Bulan Ini");
            viewer.setVisible(true);

        } catch (java.sql.SQLException | net.sf.jasperreports.engine.JRException | java.io.FileNotFoundException e) {
            System.err.println("Gagal mencetak laporan: " + e.getMessage());
            javax.swing.JOptionPane.showMessageDialog(this, "Terjadi kesalahan saat mencetak laporan:\n" + e.getMessage(), "Report Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        } finally {
            // 7. Reset kursor
            this.setCursor(java.awt.Cursor.getDefaultCursor());
        }
    }//GEN-LAST:event_buttonCetakLaporanKeuanganActionPerformed

    private void buttonRestockTambahBahanActionPerformed(java.awt.event.ActionEvent evt)
    {
        // ============================================================
        // 1. DATA ACQUISITION FROM UI COMPONENTS
        // ============================================================
        String selectedSupplier = (String) checkRestockSupplier.getSelectedItem();
        String selectedBahan = (String) checkRestockPilihBahan.getSelectedItem();
        String hargaBeliSatuanStr = inputRestockHargaBeliSatuan.getText().trim();
        String jumlahStr = inputRestockJumlah.getText().trim();
        String satuan = inputRestockSatuanBahan.getText().trim();

        // ============================================================
        // 2. DEFENSIVE VALIDATION LAYER
        // ============================================================
        // Validasi Komponen Supplier
        if (selectedSupplier.equals("--- Pilih Supplier ---") || selectedSupplier == null)
        {
            JOptionPane.showMessageDialog(this, 
                "Silakan pilih supplier terlebih dahulu sebelum menambahkan bahan.", 
                "Peringatan", JOptionPane.WARNING_MESSAGE);
            checkRestockSupplier.requestFocus();
            return;
        }

        // Validasi Pilihan Bahan Baku
        if (selectedBahan.equals("--- Pilih Bahan ---") || selectedBahan == null)
        {
            JOptionPane.showMessageDialog(this, 
                "Silakan pilih bahan yang ingin direstock.", 
                "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Validasi Komponen Harga Beli Manual (Mendukung format angka desimal/bulat)
        if (hargaBeliSatuanStr.isEmpty() || hargaBeliSatuanStr.equals("Masukkan harga satuan...") || !hargaBeliSatuanStr.matches("\\d+(\\.\\d{1,2})?")) 
        {
            JOptionPane.showMessageDialog(this, 
                "Silakan masukkan harga beli satuan yang valid (angka).", 
                "Peringatan", JOptionPane.WARNING_MESSAGE);
            inputRestockHargaBeliSatuan.requestFocus();
            return;
        }

        // Validasi Komponen Jumlah Volume Bahan (Mendukung gramasi desimal/pecahan)
        if (jumlahStr.isEmpty() || jumlahStr.equals("Masukkan jumlah satuan...") || !jumlahStr.matches("\\d+(\\.\\d{1,2})?")) 
        {
            JOptionPane.showMessageDialog(this, 
                "Silakan masukkan jumlah yang valid (angka).", 
                "Peringatan", JOptionPane.WARNING_MESSAGE);
            inputRestockJumlah.requestFocus();
            return;
        }

        // ============================================================
        // 3. MATHEMATICAL CALCULATION
        // ============================================================
        double hargaBeliSatuan = Double.parseDouble(hargaBeliSatuanStr);
        double jumlah = Double.parseDouble(jumlahStr);
        double subtotal = hargaBeliSatuan * jumlah;

        DefaultTableModel model = (DefaultTableModel) tableRestockTransaksi.getModel();
        
        // ============================================================
        // 4. ITEM CONSOLIDATION LOGIC (Mencegah Redundansi Baris JTable)
        // ============================================================
        boolean itemEksis = false;
        int barisEksisIndex = -1;

        // Pindai JTable untuk mendeteksi apakah bahan baku sudah dimasukkan sebelumnya
        for (int i = 0; i < model.getRowCount(); i++)
        {
            if (model.getValueAt(i, 1).toString().equals(selectedBahan))
            {
                itemEksis = true;
                barisEksisIndex = i;
                break;
            }
        }

        if (itemEksis)
        {
            // Jika bahan sudah ada, akumulasikan QTY lama dengan QTY baru
            double jumlahLama = Double.parseDouble(model.getValueAt(barisEksisIndex, 2).toString());
            double jumlahBaru = jumlahLama + jumlah;
            double subtotalBaru = jumlahBaru * hargaBeliSatuan; // Mengikuti rate harga beli terbaru yang diinput

            // Update sel data pada baris yang sama
            model.setValueAt(jumlahBaru, barisEksisIndex, 2);
            model.setValueAt(CurrencyHelper.formatRupiah(hargaBeliSatuan), barisEksisIndex, 4);
            model.setValueAt(CurrencyHelper.formatRupiah(subtotalBaru), barisEksisIndex, 5);
        }
        else
        {
            // Jika bahan belum ada, inject sebagai record baris baru di tabel antrean
            model.addRow(new Object[] { 
                model.getRowCount() + 1, 
                selectedBahan, 
                jumlah, 
                satuan, 
                CurrencyHelper.formatRupiah(hargaBeliSatuan),
                CurrencyHelper.formatRupiah(subtotal) 
            });
        }
        
        // ============================================================
        // 5. TRANSACTIONAL UX LOCK & POST-ADD CLEANUP
        // ============================================================
        // Kunci ComboBox Supplier agar tidak terjadi kerancuan multi-supplier dalam satu nota
        if (model.getRowCount() > 0)
        {
            checkRestockSupplier.setEnabled(false);
        }
        
        // ============================================================
        // 6. ACCUMULATE GRAND TOTAL
        // ============================================================
        double totalBayar = 0.0;
        for (int i = 0; i < model.getRowCount(); i++) 
        {
            double subtotalBaris = CurrencyHelper.parseRupiah(model.getValueAt(i, 5).toString());
            totalBayar += subtotalBaris;
        }
        
        labelRestockTotalBayar.setText(CurrencyHelper.formatRupiah(totalBayar));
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
    private javax.swing.JPanel KasirPanel;
    private javax.swing.JPanel KategoriPanel;
    private javax.swing.JPanel LaporanAnalisisKeuangan;
    private javax.swing.JPanel LaporanPembelian;
    private javax.swing.JPanel LaporanPenjualan;
    private javax.swing.JPanel LaporanStokInventaris;
    private javax.swing.JPanel MenuPanel;
    private javax.swing.JPanel NavigasiDashboardAdmin;
    private javax.swing.JPanel NavigasiLaporan;
    private javax.swing.JPanel NavigasiMaster;
    private javax.swing.JPanel NavigasiTransaksi;
    private javax.swing.JPanel PanelPieChartGrafikMetodePembayaran;
    private javax.swing.JPanel ProsesOrderan;
    private javax.swing.JPanel ResepPanel;
    private javax.swing.JPanel RestockPanel;
    private javax.swing.JPanel SupplierPanel;
    private javax.swing.JPanel UserPanel;
    private javax.swing.JButton buttonCetakLaporanInventaris;
    private javax.swing.JButton buttonCetakLaporanKeuangan;
    private javax.swing.JButton buttonCetakLaporanPembelian;
    private javax.swing.JButton buttonCetakLaporanPenjualan;
    private javax.swing.JButton buttonClearCariBahan;
    private javax.swing.JButton buttonClearCariBukuKas;
    private javax.swing.JButton buttonClearCariKategori;
    private javax.swing.JButton buttonClearCariLogPembelian;
    private javax.swing.JButton buttonClearCariLogTransaksi;
    private javax.swing.JButton buttonClearCariMenu;
    private javax.swing.JButton buttonClearCariReset;
    private javax.swing.JButton buttonClearCariRiwayatStokKeluar;
    private javax.swing.JButton buttonClearCariRiwayatStokMasuk;
    private javax.swing.JButton buttonClearCariUsername;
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
    private javax.swing.JButton buttonKasirProsesPembayaran;
    private javax.swing.JButton buttonLogout;
    private javax.swing.JButton buttonPilihMenu;
    private javax.swing.JButton buttonProsesKurangiJumlah;
    private javax.swing.JButton buttonProsesTambahJumlah;
    private javax.swing.JButton buttonRestockHapusBahan;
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
    private javax.swing.JPanel chartPenjualanKasirBulanIni;
    private javax.swing.JComboBox<String> checkRestockPilihBahan;
    private javax.swing.JComboBox<String> checkRestockSupplier;
    private javax.swing.JComboBox<String> comboKategoriMenu;
    private javax.swing.JTextField inputCariBahan;
    private javax.swing.JTextField inputCariBukuKas;
    private javax.swing.JTextField inputCariKategori;
    private javax.swing.JTextField inputCariLogPembelian;
    private javax.swing.JTextField inputCariLogTransaksi;
    private javax.swing.JTextField inputCariMenu;
    private javax.swing.JTextField inputCariResep;
    private javax.swing.JTextField inputCariRiwayatStokKeluar;
    private javax.swing.JTextField inputCariRiwayatStokMasuk;
    private javax.swing.JTextField inputCariSupplier;
    private javax.swing.JTextField inputCariUsername;
    private javax.swing.JButton inputClearCariSupplier;
    private javax.swing.JTextField inputProsesKembalian;
    private javax.swing.JTextField inputProsesTotalPembayaran;
    private javax.swing.JTextField inputRestockHargaBeliSatuan;
    private javax.swing.JTextField inputRestockJumlah;
    private javax.swing.JTextField inputRestockSatuanBahan;
    private javax.swing.JTextField inputRestockTanggalPembelian;
    private javax.swing.JTextField inputSearchPilihMenu;
    private javax.swing.JTextField inputUangTunaiDiterima;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel100;
    private javax.swing.JLabel jLabel101;
    private javax.swing.JLabel jLabel102;
    private javax.swing.JLabel jLabel103;
    private javax.swing.JLabel jLabel107;
    private javax.swing.JLabel jLabel108;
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
    private javax.swing.JLabel jLabel37;
    private javax.swing.JLabel jLabel38;
    private javax.swing.JLabel jLabel39;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel40;
    private javax.swing.JLabel jLabel41;
    private javax.swing.JLabel jLabel42;
    private javax.swing.JLabel jLabel44;
    private javax.swing.JLabel jLabel45;
    private javax.swing.JLabel jLabel46;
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
    private javax.swing.JLabel jLabel95;
    private javax.swing.JLabel jLabel96;
    private javax.swing.JLabel jLabel97;
    private javax.swing.JLabel jLabel98;
    private javax.swing.JLabel jLabel99;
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
    private javax.swing.JPanel jPanel78;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel81;
    private javax.swing.JPanel jPanel82;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane10;
    private javax.swing.JScrollPane jScrollPane11;
    private javax.swing.JScrollPane jScrollPane12;
    private javax.swing.JScrollPane jScrollPane13;
    private javax.swing.JScrollPane jScrollPane14;
    private javax.swing.JScrollPane jScrollPane15;
    private javax.swing.JScrollPane jScrollPane16;
    private javax.swing.JScrollPane jScrollPane17;
    private javax.swing.JScrollPane jScrollPane18;
    private javax.swing.JScrollPane jScrollPane19;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane20;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JScrollPane jScrollPane6;
    private javax.swing.JScrollPane jScrollPane7;
    private javax.swing.JScrollPane jScrollPane8;
    private javax.swing.JScrollPane jScrollPane9;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JLabel labelBahanPalingBanyakDibeli;
    private javax.swing.JLabel labelLabaKotorGrossProfit;
    private javax.swing.JLabel labelLaporanBahanCepatHabis;
    private javax.swing.JLabel labelLaporanBahanStokKritis;
    private javax.swing.JLabel labelLaporanMenuTerlaris;
    private javax.swing.JLabel labelLaporanRataRataTransaksi;
    private javax.swing.JLabel labelLaporanTotalJenisBahan;
    private javax.swing.JLabel labelLaporanTotalNilaiAset;
    private javax.swing.JLabel labelLaporanTotalOmzet;
    private javax.swing.JLabel labelLaporanTotalTransaksi;
    private javax.swing.JLabel labelMenuHabis;
    private javax.swing.JLabel labelMenuTanpaResep;
    private javax.swing.JLabel labelMenuTersedia;
    private javax.swing.JLabel labelMitraAktif;
    private javax.swing.JLabel labelRestockDibawahMinimum;
    private javax.swing.JTextField labelRestockNamaAdmin;
    private javax.swing.JTextField labelRestockNoTransaksi;
    private javax.swing.JLabel labelRestockSupplierAktif;
    private javax.swing.JLabel labelRestockTotalBayar;
    private javax.swing.JLabel labelRestockTotalPengeluaran;
    private javax.swing.JLabel labelSupplierUtama;
    private javax.swing.JLabel labelTopSuppplier;
    private javax.swing.JLabel labelTotalBahan;
    private javax.swing.JLabel labelTotalBahanKritis;
    private javax.swing.JLabel labelTotalKategori;
    private javax.swing.JLabel labelTotalKomposisi;
    private javax.swing.JLabel labelTotalMenu;
    private javax.swing.JLabel labelTotalMenuSiapJual;
    private javax.swing.JLabel labelTotalNilaiPengadaan;
    private javax.swing.JLabel labelTotalOmzetRevenue;
    private javax.swing.JLabel labelTotalPendapatanHariIni;
    private javax.swing.JLabel labelTotalPengeluaranBulanIni;
    private javax.swing.JLabel labelTotalPengeluaranExpense;
    private javax.swing.JLabel labelTotalResep;
    private javax.swing.JLabel labelTotalRoleAdmin;
    private javax.swing.JLabel labelTotalRoleKasir;
    private javax.swing.JLabel labelTotalStokHabis;
    private javax.swing.JLabel labelTotalStokMenipis;
    private javax.swing.JLabel labelTotalSupplier;
    private javax.swing.JLabel labelTotalTransaksiRestok;
    private javax.swing.JLabel labelTotalTransaksiSelesai;
    private javax.swing.JLabel labelTotalUser;
    private javax.swing.JLabel labelUserRole;
    private javax.swing.JLabel labelUsername;
    private javax.swing.JPanel paneLineChartTrenPenjualan;
    private javax.swing.JPanel panelBarChartGrafikTrenPenjualan7Hari;
    private javax.swing.JPanel panelChartIncomeVsExpense;
    private javax.swing.JPanel panelChartLaporan5StokRendah;
    private javax.swing.JPanel panelChartLaporanKomposisiSatuan;
    private javax.swing.JPanel panelChartMetodePembayaranTren;
    private javax.swing.JPanel panelChartPengeluaranPersupplier;
    private javax.swing.JPanel panelChartTrenPengeluaran;
    private javax.swing.JPanel panelPieChartKategoriTerlari;
    private javax.swing.JPanel panelPieChartMarginKeuntungan;
    private javax.swing.JTabbedPane tabbedLaporan;
    private javax.swing.JTabbedPane tabbedMaster;
    private javax.swing.JTabbedPane tabbedTransaksi;
    private javax.swing.JTable tabelLaporanLogTransaksi;
    private javax.swing.JTable tableAktivitasTransaksiTerakhir;
    private javax.swing.JTable tableAnalisisHPPandProfitabilitas;
    private javax.swing.JTable tableBukuKasTerpadu;
    private javax.swing.JTable tableDetailItemPembelian;
    private javax.swing.JTable tableLaporanDetailItem;
    private javax.swing.JTable tableLaporanInventarisRealTime;
    private javax.swing.JTable tableLogPembelian;
    private javax.swing.JTable tableMasterBahan;
    private javax.swing.JTable tableMasterKategori;
    private javax.swing.JTable tableMasterMenu;
    private javax.swing.JTable tableMasterResep;
    private javax.swing.JTable tableMasterSupplier;
    private javax.swing.JTable tableMasterUser;
    private javax.swing.JTable tablePeringatanStokBahan;
    private javax.swing.JTable tablePilihMenu;
    private javax.swing.JTable tableProsesOrderan;
    private javax.swing.JTable tableRestockTransaksi;
    private javax.swing.JTable tableRiwayatStokKeluar;
    private javax.swing.JTable tableRiwayatStokMasuk;
    private javax.swing.JToggleButton toggleButtonBank;
    private javax.swing.JToggleButton toggleButtonQris;
    private javax.swing.JToggleButton toggleButtonTunai;
    // End of variables declaration//GEN-END:variables
}
