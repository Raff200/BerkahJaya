package com.berkahjaya;

import com.berkahjaya.view.LoginFrame;
import javax.swing.*;

/**
 * Main class - Entry point aplikasi Toko Berkah Jaya POS System.
 * 
 * Cara menjalankan:
 * 1. Pastikan MySQL/XAMPP sudah berjalan
 * 2. Import db_berkah_jaya_v2.sql ke phpMyAdmin
 * 3. Tambahkan mysql-connector-j ke library NetBeans
 * 4. Run file ini
 * 
 * Login default:
 * - Admin: username=admin, password=admin123
 * - Petugas: username=petugas1, password=petugas123
 */
public class Main {
    
    public static void main(String[] args) {
        // Set Look and Feel to Nimbus for a modern, professional look
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    
                    // Custom Nimbus defaults
                    UIManager.put("control", new java.awt.Color(245, 247, 250));
                    UIManager.put("info", new java.awt.Color(242, 242, 242));
                    UIManager.put("nimbusBase", new java.awt.Color(41, 128, 185));
                    UIManager.put("nimbusAlertYellow", new java.awt.Color(248, 187, 0));
                    UIManager.put("nimbusDisabledText", new java.awt.Color(128, 128, 128));
                    UIManager.put("nimbusFocus", new java.awt.Color(52, 152, 219));
                    UIManager.put("nimbusGreen", new java.awt.Color(39, 174, 96));
                    UIManager.put("nimbusInfoBlue", new java.awt.Color(52, 152, 219));
                    UIManager.put("nimbusLightBackground", new java.awt.Color(255, 255, 255));
                    UIManager.put("nimbusOrange", new java.awt.Color(191, 98, 4));
                    UIManager.put("nimbusRed", new java.awt.Color(231, 76, 60));
                    UIManager.put("nimbusSelectedText", new java.awt.Color(255, 255, 255));
                    UIManager.put("nimbusSelectionBackground", new java.awt.Color(52, 152, 219));
                    UIManager.put("text", new java.awt.Color(44, 62, 80));
                    break;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Jalankan aplikasi di Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}
