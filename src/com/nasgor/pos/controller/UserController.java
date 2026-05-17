package com.nasgor.pos.controller;

import com.nasgor.pos.config.DatabaseConfig;
import com.nasgor.pos.model.UserModel;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller untuk mengisolasi dan menangani seluruh operasi CRUD pada tabel 'user'.
 */
public class UserController
{
    public UserController()
    {
    }

    /**
     * Menarik seluruh data pengguna dari database untuk disajikan ke UI JTable Master Data.
     * @return List kumpulan objek UserModel
     */
    public List<UserModel> ambilSemuaUser()
    {
        List<UserModel> listUser = new ArrayList<>();
        String sql = "SELECT id_user, nama_user, username, password, role FROM user ORDER BY id_user ASC";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery())
        {
            while (rs.next())
            {
                UserModel user = new UserModel(
                    rs.getString("id_user"),
                    rs.getString("nama_user"),
                    rs.getString("username"),
                    rs.getString("password"),
                    rs.getString("role") // Validasi ENUM: 'Admin' atau 'Kasir'
                );
                listUser.add(user);
            }
        }
        catch (SQLException e)
        {
            System.err.println("[Controller Error] Gagal fetch data user: " + e.getMessage());
        }
        return listUser;
    }

    /**
     * Menyimpan data pengguna baru ke database dengan proteksi duplikasi username.
     * @param user Objek entitas UserModel
     * @return int Status Code (1: Sukses, -1: Username sudah dipakai, -2: Fatal SQL Error)
     */
    public int tambahUser(UserModel user)
    {
        String sql = "INSERT INTO user (id_user, nama_user, username, password, role) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, user.getIdUser());
            ps.setString(2, user.getNamaUser());
            ps.setString(3, user.getUsername());
            ps.setString(4, user.getPassword()); // Disarankan di-hash terlebih dahulu menggunakan Bcrypt
            ps.setString(5, user.getRole());
            
            ps.executeUpdate();
            return 1; // OPERASI BERHASIL
        }
        catch (SQLException e)
        {
            // Menangkap Error MySQL 1062: Duplicate entry untuk UNIQUE KEY 'username'
            if (e.getErrorCode() == 1062)
            {
                System.err.println("[Integrity Violation] Gagal menambah user. Username '" + user.getUsername() + "' sudah terdaftar.");
                return -1;
            }
            
            System.err.println("[Controller Error] Gagal insert data user: " + e.getMessage());
            return -2;
        }
    }

    /**
     * Memperbarui informasi profil data user berdasarkan ID Primary Key.
     * @param user Objek entitas UserModel membawa data perubahan baru
     * @return int Status Code (1: Sukses, -1: Username bentrok dengan akun lain, -2: Fatal SQL Error)
     */
    public int ubahUser(UserModel user)
    {
        String sql = "UPDATE user SET nama_user = ?, username = ?, password = ?, role = ? WHERE id_user = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, user.getNamaUser());
            ps.setString(2, user.getUsername());
            ps.setString(3, user.getPassword());
            ps.setString(4, user.getRole());
            ps.setString(5, user.getIdUser());
            
            ps.executeUpdate();
            return 1; // OPERASI BERHASIL
        }
        catch (SQLException e)
        {
            if (e.getErrorCode() == 1062)
            {
                System.err.println("[Integrity Violation] Gagal mengubah user. Username '" + user.getUsername() + "' sudah digunakan oleh akun lain.");
                return -1;
            }
            
            System.err.println("[Controller Error] Gagal update data user: " + e.getMessage());
            return -2;
        }
    }

    /**
     * Menghapus data akun pengguna secara aman dari database.
     * @param idUser String target primary key id_user yang akan dieksekusi
     * @return int Status Code (1: Sukses, 0: Record tidak ditemukan, -1: Terikat Relasi Transaksi Penjualan/Pembelian, -2: Fatal SQL Error)
     */
    public int hapusUser(String idUser)
    {
        String sql = "DELETE FROM user WHERE id_user = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, idUser);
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
            // Menangkap Error MySQL 1451 (Constraint Violation dari tabel 'transaksi' atau 'pembelian_bahan')
            if (e.getErrorCode() == 1451)
            {
                System.err.println("[Integrity Violation] Gagal hapus. ID User '" + idUser + "' sudah memiliki riwayat rekam jejak nota penjualan/restock.");
                return -1; 
            }
            
            System.err.println("[Database Error] Kesalahan fatal kueri data user: " + e.getMessage());
            return -2;
        }
    }
}