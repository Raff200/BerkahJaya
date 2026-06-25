package com.berkahjaya.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.swing.JOptionPane;

/**
 * Kelas untuk mengelola koneksi ke database MySQL.
 * Setiap pemanggilan getConnection() menghasilkan koneksi baru
 * yang aman digunakan dengan try-with-resources di DAO.
 */
public class Koneksi {
    
    private static final String DB_URL = "jdbc:mysql://localhost:3306/db_berkah_jaya_v2";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";
    
    private static boolean driverLoaded = false;
    
    /**
     * Mendapatkan koneksi baru ke database.
     * Koneksi ini aman untuk digunakan dalam try-with-resources.
     * @return Connection object baru
     */
    public static Connection getConnection() {
        try {
            if (!driverLoaded) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                driverLoaded = true;
            }
            return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(null, 
                "MySQL JDBC Driver tidak ditemukan!\nPastikan mysql-connector-j sudah ditambahkan ke library.", 
                "Error Driver", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, 
                "Gagal koneksi ke database!\nPastikan MySQL sudah berjalan.\n\nDetail: " + e.getMessage(), 
                "Error Koneksi", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
        return null;
    }
}
