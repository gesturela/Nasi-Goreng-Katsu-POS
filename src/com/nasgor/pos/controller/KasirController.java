package com.nasgor.pos.controller;

import com.nasgor.pos.config.DatabaseConfig;
import com.nasgor.pos.model.Pesanan;
import com.nasgor.pos.utils.CurrencyHelper;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import javax.swing.table.DefaultTableModel;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.JRResultSetDataSource;
import net.sf.jasperreports.view.JasperViewer;
import org.mindrot.jbcrypt.BCrypt;
import com.nasgor.pos.utils.IdGenerator;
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

    // ==========================================
    // 2. METHOD UTAMA (Controller Logic)
    // ==========================================

    /**
     * + login() : boolean
     * Verifikasi kredensial menggunakan hashing BCrypt.
     */
    public boolean login()
    {
        String sql = "SELECT password FROM user WHERE username = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, this.username);
            
            try (ResultSet rs = ps.executeQuery())
            {
                if (rs.next())
                {
                    String hashedInDB = rs.getString("password");
                    // Membandingkan plain text dari UI dengan hash di DB
                    return BCrypt.checkpw(this.password, hashedInDB);
                }
            }
        }
        catch (SQLException e)
        {
            System.err.println("[Auth Error] " + e.getMessage());
        }
        return false;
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
     * Melakukan proses pembayaran dengan transaksi ACID dan optimasi batch processing.
     */
    public boolean prosesPembayaran(String idTrx, String idUser, double total, String metode, DefaultTableModel model)
    {
        // SQL Header: Mengacu pada tabel `transaksi`
        String sqlHeader = "INSERT INTO transaksi (id_transaksi, id_user, tanggal, total_harga, metode_bayar) VALUES (?, ?, CURRENT_TIMESTAMP, ?, ?)";
        
        // SQL Detail: Mengacu pada tabel `detail_transaksi`
        String sqlDetail = "INSERT INTO detail_transaksi (id_detail_transaksi, id_transaksi, id_menu, jumlah, harga_snapshot, subtotal) VALUES (?, ?, ?, ?, ?, ?)";
        
        // SQL Stok: Optimasi JOIN antara `bahan` dan `resep` untuk pemotongan stok otomatis
        String sqlUpdateStok = "UPDATE bahan b " +
                            "JOIN resep r ON b.id_bahan = r.id_bahan " +
                            "SET b.stok = b.stok - (r.takaran * ?) " +
                            "WHERE r.id_menu = ?";

        try (Connection conn = DatabaseConfig.getConnection())
        {
            // Mengaktifkan mode Transaksi (ACID: Atomic, Consistent, Isolated, Durable)
            conn.setAutoCommit(false); 

            try (PreparedStatement psH = conn.prepareStatement(sqlHeader);
                PreparedStatement psD = conn.prepareStatement(sqlDetail);
                PreparedStatement psS = conn.prepareStatement(sqlUpdateStok))
            {
                // 1. Eksekusi Header Transaksi
                psH.setString(1, idTrx);
                psH.setString(2, idUser);
                psH.setDouble(3, total);
                psH.setString(4, metode); // Pastikan input: 'Tunai', 'QRIS', atau 'Transfer'
                psH.executeUpdate();

                // 2. Iterasi Keranjang Belanja
                for (int i = 0; i < model.getRowCount(); i++)
                {
                    // Ambil data dari model tabel (View)
                    String idMenu = model.getValueAt(i, 0).toString();
                    int qty = Integer.parseInt(model.getValueAt(i, 3).toString());
                    
                    // Prioritas: Ambil harga asli dari kolom hidden (index 4) untuk menghindari NumberFormatException
                    double hargaSnapshot = CurrencyHelper.parseRupiah(model.getValueAt(i, 2).toString());
                    double subtotalItem = qty * hargaSnapshot;

                    // Set Parameter Detail Transaksi
                    // Menggunakan IdGenerator.generateDetailId() sesuai instruksi
                    psD.setString(1, IdGenerator.generateDetailId()); 
                    psD.setString(2, idTrx);
                    psD.setString(3, idMenu);
                    psD.setInt(4, qty);
                    psD.setDouble(5, hargaSnapshot);
                    psD.setDouble(6, subtotalItem);
                    psD.addBatch();

                    // Set Parameter Update Stok
                    // Logika: mengurangi stok bahan baku berdasarkan takaran di resep * jumlah porsi
                    psS.setInt(1, qty);
                    psS.setString(2, idMenu);
                    psS.addBatch();
                }

                // Eksekusi Batch untuk efisiensi performa I/O Database
                psD.executeBatch();
                psS.executeBatch();
                
                // Finalisasi: Simpan semua perubahan secara permanen
                conn.commit(); 
                return true;
            }
            catch (SQLException ex)
            {
                // Jika terjadi satu saja kegagalan, batalkan seluruh rangkaian (Rollback)
                conn.rollback(); 
                System.err.println("[Transaction Aborted] Terjadi kesalahan: " + ex.getMessage());
                return false;
            }
        }
        catch (SQLException e)
        {
            System.err.println("[Database Error] Koneksi terputus atau query tidak valid: " + e.getMessage());
            return false;
        }
    }

    /**
     * Cetak Struk Belanja Terintegrasi (Standar POS Industri)
     * Melakukan pre-fetching data transaksi langsung dari database untuk akurasi audit.
     */
    public void cetakStruk(String idTrx, String uangBayar, String kembalian)
    {
        // Query 1: Metadata Header Transaksi
        String sqlHeader = "SELECT t.tanggal, t.total_harga, t.metode_bayar, u.nama_user " +
                        "FROM transaksi t " +
                        "JOIN user u ON t.id_user = u.id_user " +
                        "WHERE t.id_transaksi = ?";
                        
        // Query 2: Matrix Baris Detail Item (Menarik id_detail_transaksi sesuai JRXML baru)
        String sqlDetail = "SELECT dt.id_detail_transaksi, m.nama_menu, dt.jumlah, dt.harga_snapshot, dt.subtotal " +
                        "FROM detail_transaksi dt " +
                        "JOIN menu m ON dt.id_menu = m.id_menu " +
                        "WHERE dt.id_transaksi = ?";

        try (Connection conn = DatabaseConfig.getConnection();
            PreparedStatement psH = conn.prepareStatement(sqlHeader);
            PreparedStatement psD = conn.prepareStatement(sqlDetail))
        {
            // 1. Ambil Data Header Transaksi
            psH.setString(1, idTrx);
            
            try (ResultSet rsH = psH.executeQuery())
            {
                if (!rsH.next())
                {
                    throw new SQLException("Data transaksi dengan ID " + idTrx + " tidak ditemukan!");
                }
                
                // Ekstraksi nilai database murni
                String tanggalTrx = rsH.getTimestamp("tanggal").toString();
                double totalHarga = rsH.getDouble("total_harga");
                String metodeBayar = rsH.getString("metode_bayar");
                String namaKasir = rsH.getString("nama_user");

                // 2. Petakan ke Parameter JasperReports (Sesuai tipe data String di JRXML)
                Map<String, Object> parameters = new HashMap<>();
                parameters.put("id_transaksi", idTrx);
                parameters.put("nama_kasir", namaKasir);
                parameters.put("tanggal", tanggalTrx);
                parameters.put("metode_bayar", metodeBayar);
                parameters.put("total_harga", CurrencyHelper.formatRupiah(totalHarga));
                parameters.put("uang_bayar", uangBayar);
                parameters.put("kembalian", kembalian);

                // 3. Ambil Data Detail Item (Data Source)
                psD.setString(1, idTrx);
                
                try (ResultSet rsD = psD.executeQuery())
                {
                    // Bungkus ResultSet ke dalam data source Jasper
                    JRResultSetDataSource dataSource = 
                        new JRResultSetDataSource(rsD);

                    // 4. Load Kompilasi Layout Laporan (.jasper lebih disukai untuk bypass Digester)
                    // Jika masih menggunakan .jrxml, gunakan JasperCompileManager terlebih dahulu
                    InputStream reportStream = getClass().getResourceAsStream("/com/nasgor/pos/resources/reports/StrukKasir.jasper");
                    
                    if (reportStream == null)
                    {
                        // Fallback compile jika file biner .jasper belum digenerate oleh IDE Studio
                        System.out.println("[Print Info] Membaca raw JRXML untuk kompilasi...");
                        InputStream jrxmlStream = getClass().getResourceAsStream("/com/nasgor/pos/resources/reports/StrukKasir.jrxml");
                        
                        if (jrxmlStream == null)
                        {
                            throw new FileNotFoundException("File template StrukKasir tidak ditemukan!");
                        }
                        
                        JasperReport jr =JasperCompileManager.compileReport(jrxmlStream);
                        JasperPrint jp = JasperFillManager.fillReport(jr, parameters, dataSource);
                        JasperViewer.viewReport(jp, false);
                    }
                    else
                    {
                        // Eksekusi langsung fill menggunakan biner .jasper (Sangat cepat dan efisien)
                        JasperPrint jp = JasperFillManager.fillReport(reportStream, parameters, dataSource);
                        JasperViewer.viewReport(jp, false);
                    }
                }
            }
        }
        catch (NoClassDefFoundError e)
        {
            // Penanganan preventif jika ekosistem classpath Apache Commons/Jackson belum lengkap
            System.err.println("[Fatal Classpath Error] Terjadi kegagalan inisialisasi library Jasper: " + e.getMessage());
            JOptionPane.showMessageDialog(null, 
                "Gagal memuat engine cetak struk.\nPastikan library Jackson & Commons Logging sudah terpasang.", 
                "Missing Dependency", JOptionPane.ERROR_MESSAGE);
        }
        catch (Exception e)
        {
            System.err.println("[Print Error] Kegagalan sistem cetak internal: " + e.getMessage());
            JOptionPane.showMessageDialog(null, 
                "Gagal mencetak struk belanja:\n" + e.getMessage(), 
                "Print System Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    // ==========================================
    // 3. GETTER & SETTER (Enkapsulasi)
    // ==========================================
    public String getUsername() { return username; }
    public void setUsername(String u) { this.username = u; }
    public String getPassword() { return password; }
    public void setPassword(String p) { this.password = p; }
}