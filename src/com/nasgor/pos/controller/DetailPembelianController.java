package com.nasgor.pos.controller;

import com.nasgor.pos.config.DatabaseConfig;
import com.nasgor.pos.model.DetailPembelianModel;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DetailPembelianController 
{
    /**
     * Membaca daftar rincian bahan baku yang masuk pada satu sesi faktur pembelian.
     */
    public List<DetailPembelianModel> getDetailByPembelian(String idPembelian)
    {
        List<DetailPembelianModel> listDetail = new ArrayList<>();
        String sql = "SELECT * FROM detail_pembelian WHERE id_pembelian = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, idPembelian);
            
            try (ResultSet rs = ps.executeQuery())
            {
                while (rs.next())
                {
                    DetailPembelianModel detail = new DetailPembelianModel();
                    detail.setIdDetailPembelian(rs.getString("id_detail_pembelian"));
                    detail.setIdPembelian(rs.getString("id_pembelian"));
                    detail.setIdBahan(rs.getString("id_bahan"));
                    detail.setJumlah(rs.getDouble("jumlah"));
                    detail.setHargaBeli(rs.getDouble("harga_beli"));
                    detail.setSubtotal(rs.getDouble("subtotal"));
                    
                    listDetail.add(detail);
                }
            }
        }
        catch (SQLException e)
        {
            System.err.println("[DB Error] Gagal memuat detail faktur pembelian: " + e.getMessage());
        }

        return listDetail;
    }
}