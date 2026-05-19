package com.nasgor.pos.controller;

import com.nasgor.pos.config.DatabaseConfig;
import com.nasgor.pos.model.DetailTransaksiModel;
import com.nasgor.pos.model.Pesanan;
import com.nasgor.pos.model.TransaksiModel;
import com.nasgor.pos.utils.CurrencyHelper;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.table.DefaultTableModel;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.JRResultSetDataSource;
import net.sf.jasperreports.view.JasperViewer;
import java.io.InputStream;
import java.io.FileNotFoundException;
import javax.swing.JOptionPane;

public class KasirController
{
    // ==========================================
    // 1. ATRIBUT (Private) - Sesuai Diagram UML
    // ==========================================
    private String username;
    private String password;

    public KasirController()
    {
    }

    public KasirController(String username, String password)
    {
        this.username = username;
        this.password = password;
    }

    /**
     * + inputPesanan() : Pesanan
     * Method Factory untuk menginisialisasi objek Pesanan baru.
     */
    public Pesanan inputPesanan()
    {
        return new Pesanan();
    }

    /**
     * + prosesPembayaran() : boolean
     * Melakukan proses transaksi penjualan dengan mematuhi prinsip ACID dan Strict MVC.
     * Menggunakan Stateful Retrieval untuk menghasilkan ID Detail Transaksi secara dinamis.
     */
    public boolean prosesPembayaran(TransaksiModel header, java.util.List<DetailTransaksiModel> listDetail)
    {
        // 1. Deklarasi SQL Pre-compiled
        String sqlHeader = "INSERT INTO transaksi (id_transaksi, id_user, tanggal, total_harga, metode_bayar) VALUES (?, ?, CURRENT_TIMESTAMP, ?, ?)";
        
        String sqlDetail = "INSERT INTO detail_transaksi (id_detail_transaksi, id_transaksi, id_menu, jumlah, harga_snapshot, subtotal) VALUES (?, ?, ?, ?, ?, ?)";
        
        String sqlUpdateStok = "UPDATE bahan b " +
                               "JOIN resep r ON b.id_bahan = r.id_bahan " +
                               "SET b.stok = b.stok - (r.takaran * ?) " +
                               "WHERE r.id_menu = ?";

        // Kueri pengambilan state ID terakhir untuk mencegah Duplicate Entry Primary Key
        String sqlLastDetailSeq = "SELECT CAST(RIGHT(id_detail_transaksi, 5) AS UNSIGNED) AS last_seq " +
                                  "FROM detail_transaksi WHERE id_detail_transaksi LIKE 'DTL-J-%' " +
                                  "ORDER BY last_seq DESC LIMIT 1";

        Connection conn = null;

        try
        {
            conn = DatabaseConfig.getConnection();
            
            // Mengaktifkan mode Transaksi (ACID: Atomic, Consistent, Isolated, Durable)
            conn.setAutoCommit(false); 

            try (PreparedStatement psH = conn.prepareStatement(sqlHeader);
                 PreparedStatement psD = conn.prepareStatement(sqlDetail);
                 PreparedStatement psS = conn.prepareStatement(sqlUpdateStok);
                 PreparedStatement psSeq = conn.prepareStatement(sqlLastDetailSeq))
            {
                // 2. Eksekusi Header Transaksi (Menggunakan TransaksiModel)
                psH.setString(1, header.getIdTransaksi());
                psH.setString(2, header.getIdUser());
                psH.setDouble(3, header.getTotalHarga());
                psH.setString(4, header.getMetodeBayar()); 
                psH.executeUpdate();

                // 3. Retrieval State Sequence untuk ID Detail Transaksi
                int lastDetailSequence = 0;
                try (ResultSet rsSeq = psSeq.executeQuery())
                {
                    if (rsSeq.next())
                    {
                        lastDetailSequence = rsSeq.getInt("last_seq");
                    }
                }

                // 4. Iterasi Data Keranjang Belanja (Menggunakan List<DetailTransaksiModel>)
                for (DetailTransaksiModel detail : listDetail)
                {
                    // Increment stateful ID agar berlanjut dari database, bukan dari 1
                    lastDetailSequence++;
                    String idDetailGen = String.format("DTL-J-%05d", lastDetailSequence);

                    // A. Mapping Parameter Detail Transaksi
                    psD.setString(1, idDetailGen); 
                    psD.setString(2, header.getIdTransaksi());
                    psD.setString(3, detail.getIdMenu());
                    psD.setInt(4, detail.getJumlah());
                    psD.setDouble(5, detail.getHargaSnapshot());
                    psD.setDouble(6, detail.getSubtotal());
                    psD.addBatch();

                    // B. Mapping Parameter Update Stok Bahan Baku (Pengurangan)
                    psS.setInt(1, detail.getJumlah());
                    psS.setString(2, detail.getIdMenu());
                    psS.addBatch();
                }

                // 5. Eksekusi I/O Batch secara serentak ke Server DBMS
                psD.executeBatch();
                psS.executeBatch();
                
                // 6. Finalisasi: Tulis seluruh memori transaksi ke disk secara permanen
                conn.commit(); 
                return true;
            }
            catch (SQLException ex)
            {
                System.err.println("[ACID Rollback Triggered] Mendeteksi kegagalan batch statement, membatalkan transaksi...");
                if (conn != null)
                {
                    conn.rollback();
                }
                System.err.println("[Transaction Aborted] Terjadi kesalahan: " + ex.getMessage());
                return false;
            }
        }
        catch (SQLException e)
        {
            System.err.println("[Database Error] Koneksi terputus atau kueri tidak valid: " + e.getMessage());
            return false;
        }
        finally
        {
            // Mencegah Connection Pool Pollution
            if (conn != null)
            {
                try
                {
                    conn.setAutoCommit(true);
                    conn.close();
                }
                catch (SQLException e)
                {
                    System.err.println("[Resource Leak Error] Gagal mereset properti auto-commit: " + e.getMessage());
                }
            }
        }
    }

    /**
     * + cetakStruk() : void
     * Mencetak struk belanja terintegrasi menggunakan JasperReports.
     * Menggunakan pendekatan CQRS untuk pelaporan: memadukan parameter DTO dari memory 
     * dan ResultSet JOIN Data Source langsung dari database untuk efisiensi I/O.
     */
    public void cetakStruk(String idTrx, java.util.Map<String, Object> parameters, java.sql.Connection conn)
    {
        String sqlDetail = "SELECT dt.id_detail_transaksi, m.nama_menu, dt.jumlah, dt.harga_snapshot, dt.subtotal " +
                           "FROM detail_transaksi dt " +
                           "JOIN menu m ON dt.id_menu = m.id_menu " +
                           "WHERE dt.id_transaksi = ?";

        try (java.sql.PreparedStatement psD = conn.prepareStatement(sqlDetail))
        {
            psD.setString(1, idTrx);
            
            try (java.sql.ResultSet rsD = psD.executeQuery())
            {
                net.sf.jasperreports.engine.JRResultSetDataSource dataSource = 
                    new net.sf.jasperreports.engine.JRResultSetDataSource(rsD);

                net.sf.jasperreports.engine.JasperReport jasperReport = null;

                String pathJasper = "/com/nasgor/pos/resources/reports/StrukKasir.jasper";
                String pathJrxml  = "/com/nasgor/pos/resources/reports/StrukKasir.jrxml";

                java.io.InputStream reportStream = getClass().getResourceAsStream(pathJasper);
                
                if (reportStream != null)
                {
                    System.out.println("[Print Info] Memuat objek laporan dari berkas biner .jasper...");
                    jasperReport = (net.sf.jasperreports.engine.JasperReport) net.sf.jasperreports.engine.util.JRLoader.loadObject(reportStream);
                }
                else
                {
                    System.out.println("[Print Warning] Berkas .jasper tidak ditemukan. Fallback ke kompilasi dinamis JRXML...");
                    java.io.InputStream jrxmlStream = getClass().getResourceAsStream(pathJrxml);
                    
                    if (jrxmlStream == null)
                    {
                        throw new java.io.FileNotFoundException("Kritis: Berkas template StrukKasir tidak ditemukan di direktori resource package!");
                    }
                    
                    jasperReport = net.sf.jasperreports.engine.JasperCompileManager.compileReport(jrxmlStream);
                }

                if (jasperReport != null)
                {
                    net.sf.jasperreports.engine.JasperPrint jasperPrint = 
                        net.sf.jasperreports.engine.JasperFillManager.fillReport(jasperReport, parameters, dataSource);
                        
                    net.sf.jasperreports.view.JasperViewer.viewReport(jasperPrint, false);
                }
            }
        }
        catch (NoClassDefFoundError e)
        {
            System.err.println("[Fatal Classpath Error] Kegagalan inisialisasi library Jasper: " + e.getMessage());
            javax.swing.JOptionPane.showMessageDialog(null, 
                "Gagal memuat engine cetak struk.\nPastikan pustaka pendukung JasperReports telah dimasukkan ke Library proyek.", 
                "Missing Dependency", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
        catch (Exception e)
        {
            System.err.println("[Print Error] Kegagalan sistem cetak internal: " + e.getMessage());
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(null, 
                "Gagal mencetak struk belanja:\n" + e.getMessage(), 
                "Print System Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }
}