package com.nasgor.pos.controller;
import com.nasgor.pos.config.DatabaseConfig;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.mindrot.jbcrypt.BCrypt;
import com.nasgor.pos.utils.UserSession;
import com.nasgor.pos.view.DashboardFrame;
import com.nasgor.pos.view.LoginFrame;

public class LoginController {
    public boolean login(String username, String password) {
        String query = "SELECT * FROM user WHERE username = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
             
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                String storedHash = rs.getString("password");
                if (BCrypt.checkpw(password, storedHash)) {

                    // Login berhasil, simpan informasi pengguna di session
                    UserSession.setIdUser(rs.getString("id_user"));
                    UserSession.setUsername(rs.getString("username"));
                    UserSession.setNamaLengkap(rs.getString("nama_user"));
                    UserSession.setRole(rs.getString("role"));

                    if (UserSession.getRole().equalsIgnoreCase("Admin")) {

                        // Tampilkan menu admin
                        DashboardFrame dashboardFrame = new DashboardFrame();
                        dashboardFrame.setSize(1280, 1024);
                        dashboardFrame.setLocationRelativeTo(null);
                        dashboardFrame.setVisible(true);

                    } else if (UserSession.getRole().equalsIgnoreCase("Kasir")) {

                        // Tampilkan menu kasir
                        DashboardFrame dashboardFrame = new DashboardFrame();
                        dashboardFrame.setSize(1280, 1024);
                        dashboardFrame.setLocationRelativeTo(null);
                        dashboardFrame.setVisible(true);
                    }
                    else {
                        // Tampilkan menu default atau error
                        LoginController.logout(); // Logout jika role tidak dikenali
                        return false;
                    }
                    return true;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static void logout() {
        // Hapus data sesi saat logout
        UserSession.clear();
        
        // Kembali ke halaman login
        LoginFrame loginFrame = new LoginFrame();
        loginFrame.setVisible(true);
        loginFrame.setLocationRelativeTo(null);
    }
}