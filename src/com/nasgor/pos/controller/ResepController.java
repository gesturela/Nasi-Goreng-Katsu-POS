package com.nasgor.pos.controller;

import com.nasgor.pos.config.DatabaseConfig;
import com.nasgor.pos.model.ResepModel;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller untuk mengisolasi dan menangani seluruh operasi CRUD pada tabel 'resep'.
 */
public class ResepController
{
    public ResepController()
    {
    }

    /**
     * Menarik daftar resep bahan baku spesifik berdasarkan filter ID Menu tertentu.
     * Sangat berguna untuk memuat komposisi dapur saat item menu diklik.
     * @param idMenu Target ID Menu produk penjualan
     * @return List kumpulan objek ResepModel komplit dengan nama bahan baku
     */
    public List<ResepModel> ambilResepBerdasarkanMenu(String idMenu)
    {
        List<ResepModel> listResep = new ArrayList<>();
        String sql = "SELECT r.id_resep, r.id_menu, r.id_bahan, r.takaran, r.satuan_takaran, b.nama_bahan " +
                     "FROM resep r " +
                     "JOIN bahan b ON r.id_bahan = b.id_bahan " +
                     "WHERE r.id_menu = ? ORDER BY r.id_resep ASC";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, idMenu);
            try (ResultSet rs = ps.executeQuery())
            {
                while (rs.next())
                {
                    ResepModel resep = new ResepModel();
                    resep.setIdResep(rs.getString("id_resep"));
                    resep.setIdMenu(rs.getString("id_menu"));
                    resep.setIdBahan(rs.getString("id_bahan"));
                    resep.setTakaran(rs.getDouble("takaran"));
                    resep.setSatuanTakaran(rs.getString("satuan_takaran"));
                    resep.setNamaBahan(rs.getString("nama_bahan")); // Diambil dari tabel bahan baku lewat JOIN
                    
                    listResep.add(resep);
                }
            }
        }
        catch (SQLException e)
        {
            System.err.println("[Controller Error] Gagal fetch data resep relasional: " + e.getMessage());
        }
        return listResep;
    }

    /**
     * Menyimpan data resep/komposisi baru ke database.
     * @param resep Objek entitas ResepModel berisi takaran porsi produk
     * @return boolean True jika baris data berhasil masuk ke database
     */
    public boolean tambahResep(ResepModel resep)
    {
        String sql = "INSERT INTO resep (id_resep, id_menu, id_bahan, takaran, satuan_takaran) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, resep.getIdResep());
            ps.setString(2, resep.getIdMenu());
            ps.setString(3, resep.getIdBahan());
            ps.setDouble(4, resep.getTakaran());
            ps.setString(5, resep.getSatuanTakaran());
            
            return ps.executeUpdate() > 0;
        }
        catch (SQLException e)
        {
            System.err.println("[Controller Error] Gagal insert data resep: " + e.getMessage());
            return false;
        }
    }

    /**
     * Memperbarui kuantitas takaran atau satuan ukur resep berdasarkan ID Resep.
     * @param resep Objek entitas ResepModel yang membawa data perubahan baru
     * @return boolean True jika perubahan berhasil disimpan ke disk database
     */
    public boolean ubahResep(ResepModel resep)
    {
        String sql = "UPDATE resep SET id_menu = ?, id_bahan = ?, takaran = ?, satuan_takaran = ? WHERE id_resep = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, resep.getIdMenu());
            ps.setString(2, resep.getIdBahan());
            ps.setDouble(3, resep.getTakaran());
            ps.setString(4, resep.getSatuanTakaran());
            ps.setString(5, resep.getIdResep());
            
            return ps.executeUpdate() > 0;
        }
        catch (SQLException e)
        {
            System.err.println("[Controller Error] Gagal update data resep: " + e.getMessage());
            return false;
        }
    }

    /**
     * Menghapus baris data resep secara bersih dari database.
     * @param idResep Target primary key id_resep yang akan dieksekusi
     * @return int Status Code (1: Sukses, 0: Data tidak ditemukan, -2: Fatal SQL Error)
     */
    public int hapusResep(String idResep)
    {
        String sql = "DELETE FROM resep WHERE id_resep = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, idResep);
            int rowsAffected = ps.executeUpdate();
            
            if (rowsAffected > 0)
            {
                return 1; // OPERASI BERHASIL
            }
            else
            {
                return 0; // RECORD TIDAK DITEMUKAN
            }
        }
        catch (SQLException e)
        {
            System.err.println("[Database Error] Kesalahan fatal kueri data resep: " + e.getMessage());
            return -2;
        }
    }
}