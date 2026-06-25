package com.berkahjaya.view;

import com.berkahjaya.dao.*;
import com.berkahjaya.model.*;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.print.PrinterException;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Panel Transaksi / Kasir - Modern POS Split-View Layout.
 * Kiri: Daftar barang dengan search + product cards.
 * Kanan: Keranjang belanja + pembayaran.
 * Bawah: Riwayat transaksi (collapsible).
 */
public class PanelTransaksi extends JPanel implements Refreshable {
    
    private User currentUser;
    private JComboBox<String> cmbCustomer;
    private JTextField txtTanggal, txtNoFaktur;
    private JTextField txtGrandTotal, txtUangBayar, txtKembalian;
    private JTextField txtSearchBarang;
    private JButton btnProses, btnReset, btnToggleRiwayat;
    private JTable tableKeranjang, tableRiwayat;
    private DefaultTableModel modelKeranjang, modelRiwayat;
    private JPanel pnlProductCards, pnlRiwayatWrapper;
    private JScrollPane spProducts;
    private JLabel lblKeranjangCount, lblRiwayatToggle;
    private boolean riwayatVisible = false;
    
    private BarangDAO barangDAO = new BarangDAO();
    private CustomerDAO customerDAO = new CustomerDAO();
    private PenjualanDAO penjualanDAO = new PenjualanDAO();
    
    private List<Customer> customerList;
    private List<Barang> barangList;
    private List<Barang> filteredBarangList;
    
    // Keranjang belanja
    private List<DetailPenjualan> keranjang = new ArrayList<>();
    private double grandTotal = 0;
    
    // Modern Color Palette
    private final Color PRIMARY = new Color(41, 128, 185);
    private final Color PRIMARY_DARK = new Color(30, 58, 95);
    private final Color SECONDARY = new Color(52, 152, 219);
    private final Color SUCCESS = new Color(39, 174, 96);
    private final Color SUCCESS_LIGHT = new Color(233, 247, 239);
    private final Color DANGER = new Color(231, 76, 60);
    private final Color DANGER_LIGHT = new Color(250, 229, 211);
    private final Color WARNING = new Color(243, 156, 18);
    private final Color BG_COLOR = new Color(245, 247, 250);
    private final Color TEXT_COLOR = new Color(44, 62, 80);
    private final Color CARD_HOVER = new Color(235, 245, 255);
    private final Color CARD_BORDER = new Color(223, 228, 234);
    
    public PanelTransaksi(User user) {
        this.currentUser = user;
        initComponents();
        loadComboData();
        loadRiwayat();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(0, 12));
        setBackground(BG_COLOR);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // ========== HEADER ==========
        JPanel pnlHeader = new JPanel(new BorderLayout(15, 0));
        pnlHeader.setOpaque(false);
        
        JLabel lblTitle = new JLabel("Kasir & Transaksi");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(TEXT_COLOR);
        
        // Badge keranjang count
        lblKeranjangCount = new JLabel("0 item di keranjang");
        lblKeranjangCount.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblKeranjangCount.setForeground(PRIMARY);
        
        pnlHeader.add(lblTitle, BorderLayout.WEST);
        pnlHeader.add(lblKeranjangCount, BorderLayout.EAST);
        
        // ========== MAIN SPLIT AREA ==========
        JPanel pnlMainContent = new JPanel(new BorderLayout(12, 0));
        pnlMainContent.setOpaque(false);
        
        // --- LEFT PANEL: Pilih Barang ---
        JPanel pnlLeft = new JPanel(new BorderLayout(0, 10));
        pnlLeft.setOpaque(false);
        pnlLeft.setPreferredSize(new Dimension(560, 0));
        
        // Info Transaksi Bar
        JPanel pnlInfoBar = createInfoTransaksiBar();
        
        // Search Barang
        JPanel pnlSearchBar = new JPanel(new BorderLayout(10, 0));
        pnlSearchBar.setBackground(Color.WHITE);
        pnlSearchBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(CARD_BORDER, 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        
        JLabel lblSearchIcon = new JLabel("🔍");
        lblSearchIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        
        txtSearchBarang = new JTextField();
        txtSearchBarang.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtSearchBarang.setBorder(BorderFactory.createEmptyBorder());
        txtSearchBarang.putClientProperty("JTextField.placeholderText", "Cari barang...");
        // Placeholder simulation
        txtSearchBarang.setForeground(Color.GRAY);
        txtSearchBarang.setText("Cari nama barang...");
        txtSearchBarang.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (txtSearchBarang.getText().equals("Cari nama barang...")) {
                    txtSearchBarang.setText("");
                    txtSearchBarang.setForeground(TEXT_COLOR);
                }
            }
            @Override
            public void focusLost(FocusEvent e) {
                if (txtSearchBarang.getText().trim().isEmpty()) {
                    txtSearchBarang.setText("Cari nama barang...");
                    txtSearchBarang.setForeground(Color.GRAY);
                }
            }
        });
        txtSearchBarang.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                filterProducts();
            }
        });
        
        pnlSearchBar.add(lblSearchIcon, BorderLayout.WEST);
        pnlSearchBar.add(txtSearchBarang, BorderLayout.CENTER);
        
        // Product Cards Grid
        pnlProductCards = new JPanel(new GridLayout(0, 2, 10, 10));
        pnlProductCards.setOpaque(false);
        
        spProducts = new JScrollPane(pnlProductCards);
        spProducts.setBorder(BorderFactory.createEmptyBorder());
        spProducts.getViewport().setBackground(BG_COLOR);
        spProducts.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        spProducts.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        spProducts.getVerticalScrollBar().setUnitIncrement(16);
        
        pnlLeft.add(pnlInfoBar, BorderLayout.NORTH);
        
        JPanel pnlLeftCenter = new JPanel(new BorderLayout(0, 10));
        pnlLeftCenter.setOpaque(false);
        pnlLeftCenter.add(pnlSearchBar, BorderLayout.NORTH);
        pnlLeftCenter.add(spProducts, BorderLayout.CENTER);
        pnlLeft.add(pnlLeftCenter, BorderLayout.CENTER);
        
        // --- RIGHT PANEL: Keranjang & Pembayaran ---
        JPanel pnlRight = createKeranjangPanel();
        
        pnlMainContent.add(pnlLeft, BorderLayout.CENTER);
        pnlMainContent.add(pnlRight, BorderLayout.EAST);
        
        // ========== BOTTOM: Riwayat Transaksi (Collapsible) ==========
        JPanel pnlBottom = createRiwayatPanel();
        
        // ========== ASSEMBLE ==========
        add(pnlHeader, BorderLayout.NORTH);
        add(pnlMainContent, BorderLayout.CENTER);
        add(pnlBottom, BorderLayout.SOUTH);
    }
    
    // ========== INFO TRANSAKSI BAR ==========
    
    private JPanel createInfoTransaksiBar() {
        JPanel pnlInfo = new JPanel(new GridLayout(1, 3, 10, 0));
        pnlInfo.setOpaque(false);
        
        // Card: No Faktur
        JPanel cardFaktur = createInfoCard("No. Faktur", "");
        txtNoFaktur = (JTextField) ((JPanel) cardFaktur.getComponent(0)).getComponent(1);
        txtNoFaktur.setText(penjualanDAO.generateNoFaktur());
        
        // Card: Tanggal
        JPanel cardTanggal = createInfoCard("Tanggal", "");
        txtTanggal = (JTextField) ((JPanel) cardTanggal.getComponent(0)).getComponent(1);
        
        // Live clock for current time
        Timer clockTimer = new Timer(1000, e -> {
            txtTanggal.setText(new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date()));
        });
        clockTimer.start();
        txtTanggal.setText(new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date()));
        
        // Card: Customer
        JPanel cardCustomer = new JPanel(new BorderLayout());
        cardCustomer.setBackground(Color.WHITE);
        cardCustomer.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(CARD_BORDER, 1),
            BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        JPanel innerCustomer = new JPanel(new BorderLayout(0, 4));
        innerCustomer.setOpaque(false);
        JLabel lblCust = new JLabel("Customer");
        lblCust.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblCust.setForeground(new Color(149, 165, 166));
        cmbCustomer = new JComboBox<>();
        cmbCustomer.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        innerCustomer.add(lblCust, BorderLayout.NORTH);
        innerCustomer.add(cmbCustomer, BorderLayout.CENTER);
        cardCustomer.add(innerCustomer);
        
        pnlInfo.add(cardFaktur);
        pnlInfo.add(cardTanggal);
        pnlInfo.add(cardCustomer);
        
        return pnlInfo;
    }
    
    private JPanel createInfoCard(String label, String value) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(CARD_BORDER, 1),
            BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        JPanel inner = new JPanel(new BorderLayout(0, 4));
        inner.setOpaque(false);
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lbl.setForeground(new Color(149, 165, 166));
        JTextField txt = new JTextField(value);
        txt.setFont(new Font("Segoe UI", Font.BOLD, 13));
        txt.setForeground(TEXT_COLOR);
        txt.setEditable(false);
        txt.setBorder(BorderFactory.createEmptyBorder());
        txt.setBackground(Color.WHITE);
        inner.add(lbl, BorderLayout.NORTH);
        inner.add(txt, BorderLayout.CENTER);
        card.add(inner);
        return card;
    }
    
    // ========== PRODUCT CARD ==========
    
    private JPanel createProductCard(Barang barang) {
        JPanel card = new JPanel(new BorderLayout(8, 6)) {
            private boolean hovered = false;
            
            {
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        hovered = true;
                        repaint();
                    }
                    @Override
                    public void mouseExited(MouseEvent e) {
                        hovered = false;
                        repaint();
                    }
                });
            }
            
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Shadow
                if (hovered) {
                    g2d.setColor(new Color(0, 0, 0, 15));
                    g2d.fill(new RoundRectangle2D.Double(2, 3, getWidth() - 4, getHeight() - 4, 12, 12));
                }
                
                // Card background
                g2d.setColor(hovered ? CARD_HOVER : Color.WHITE);
                g2d.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 12, 12));
                
                // Card border
                g2d.setColor(hovered ? SECONDARY : CARD_BORDER);
                g2d.draw(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 12, 12));
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        card.setPreferredSize(new Dimension(0, 100));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Left: Info
        JPanel pnlInfo = new JPanel();
        pnlInfo.setLayout(new BoxLayout(pnlInfo, BoxLayout.Y_AXIS));
        pnlInfo.setOpaque(false);
        
        JLabel lblNama = new JLabel(barang.getNamaBarang());
        lblNama.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblNama.setForeground(TEXT_COLOR);
        lblNama.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        NumberFormat nf = NumberFormat.getInstance(new Locale("id", "ID"));
        JLabel lblHarga = new JLabel("Rp " + nf.format(barang.getHargaJual()));
        lblHarga.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblHarga.setForeground(PRIMARY);
        lblHarga.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel lblDetail = new JLabel("Stok: " + barang.getStok() + " " + barang.getSatuan());
        lblDetail.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblDetail.setForeground(barang.getStok() < 10 ? DANGER : new Color(149, 165, 166));
        lblDetail.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        if (barang.getStok() < 10 && barang.getStok() > 0) {
            lblDetail.setText("⚠ Stok Rendah: " + barang.getStok() + " " + barang.getSatuan());
        } else if (barang.getStok() <= 0) {
            lblDetail.setText("❌ Stok Habis!");
            lblDetail.setForeground(DANGER);
        }
        
        pnlInfo.add(lblNama);
        pnlInfo.add(Box.createRigidArea(new Dimension(0, 4)));
        pnlInfo.add(lblHarga);
        pnlInfo.add(Box.createRigidArea(new Dimension(0, 2)));
        pnlInfo.add(lblDetail);
        
        // Right: Add Button + Qty
        JPanel pnlAction = new JPanel(new BorderLayout(0, 6));
        pnlAction.setOpaque(false);
        pnlAction.setPreferredSize(new Dimension(80, 0));
        
        JTextField txtQty = new JTextField("1");
        txtQty.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtQty.setHorizontalAlignment(JTextField.CENTER);
        txtQty.setPreferredSize(new Dimension(60, 28));
        
        JButton btnAdd = new JButton("+") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) {
                    g2d.setColor(SUCCESS.darker());
                } else if (getModel().isRollover()) {
                    g2d.setColor(SUCCESS.brighter());
                } else {
                    g2d.setColor(SUCCESS);
                }
                g2d.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 8, 8));
                g2d.setColor(Color.WHITE);
                g2d.setFont(new Font("Segoe UI", Font.BOLD, 18));
                FontMetrics fm = g2d.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2d.drawString(getText(), x, y);
            }
        };
        btnAdd.setContentAreaFilled(false);
        btnAdd.setBorderPainted(false);
        btnAdd.setFocusPainted(false);
        btnAdd.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAdd.setPreferredSize(new Dimension(60, 36));
        btnAdd.setToolTipText("Tambah ke keranjang");
        
        if (barang.getStok() <= 0) {
            btnAdd.setEnabled(false);
            txtQty.setEnabled(false);
        }
        
        btnAdd.addActionListener(e -> {
            try {
                int qty = Integer.parseInt(txtQty.getText().trim());
                tambahKeKeranjang(barang, qty);
                txtQty.setText("1");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Jumlah harus berupa angka!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            }
        });
        
        pnlAction.add(txtQty, BorderLayout.NORTH);
        pnlAction.add(btnAdd, BorderLayout.CENTER);
        
        card.add(pnlInfo, BorderLayout.CENTER);
        card.add(pnlAction, BorderLayout.EAST);
        
        return card;
    }
    
    // ========== KERANJANG PANEL (RIGHT) ==========
    
    private JPanel createKeranjangPanel() {
        JPanel pnlRight = new JPanel(new BorderLayout(0, 10));
        pnlRight.setBackground(Color.WHITE);
        pnlRight.setPreferredSize(new Dimension(420, 0));
        pnlRight.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(CARD_BORDER, 1),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
        // Header: Keranjang
        JPanel pnlCartHeader = new JPanel(new BorderLayout());
        pnlCartHeader.setOpaque(false);
        
        JLabel lblCart = new JLabel("🛒 Keranjang Belanja");
        lblCart.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblCart.setForeground(TEXT_COLOR);
        
        JButton btnClearCart = new JButton("Kosongkan");
        btnClearCart.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        btnClearCart.setForeground(DANGER);
        btnClearCart.setBackground(Color.WHITE);
        btnClearCart.setBorder(BorderFactory.createLineBorder(DANGER, 1));
        btnClearCart.setFocusPainted(false);
        btnClearCart.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnClearCart.setPreferredSize(new Dimension(90, 28));
        btnClearCart.addActionListener(e -> {
            if (!keranjang.isEmpty()) {
                int confirm = JOptionPane.showConfirmDialog(this,
                    "Kosongkan semua item di keranjang?", "Konfirmasi",
                    JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    keranjang.clear();
                    refreshKeranjangTable();
                }
            }
        });
        
        pnlCartHeader.add(lblCart, BorderLayout.WEST);
        pnlCartHeader.add(btnClearCart, BorderLayout.EAST);
        
        // Keranjang table
        String[] colsKeranjang = {"Barang", "Qty", "Subtotal", ""};
        modelKeranjang = new DefaultTableModel(colsKeranjang, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tableKeranjang = new JTable(modelKeranjang);
        styleKeranjangTable(tableKeranjang);
        
        JScrollPane spKeranjang = new JScrollPane(tableKeranjang);
        spKeranjang.getViewport().setBackground(Color.WHITE);
        spKeranjang.setBorder(BorderFactory.createLineBorder(CARD_BORDER));
        
        // Payment Section
        JPanel pnlPayment = createPaymentSection();
        
        pnlRight.add(pnlCartHeader, BorderLayout.NORTH);
        pnlRight.add(spKeranjang, BorderLayout.CENTER);
        pnlRight.add(pnlPayment, BorderLayout.SOUTH);
        
        return pnlRight;
    }
    
    private JPanel createPaymentSection() {
        JPanel pnlPayment = new JPanel();
        pnlPayment.setLayout(new BoxLayout(pnlPayment, BoxLayout.Y_AXIS));
        pnlPayment.setOpaque(false);
        pnlPayment.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        
        // Separator
        JSeparator sep = new JSeparator();
        sep.setForeground(CARD_BORDER);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        pnlPayment.add(sep);
        pnlPayment.add(Box.createRigidArea(new Dimension(0, 10)));
        
        // Grand Total
        JPanel rowTotal = new JPanel(new BorderLayout());
        rowTotal.setOpaque(false);
        rowTotal.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        JLabel lblTotalLabel = new JLabel("GRAND TOTAL");
        lblTotalLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTotalLabel.setForeground(TEXT_COLOR);
        txtGrandTotal = new JTextField("Rp 0");
        txtGrandTotal.setEditable(false);
        txtGrandTotal.setFont(new Font("Segoe UI", Font.BOLD, 22));
        txtGrandTotal.setForeground(SUCCESS);
        txtGrandTotal.setBackground(SUCCESS_LIGHT);
        txtGrandTotal.setHorizontalAlignment(JTextField.RIGHT);
        txtGrandTotal.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(SUCCESS, 1),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        rowTotal.add(lblTotalLabel, BorderLayout.WEST);
        rowTotal.add(txtGrandTotal, BorderLayout.CENTER);
        
        pnlPayment.add(rowTotal);
        pnlPayment.add(Box.createRigidArea(new Dimension(0, 10)));
        
        // Uang Bayar
        JPanel rowBayar = new JPanel(new BorderLayout(10, 0));
        rowBayar.setOpaque(false);
        rowBayar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        JLabel lblBayar = new JLabel("Uang Bayar (Rp)");
        lblBayar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblBayar.setForeground(TEXT_COLOR);
        lblBayar.setPreferredSize(new Dimension(130, 30));
        txtUangBayar = new JTextField();
        txtUangBayar.setFont(new Font("Segoe UI", Font.BOLD, 16));
        txtUangBayar.setHorizontalAlignment(JTextField.RIGHT);
        txtUangBayar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(PRIMARY, 1),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        txtUangBayar.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) { calculateKembalian(); }
        });
        rowBayar.add(lblBayar, BorderLayout.WEST);
        rowBayar.add(txtUangBayar, BorderLayout.CENTER);
        
        pnlPayment.add(rowBayar);
        pnlPayment.add(Box.createRigidArea(new Dimension(0, 8)));
        
        // Kembalian
        JPanel rowKembali = new JPanel(new BorderLayout(10, 0));
        rowKembali.setOpaque(false);
        rowKembali.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        JLabel lblKembali = new JLabel("Kembalian");
        lblKembali.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblKembali.setForeground(TEXT_COLOR);
        lblKembali.setPreferredSize(new Dimension(130, 30));
        txtKembalian = new JTextField("Rp 0");
        txtKembalian.setEditable(false);
        txtKembalian.setFont(new Font("Segoe UI", Font.BOLD, 18));
        txtKembalian.setForeground(PRIMARY_DARK);
        txtKembalian.setBackground(new Color(236, 240, 241));
        txtKembalian.setHorizontalAlignment(JTextField.RIGHT);
        txtKembalian.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(CARD_BORDER, 1),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        rowKembali.add(lblKembali, BorderLayout.WEST);
        rowKembali.add(txtKembalian, BorderLayout.CENTER);
        
        pnlPayment.add(rowKembali);
        pnlPayment.add(Box.createRigidArea(new Dimension(0, 12)));
        
        // Buttons
        JPanel rowButtons = new JPanel(new GridLayout(1, 2, 10, 0));
        rowButtons.setOpaque(false);
        rowButtons.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        
        btnReset = new JButton("🔄 Reset") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg = getModel().isPressed() ? new Color(120, 130, 140) : 
                           getModel().isRollover() ? new Color(160, 170, 180) : new Color(149, 165, 166);
                g2d.setColor(bg);
                g2d.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 10, 10));
                g2d.setColor(Color.WHITE);
                g2d.setFont(new Font("Segoe UI", Font.BOLD, 14));
                FontMetrics fm = g2d.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2d.drawString(getText(), x, y);
            }
        };
        btnReset.setContentAreaFilled(false);
        btnReset.setBorderPainted(false);
        btnReset.setFocusPainted(false);
        btnReset.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnReset.setPreferredSize(new Dimension(0, 48));
        btnReset.addActionListener(e -> resetForm());
        
        btnProses = new JButton("✅ Proses & Cetak Struk") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color startColor = getModel().isPressed() ? SUCCESS.darker() : 
                                   getModel().isRollover() ? SUCCESS.brighter() : SUCCESS;
                Color endColor = getModel().isPressed() ? new Color(20, 130, 70) :
                                 getModel().isRollover() ? new Color(50, 200, 120) : new Color(30, 150, 80);
                GradientPaint gp = new GradientPaint(0, 0, startColor, getWidth(), 0, endColor);
                g2d.setPaint(gp);
                g2d.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 10, 10));
                g2d.setColor(Color.WHITE);
                g2d.setFont(new Font("Segoe UI", Font.BOLD, 14));
                FontMetrics fm = g2d.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2d.drawString(getText(), x, y);
            }
        };
        btnProses.setContentAreaFilled(false);
        btnProses.setBorderPainted(false);
        btnProses.setFocusPainted(false);
        btnProses.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnProses.setPreferredSize(new Dimension(0, 48));
        btnProses.addActionListener(e -> prosesTransaksi());
        
        rowButtons.add(btnReset);
        rowButtons.add(btnProses);
        
        pnlPayment.add(rowButtons);
        
        return pnlPayment;
    }
    
    // ========== RIWAYAT PANEL (BOTTOM - COLLAPSIBLE) ==========
    
    private JPanel createRiwayatPanel() {
        JPanel pnlBottom = new JPanel(new BorderLayout(0, 0));
        pnlBottom.setOpaque(false);
        
        // Toggle Button
        JPanel pnlToggle = new JPanel(new BorderLayout());
        pnlToggle.setBackground(Color.WHITE);
        pnlToggle.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(CARD_BORDER, 1),
            BorderFactory.createEmptyBorder(8, 15, 8, 15)
        ));
        pnlToggle.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        lblRiwayatToggle = new JLabel("📜 Riwayat Transaksi Terakhir  ▼");
        lblRiwayatToggle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblRiwayatToggle.setForeground(TEXT_COLOR);
        
        pnlToggle.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                riwayatVisible = !riwayatVisible;
                pnlRiwayatWrapper.setVisible(riwayatVisible);
                lblRiwayatToggle.setText("📜 Riwayat Transaksi Terakhir  " + (riwayatVisible ? "▲" : "▼"));
                revalidate();
                repaint();
            }
            @Override
            public void mouseEntered(MouseEvent e) {
                pnlToggle.setBackground(new Color(248, 249, 252));
            }
            @Override
            public void mouseExited(MouseEvent e) {
                pnlToggle.setBackground(Color.WHITE);
            }
        });
        
        pnlToggle.add(lblRiwayatToggle, BorderLayout.WEST);
        
        // Riwayat Table
        pnlRiwayatWrapper = new JPanel(new BorderLayout());
        pnlRiwayatWrapper.setBackground(Color.WHITE);
        pnlRiwayatWrapper.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 1, 1, 1, CARD_BORDER),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        pnlRiwayatWrapper.setVisible(false);
        
        String[] colsRiwayat = {"No. Faktur", "Tanggal", "Customer", "Total (Rp)", "Kasir"};
        modelRiwayat = new DefaultTableModel(colsRiwayat, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tableRiwayat = new JTable(modelRiwayat);
        styleTable(tableRiwayat);
        
        JScrollPane spRiwayat = new JScrollPane(tableRiwayat);
        spRiwayat.getViewport().setBackground(Color.WHITE);
        spRiwayat.setBorder(BorderFactory.createEmptyBorder());
        spRiwayat.setPreferredSize(new Dimension(0, 180));
        
        pnlRiwayatWrapper.add(spRiwayat, BorderLayout.CENTER);
        
        pnlBottom.add(pnlToggle, BorderLayout.NORTH);
        pnlBottom.add(pnlRiwayatWrapper, BorderLayout.CENTER);
        
        return pnlBottom;
    }
    
    // ========== BUSINESS LOGIC ==========
    
    private void tambahKeKeranjang(Barang barang, int jumlah) {
        if (jumlah <= 0) {
            JOptionPane.showMessageDialog(this, "Jumlah beli minimal 1!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Cek stok tersedia (dikurangi yang sudah di keranjang)
        int stokDiKeranjang = 0;
        DetailPenjualan existingDetail = null;
        for (DetailPenjualan d : keranjang) {
            if (d.getIdBarang().equals(barang.getIdBarang())) {
                stokDiKeranjang += d.getJumlahBeli();
                existingDetail = d;
            }
        }
        int stokTersedia = barang.getStok() - stokDiKeranjang;
        
        if (jumlah > stokTersedia) {
            JOptionPane.showMessageDialog(this, 
                "Stok tidak mencukupi!\nStok tersisa: " + stokTersedia + " " + barang.getSatuan() +
                (stokDiKeranjang > 0 ? "\n(Sudah di keranjang: " + stokDiKeranjang + ")" : ""),
                "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Tambahkan ke keranjang atau update yang ada
        if (existingDetail != null) {
            int newQty = existingDetail.getJumlahBeli() + jumlah;
            existingDetail.setJumlahBeli(newQty);
            existingDetail.setSubtotal(newQty * existingDetail.getHargaSatuan());
        } else {
            DetailPenjualan detail = new DetailPenjualan(
                barang.getIdBarang(),
                barang.getNamaBarang(),
                barang.getSatuan(),
                barang.getHargaJual(),
                jumlah
            );
            keranjang.add(detail);
        }
        
        refreshKeranjangTable();
    }
    
    private void refreshKeranjangTable() {
        modelKeranjang.setRowCount(0);
        NumberFormat nf = NumberFormat.getInstance(new Locale("id", "ID"));
        grandTotal = 0;
        
        for (DetailPenjualan d : keranjang) {
            modelKeranjang.addRow(new Object[]{
                d.getNamaBarang(), 
                d.getJumlahBeli() + " " + d.getSatuan(),
                "Rp " + nf.format(d.getSubtotal()),
                "✕"
            });
            grandTotal += d.getSubtotal();
        }
        
        NumberFormat nfCurrency = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        txtGrandTotal.setText(nfCurrency.format(grandTotal));
        calculateKembalian();
        
        // Update badge
        lblKeranjangCount.setText(keranjang.size() + " item di keranjang · " + nfCurrency.format(grandTotal));
        
        // Setup delete button on last column
        if (tableKeranjang.getColumnCount() > 3) {
            tableKeranjang.getColumnModel().getColumn(3).setMaxWidth(35);
            tableKeranjang.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                    JLabel lbl = new JLabel("✕", JLabel.CENTER);
                    lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
                    lbl.setForeground(DANGER);
                    lbl.setCursor(new Cursor(Cursor.HAND_CURSOR));
                    lbl.setOpaque(true);
                    lbl.setBackground(isSelected ? new Color(52, 152, 219) : Color.WHITE);
                    if (isSelected) lbl.setForeground(Color.WHITE);
                    return lbl;
                }
            });
        }
        
        // Click handler for delete column
        // Remove existing listeners to avoid duplicates
        for (MouseListener ml : tableKeranjang.getMouseListeners()) {
            if (ml instanceof CartMouseListener) {
                tableKeranjang.removeMouseListener(ml);
            }
        }
        tableKeranjang.addMouseListener(new CartMouseListener());
    }
    
    // Custom mouse listener class to allow identification and removal
    private class CartMouseListener extends MouseAdapter {
        @Override
        public void mouseClicked(MouseEvent e) {
            int col = tableKeranjang.columnAtPoint(e.getPoint());
            int row = tableKeranjang.rowAtPoint(e.getPoint());
            if (col == 3 && row >= 0 && row < keranjang.size()) {
                keranjang.remove(row);
                refreshKeranjangTable();
            }
        }
    }
    
    private void calculateKembalian() {
        try {
            if (!txtUangBayar.getText().trim().isEmpty() && grandTotal > 0) {
                double bayar = Double.parseDouble(txtUangBayar.getText().trim());
                double kembalian = bayar - grandTotal;
                NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
                if (kembalian >= 0) {
                    txtKembalian.setText(nf.format(kembalian));
                    txtKembalian.setForeground(SUCCESS);
                    txtKembalian.setBackground(SUCCESS_LIGHT);
                    txtKembalian.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(SUCCESS, 1),
                        BorderFactory.createEmptyBorder(5, 10, 5, 10)
                    ));
                } else {
                    txtKembalian.setText("- " + nf.format(Math.abs(kembalian)));
                    txtKembalian.setForeground(DANGER);
                    txtKembalian.setBackground(DANGER_LIGHT);
                    txtKembalian.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(DANGER, 1),
                        BorderFactory.createEmptyBorder(5, 10, 5, 10)
                    ));
                }
            } else {
                txtKembalian.setText("Rp 0");
                txtKembalian.setForeground(PRIMARY_DARK);
                txtKembalian.setBackground(new Color(236, 240, 241));
                txtKembalian.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(CARD_BORDER, 1),
                    BorderFactory.createEmptyBorder(5, 10, 5, 10)
                ));
            }
        } catch (NumberFormatException e) {
            txtKembalian.setText("Rp 0");
        }
    }
    
    private void prosesTransaksi() {
        // Validasi
        if (cmbCustomer.getSelectedIndex() < 0) {
            JOptionPane.showMessageDialog(this, "Pilih customer!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (keranjang.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Keranjang masih kosong!\nTambahkan barang terlebih dahulu.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (txtUangBayar.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Masukkan uang pembayaran!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            txtUangBayar.requestFocus();
            return;
        }
        
        double uangBayar;
        try {
            uangBayar = Double.parseDouble(txtUangBayar.getText().trim());
            if (uangBayar < grandTotal) {
                JOptionPane.showMessageDialog(this, "Uang pembayaran kurang!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Format angka uang bayar salah!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        Customer selectedCustomer = customerList.get(cmbCustomer.getSelectedIndex());
        double kembalian = uangBayar - grandTotal;
        Date dateNow = new Date();
        
        // Build Penjualan object
        Penjualan p = new Penjualan();
        p.setNoFaktur(txtNoFaktur.getText());
        p.setTglTransaksi(dateNow);
        p.setIdCustomer(selectedCustomer.getIdCustomer());
        p.setTotalBayar(grandTotal);
        p.setIdUser(currentUser.getIdUser());
        p.setDetails(new ArrayList<>(keranjang));
        
        // Simpan ke database (dalam satu transaksi DB)
        if (penjualanDAO.insertTransaksi(p)) {
            // Tampilkan Struk
            tampilkanStruk(selectedCustomer, keranjang, grandTotal, uangBayar, kembalian, dateNow);
            
            // Refresh
            loadComboData();
            loadRiwayat();
            resetForm();
        } else {
            JOptionPane.showMessageDialog(this, "Terjadi kesalahan saat menyimpan transaksi!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void tampilkanStruk(Customer c, List<DetailPenjualan> items, double total, double bayar, double kembali, Date date) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Cetak Struk Pembayaran", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(420, 580);
        dialog.setLocationRelativeTo(this);
        
        // Struk panel with receipt-like styling
        JPanel pnlStruk = new JPanel(new BorderLayout());
        pnlStruk.setBackground(Color.WHITE);
        pnlStruk.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        JTextArea txtStruk = new JTextArea();
        txtStruk.setFont(new Font("Monospaced", Font.PLAIN, 12));
        txtStruk.setEditable(false);
        txtStruk.setMargin(new Insets(20, 20, 20, 20));
        txtStruk.setBackground(new Color(255, 253, 245));
        
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");
        NumberFormat nf = NumberFormat.getInstance(new Locale("id", "ID"));
        
        StringBuilder sb = new StringBuilder();
        sb.append("======================================\n");
        sb.append("         TOKO BERKAH JAYA             \n");
        sb.append("    Jl. Raya Utama No. 123, Kota      \n");
        sb.append("======================================\n");
        sb.append("No. Faktur: ").append(txtNoFaktur.getText()).append("\n");
        sb.append("Tanggal   : ").append(sdf.format(date)).append("\n");
        sb.append("Kasir     : ").append(currentUser.getNamaLengkap()).append("\n");
        sb.append("Pelanggan : ").append(c.getNamaCustomer()).append("\n");
        sb.append("--------------------------------------\n");
        
        for (DetailPenjualan d : items) {
            sb.append(d.getNamaBarang()).append("\n");
            sb.append("  ").append(d.getJumlahBeli()).append(" x Rp ").append(nf.format(d.getHargaSatuan()));
            // Pad to align subtotal
            String subtotalStr = "Rp " + nf.format(d.getSubtotal());
            int padding = 36 - (2 + String.valueOf(d.getJumlahBeli()).length() + 5 + nf.format(d.getHargaSatuan()).length() + subtotalStr.length());
            for (int i = 0; i < Math.max(1, padding); i++) sb.append(" ");
            sb.append(subtotalStr).append("\n");
        }
        
        sb.append("--------------------------------------\n");
        sb.append(String.format("%-22s Rp %s\n", "TOTAL BAYAR  :", nf.format(total)));
        sb.append(String.format("%-22s Rp %s\n", "TUNAI        :", nf.format(bayar)));
        sb.append(String.format("%-22s Rp %s\n", "KEMBALIAN    :", nf.format(kembali)));
        sb.append("======================================\n");
        sb.append("   Terima Kasih Atas Kunjungan Anda   \n");
        sb.append("======================================\n");
        
        txtStruk.setText(sb.toString());
        
        JPanel pnlBtn = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        pnlBtn.setBackground(Color.WHITE);
        
        JButton btnPrint = new JButton("🖨 Cetak Struk");
        btnPrint.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnPrint.setBackground(PRIMARY);
        btnPrint.setForeground(Color.WHITE);
        btnPrint.setFocusPainted(false);
        btnPrint.setContentAreaFilled(true);
        btnPrint.setOpaque(true);
        btnPrint.setPreferredSize(new Dimension(150, 40));
        btnPrint.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnPrint.addActionListener(e -> {
            try {
                txtStruk.print();
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(dialog, "Gagal mencetak struk!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        JButton btnTutup = new JButton("Tutup");
        btnTutup.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnTutup.setFocusPainted(false);
        btnTutup.setPreferredSize(new Dimension(100, 40));
        btnTutup.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnTutup.addActionListener(e -> dialog.dispose());
        
        pnlBtn.add(btnPrint);
        pnlBtn.add(btnTutup);
        
        pnlStruk.add(new JScrollPane(txtStruk), BorderLayout.CENTER);
        
        dialog.add(pnlStruk, BorderLayout.CENTER);
        dialog.add(pnlBtn, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
    
    // ========== PRODUCT FILTERING ==========
    
    private void filterProducts() {
        String keyword = txtSearchBarang.getText().trim().toLowerCase();
        if (keyword.equals("cari nama barang...")) keyword = "";
        
        pnlProductCards.removeAll();
        
        if (keyword.isEmpty()) {
            filteredBarangList = new ArrayList<>(barangList);
        } else {
            filteredBarangList = new ArrayList<>();
            for (Barang b : barangList) {
                if (b.getNamaBarang().toLowerCase().contains(keyword) ||
                    b.getIdBarang().toLowerCase().contains(keyword)) {
                    filteredBarangList.add(b);
                }
            }
        }
        
        for (Barang b : filteredBarangList) {
            pnlProductCards.add(createProductCard(b));
        }
        
        // Add filler panels if odd number of products
        if (filteredBarangList.size() % 2 != 0) {
            JPanel filler = new JPanel();
            filler.setOpaque(false);
            pnlProductCards.add(filler);
        }
        
        pnlProductCards.revalidate();
        pnlProductCards.repaint();
    }
    
    // ========== DATA LOADING ==========
    
    @Override
    public void refreshData() {
        loadComboData();
        loadRiwayat();
    }
    
    private void loadComboData() {
        cmbCustomer.removeAllItems();
        customerList = customerDAO.getAll();
        for (Customer c : customerList) {
            cmbCustomer.addItem(c.getIdCustomer() + " - " + c.getNamaCustomer());
        }
        
        barangList = barangDAO.getAll();
        filterProducts();
    }
    
    private void loadRiwayat() {
        modelRiwayat.setRowCount(0);
        NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        for (Penjualan p : penjualanDAO.getAll()) {
            modelRiwayat.addRow(new Object[]{
                p.getNoFaktur(), sdf.format(p.getTglTransaksi()),
                p.getNamaCustomer(), nf.format(p.getTotalBayar()),
                p.getNamaUser()
            });
        }
    }
    
    private void resetForm() {
        keranjang.clear();
        modelKeranjang.setRowCount(0);
        grandTotal = 0;
        txtGrandTotal.setText("Rp 0");
        txtUangBayar.setText("");
        txtKembalian.setText("Rp 0");
        txtKembalian.setForeground(PRIMARY_DARK);
        txtKembalian.setBackground(new Color(236, 240, 241));
        txtNoFaktur.setText(penjualanDAO.generateNoFaktur());
        txtTanggal.setText(new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date()));
        if (cmbCustomer.getItemCount() > 0) cmbCustomer.setSelectedIndex(0);
        lblKeranjangCount.setText("0 item di keranjang");
        loadComboData();
    }
    
    // ========== UI HELPERS ==========
    
    private void styleKeranjangTable(JTable tbl) {
        tbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tbl.setRowHeight(36);
        tbl.setGridColor(new Color(240, 242, 245));
        tbl.setSelectionBackground(new Color(235, 245, 255));
        tbl.setSelectionForeground(TEXT_COLOR);
        tbl.setShowVerticalLines(false);
        tbl.setIntercellSpacing(new Dimension(0, 1));
        
        // Alternating row colors
        tbl.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 249, 252));
                }
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return c;
            }
        });
        
        JTableHeader header = tbl.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBackground(PRIMARY_DARK);
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(0, 34));
        header.setOpaque(true);
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                lbl.setBackground(PRIMARY_DARK);
                lbl.setForeground(Color.WHITE);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
                lbl.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                lbl.setOpaque(true);
                return lbl;
            }
        });
    }
    
    private void styleTable(JTable tbl) {
        tbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tbl.setRowHeight(32);
        tbl.setGridColor(new Color(236, 240, 241));
        tbl.setSelectionBackground(new Color(52, 152, 219));
        tbl.setSelectionForeground(Color.WHITE);
        tbl.setShowVerticalLines(false);
        JTableHeader header = tbl.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(PRIMARY);
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(0, 36));
        header.setOpaque(true);
        ((DefaultTableCellRenderer)header.getDefaultRenderer()).setOpaque(true);
    }
}
