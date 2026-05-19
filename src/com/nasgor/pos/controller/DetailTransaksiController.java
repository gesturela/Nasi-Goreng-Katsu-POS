package com.nasgor.pos.controller;

import com.nasgor.pos.config.DatabaseConfig;
import com.nasgor.pos.model.DetailTransaksiModel;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DetailTransaksiController 
{
    /**
     * Mengambil daftar item yang dibeli berdasarkan ID Transaksi induk.
     */
    public List<DetailTransaksiModel> getDetailByTransaksi(String idTransaksi)
    {
        List<DetailTransaksiModel> listDetail = new ArrayList<>();
        
        // Relasi JOIN opsional bisa ditambahkan di sini jika ingin menarik nama menu secara langsung,
        // namun untuk mapping murni ke model, kita ambil data literal dari tabel detail_transaksi.
        String sql = "SELECT * FROM detail_transaksi WHERE id_transaksi = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, idTransaksi);
            
            try (ResultSet rs = ps.executeQuery())
            {
                while (rs.next())
                {
                    DetailTransaksiModel detail = new DetailTransaksiModel();
                    detail.setIdDetailTransaksi(rs.getString("id_detail_transaksi"));
                    detail.setIdTransaksi(rs.getString("id_transaksi"));
                    detail.setIdMenu(rs.getString("id_menu"));
                    detail.setJumlah(rs.getInt("jumlah"));
                    detail.setHargaSnapshot(rs.getDouble("harga_snapshot"));
                    detail.setSubtotal(rs.getDouble("subtotal"));
                    
                    listDetail.add(detail);
                }
            }
        }
        catch (SQLException e)
        {
            System.err.println("[DB Error] Gagal memuat detail transaksi " + idTransaksi + ": " + e.getMessage());
        }

        return listDetail;
    }
    
    /**
     * Menghitung total item terjual dari menu tertentu (Analitik Penjualan).
     */
    public int getTotalTerjualByMenu(String idMenu)
    {
        int totalQty = 0;
        String sql = "SELECT SUM(jumlah) AS total_terjual FROM detail_transaksi WHERE id_menu = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, idMenu);
            
            try (ResultSet rs = ps.executeQuery())
            {
                if (rs.next())
                {
                    totalQty = rs.getInt("total_terjual");
                }
            }
        }
        catch (SQLException e)
        {
            System.err.println("[Analytics Error] Gagal mengkalkulasi total terjual menu: " + e.getMessage());
        }
        
        return totalQty;
    }
}