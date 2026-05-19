package com.nasgor.pos.controller;

import com.nasgor.pos.config.DatabaseConfig;
import com.nasgor.pos.model.BahanModel;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller untuk mengisolasi dan menangani seluruh operasi CRUD pada tabel 'bahan'.
 */
public class BahanController
{
    public BahanController()
    {
    }

    /**
     * Menarik seluruh data bahan baku dari database.
     * @return List kumpulan objek BahanModel
     */
    public List<BahanModel> ambilSemuaBahan()
    {
        List<BahanModel> listBahan = new ArrayList<>();
        String sql = "SELECT id_bahan, nama_bahan, stok, satuan FROM bahan ORDER BY id_bahan ASC";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery())
        {
            while (rs.next())
            {
                BahanModel bahan = new BahanModel(
                    rs.getString("id_bahan"),
                    rs.getString("nama_bahan"),
                    rs.getDouble("stok"),
                    rs.getString("satuan")
                );
                listBahan.add(bahan);
            }
        }
        catch (SQLException e)
        {
            System.err.println("[Controller Error] Gagal fetch data bahan: " + e.getMessage());
        }
        return listBahan;
    }

    /**
     * Menyimpan data bahan baku baru ke database.
     * @param bahan Objek entitas BahanModel yang akan divalidasi dan disimpan
     * @return boolean True jika baris data berhasil masuk ke database
     */
    public boolean tambahBahan(BahanModel bahan)
    {
        String sql = "INSERT INTO bahan (id_bahan, nama_bahan, stok, satuan) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, bahan.getIdBahan());
            ps.setString(2, bahan.getNamaBahan());
            ps.setDouble(3, bahan.getStok());
            ps.setString(4, bahan.getSatuan());
            
            return ps.executeUpdate() > 0;
        }
        catch (SQLException e)
        {
            System.err.println("[Controller Error] Gagal insert data bahan: " + e.getMessage());
            return false;
        }
    }

    /**
     * Memperbarui atribut nama bahan dan satuan berdasarkan ID Bahan.
     * Note: Perubahan stok secara masal dilarang lewat sini, wajib melalui transaksi pembelian/restock.
     */
    public boolean ubahBahan(BahanModel bahan)
    {
        String sql = "UPDATE bahan SET nama_bahan = ?, stok = ?, satuan = ? WHERE id_bahan = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, bahan.getNamaBahan());
            ps.setDouble(2, bahan.getStok());
            ps.setString(3, bahan.getSatuan());
            ps.setString(4, bahan.getIdBahan());

            return ps.executeUpdate() > 0;
        }
        catch (SQLException e)
        {
            System.err.println("[Controller Error] Gagal update data bahan: " + e.getMessage());
            return false;
        }
    }

    /**
     * Menghapus bahan secara aman dengan menangkap penolakan relasi database.
     * @param idBahan String target primary key id_bahan
     * @return int Status Code (1: Sukses, 0: Data Hilang/Tidak ditemukan, -1: Terikat Relasi Restock/Resep, -2: Fatal SQL Error)
     */
    public int hapusBahan(String idBahan)
    {
        String sql = "DELETE FROM bahan WHERE id_bahan = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, idBahan);
            int rowsAffected = ps.executeUpdate();
            
            if (rowsAffected > 0)
            {
                return 1; // OPERASI BERHASIL
            }
            else
            {
                return 0; // RECORD TARGET TIDAK DITEMUKAN
            }
        }
        catch (SQLException e)
        {
            // Menangkap Error Code 1451 MySQL (Constraint Violation dari fk_dtl_beli_bahan / resep)
            if (e.getErrorCode() == 1451)
            {
                System.err.println("[Integrity Violation] Gagal hapus. Bahan terikat di detail_pembelian atau resep.");
                return -1; 
            }
            
            System.err.println("[Database Error] Kesalahan fatal query data bahan: " + e.getMessage());
            return -2;
        }
    }
}