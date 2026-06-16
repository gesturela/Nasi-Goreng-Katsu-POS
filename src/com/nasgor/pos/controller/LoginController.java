package com.nasgor.pos.controller;
import com.nasgor.pos.config.DatabaseConfig;
import org.mindrot.jbcrypt.BCrypt;
import com.nasgor.pos.utils.UserSession;
import com.nasgor.pos.view.DashboardFrame;
import com.nasgor.pos.view.LoginFrame;

public class LoginController {
    public boolean login(String username, String password) {
        String query = "SELECT id_user, username, password, nama_user, role FROM user WHERE username = ?";
        
        try (java.sql.Connection conn = DatabaseConfig.getConnection()) {
            if (conn == null) {
                return false;
            }
            
            try (java.sql.PreparedStatement stmt = conn.prepareStatement(query)) {
                stmt.setString(1, username);
                
                try (java.sql.ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        String storedHash = rs.getString("password");
                        
                        if (BCrypt.checkpw(password, storedHash)) {
                            String idUser = rs.getString("id_user");
                            String user = rs.getString("username");
                            String nama = rs.getString("nama_user");
                            String role = rs.getString("role");

                            UserSession.setIdUser(idUser);
                            UserSession.setUsername(user);
                            UserSession.setNamaLengkap(nama);
                            UserSession.setRole(role);

                            if (role != null && (role.equalsIgnoreCase("Admin") || role.equalsIgnoreCase("Kasir"))) {
                                DashboardFrame dashboardFrame = new DashboardFrame();
                                dashboardFrame.configureAccessByRole(role);
                                
                                dashboardFrame.setExtendedState(javax.swing.JFrame.MAXIMIZED_BOTH); 
                                
                                dashboardFrame.setLocationRelativeTo(null);
                                dashboardFrame.setVisible(true);
                                return true;
                            } else {
                                UserSession.setIdUser(null);
                                UserSession.setUsername(null);
                                UserSession.setNamaLengkap(null);
                                UserSession.setRole(null);
                                return false;
                            }
                        }
                    }
                }
            }
        } catch (java.sql.SQLException e) {
            System.err.println("[Critical Error] Gagal melakukan proses autentikasi database: " + e.getMessage());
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