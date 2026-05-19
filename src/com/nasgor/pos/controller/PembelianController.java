package com.nasgor.pos.controller;

import com.nasgor.pos.config.DatabaseConfig;
import com.nasgor.pos.model.PembelianBahanModel;
import com.nasgor.pos.model.DetailPembelianModel;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class PembelianController 
{
    /**
     * Mengambil seluruh riwayat faktur pembelian bahan baku untuk tabel master pelaporan.
     */
    public List<PembelianBahanModel> getAllPembelian()
    {
        List<PembelianBahanModel> listPembelian = new ArrayList<>();
        String sql = "SELECT * FROM pembelian_bahan ORDER BY tanggal_pembelian DESC";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery())
        {
            while (rs.next())
            {
                PembelianBahanModel beli = new PembelianBahanModel();
                beli.setIdPembelian(rs.getString("id_pembelian"));
                beli.setIdUser(rs.getString("id_user"));
                beli.setIdSupplier(rs.getString("id_supplier"));
                beli.setTanggalPembelian(rs.getTimestamp("tanggal_pembelian"));
                beli.setTotalBeli(rs.getDouble("total_beli"));
                
                listPembelian.add(beli);
            }
        }
        catch (SQLException e)
        {
            System.err.println("[DB Error] Gagal memuat riwayat pembelian: " + e.getMessage());
        }

        return listPembelian;
    }

    /**
     * Generator ID Pembelian Dinamis (Format: BLI-YYYYMMDD-001)
     */
    public String generateIdPembelian()
    {
        String datePrefix = new SimpleDateFormat("yyyyMMdd").format(new Date());
        String prefix = "BLI-" + datePrefix + "-";
        int lastSeq = 0;

        String sql = "SELECT CAST(RIGHT(id_pembelian, 3) AS UNSIGNED) AS last_seq " +
                     "FROM pembelian_bahan WHERE id_pembelian LIKE ? " +
                     "ORDER BY last_seq DESC LIMIT 1";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, prefix + "%");
            
            try (ResultSet rs = ps.executeQuery())
            {
                if (rs.next())
                {
                    lastSeq = rs.getInt("last_seq");
                }
            }
            lastSeq++;
        }
        catch (SQLException e)
        {
            System.err.println("[IdGenerator] Error Pembelian ID: " + e.getMessage());
            if (lastSeq == 0)
            {
                lastSeq = 1;
            }
        }

        return String.format("%s%03d", prefix, lastSeq);
    }

    /**
     * + prosesRestockBahan() : boolean
     * Mengeksekusi I/O database secara Batch dan Atomic.
     * Operasi: INSERT Header -> INSERT Detail -> UPDATE Stok Bahan Baku (Bertambah).
     */
    public boolean prosesRestockBahan(PembelianBahanModel header, List<DetailPembelianModel> listDetail)
    {
        String sqlHeader = "INSERT INTO pembelian_bahan (id_pembelian, id_user, id_supplier, tanggal_pembelian, total_beli) VALUES (?, ?, ?, CURRENT_TIMESTAMP, ?)";
        String sqlDetail = "INSERT INTO detail_pembelian (id_detail_pembelian, id_pembelian, id_bahan, jumlah, harga_beli, subtotal) VALUES (?, ?, ?, ?, ?, ?)";
        
        // Logika penambahan stok aktual di gudang berdasarkan barang masuk
        String sqlUpdateStok = "UPDATE bahan SET stok = stok + ? WHERE id_bahan = ?";
        
        // Stateful retrieval untuk mencegah tabrakan ID Detail ("DTL-B-XXXXX")
        String sqlLastDetailSeq = "SELECT CAST(RIGHT(id_detail_pembelian, 5) AS UNSIGNED) AS last_seq " +
                                  "FROM detail_pembelian WHERE id_detail_pembelian LIKE 'DTL-B-%' " +
                                  "ORDER BY last_seq DESC LIMIT 1";

        Connection conn = null;

        try
        {
            conn = DatabaseConfig.getConnection();
            conn.setAutoCommit(false); 

            try (PreparedStatement psH = conn.prepareStatement(sqlHeader);
                 PreparedStatement psD = conn.prepareStatement(sqlDetail);
                 PreparedStatement psS = conn.prepareStatement(sqlUpdateStok);
                 PreparedStatement psSeq = conn.prepareStatement(sqlLastDetailSeq))
            {
                // 1. Eksekusi Header Pembelian
                psH.setString(1, header.getIdPembelian());
                psH.setString(2, header.getIdUser());
                psH.setString(3, header.getIdSupplier());
                psH.setDouble(4, header.getTotalBeli());
                psH.executeUpdate();

                // 2. Ambil state ID Detail Pembelian terakhir
                int lastDetailSequence = 0;
                try (ResultSet rsSeq = psSeq.executeQuery())
                {
                    if (rsSeq.next())
                    {
                        lastDetailSequence = rsSeq.getInt("last_seq");
                    }
                }

                // 3. Looping Pemasukan Detail Item (Memanfaatkan Model DTO)
                for (DetailPembelianModel detail : listDetail)
                {
                    lastDetailSequence++;
                    String idDetailGen = String.format("DTL-B-%05d", lastDetailSequence);

                    // A. Batch Insert Detail
                    psD.setString(1, idDetailGen); 
                    psD.setString(2, header.getIdPembelian());
                    psD.setString(3, detail.getIdBahan());
                    psD.setDouble(4, detail.getJumlah());
                    psD.setDouble(5, detail.getHargaBeli());
                    psD.setDouble(6, detail.getSubtotal());
                    psD.addBatch();

                    // B. Batch Update Penambahan Stok Fisik
                    psS.setDouble(1, detail.getJumlah());
                    psS.setString(2, detail.getIdBahan());
                    psS.addBatch();
                }

                // 4. Eksekusi Batch dan Commit
                psD.executeBatch();
                psS.executeBatch();
                
                conn.commit(); 
                return true;
            }
            catch (SQLException ex)
            {
                System.err.println("[ACID Rollback] Transaksi restock digagalkan. " + ex.getMessage());
                if (conn != null)
                {
                    conn.rollback();
                }
                return false;
            }
        }
        catch (SQLException e)
        {
            System.err.println("[DB Error] Koneksi bermasalah: " + e.getMessage());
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
                    System.err.println("[Resource Leak] Gagal mereset properti koneksi: " + e.getMessage());
                }
            }
        }
    }
}