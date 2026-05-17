package com.nasgor.pos.controller;

import com.nasgor.pos.config.DatabaseConfig;
import com.nasgor.pos.model.MenuModel;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller untuk mengelola seluruh operasi CRUD pada tabel 'menu'.
 */
public class MenuController
{
    public MenuController()
    {
    }

    /**
     * Menarik seluruh data menu dari database.
     * @return List kumpulan objek MenuModel
     */
    public List<MenuModel> ambilSemuaMenu()
    {
        List<MenuModel> listMenu = new ArrayList<>();
        String sql = "SELECT id_menu, nama_menu, harga, status_tersedia, id_kategori FROM menu ORDER BY id_menu ASC";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery())
        {
            while (rs.next())
            {
                MenuModel menu = new MenuModel(
                    rs.getString("id_menu"),
                    rs.getString("nama_menu"),
                    rs.getDouble("harga"),
                    rs.getString("status_tersedia"),
                    rs.getString("id_kategori")
                );
                listMenu.add(menu);
            }
        }
        catch (SQLException e)
        {
            System.err.println("[Controller Error] Gagal fetch data menu: " + e.getMessage());
        }
        return listMenu;
    }

    /**
     * Menyimpan data menu baru ke database.
     * @param menu Objek data entitas MenuModel
     * @return boolean True jika operasi berhasil
     */
    public boolean tambahMenu(MenuModel menu)
    {
        String sql = "INSERT INTO menu (id_menu, nama_menu, harga, status_tersedia, id_kategori) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, menu.getIdMenu());
            ps.setString(2, menu.getNamaMenu());
            ps.setDouble(3, menu.getHarga());
            ps.setString(4, menu.getStatusTersedia());
            ps.setString(5, menu.getIdKategori());
            
            return ps.executeUpdate() > 0;
        }
        catch (SQLException e)
        {
            System.err.println("[Controller Error] Gagal insert data menu: " + e.getMessage());
            return false;
        }
    }

    /**
     * Memperbarui data menu yang sudah ada berdasarkan ID.
     */
    public boolean ubahMenu(MenuModel menu)
    {
        String sql = "UPDATE menu SET nama_menu = ?, harga = ?, status_tersedia = ?, id_kategori = ? WHERE id_menu = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, menu.getNamaMenu());
            ps.setDouble(2, menu.getHarga());
            ps.setString(3, menu.getStatusTersedia());
            ps.setString(4, menu.getIdKategori());
            ps.setString(5, menu.getIdMenu());

            return ps.executeUpdate() > 0;
        }
        catch (SQLException e)
        {
            System.err.println("[Controller Error] Gagal update data menu: " + e.getMessage());
            return false;
        }
    }

    /**
     * Menghapus data menu berdasarkan ID dengan enkapsulasi error penuh.
     * @param idMenu String ID primary key menu
     * @return int Kode status hasil eksekusi (1: Sukses, 0: Tidak ditemukan, -1: Terikat relasi, -2: Fatal Error)
     */
    public int hapusMenu(String idMenu)
    {
        String sql = "DELETE FROM menu WHERE id_menu = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, idMenu);
            int rowsAffected = ps.executeUpdate();
            
            if (rowsAffected > 0)
            {
                return 1; // SUKSES
            }
            else
            {
                return 0; // DATA TIDAK DITEMUKAN
            }
        }
        catch (SQLException e)
        {
            // Tangkap Error Code 1451 secara spesifik di layer database
            if (e.getErrorCode() == 1451)
            {
                System.err.println("[Integrity Violation] Menu terikat dengan transaksi/resep.");
                return -1; // TERIKAT REFERENSI FOREIGN KEY
            }
            
            System.err.println("[Database Error] Kegagalan query hapus menu: " + e.getMessage());
            return -2; // FATAL/SQL ERROR LAINNYA
        }
    }
}