package com.berkahjaya.view;

import com.berkahjaya.dao.*;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Dashboard khusus Petugas Kasir.
 * Menampilkan informasi yang relevan untuk kasir:
 * - Jumlah transaksi hari ini
 * - Total pendapatan hari ini
 * - Total customer terdaftar
 * - Quick tips/panduan kasir
 */
public class PanelDashboardPetugas extends JPanel {
    
    private JLabel lblTransaksiHariIni, lblPendapatanHariIni, lblTotalCustomer;
    private JLabel lblTanggalHariIni;
    
    // Modern Color Palette
    private final Color BG_COLOR = new Color(245, 247, 250);
    private final Color TEXT_DARK = new Color(44, 62, 80);
    private final Color TEXT_MUTED = new Color(127, 140, 141);
    
    private final Color CARD1_COLOR = new Color(52, 152, 219);  // Blue - Transaksi
    private final Color CARD2_COLOR = new Color(39, 174, 96);   // Green - Pendapatan
    private final Color CARD3_COLOR = new Color(155, 89, 182);  // Purple - Customer
    
    public PanelDashboardPetugas() {
        initComponents();
        refreshData();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(20, 20));
        setBackground(BG_COLOR);
        setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));
        
        // === HEADER ===
        JPanel pnlHeader = new JPanel(new BorderLayout(0, 8));
        pnlHeader.setOpaque(false);
        
        JLabel lblTitle = new JLabel("Dashboard Kasir");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTitle.setForeground(TEXT_DARK);
        
        lblTanggalHariIni = new JLabel();
        lblTanggalHariIni.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        lblTanggalHariIni.setForeground(TEXT_MUTED);
        updateTanggal();
        
        pnlHeader.add(lblTitle, BorderLayout.NORTH);
        pnlHeader.add(lblTanggalHariIni, BorderLayout.SOUTH);
        
        // === STAT CARDS ===
        JPanel pnlCards = new JPanel(new GridLayout(1, 3, 25, 0));
        pnlCards.setOpaque(false);
        pnlCards.setPreferredSize(new Dimension(0, 140));
        
        lblTransaksiHariIni = new JLabel("0");
        lblPendapatanHariIni = new JLabel("Rp 0");
        lblTotalCustomer = new JLabel("0");
        
        pnlCards.add(createStatCard("Transaksi Hari Ini", lblTransaksiHariIni, CARD1_COLOR, "📋"));
        pnlCards.add(createStatCard("Pendapatan Hari Ini", lblPendapatanHariIni, CARD2_COLOR, "💰"));
        pnlCards.add(createStatCard("Total Customer", lblTotalCustomer, CARD3_COLOR, "👥"));
        
        // === WELCOME & GUIDE SECTION ===
        JPanel pnlContent = new JPanel(new GridLayout(1, 2, 20, 0));
        pnlContent.setOpaque(false);
        
        // Left: Welcome card
        JPanel pnlWelcome = new RoundedPanel(15);
        pnlWelcome.setLayout(new BorderLayout(15, 15));
        pnlWelcome.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        
        JLabel lblWelcomeTitle = new JLabel("Selamat Datang, Kasir!");
        lblWelcomeTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblWelcomeTitle.setForeground(TEXT_DARK);
        
        JTextArea txtInfo = new JTextArea(
            "Sebagai petugas kasir, tugas utama Anda adalah:\n\n" +
            "🛒  Melayani transaksi penjualan pelanggan\n" +
            "👤  Mencari dan mengelola data customer\n" +
            "🧾  Mencetak struk pembayaran\n\n" +
            "Gunakan menu di sebelah kiri untuk memulai.\n" +
            "Klik 'Transaksi' untuk langsung memulai\n" +
            "melayani pelanggan."
        );
        txtInfo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtInfo.setForeground(new Color(90, 100, 110));
        txtInfo.setEditable(false);
        txtInfo.setOpaque(false);
        txtInfo.setLineWrap(true);
        txtInfo.setWrapStyleWord(true);
        
        pnlWelcome.add(lblWelcomeTitle, BorderLayout.NORTH);
        pnlWelcome.add(txtInfo, BorderLayout.CENTER);
        
        // Right: Quick Guide card
        JPanel pnlGuide = new RoundedPanel(15);
        pnlGuide.setLayout(new BorderLayout(15, 15));
        pnlGuide.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        
        JLabel lblGuideTitle = new JLabel("📖 Panduan Cepat Kasir");
        lblGuideTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblGuideTitle.setForeground(TEXT_DARK);
        
        JTextArea txtGuide = new JTextArea(
            "Langkah-langkah melakukan transaksi:\n\n" +
            "1️⃣  Buka menu 'Transaksi'\n" +
            "2️⃣  Pilih customer dari dropdown\n" +
            "3️⃣  Cari dan klik barang yang dibeli\n" +
            "4️⃣  Atur jumlah, lalu klik tombol '+'\n" +
            "5️⃣  Masukkan uang pembayaran\n" +
            "6️⃣  Klik 'Proses & Cetak Struk'\n\n" +
            "💡 Tips: Gunakan kolom pencarian untuk\n" +
            "     menemukan barang dengan cepat."
        );
        txtGuide.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtGuide.setForeground(new Color(90, 100, 110));
        txtGuide.setEditable(false);
        txtGuide.setOpaque(false);
        txtGuide.setLineWrap(true);
        txtGuide.setWrapStyleWord(true);
        
        pnlGuide.add(lblGuideTitle, BorderLayout.NORTH);
        pnlGuide.add(txtGuide, BorderLayout.CENTER);
        
        pnlContent.add(pnlWelcome);
        pnlContent.add(pnlGuide);
        
        // === ASSEMBLY ===
        JPanel pnlTop = new JPanel(new BorderLayout(0, 25));
        pnlTop.setOpaque(false);
        pnlTop.add(pnlHeader, BorderLayout.NORTH);
        pnlTop.add(pnlCards, BorderLayout.CENTER);
        
        add(pnlTop, BorderLayout.NORTH);
        add(pnlContent, BorderLayout.CENTER);
    }
    
    private JPanel createStatCard(String title, JLabel valueLabel, Color accentColor, String emoji) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Shadow
                g2.setColor(new Color(0, 0, 0, 10));
                g2.fill(new RoundRectangle2D.Double(3, 3, getWidth() - 6, getHeight() - 6, 15, 15));
                // Card bg
                g2.setColor(Color.WHITE);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 4, getHeight() - 4, 15, 15));
                // Accent strip
                g2.setColor(accentColor);
                g2.fill(new RoundRectangle2D.Double(0, 0, 8, getHeight() - 4, 15, 15));
                g2.fillRect(4, 0, 4, getHeight() - 4);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setLayout(new BorderLayout(12, 0));
        card.setBorder(BorderFactory.createEmptyBorder(18, 25, 18, 20));
        
        // Emoji icon
        JLabel lblEmoji = new JLabel(emoji);
        lblEmoji.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));
        lblEmoji.setVerticalAlignment(JLabel.CENTER);
        
        JPanel pnlText = new JPanel(new GridLayout(2, 1, 0, 4));
        pnlText.setOpaque(false);
        
        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTitle.setForeground(TEXT_MUTED);
        
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valueLabel.setForeground(TEXT_DARK);
        
        pnlText.add(lblTitle);
        pnlText.add(valueLabel);
        
        card.add(lblEmoji, BorderLayout.WEST);
        card.add(pnlText, BorderLayout.CENTER);
        return card;
    }
    
    private void updateTanggal() {
        SimpleDateFormat sdf = new SimpleDateFormat("EEEE, dd MMMM yyyy", new Locale("id", "ID"));
        lblTanggalHariIni.setText("📅 " + sdf.format(new Date()));
    }
    
    public void refreshData() {
        try {
            PenjualanDAO penjualanDAO = new PenjualanDAO();
            CustomerDAO customerDAO = new CustomerDAO();
            
            // Transaksi hari ini
            int transaksiToday = penjualanDAO.countToday();
            lblTransaksiHariIni.setText(String.valueOf(transaksiToday));
            
            // Pendapatan hari ini  
            double pendapatanToday = penjualanDAO.getTotalPendapatanToday();
            NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
            lblPendapatanHariIni.setText(nf.format(pendapatanToday));
            
            // Total customer
            lblTotalCustomer.setText(String.valueOf(customerDAO.getAll().size()));
            
            // Update tanggal
            updateTanggal();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Rounded panel with shadow effect.
     */
    static class RoundedPanel extends JPanel {
        private int radius;
        
        RoundedPanel(int radius) {
            this.radius = radius;
            setOpaque(false);
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            // Shadow
            g2.setColor(new Color(0, 0, 0, 8));
            g2.fill(new RoundRectangle2D.Double(4, 4, getWidth() - 8, getHeight() - 8, radius + 5, radius + 5));
            // Background
            g2.setColor(Color.WHITE);
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 6, getHeight() - 6, radius, radius));
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
