package com.berkahjaya.view;

import com.berkahjaya.dao.*;
import javax.swing.*;
import java.awt.*;
import java.text.NumberFormat;
import java.util.Locale;

public class PanelDashboard extends JPanel {
    
    private JLabel lblTotalBarang, lblTotalCustomer, lblTotalTransaksi, lblTotalPendapatan;
    
    // Modern Color Palette
    private final Color BG_COLOR = new Color(245, 247, 250);
    private final Color TEXT_DARK = new Color(44, 62, 80);
    private final Color TEXT_MUTED = new Color(127, 140, 141);
    
    private final Color CARD1_COLOR = new Color(52, 152, 219);  // Blue
    private final Color CARD2_COLOR = new Color(46, 204, 113);  // Green
    private final Color CARD3_COLOR = new Color(155, 89, 182);  // Purple
    private final Color CARD4_COLOR = new Color(241, 196, 15);  // Yellow
    
    public PanelDashboard() {
        initComponents();
        refreshData();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(20, 20));
        setBackground(BG_COLOR);
        setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));
        
        JPanel pnlHeader = new JPanel(new GridLayout(2, 1, 0, 5));
        pnlHeader.setOpaque(false);
        JLabel lblTitle = new JLabel("Dashboard Overview");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTitle.setForeground(TEXT_DARK);
        
        JLabel lblSubtitle = new JLabel("Ringkasan performa sistem Toko Berkah Jaya hari ini.");
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        lblSubtitle.setForeground(TEXT_MUTED);
        
        pnlHeader.add(lblTitle);
        pnlHeader.add(lblSubtitle);
        
        JPanel pnlCards = new JPanel(new GridLayout(1, 4, 25, 0));
        pnlCards.setOpaque(false);
        pnlCards.setPreferredSize(new Dimension(0, 140));
        
        lblTotalBarang = new JLabel("0");
        lblTotalCustomer = new JLabel("0");
        lblTotalTransaksi = new JLabel("0");
        lblTotalPendapatan = new JLabel("Rp 0");
        
        pnlCards.add(createStatCard("Total Barang", lblTotalBarang, CARD1_COLOR));
        pnlCards.add(createStatCard("Total Customer", lblTotalCustomer, CARD2_COLOR));
        pnlCards.add(createStatCard("Total Transaksi", lblTotalTransaksi, CARD3_COLOR));
        pnlCards.add(createStatCard("Total Pendapatan", lblTotalPendapatan, CARD4_COLOR));
        
        JPanel pnlContent = new JPanel(new BorderLayout(20, 20));
        pnlContent.setOpaque(false);
        
        JPanel pnlWelcome = new CustomPanel();
        pnlWelcome.setLayout(new BorderLayout(20, 20));
        pnlWelcome.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        
        JLabel lblWelcomeTitle = new JLabel("Selamat Datang di Sistem POS!");
        lblWelcomeTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblWelcomeTitle.setForeground(TEXT_DARK);
        
        JTextArea txtInfo = new JTextArea(
            "Sistem Point of Sale (POS) Toko Berkah Jaya v2.0 siap digunakan.\n\n" +
            "Gunakan menu di sebelah kiri untuk mengakses fitur-fitur sistem:\n" +
            "• Data Barang - Kelola produk dan stok\n" +
            "• Data Customer - Kelola data pelanggan\n" +
            "• Data Kategori - Kelola kategori barang\n" +
            "• Kelola User - Manajemen pengguna sistem\n" +
            "• Transaksi - Proses penjualan\n" +
            "• Laporan - Lihat riwayat penjualan"
        );
        txtInfo.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        txtInfo.setForeground(new Color(90, 100, 110));
        txtInfo.setEditable(false);
        txtInfo.setOpaque(false);
        txtInfo.setLineWrap(true);
        txtInfo.setWrapStyleWord(true);
        
        pnlWelcome.add(lblWelcomeTitle, BorderLayout.NORTH);
        pnlWelcome.add(txtInfo, BorderLayout.CENTER);
        
        pnlContent.add(pnlWelcome, BorderLayout.CENTER);
        
        JPanel pnlTop = new JPanel(new BorderLayout(0, 30));
        pnlTop.setOpaque(false);
        pnlTop.add(pnlHeader, BorderLayout.NORTH);
        pnlTop.add(pnlCards, BorderLayout.CENTER);
        
        add(pnlTop, BorderLayout.NORTH);
        add(pnlContent, BorderLayout.CENTER);
    }
    
    private JPanel createStatCard(String title, JLabel valueLabel, Color accentColor) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0, 0, 0, 10));
                g2.fillRoundRect(3, 3, getWidth() - 6, getHeight() - 6, 15, 15);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 4, getHeight() - 4, 15, 15);
                g2.setColor(accentColor);
                g2.fillRoundRect(0, 0, 8, getHeight() - 4, 15, 15);
                g2.fillRect(4, 0, 4, getHeight() - 4);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 20));
        
        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTitle.setForeground(TEXT_MUTED);
        
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        valueLabel.setForeground(TEXT_DARK);
        
        JPanel pnlText = new JPanel(new GridLayout(2, 1, 0, 5));
        pnlText.setOpaque(false);
        pnlText.add(lblTitle);
        pnlText.add(valueLabel);
        
        card.add(pnlText, BorderLayout.CENTER);
        return card;
    }
    
    public void refreshData() {
        try {
            BarangDAO barangDAO = new BarangDAO();
            CustomerDAO customerDAO = new CustomerDAO();
            PenjualanDAO penjualanDAO = new PenjualanDAO();
            
            lblTotalBarang.setText(String.valueOf(barangDAO.getAll().size()));
            lblTotalCustomer.setText(String.valueOf(customerDAO.getAll().size()));
            lblTotalTransaksi.setText(String.valueOf(penjualanDAO.getAll().size()));
            
            double totalPendapatan = penjualanDAO.getTotalPendapatan();
            NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
            lblTotalPendapatan.setText(nf.format(totalPendapatan));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    class CustomPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(0, 0, 0, 8));
            g2.fillRoundRect(4, 4, getWidth() - 8, getHeight() - 8, 20, 20);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, getWidth() - 6, getHeight() - 6, 20, 20);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
