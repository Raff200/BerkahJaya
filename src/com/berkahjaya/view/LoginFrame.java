package com.berkahjaya.view;

import com.berkahjaya.dao.UserDAO;
import com.berkahjaya.model.User;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

public class LoginFrame extends JFrame {
    
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private JLabel lblStatus;
    
    // Color scheme
    private final Color PRIMARY = new Color(30, 58, 95);
    private final Color SECONDARY = new Color(74, 144, 217);
    private final Color ACCENT = new Color(245, 166, 35);
    private final Color BG_LIGHT = new Color(240, 242, 245);
    private final Color WHITE = Color.WHITE;
    private final Color TEXT_DARK = new Color(44, 62, 80);
    private final Color DANGER = new Color(231, 76, 60);
    
    public LoginFrame() {
        initComponents();
    }
    
    private void initComponents() {
        setTitle("Toko Berkah Jaya - Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 550);
        setLocationRelativeTo(null);
        setResizable(false);
        
        // Main panel with gradient
        JPanel mainPanel = new JPanel(new GridLayout(1, 2)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, PRIMARY, 0, getHeight(), new Color(44, 82, 130));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth() / 2, getHeight());
                g2d.setColor(WHITE);
                g2d.fillRect(getWidth() / 2, 0, getWidth() / 2, getHeight());
            }
        };
        
        // Left panel - Branding
        JPanel leftPanel = new JPanel();
        leftPanel.setOpaque(false);
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBorder(BorderFactory.createEmptyBorder(80, 50, 80, 50));
        
        JLabel lblIcon = new JLabel("\uD83C\uDFEA");
        lblIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 72));
        lblIcon.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel lblStore = new JLabel("TOKO BERKAH JAYA");
        lblStore.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblStore.setForeground(WHITE);
        lblStore.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel lblTagline = new JLabel("Point of Sale System");
        lblTagline.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        lblTagline.setForeground(new Color(255, 255, 255, 180));
        lblTagline.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel lblDesc = new JLabel("<html><center>Sistem kasir terintegrasi untuk<br>manajemen toko yang efisien</center></html>");
        lblDesc.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblDesc.setForeground(new Color(255, 255, 255, 150));
        lblDesc.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        leftPanel.add(Box.createVerticalGlue());
        leftPanel.add(lblIcon);
        leftPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        leftPanel.add(lblStore);
        leftPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        leftPanel.add(lblTagline);
        leftPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        leftPanel.add(lblDesc);
        leftPanel.add(Box.createVerticalGlue());
        
        // Right panel - Login form
        JPanel rightPanel = new JPanel();
        rightPanel.setOpaque(false);
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(60, 50, 60, 50));
        
        JLabel lblWelcome = new JLabel("Selamat Datang!");
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblWelcome.setForeground(PRIMARY);
        lblWelcome.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel lblSubtitle = new JLabel("Silakan login untuk melanjutkan");
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSubtitle.setForeground(new Color(149, 165, 166));
        lblSubtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Username field
        JPanel usernamePanel = createFieldPanel("Username", "\uD83D\uDC64");
        txtUsername = new JTextField();
        styleTextField(txtUsername);
        usernamePanel.add(txtUsername);
        
        // Password field
        JPanel passwordPanel = createFieldPanel("Password", "\uD83D\uDD12");
        txtPassword = new JPasswordField();
        styleTextField(txtPassword);
        passwordPanel.add(txtPassword);
        
        // Login button
        btnLogin = new JButton("LOGIN") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) {
                    g2d.setColor(PRIMARY.darker());
                } else if (getModel().isRollover()) {
                    g2d.setColor(SECONDARY);
                } else {
                    GradientPaint gp = new GradientPaint(0, 0, SECONDARY, getWidth(), 0, PRIMARY);
                    g2d.setPaint(gp);
                }
                g2d.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 12, 12));
                g2d.setColor(WHITE);
                g2d.setFont(new Font("Segoe UI", Font.BOLD, 15));
                FontMetrics fm = g2d.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2d.drawString(getText(), x, y);
            }
        };
        btnLogin.setPreferredSize(new Dimension(300, 45));
        btnLogin.setMaximumSize(new Dimension(300, 45));
        btnLogin.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnLogin.setContentAreaFilled(false);
        btnLogin.setBorderPainted(false);
        btnLogin.setFocusPainted(false);
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Status label
        lblStatus = new JLabel(" ");
        lblStatus.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblStatus.setForeground(DANGER);
        lblStatus.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        rightPanel.add(Box.createVerticalGlue());
        rightPanel.add(lblWelcome);
        rightPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        rightPanel.add(lblSubtitle);
        rightPanel.add(Box.createRigidArea(new Dimension(0, 35)));
        rightPanel.add(usernamePanel);
        rightPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        rightPanel.add(passwordPanel);
        rightPanel.add(Box.createRigidArea(new Dimension(0, 25)));
        rightPanel.add(btnLogin);
        rightPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        rightPanel.add(lblStatus);
        rightPanel.add(Box.createVerticalGlue());
        
        mainPanel.add(leftPanel);
        mainPanel.add(rightPanel);
        setContentPane(mainPanel);
        
        // Event listeners
        btnLogin.addActionListener(e -> doLogin());
        txtPassword.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) doLogin();
            }
        });
        txtUsername.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) txtPassword.requestFocus();
            }
        });
    }
    
    private JPanel createFieldPanel(String label, String icon) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setMaximumSize(new Dimension(300, 70));
        panel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel lbl = new JLabel(icon + "  " + label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(TEXT_DARK);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(lbl);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));
        return panel;
    }
    
    private void styleTextField(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setPreferredSize(new Dimension(300, 40));
        field.setMaximumSize(new Dimension(300, 40));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220), 1, true),
            BorderFactory.createEmptyBorder(5, 12, 5, 12)
        ));
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(SECONDARY, 2, true),
                    BorderFactory.createEmptyBorder(5, 12, 5, 12)
                ));
            }
            @Override
            public void focusLost(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(220, 220, 220), 1, true),
                    BorderFactory.createEmptyBorder(5, 12, 5, 12)
                ));
            }
        });
    }
    
    private void doLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();
        
        if (username.isEmpty() || password.isEmpty()) {
            lblStatus.setText("Username dan Password harus diisi!");
            return;
        }
        
        UserDAO userDAO = new UserDAO();
        User user = userDAO.login(username, password);
        
        if (user != null) {
            lblStatus.setForeground(new Color(39, 174, 96));
            lblStatus.setText("Login berhasil! Membuka dashboard...");
            
            Timer timer = new Timer(500, e -> {
                dispose();
                if (user.getLevel().equals("Admin")) {
                    new DashboardAdmin(user).setVisible(true);
                } else {
                    new DashboardPetugas(user).setVisible(true);
                }
            });
            timer.setRepeats(false);
            timer.start();
        } else {
            lblStatus.setForeground(DANGER);
            lblStatus.setText("Username atau Password salah!");
            txtPassword.setText("");
        }
    }
}
