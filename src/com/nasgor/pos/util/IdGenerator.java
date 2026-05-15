package com.nasgor.pos.util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Date;
import com.nasgor.pos.config.DatabaseConfig;

public class IdGenerator 
{
    // =========================================================================
    // SECTION 1: MASTER DATA ID GENERATORS
    // =========================================================================

    public static String generatedUserId() 
    {
        String prefix = "USR-";
        int lastId = 0;

        // Menggunakan try-with-resources untuk memastikan resource DB ditutup otomatis
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pst = conn.prepareStatement("SELECT id_user FROM user WHERE id_user LIKE ? ORDER BY id_user DESC LIMIT 1")) 
        {
            pst.setString(1, prefix + "%");
            try (ResultSet rs = pst.executeQuery()) 
            {
                if (rs.next()) 
                {
                    String id = rs.getString("id_user");
                    // Mengambil angka setelah tanda hubung terakhir agar lebih aman
                    lastId = Integer.parseInt(id.substring(id.lastIndexOf("-") + 1));
                }
            }
            lastId++;
        } 
        catch (SQLException | NumberFormatException e) 
        {
            System.err.println("[IdGenerator] Error User ID: " + e.getMessage());
            lastId = 1;
        }

        return String.format("%s%03d", prefix, lastId);
    }

    public static String generatedMenuId() 
    {
        String prefix = "MNU-";
        int lastId = 0;

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pst = conn.prepareStatement("SELECT id_menu FROM menu WHERE id_menu LIKE ? ORDER BY id_menu DESC LIMIT 1")) 
        {
            pst.setString(1, prefix + "%");
            try (ResultSet rs = pst.executeQuery()) 
            {
                if (rs.next()) 
                {
                    String id = rs.getString("id_menu");
                    lastId = Integer.parseInt(id.substring(id.lastIndexOf("-") + 1));
                }
            }
            lastId++;
        } 
        catch (SQLException | NumberFormatException e) 
        {
            System.err.println("[IdGenerator] Error Menu ID: " + e.getMessage());
            lastId = 1;
        }

        return String.format("%s%03d", prefix, lastId);
    }

    public static String generatedKategoriId() 
    {
        String prefix = "CAT-";
        int lastId = 0;

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pst = conn.prepareStatement("SELECT id_kategori FROM kategori_menu WHERE id_kategori LIKE ? ORDER BY id_kategori DESC LIMIT 1")) 
        {
            pst.setString(1, prefix + "%");
            try (ResultSet rs = pst.executeQuery()) 
            {
                if (rs.next()) 
                {
                    String id = rs.getString("id_kategori");
                    lastId = Integer.parseInt(id.substring(id.lastIndexOf("-") + 1));
                }
            }
            lastId++;
        } 
        catch (SQLException | NumberFormatException e) 
        {
            System.err.println("[IdGenerator] Error Category ID: " + e.getMessage());
            lastId = 1;
        }

        return String.format("%s%03d", prefix, lastId);
    }

    public static String generateBahanId() 
    {
        String prefix = "BHN-";
        int lastId = 0;

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pst = conn.prepareStatement("SELECT id_bahan FROM bahan WHERE id_bahan LIKE ? ORDER BY id_bahan DESC LIMIT 1")) 
        {
            pst.setString(1, prefix + "%");
            try (ResultSet rs = pst.executeQuery()) 
            {
                if (rs.next()) 
                {
                    String id = rs.getString("id_bahan");
                    lastId = Integer.parseInt(id.substring(id.lastIndexOf("-") + 1));
                }
            }
            lastId++;
        } 
        catch (SQLException | NumberFormatException e) 
        {
            System.err.println("[IdGenerator] Error Bahan ID: " + e.getMessage());
            lastId = 1;
        }

        return String.format("%s%03d", prefix, lastId);
    }

    public static String generateSupplierId() 
    {
        String prefix = "SUP-";
        int lastId = 0;

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pst = conn.prepareStatement("SELECT id_supplier FROM supplier WHERE id_supplier LIKE ? ORDER BY id_supplier DESC LIMIT 1")) 
        {
            pst.setString(1, prefix + "%");
            try (ResultSet rs = pst.executeQuery()) 
            {
                if (rs.next()) 
                {
                    String id = rs.getString("id_supplier");
                    lastId = Integer.parseInt(id.substring(id.lastIndexOf("-") + 1));
                }
            }
            lastId++;
        } 
        catch (SQLException | NumberFormatException e) 
        {
            System.err.println("[IdGenerator] Error Supplier ID: " + e.getMessage());
            lastId = 1;
        }

        return String.format("%s%03d", prefix, lastId);
    }

    public static String generateResepId()
    {
        String prefix = "RSP-";
        int lastId = 0;

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pst = conn.prepareStatement("SELECT id_resep FROM resep WHERE id_resep LIKE ? ORDER BY id_resep DESC LIMIT 1")) 
        {
            pst.setString(1, prefix + "%");
            try (ResultSet rs = pst.executeQuery()) 
            {
                if (rs.next()) 
                {
                    String id = rs.getString("id_resep");
                    lastId = Integer.parseInt(id.substring(id.lastIndexOf("-") + 1));
                }
            }
            lastId++;
        } 
        catch (SQLException | NumberFormatException e) 
        {
            System.err.println("[IdGenerator] Error Resep ID: " + e.getMessage());
            lastId = 1;
        }

        return String.format("%s%03d", prefix, lastId);
    }

    // =========================================================================
    // SECTION 2: TRANSACTION ID GENERATORS (SALES)
    // =========================================================================

    public static String generateTransactionId() 
    {
        String datePart = new SimpleDateFormat("yyyyMMdd").format(new Date());
        String prefix = "TRX-" + datePart + "-";
        int lastId = 0;

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pst = conn.prepareStatement("SELECT id_transaksi FROM transaksi WHERE id_transaksi LIKE ? ORDER BY id_transaksi DESC LIMIT 1")) 
        {
            pst.setString(1, prefix + "%");
            try (ResultSet rs = pst.executeQuery()) 
            {
                if (rs.next()) 
                {
                    String id = rs.getString("id_transaksi");
                    lastId = Integer.parseInt(id.substring(id.lastIndexOf("-") + 1));
                }
            }
            lastId++;
        } 
        catch (SQLException | NumberFormatException e) 
        {
            System.err.println("[IdGenerator] Error Transaksi ID: " + e.getMessage());
            lastId = 1;
        }

        return String.format("%s%03d", prefix, lastId);
    }

    public static String generateDetailId() 
    {
        String datePart = new SimpleDateFormat("yyMMdd").format(new Date());
        String prefix = "DTL-J-" + datePart + "-";
        int lastId = 0;

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pst = conn.prepareStatement("SELECT id_detail_transaksi FROM detail_transaksi WHERE id_detail_transaksi LIKE ? ORDER BY id_detail_transaksi DESC LIMIT 1")) 
        {
            pst.setString(1, prefix + "%");
            try (ResultSet rs = pst.executeQuery()) 
            {
                if (rs.next()) 
                {
                    String id = rs.getString("id_detail_transaksi");
                    lastId = Integer.parseInt(id.substring(id.lastIndexOf("-") + 1));
                }
            }
            lastId++;
        } 
        catch (SQLException | NumberFormatException e) 
        {
            System.err.println("[IdGenerator] Error Detail ID: " + e.getMessage());
            lastId = 1;
        }

        return String.format("%s%04d", prefix, lastId);
    }

    // =========================================================================
    // SECTION 3: PURCHASING ID GENERATORS (INVENTORY)
    // =========================================================================

    public static String generatePembelianId() 
    {
        String prefix = "PBL-";
        int lastId = 0;

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pst = conn.prepareStatement("SELECT id_pembelian FROM pembelian_bahan WHERE id_pembelian LIKE ? ORDER BY id_pembelian DESC LIMIT 1")) 
        {
            pst.setString(1, prefix + "%");
            try (ResultSet rs = pst.executeQuery()) 
            {
                if (rs.next()) 
                {
                    String id = rs.getString("id_pembelian");
                    lastId = Integer.parseInt(id.substring(id.lastIndexOf("-") + 1));
                }
            }
            lastId++;
        } 
        catch (SQLException | NumberFormatException e) 
        {
            System.err.println("[IdGenerator] Error Pembelian ID: " + e.getMessage());
            lastId = 1;
        }

        return String.format("%s%04d", prefix, lastId);
    }

    public static String generateDetailPembelianId() 
    {
        String prefix = "DTL-B-";
        int lastId = 0;

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pst = conn.prepareStatement("SELECT id_detail_pembelian FROM detail_pembelian WHERE id_detail_pembelian LIKE ? ORDER BY id_detail_pembelian DESC LIMIT 1")) 
        {
            pst.setString(1, prefix + "%");
            try (ResultSet rs = pst.executeQuery()) 
            {
                if (rs.next()) 
                {
                    String id = rs.getString("id_detail_pembelian");
                    lastId = Integer.parseInt(id.substring(id.lastIndexOf("-") + 1));
                }
            }
            lastId++;
        } 
        catch (SQLException | NumberFormatException e) 
        {
            System.err.println("[IdGenerator] Error Detail Pembelian ID: " + e.getMessage());
            lastId = 1;
        }

        return String.format("%s%04d", prefix, lastId);
    }
}