package com.nasgor.pos.controller;

import com.nasgor.pos.config.DatabaseConfig;
import com.nasgor.pos.model.KategoriModel;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller untuk menangani seluruh operasi CRUD pada tabel 'kategori'.
 */
public class KategoriController
{
    public KategoriController()
    {
    }

    /**
     * Mengambil seluruh data kategori dari database.
     * @return List kumpulan objek KategoriModel
     */
    public List<KategoriModel> ambilSemuaKategori()
    {
        List<KategoriModel> listKategori = new ArrayList<>();
        String sql = "SELECT id_kategori, nama_kategori FROM kategori_menu ORDER BY id_kategori ASC";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery())
        {
            while (rs.next())
            {
                KategoriModel kategori = new KategoriModel(
                    rs.getString("id_kategori"),
                    rs.getString("nama_kategori")
                );
                listKategori.add(kategori);
            }
        }
        catch (SQLException e)
        {
            System.err.println("[Controller Error] Gagal fetch data kategori: " + e.getMessage());
        }
        return listKategori;
    }

    /**
     * Menyimpan data kategori baru ke database.
     * @param kategori Objek KategoriModel
     * @return boolean True jika baris data berhasil ditambahkan
     */
    public boolean tambahKategori(KategoriModel kategori)
    {
        String sql = "INSERT INTO kategori_menu (id_kategori, nama_kategori) VALUES (?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, kategori.getIdKategori());
            ps.setString(2, kategori.getNamaKategori());
            
            return ps.executeUpdate() > 0;
        }
        catch (SQLException e)
        {
            System.err.println("[Controller Error] Gagal insert data kategori: " + e.getMessage());
            return false;
        }
    }

    /**
     * Memperbarui nama kategori berdasarkan ID.
     * @param kategori Objek KategoriModel berisi ID target dan nama baru
     * @return boolean True jika baris data berhasil diperbarui
     */
    public boolean ubahKategori(KategoriModel kategori)
    {
        String sql = "UPDATE kategori_menu SET nama_kategori = ? WHERE id_kategori = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, kategori.getNamaKategori());
            ps.setString(2, kategori.getIdKategori());
            
            return ps.executeUpdate() > 0;
        }
        catch (SQLException e)
        {
            System.err.println("[Controller Error] Gagal update data kategori: " + e.getMessage());
            return false;
        }
    }

    /**
     * Menghapus data kategori secara aman dengan isolasi integritas relasi.
     * @param idKategori String ID primary key kategori yang akan dihapus
     * @return int Kode Status (1: Sukses, 0: Tidak ditemukan, -1: Gagal karena terikat data Menu, -2: Fatal SQL Error)
     */
    public int hapusKategori(String idKategori)
    {
        String sql = "DELETE FROM kategori_menu WHERE id_kategori = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, idKategori);
            int rowsAffected = ps.executeUpdate();
            
            if (rowsAffected > 0)
            {
                return 1; // SUKSES
            }
            else
            {
                return 0; // NOT FOUND
            }
        }
        catch (SQLException e)
        {
            // Tangkap Error MySQL 1451: Terikat dengan data tabel 'menu' (Foreign Key Constraint)
            if (e.getErrorCode() == 1451)
            {
                System.err.println("[Integrity Violation] Kategori gagal dihapus karena terikat dengan produk menu.");
                return -1; 
            }
            
            System.err.println("[Database Error] Kegagalan fatal query hapus kategori: " + e.getMessage());
            return -2;
        }
    }
}