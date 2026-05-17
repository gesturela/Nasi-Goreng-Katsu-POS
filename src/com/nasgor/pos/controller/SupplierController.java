package com.nasgor.pos.controller;

import com.nasgor.pos.config.DatabaseConfig;
import com.nasgor.pos.model.SupplierModel;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller untuk mengisolasi dan menangani seluruh operasi CRUD pada tabel 'supplier'.
 */
public class SupplierController
{
    public SupplierController()
    {
    }

    /**
     * Menarik seluruh data supplier dari database untuk disajikan ke UI JTable.
     * @return List kumpulan objek SupplierModel
     */
    public List<SupplierModel> ambilSemuaSupplier()
    {
        List<SupplierModel> listSupplier = new ArrayList<>();
        String sql = "SELECT id_supplier, nama_supplier, alamat, no_tlp FROM supplier ORDER BY id_supplier ASC";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery())
        {
            while (rs.next())
            {
                SupplierModel supplier = new SupplierModel(
                    rs.getString("id_supplier"),
                    rs.getString("nama_supplier"),
                    rs.getString("alamat"),
                    rs.getString("no_tlp")
                );
                listSupplier.add(supplier);
            }
        }
        catch (SQLException e)
        {
            System.err.println("[Controller Error] Gagal fetch data supplier: " + e.getMessage());
        }
        return listSupplier;
    }

    /**
     * Menyimpan data supplier baru ke database.
     * @param supplier Objek entitas SupplierModel
     * @return boolean True jika baris data berhasil ditambahkan
     */
    public boolean tambahSupplier(SupplierModel supplier)
    {
        String sql = "INSERT INTO supplier (id_supplier, nama_supplier, alamat, no_tlp) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, supplier.getIdSupplier());
            ps.setString(2, supplier.getNamaSupplier());
            ps.setString(3, supplier.getAlamat());
            ps.setString(4, supplier.getNoTlp());
            
            return ps.executeUpdate() > 0;
        }
        catch (SQLException e)
        {
            System.err.println("[Controller Error] Gagal insert data supplier: " + e.getMessage());
            return false;
        }
    }

    /**
     * Memperbarui informasi profil supplier berdasarkan ID Primary Key.
     * @param supplier Objek entitas SupplierModel membawa data pembaruan
     * @return boolean True jika perubahan berhasil tereksekusi
     */
    public boolean ubahSupplier(SupplierModel supplier)
    {
        String sql = "UPDATE supplier SET nama_supplier = ?, alamat = ?, no_tlp = ? WHERE id_supplier = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, supplier.getNamaSupplier());
            ps.setString(2, supplier.getAlamat());
            ps.setString(3, supplier.getNoTlp());
            ps.setString(4, supplier.getIdSupplier());
            
            return ps.executeUpdate() > 0;
        }
        catch (SQLException e)
        {
            System.err.println("[Controller Error] Gagal update data supplier: " + e.getMessage());
            return false;
        }
    }

    /**
     * Menghapus data supplier secara aman dengan penanganan integritas relasional relasi restock.
     * @param idSupplier String target primary key id_supplier
     * @return int Status Code (1: Sukses, 0: Record tidak ditemukan, -1: Terikat Relasi Nota Pembelian, -2: Fatal SQL Error)
     */
    public int hapusSupplier(String idSupplier)
    {
        String sql = "DELETE FROM supplier WHERE id_supplier = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, idSupplier);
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
            // Menangkap Error Code 1451 MySQL (Constraint Violation dari tabel child 'pembelian_bahan')
            if (e.getErrorCode() == 1451)
            {
                System.err.println("[Integrity Violation] Gagal hapus. Supplier memiliki rekam jejak nota pada pembelian_bahan.");
                return -1; 
            }
            
            System.err.println("[Database Error] Kesalahan fatal query data supplier: " + e.getMessage());
            return -2;
        }
    }
}