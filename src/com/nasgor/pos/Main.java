package com.nasgor.pos;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */

import com.nasgor.pos.config.DatabaseConfig;
import com.nasgor.pos.view.DashboardFrame;
import com.nasgor.pos.view.LoginFrame;
import com.nasgor.pos.view.theme.UIThemeManager;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import java.sql.Connection;
import java.sql.SQLException;

/**
 *
 * @author aleew
 */
public class Main {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        
        // 1. Setup UI Theme
        UIThemeManager.setup();

        // 2. Test Koneksi Database sebelum aplikasi berjalan
        if (checkDatabaseConnection()) 
        {
            // 3. Jalankan UI jika koneksi sukses
            java.awt.EventQueue.invokeLater(() -> 
            {
                int mode = JOptionPane.showOptionDialog(null, 
                    "Pilih mode aplikasi:", 
                    "Mode Aplikasi", 
                    JOptionPane.DEFAULT_OPTION, 
                    JOptionPane.INFORMATION_MESSAGE, 
                    null, 
                    new String[]{"Dashboard", "Login"}, // Opsi mode
                    "Dashboard"); // Default pilihan

                if (mode == 1) 
                {
                    SwingUtilities.invokeLater(() -> 
                    {
                        // 1. Instansiasi objek tunggal di dalam EDT
                        LoginFrame loginFrame = new LoginFrame();
                        
                        // 2. Atur posisi ke tengah screen sebelum dirender
                        loginFrame.setLocationRelativeTo(null);
                        
                        // 3. Tampilkan frame sebagai langkah final (mencegah window jumping/flicker)
                        loginFrame.setVisible(true);
                    });
                }
                else 
                {
                    SwingUtilities.invokeLater(() -> 
                    {
                            // 1. Instansiasi objek tunggal di dalam EDT
                        DashboardFrame dashboardFrame = new DashboardFrame();
                        
                        // Size 1280x720 sudah cukup untuk menampilkan semua menu tanpa perlu scroll
                        dashboardFrame.setSize(1280, 720);
                        
                        dashboardFrame.setVisible(true);
                        dashboardFrame.setLocationRelativeTo(null);
                    });
                }
            });
        } 
        else 
        {
            // Keluar jika database tidak siap
            System.exit(0);
        }
    }
    
    private static boolean checkDatabaseConnection() 
    {
        try (Connection conn = DatabaseConfig.getConnection()) 
        {
            if (conn != null) 
            {
                System.out.println("Database Terhubung!");
                return true;
            }
        } 
        catch (SQLException e) 
        {
            JOptionPane.showMessageDialog(null, 
                "Gagal terhubung ke database!\nPastikan MySQL (XAMPP) sudah aktif.\nError: " + e.getMessage(),
                "Database Error", 
                JOptionPane.ERROR_MESSAGE);
        }
        return false;
    }
}
