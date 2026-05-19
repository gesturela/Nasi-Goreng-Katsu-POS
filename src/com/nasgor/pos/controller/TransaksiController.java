package com.nasgor.pos.controller;

import com.nasgor.pos.config.DatabaseConfig;
import com.nasgor.pos.model.TransaksiModel;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class TransaksiController 
{
    /**
     * Mengambil seluruh riwayat transaksi untuk dirender pada JTable Laporan.
     */
    public List<TransaksiModel> getAllTransaksi()
    {
        List<TransaksiModel> listTransaksi = new ArrayList<>();
        String sql = "SELECT * FROM transaksi ORDER BY tanggal DESC";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery())
        {
            while (rs.next())
            {
                TransaksiModel trx = new TransaksiModel();
                trx.setIdTransaksi(rs.getString("id_transaksi"));
                trx.setIdUser(rs.getString("id_user"));
                trx.setTanggal(rs.getTimestamp("tanggal"));
                trx.setTotalHarga(rs.getDouble("total_harga"));
                trx.setMetodeBayar(rs.getString("metode_bayar"));
                
                listTransaksi.add(trx);
            }
        }
        catch (SQLException e)
        {
            System.err.println("[DB Error] Gagal memuat riwayat transaksi: " + e.getMessage());
        }

        return listTransaksi;
    }

    /**
     * Generator ID Transaksi Dinamis berdasarkan tanggal aktual.
     * Format: TRX-YYYYMMDD-001 (Contoh: TRX-20260520-001)
     */
    public String generateIdTransaksi()
    {
        String datePrefix = new SimpleDateFormat("yyyyMMdd").format(new Date());
        String prefix = "TRX-" + datePrefix + "-";
        int lastSeq = 0;

        String sql = "SELECT CAST(RIGHT(id_transaksi, 3) AS UNSIGNED) AS last_seq " +
                     "FROM transaksi WHERE id_transaksi LIKE ? " +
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
            System.err.println("[IdGenerator] Error Transaksi ID: " + e.getMessage());
            if (lastSeq == 0)
            {
                lastSeq = 1;
            }
        }

        return String.format("%s%03d", prefix, lastSeq);
    }
}