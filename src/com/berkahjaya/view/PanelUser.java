package com.berkahjaya.view;

import com.berkahjaya.dao.UserDAO;
import com.berkahjaya.model.User;
import javax.swing.*;
import javax.swing.table.*;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.*;

public class PanelUser extends JPanel implements Refreshable {
    
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtId, txtUsername, txtPassword, txtNamaLengkap;
    private JComboBox<String> cmbLevel;
    private JButton btnAdd, btnUpdate, btnDelete, btnClear;
    private UserDAO userDAO = new UserDAO();
    
    // Warning labels
    private JLabel lblWarningNama;
    private Timer timerWarningNama;
    
    // Modern Color Palette
    private final Color PRIMARY = new Color(41, 128, 185);
    private final Color SECONDARY = new Color(52, 152, 219);
    private final Color SUCCESS = new Color(39, 174, 96);
    private final Color DANGER = new Color(231, 76, 60);
    private final Color BG_COLOR = new Color(245, 247, 250);
    private final Color TEXT_COLOR = new Color(44, 62, 80);
    
    public PanelUser() {
        initComponents();
        loadData();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(20, 20));
        setBackground(BG_COLOR);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // --- HEADER SECTION ---
        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setOpaque(false);
        
        JLabel lblTitle = new JLabel("Kelola User");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(TEXT_COLOR);
        pnlHeader.add(lblTitle, BorderLayout.WEST);
        
        // --- FORM SECTION ---
        JPanel pnlFormCard = new JPanel(new BorderLayout(0, 15));
        pnlFormCard.setBackground(Color.WHITE);
        pnlFormCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(223, 228, 234), 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        // Menggunakan GridBagLayout agar bisa mendukung label peringatan
        JPanel pnlFormInput = new JPanel(new GridBagLayout());
        pnlFormInput.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 8, 4, 8);
        
        // === Baris 1: ID User + Username ===
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        pnlFormInput.add(createLabel("ID User (Auto):"), gbc);
        
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtId = createTextField(); 
        txtId.setEditable(false);
        txtId.setBackground(new Color(236, 240, 241));
        pnlFormInput.add(txtId, gbc);
        
        gbc.gridx = 2; gbc.weightx = 0;
        pnlFormInput.add(createLabel("Username:"), gbc);
        
        gbc.gridx = 3; gbc.weightx = 1.0;
        txtUsername = createTextField();
        pnlFormInput.add(txtUsername, gbc);
        
        // === Baris 2: Password + Nama Lengkap ===
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        pnlFormInput.add(createLabel("Password:"), gbc);
        
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtPassword = createTextField();
        pnlFormInput.add(txtPassword, gbc);
        
        gbc.gridx = 2; gbc.weightx = 0;
        pnlFormInput.add(createLabel("Nama Lengkap:"), gbc);
        
        gbc.gridx = 3; gbc.weightx = 1.0;
        txtNamaLengkap = createTextField();
        // Validasi: Nama hanya boleh huruf, spasi, titik, koma, apostrof, strip
        ((AbstractDocument) txtNamaLengkap.getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
                if (string.matches("[a-zA-Z\\s.,'-]*")) {
                    super.insertString(fb, offset, string, attr);
                } else {
                    showWarning(txtNamaLengkap, lblWarningNama, "⚠ Nama hanya boleh huruf dan spasi!", timerWarningNama);
                }
            }
            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
                if (text.matches("[a-zA-Z\\s.,'-]*")) {
                    super.replace(fb, offset, length, text, attrs);
                } else {
                    showWarning(txtNamaLengkap, lblWarningNama, "⚠ Nama hanya boleh huruf dan spasi!", timerWarningNama);
                }
            }
        });
        pnlFormInput.add(txtNamaLengkap, gbc);
        
        // === Baris 3: Warning Label untuk Nama ===
        gbc.gridx = 3; gbc.gridy = 2; gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 8, 4, 8);
        lblWarningNama = createWarningLabel();
        pnlFormInput.add(lblWarningNama, gbc);
        
        // === Baris 4: Level Akses ===
        gbc.insets = new Insets(4, 8, 4, 8);
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        pnlFormInput.add(createLabel("Level Akses:"), gbc);
        
        gbc.gridx = 1; gbc.weightx = 1.0;
        cmbLevel = new JComboBox<>(new String[]{"Admin", "Petugas"});
        cmbLevel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        pnlFormInput.add(cmbLevel, gbc);
        
        // Buttons
        JPanel pnlButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        pnlButtons.setOpaque(false);
        
        btnAdd = createButton("Tambah", SUCCESS, Color.WHITE);
        btnUpdate = createButton("Update", SECONDARY, Color.WHITE);
        btnDelete = createButton("Hapus", DANGER, Color.WHITE);
        btnClear = createButton("Clear Form", new Color(149, 165, 166), Color.WHITE);
        
        pnlButtons.add(btnAdd);
        pnlButtons.add(btnUpdate);
        pnlButtons.add(btnDelete);
        pnlButtons.add(btnClear);
        
        pnlFormCard.add(pnlFormInput, BorderLayout.CENTER);
        pnlFormCard.add(pnlButtons, BorderLayout.SOUTH);
        
        // --- TABLE SECTION ---
        JPanel pnlTableCard = new JPanel(new BorderLayout());
        pnlTableCard.setBackground(Color.WHITE);
        pnlTableCard.setBorder(BorderFactory.createLineBorder(new Color(223, 228, 234), 1));
        
        String[] columns = {"ID User", "Username", "Password", "Nama Lengkap", "Level"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        styleTable(table);
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        pnlTableCard.add(scrollPane, BorderLayout.CENTER);
        
        // --- MAIN LAYOUT ASSEMBLY ---
        JPanel pnlTop = new JPanel(new BorderLayout(0, 20));
        pnlTop.setOpaque(false);
        pnlTop.add(pnlHeader, BorderLayout.NORTH);
        pnlTop.add(pnlFormCard, BorderLayout.CENTER);
        
        add(pnlTop, BorderLayout.NORTH);
        add(pnlTableCard, BorderLayout.CENTER);
        
        // --- EVENT LISTENERS ---
        btnAdd.addActionListener(e -> {
            if (!validateForm()) return;
            User u = new User();
            u.setUsername(txtUsername.getText().trim());
            u.setPassword(txtPassword.getText().trim());
            u.setNamaLengkap(txtNamaLengkap.getText().trim());
            u.setLevel(cmbLevel.getSelectedItem().toString());
            if (userDAO.insert(u)) {
                JOptionPane.showMessageDialog(this, "User berhasil ditambahkan!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                loadData(); clearForm();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal menambahkan user!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        btnUpdate.addActionListener(e -> {
            if (table.getSelectedRow() < 0 || txtId.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Pilih data di tabel!", "Peringatan", JOptionPane.WARNING_MESSAGE); return;
            }
            if (!validateForm()) return;
            User u = new User();
            u.setIdUser(Integer.parseInt(txtId.getText()));
            u.setUsername(txtUsername.getText().trim());
            u.setPassword(txtPassword.getText().trim());
            u.setNamaLengkap(txtNamaLengkap.getText().trim());
            u.setLevel(cmbLevel.getSelectedItem().toString());
            if (userDAO.update(u)) {
                JOptionPane.showMessageDialog(this, "User berhasil diupdate!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                loadData(); clearForm();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal mengupdate user!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        btnDelete.addActionListener(e -> {
            if (table.getSelectedRow() < 0) {
                JOptionPane.showMessageDialog(this, "Pilih data di tabel!", "Peringatan", JOptionPane.WARNING_MESSAGE); return;
            }
            String username = txtUsername.getText();
            int confirm = JOptionPane.showConfirmDialog(this, "Yakin hapus user '" + username + "'?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                if (userDAO.delete(Integer.parseInt(txtId.getText()))) {
                    JOptionPane.showMessageDialog(this, "User berhasil dihapus!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                    loadData(); clearForm();
                } else {
                    JOptionPane.showMessageDialog(this, "Gagal menghapus user!", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        
        btnClear.addActionListener(e -> clearForm());
        
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    txtId.setText(tableModel.getValueAt(row, 0).toString());
                    txtUsername.setText(tableModel.getValueAt(row, 1).toString());
                    txtPassword.setText(tableModel.getValueAt(row, 2).toString());
                    txtNamaLengkap.setText(tableModel.getValueAt(row, 3).toString());
                    cmbLevel.setSelectedItem(tableModel.getValueAt(row, 4).toString());
                }
            }
        });
    }
    
    // --- WARNING SYSTEM ---
    
    private JLabel createWarningLabel() {
        JLabel lbl = new JLabel(" ");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lbl.setForeground(DANGER);
        lbl.setVisible(false);
        return lbl;
    }
    
    private void showWarning(JTextField field, JLabel warningLabel, String message, Timer existingTimer) {
        // Set border merah pada field
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(DANGER, 2),
            BorderFactory.createEmptyBorder(3, 8, 3, 8)
        ));
        
        // Tampilkan pesan peringatan
        warningLabel.setText(message);
        warningLabel.setVisible(true);
        
        // Efek shake sederhana
        final Point originalLocation = field.getLocation();
        Timer shakeTimer = new Timer(30, null);
        final int[] shakeCount = {0};
        shakeTimer.addActionListener(evt -> {
            if (shakeCount[0] >= 6) {
                field.setLocation(originalLocation);
                shakeTimer.stop();
            } else {
                int dx = (shakeCount[0] % 2 == 0) ? 3 : -3;
                field.setLocation(originalLocation.x + dx, originalLocation.y);
                shakeCount[0]++;
            }
        });
        shakeTimer.start();
        
        // Auto-hide setelah 1.5 detik
        if (existingTimer != null && existingTimer.isRunning()) {
            existingTimer.stop();
        }
        
        Timer hideTimer = new Timer(1500, evt -> {
            // Restore border normal
            field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(4, 9, 4, 9)
            ));
            warningLabel.setVisible(false);
        });
        hideTimer.setRepeats(false);
        hideTimer.start();
        
        // Simpan reference timer
        if (warningLabel == lblWarningNama) {
            timerWarningNama = hideTimer;
        }
        
        // Beep audio feedback
        Toolkit.getDefaultToolkit().beep();
    }
    
    // --- HELPER METHODS ---
    
    @Override
    public void refreshData() {
        loadData();
    }
    
    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lbl.setForeground(TEXT_COLOR);
        return lbl;
    }
    
    private JTextField createTextField() {
        JTextField tf = new JTextField();
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tf.setMargin(new Insets(5, 10, 5, 10)); 
        return tf;
    }
    
    private JButton createButton(String text, Color bgColor, Color fgColor) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(bgColor);
        btn.setForeground(fgColor);
        btn.setPreferredSize(new Dimension(120, 40));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setContentAreaFilled(true);
        btn.setOpaque(true);
        return btn;
    }
    
    private void styleTable(JTable tbl) {
        tbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tbl.setRowHeight(35);
        tbl.setGridColor(new Color(236, 240, 241));
        tbl.setSelectionBackground(new Color(52, 152, 219));
        tbl.setSelectionForeground(Color.WHITE);
        tbl.setShowVerticalLines(false);
        
        JTableHeader header = tbl.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setBackground(PRIMARY);
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(0, 40));
        header.setOpaque(true); 
        ((DefaultTableCellRenderer)header.getDefaultRenderer()).setOpaque(true);
    }
    
    private void loadData() {
        tableModel.setRowCount(0);
        for (User u : userDAO.getAll()) {
            tableModel.addRow(new Object[]{u.getIdUser(), u.getUsername(), u.getPassword(), u.getNamaLengkap(), u.getLevel()});
        }
    }
    
    private boolean validateForm() {
        if (txtUsername.getText().trim().isEmpty() || txtPassword.getText().trim().isEmpty() || txtNamaLengkap.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua field harus diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (!txtNamaLengkap.getText().trim().matches("[a-zA-Z\\s.,'-]+")) {
            JOptionPane.showMessageDialog(this, "Nama hanya boleh berisi huruf, spasi, titik, dan koma!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            txtNamaLengkap.requestFocus();
            return false;
        }
        return true;
    }
    
    private void clearForm() {
        txtId.setText(""); txtUsername.setText(""); txtPassword.setText(""); txtNamaLengkap.setText("");
        cmbLevel.setSelectedIndex(0); table.clearSelection();
    }
}
