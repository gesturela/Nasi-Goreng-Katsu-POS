package com.nasgor.pos.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConfig 
{
    // Konfigurasi parameter database
    private static final String URL = "jdbc:mysql://localhost:3306/nasgorkatsu_sample";
    private static final String USER = "root";
    private static final String PASS = "";

    /**
     * Mendapatkan koneksi ke database MySQL
     * @return Connection
     * @throws SQLException 
     */
    public static Connection getConnection() throws SQLException 
    {
        try 
        {
            // Memastikan driver MySQL dimuat
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASS);
        } 
        catch (ClassNotFoundException e) 
        {
            throw new SQLException("Driver MySQL tidak ditemukan: " + e.getMessage());
        }
    }
}