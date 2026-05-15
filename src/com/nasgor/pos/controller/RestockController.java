package com.nasgor.pos.controller;

import com.nasgor.pos.config.DatabaseConfig;
import com.nasgor.pos.utils.CurrencyHelper;
import com.nasgor.pos.utils.IdGenerator;

import net.sf.jasperreports.engine.JRResultSetDataSource;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.view.JasperViewer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import javax.swing.table.DefaultTableModel;

/**
 * Controller khusus untuk mengelola manajemen restock bahan baku dari supplier.
 * Sesuai dengan skema relasional tabel db_nasgor murni dan arsitektur ACID.
 */
public class RestockController
{
    public RestockController()
    {
    }

    /**
     * Menyimpan transaksi restock pembelian bahan ke database secara menyeluruh.
     */
    public boolean simpanTransaksiRestock(String idPembelian, String namaSupplier, String namaAdmin, double totalBayar, DefaultTableModel modelRestock)
    {
        String sqlGetIdSupplier = "SELECT id_supplier FROM supplier WHERE nama_supplier = ?";
        String sqlGetIdBahan    = "SELECT id_bahan FROM bahan WHERE nama_bahan = ?";
        String sqlGetIdUser     = "SELECT id_user FROM user WHERE nama_user = ? LIMIT 1";

        String sqlInsertHeader  = "INSERT INTO pembelian_bahan (id_pembelian, id_supplier, id_user, tanggal_pembelian, total_beli) " +
                                  "VALUES (?, ?, ?, CURRENT_TIMESTAMP, ?)";

        String sqlInsertDetail  = "INSERT INTO detail_pembelian (id_detail_pembelian, id_pembelian, id_bahan, jumlah, harga_beli, subtotal) " +
                                  "VALUES (?, ?, ?, ?, ?, ?)";

        String sqlUpdateStok    = "UPDATE bahan SET stok = stok + ? WHERE id_bahan = ?";

        Connection conn = null;

        try
        {
            conn = DatabaseConfig.getConnection();
            conn.setAutoCommit(false);

            String idSupplier = "";
            String idUser = "";

            // 1. RESOLVE ID SUPPLIER
            try (PreparedStatement psSup = conn.prepareStatement(sqlGetIdSupplier))
            {
                psSup.setString(1, namaSupplier);
                try (ResultSet rsSup = psSup.executeQuery())
                {
                    if (!rsSup.next())
                    {
                        throw new SQLException("Supplier '" + namaSupplier + "' tidak terdaftar.");
                    }
                    idSupplier = rsSup.getString("id_supplier");
                }
            }

            // 2. RESOLVE ID USER
            try (PreparedStatement psUser = conn.prepareStatement(sqlGetIdUser))
            {
                psUser.setString(1, namaAdmin);
                try (ResultSet rsUser = psUser.executeQuery())
                {
                    if (!rsUser.next())
                    {
                        throw new SQLException("Akun Admin '" + namaAdmin + "' tidak valid.");
                    }
                    idUser = rsUser.getString("id_user");
                }
            }

            // 3. INJECT DATA KE HEADER
            try (PreparedStatement psHeader = conn.prepareStatement(sqlInsertHeader))
            {
                psHeader.setString(1, idPembelian);
                psHeader.setString(2, idSupplier);
                psHeader.setString(3, idUser);
                psHeader.setDouble(4, totalBayar);
                psHeader.executeUpdate();
            }

            // 4. ITERASI BATCH DETAIL DENGAN LOGIKA GENERATOR DETERMINISTIK
            try (PreparedStatement psDetail = conn.prepareStatement(sqlInsertDetail);
                 PreparedStatement psStok = conn.prepareStatement(sqlUpdateStok);
                 PreparedStatement psBahan = conn.prepareStatement(sqlGetIdBahan))
            {
                int rowCount = modelRestock.getRowCount();
                
                for (int i = 0; i < rowCount; i++)
                {
                    String namaBahan = modelRestock.getValueAt(i, 1).toString();
                    double jumlahBeli = Double.parseDouble(modelRestock.getValueAt(i, 2).toString());
                    
                    String rawHargaBeli = modelRestock.getValueAt(i, 4).toString();
                    double hargaBeli = CurrencyHelper.parseRupiah(rawHargaBeli);
                    double subtotalItem = jumlahBeli * hargaBeli;

                    // Resolve ID Bahan
                    String idBahan = "";
                    psBahan.setString(1, namaBahan);
                    try (ResultSet rsBahan = psBahan.executeQuery())
                    {
                        if (!rsBahan.next())
                        {
                            throw new SQLException("Bahan baku '" + namaBahan + "' tidak valid.");
                        }
                        idBahan = rsBahan.getString("id_bahan");
                    }

                    // SOLUSI: Pembuatan ID Detail secara sekuensial berdasarkan counter loop (i + 1)
                    // Menghasilkan format unik: DTL-PBL-0011-01, DTL-PBL-0011-02, dst.
                    String idDetailPembelian = "DTL-" + idPembelian + "-" + String.format("%02d", (i + 1));
                    
                    // Safety check batasan panjang VARCHAR(30) sesuai struktur skema detail_pembelian
                    if (idDetailPembelian.length() > 30)
                    {
                        idDetailPembelian = idDetailPembelian.substring(0, 30);
                    }

                    // Add to Batch Detail
                    psDetail.setString(1, idDetailPembelian);
                    psDetail.setString(2, idPembelian);
                    psDetail.setString(3, idBahan);
                    psDetail.setDouble(4, jumlahBeli);
                    psDetail.setDouble(5, hargaBeli);
                    psDetail.setDouble(6, subtotalItem);
                    psDetail.addBatch();

                    // Add to Batch Update Stok
                    psStok.setDouble(1, jumlahBeli);
                    psStok.setString(2, idBahan);
                    psStok.addBatch();
                }

                // Eksekusi Batch
                psDetail.executeBatch();
                psStok.executeBatch();
            }

            conn.commit();
            return true;
        }
        catch (SQLException e)
        {
            if (conn != null)
            {
                try
                {
                    System.err.println("[ACID Warning] Mengaktifkan Rollback Transaksi Pembelian...");
                    conn.rollback();
                }
                catch (SQLException ex)
                {
                    System.err.println("[Critical Rollback Error] " + ex.getMessage());
                }
            }
            System.err.println("[Database Transaction Error] Gagal memproses restock: " + e.getMessage());
            return false;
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
                catch (SQLException e)
                {
                    System.err.println("[Resource Leak] Gagal menutup koneksi: " + e.getMessage());
                }
            }
        }
    }
    /**
     * Menghasilkan cetakan Invoice Restock Full Screen Landscape menggunakan JasperReports.
     * Mengambil seluruh data secara independen dari database berdasarkan ID Pembelian.
     * * @param idPembelian Kunci utama transaksi pembelian_bahan yang akan dicetak
     */
    public void cetakInvoice(String idPembelian)
    {
        // Query 1: Metadata Header (Informasi Supplier, Transaksi, dan Akun Admin)
        String sqlHeader = "SELECT pb.tanggal_pembelian, pb.total_beli, s.nama_supplier, " +
                           "s.alamat AS alamat_supplier, s.no_tlp AS no_tlp_supplier, u.nama_user AS nama_admin " +
                           "FROM pembelian_bahan pb " +
                           "JOIN supplier s ON pb.id_supplier = s.id_supplier " +
                           "JOIN user u ON pb.id_user = u.id_user " +
                           "WHERE pb.id_pembelian = ?";

        // Query 2: Matrix Detail Item Belanjaan
        String sqlDetail = "SELECT dp.id_detail_pembelian, b.nama_bahan, dp.jumlah, " +
                           "b.satuan, CAST(dp.harga_beli AS DOUBLE) AS harga_beli, CAST(dp.subtotal AS DOUBLE) AS subtotal " +
                           "FROM detail_pembelian dp " +
                           "JOIN bahan b ON dp.id_bahan = b.id_bahan " +
                           "WHERE dp.id_pembelian = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement psHeader = conn.prepareStatement(sqlHeader);
             PreparedStatement psDetail = conn.prepareStatement(sqlDetail))
        {
            // 1. EKSTRAKSI DATA HEADER UNTUK METADATA PARAMETER
            psHeader.setString(1, idPembelian);
            
            try (ResultSet rsHeader = psHeader.executeQuery())
            {
                if (!rsHeader.next())
                {
                    throw new SQLException("Dokumen transaksi restock dengan ID " + idPembelian + " tidak ditemukan.");
                }

                // Pemetaan Parameter JasperReport (Harus presisi dengan properti nama di JRXML)
                Map<String, Object> parameters = new HashMap<>();
                parameters.put("id_pembelian", idPembelian);
                parameters.put("tanggal_pembelian", rsHeader.getTimestamp("tanggal_pembelian").toString());
                parameters.put("nama_admin", rsHeader.getString("nama_admin"));
                parameters.put("nama_supplier", rsHeader.getString("nama_supplier"));
                parameters.put("alamat_supplier", rsHeader.getString("alamat_supplier"));
                parameters.put("no_tlp_supplier", rsHeader.getString("no_tlp_supplier"));
                parameters.put("total_beli", rsHeader.getDouble("total_beli"));

                // 2. EKSTRAKSI DATA DETAIL SEBAGAI REPORT DATA SOURCE
                psDetail.setString(1, idPembelian);
                
                try (ResultSet rsDetail = psDetail.executeQuery())
                {
                    // Membungkus ResultSet ke dalam adapter data source Jasper
                    JRResultSetDataSource dataSource = new JRResultSetDataSource(rsDetail);

                    // 3. RESOURCE COMPILATION & FILLING MANAGEMENT
                    // Memprioritaskan pembacaan berkas biner (.jasper) untuk performa eksekusi instan
                    java.io.InputStream reportStream = getClass().getResourceAsStream("/com/nasgor/pos/resources/reports/InvoiceRestock.jasper");
                    
                    if (reportStream == null)
                    {
                        System.out.println("[Print Info] Berkas biner .jasper tidak tersedia. Mengompilasi source JRXML...");
                        java.io.InputStream jrxmlStream = getClass().getResourceAsStream("/com/nasgor/pos/resources/reports/InvoiceRestock.jrxml");
                        
                        if (jrxmlStream == null)
                        {
                            throw new java.io.FileNotFoundException("Template InvoiceRestock (JRXML/Jasper) gagal dimuat dari resource path.");
                        }
                        
                        JasperReport jr = JasperCompileManager.compileReport(jrxmlStream);
                        JasperPrint jp = JasperFillManager.fillReport(jr, parameters, dataSource);
                        JasperViewer.viewReport(jp, false); // Parameter false agar aplikasi utama tidak ikut tertutup
                    }
                    else
                    {
                        // Bypass kompilasi, langsung lakukan injeksi data fill report
                        JasperPrint jp = JasperFillManager.fillReport(reportStream, parameters, dataSource);
                        JasperViewer.viewReport(jp, false);
                    }
                }
            }
        }
        catch (NoClassDefFoundError e)
        {
            System.err.println("[Critical Error] Classpath library pendukung tidak lengkap: " + e.getMessage());
            javax.swing.JOptionPane.showMessageDialog(null, 
                "Gagal memuat sistem cetak.\nPastikan ekosistem Apache Commons & Jackson terinstal sempurna.", 
                "Class Load Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
        catch (Exception e)
        {
            System.err.println("[Invoice Print Error] Kegagalan runtime cetak: " + e.getMessage());
            javax.swing.JOptionPane.showMessageDialog(null, 
                "Gagal mencetak invoice pembelian:\n" + e.getMessage(), 
                "Print Engine Exception", javax.swing.JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
}