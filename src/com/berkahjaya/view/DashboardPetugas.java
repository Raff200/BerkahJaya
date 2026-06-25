package com.berkahjaya.view;

import com.berkahjaya.model.User;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Dashboard untuk Petugas Kasir.
 * Hanya menampilkan menu yang relevan untuk petugas:
 * - Dashboard (ringkasan info hari ini)
 * - Transaksi (fungsi utama kasir)
 * - Data Customer (lihat/cari customer untuk transaksi)
 * 
 * Petugas TIDAK memiliki akses ke:
 * - Data Barang (edit/tambah/hapus)
 * - Data Kategori
 * - Kelola User
 * - Laporan lengkap
 */
public class DashboardPetugas extends JFrame {
    
    private User currentUser;
    private JPanel mainPanel, sidebarPanel, contentPanel;
    private CardLayout cardLayout;
    private JLabel activeMenu;
    
    // Panel instances for refreshing
    private PanelDashboardPetugas panelDashboard;
    private PanelTransaksi panelTransaksi;
    private PanelCustomer panelCustomer;
    
    // Original Sidebar Colors
    private final Color SIDEBAR_BG = new Color(30, 58, 95);
    private final Color SIDEBAR_HOVER = new Color(52, 73, 94);
    private final Color SIDEBAR_ACTIVE = new Color(245, 166, 35); // Gold accent
    private final Color TEXT_LIGHT = new Color(236, 240, 241);
    
    public DashboardPetugas(User user) {
        this.currentUser = user;
        initComponents();
    }
    
    private void initComponents() {
        setTitle("Toko Berkah Jaya - Dashboard Petugas");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 768);
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        
        mainPanel = new JPanel(new BorderLayout());
        
        // --- SIDEBAR ---
        sidebarPanel = new JPanel();
        sidebarPanel.setBackground(SIDEBAR_BG);
        sidebarPanel.setPreferredSize(new Dimension(250, 0));
        sidebarPanel.setLayout(new BoxLayout(sidebarPanel, BoxLayout.Y_AXIS));
        
        // Branding
        JPanel brandPanel = new JPanel();
        brandPanel.setLayout(new BoxLayout(brandPanel, BoxLayout.Y_AXIS));
        brandPanel.setOpaque(false);
        brandPanel.setBorder(BorderFactory.createEmptyBorder(25, 20, 25, 20));
        
        JLabel lblBrand = new JLabel(" BERKAH JAYA");
        lblBrand.setIcon(new MenuIcon(MenuIcon.IconType.STORE, 26, Color.WHITE));
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblBrand.setForeground(Color.WHITE);
        
        JLabel lblVer = new JLabel("POS System v2.0");
        lblVer.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblVer.setForeground(new Color(189, 195, 199));
        lblVer.setBorder(BorderFactory.createEmptyBorder(5, 20, 0, 0));
        
        brandPanel.add(lblBrand);
        brandPanel.add(lblVer);
        
        // Separator
        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(210, 1));
        sep.setForeground(new Color(255, 255, 255, 50));
        
        sidebarPanel.add(brandPanel);
        sidebarPanel.add(sep);
        sidebarPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        // --- MENUS (Hanya yang relevan untuk Kasir) ---
        sidebarPanel.add(createSectionLabel("MENU KASIR"));
        JLabel menuDashboard = createMenuButton("Dashboard", MenuIcon.IconType.DASHBOARD, "dashboard");
        JLabel menuTransaksi = createMenuButton("Transaksi", MenuIcon.IconType.TRANSAKSI, "transaksi");
        JLabel menuCustomer = createMenuButton("Data Customer", MenuIcon.IconType.CUSTOMER, "customer");
        
        sidebarPanel.add(menuDashboard);
        sidebarPanel.add(menuTransaksi);
        sidebarPanel.add(menuCustomer);
        
        sidebarPanel.add(Box.createVerticalGlue());
        
        // User Info Bottom
        JSeparator sep2 = new JSeparator();
        sep2.setMaximumSize(new Dimension(210, 1));
        sep2.setForeground(new Color(255, 255, 255, 50));
        sidebarPanel.add(sep2);
        
        JPanel userPanel = new JPanel();
        userPanel.setLayout(new BoxLayout(userPanel, BoxLayout.Y_AXIS));
        userPanel.setOpaque(false);
        userPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 20, 20));
        
        JLabel lblAdmin = new JLabel("\uD83D\uDC64 Petugas Kasir");
        lblAdmin.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblAdmin.setForeground(Color.WHITE);
        
        JLabel lblName = new JLabel(currentUser.getNamaLengkap());
        lblName.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblName.setForeground(SIDEBAR_ACTIVE);
        lblName.setBorder(BorderFactory.createEmptyBorder(2, 20, 15, 0));
        
        JLabel btnLogout = new JLabel("  Logout");
        btnLogout.setIcon(new MenuIcon(MenuIcon.IconType.LOGOUT, 18, new Color(231, 76, 60)));
        btnLogout.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLogout.setForeground(new Color(231, 76, 60));
        btnLogout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogout.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int confirm = JOptionPane.showConfirmDialog(DashboardPetugas.this, "Yakin ingin logout?", "Logout", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    dispose();
                    new LoginFrame().setVisible(true);
                }
            }
        });
        
        userPanel.add(lblAdmin);
        userPanel.add(lblName);
        userPanel.add(btnLogout);
        sidebarPanel.add(userPanel);
        
        // --- CONTENT AREA ---
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        
        // Initialize panels (hanya yang dibutuhkan kasir)
        panelDashboard = new PanelDashboardPetugas();
        panelTransaksi = new PanelTransaksi(currentUser);
        panelCustomer = new PanelCustomer();
        
        contentPanel.add(panelDashboard, "dashboard");
        contentPanel.add(panelTransaksi, "transaksi");
        contentPanel.add(panelCustomer, "customer");
        
        mainPanel.add(sidebarPanel, BorderLayout.WEST);
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        setContentPane(mainPanel);
        
        // Set default active
        setActiveMenu(menuDashboard);
        cardLayout.show(contentPanel, "dashboard");
    }
    
    private JLabel createSectionLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lbl.setForeground(new Color(149, 165, 166));
        lbl.setBorder(BorderFactory.createEmptyBorder(10, 20, 5, 20));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }
    
    private JLabel createMenuButton(String text, MenuIcon.IconType iconType, String cardName) {
        JLabel lbl = new JLabel("  " + text);
        lbl.setIcon(new MenuIcon(iconType, 20, TEXT_LIGHT));
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        lbl.setForeground(TEXT_LIGHT);
        lbl.setOpaque(true);
        lbl.setBackground(SIDEBAR_BG);
        lbl.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        lbl.setMaximumSize(new Dimension(250, 45));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        lbl.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        lbl.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                if (lbl != activeMenu) lbl.setBackground(SIDEBAR_HOVER);
            }
            public void mouseExited(MouseEvent e) {
                if (lbl != activeMenu) lbl.setBackground(SIDEBAR_BG);
            }
            public void mouseClicked(MouseEvent e) {
                setActiveMenu(lbl);
                cardLayout.show(contentPanel, cardName);
                refreshActivePanel(cardName);
            }
        });
        
        return lbl;
    }
    
    private void setActiveMenu(JLabel menu) {
        if (activeMenu != null) {
            activeMenu.setBackground(SIDEBAR_BG);
            activeMenu.setFont(new Font("Segoe UI", Font.PLAIN, 15));
            activeMenu.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        }
        activeMenu = menu;
        activeMenu.setBackground(new Color(41, 128, 185));
        activeMenu.setFont(new Font("Segoe UI", Font.BOLD, 15));
        activeMenu.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 4, 0, 0, SIDEBAR_ACTIVE),
            BorderFactory.createEmptyBorder(12, 16, 12, 20)
        ));
    }
    
    private void refreshActivePanel(String cardName) {
        switch (cardName) {
            case "dashboard": panelDashboard.refreshData(); break;
            case "transaksi": panelTransaksi.refreshData(); break;
            case "customer": panelCustomer.refreshData(); break;
        }
    }
}
