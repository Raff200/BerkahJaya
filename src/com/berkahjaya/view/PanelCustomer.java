package com.berkahjaya.view;

import com.berkahjaya.dao.CustomerDAO;
import com.berkahjaya.model.Customer;
import javax.swing.*;
import javax.swing.table.*;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.*;

public class PanelCustomer extends JPanel implements Refreshable {
    
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtId, txtNama, txtAlamat, txtTelepon, txtSearch;
    private JButton btnAdd, btnUpdate, btnDelete, btnClear;
    private CustomerDAO customerDAO = new CustomerDAO();
    
    // Warning labels
    private JLabel lblWarningNama, lblWarningTelepon;
    private Timer timerWarningNama, timerWarningTelepon;
    
    // Modern Color Palette
    private final Color PRIMARY = new Color(41, 128, 185);
    private final Color SECONDARY = new Color(52, 152, 219);
    private final Color SUCCESS = new Color(39, 174, 96);
    private final Color DANGER = new Color(231, 76, 60);
    private final Color BG_COLOR = new Color(245, 247, 250);
    private final Color TEXT_COLOR = new Color(44, 62, 80);
    
    public PanelCustomer() {
        initComponents();
        loadData();
        generateId();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(20, 20));
        setBackground(BG_COLOR);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // --- HEADER SECTION ---
        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setOpaque(false);
        
        JLabel lblTitle = new JLabel("Data Customer");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(TEXT_COLOR);
        pnlHeader.add(lblTitle, BorderLayout.WEST);
        
        // Search Box
        JPanel pnlSearch = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pnlSearch.setOpaque(false);
        JLabel lblSearch = new JLabel("Cari Customer: ");
        lblSearch.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtSearch = new JTextField(20);
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtSearch.setPreferredSize(new Dimension(250, 35));
        txtSearch.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String kw = txtSearch.getText().trim();
                if (kw.isEmpty()) loadData();
                else loadSearchData(kw);
            }
        });
        pnlSearch.add(lblSearch);
        pnlSearch.add(txtSearch);
        pnlHeader.add(pnlSearch, BorderLayout.EAST);
        
        // --- FORM SECTION ---
        JPanel pnlFormCard = new JPanel(new BorderLayout(0, 15));
        pnlFormCard.setBackground(Color.WHITE);
        pnlFormCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(223, 228, 234), 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        // Use GridBagLayout for form to support warning labels
        JPanel pnlFormInput = new JPanel(new GridBagLayout());
        pnlFormInput.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 8, 4, 8);
        
        // === Baris 1: ID Customer + Nama Lengkap ===
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        pnlFormInput.add(createLabel("ID Customer:"), gbc);
        
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtId = createTextField(); 
        txtId.setEditable(false);
        txtId.setBackground(new Color(236, 240, 241));
        pnlFormInput.add(txtId, gbc);
        
        gbc.gridx = 2; gbc.weightx = 0;
        pnlFormInput.add(createLabel("Nama Lengkap:"), gbc);
        
        gbc.gridx = 3; gbc.weightx = 1.0;
        txtNama = createTextField();
        // Validasi: Nama hanya boleh huruf, spasi, titik, koma, apostrof, strip
        ((AbstractDocument) txtNama.getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
                if (string.matches("[a-zA-Z\\s.,'-]*")) {
                    super.insertString(fb, offset, string, attr);
                } else {
                    showWarning(txtNama, lblWarningNama, "⚠ Nama hanya boleh huruf dan spasi!", timerWarningNama);
                }
            }
            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
                if (text.matches("[a-zA-Z\\s.,'-]*")) {
                    super.replace(fb, offset, length, text, attrs);
                } else {
                    showWarning(txtNama, lblWarningNama, "⚠ Nama hanya boleh huruf dan spasi!", timerWarningNama);
                }
            }
        });
        pnlFormInput.add(txtNama, gbc);
        
        // === Baris 2: Warning Label untuk Nama ===
        gbc.gridx = 3; gbc.gridy = 1; gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 8, 4, 8);
        lblWarningNama = createWarningLabel();
        pnlFormInput.add(lblWarningNama, gbc);
        
        // === Baris 3: Alamat + Telepon ===
        gbc.insets = new Insets(4, 8, 4, 8);
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        pnlFormInput.add(createLabel("Alamat:"), gbc);
        
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtAlamat = createTextField();
        pnlFormInput.add(txtAlamat, gbc);
        
        gbc.gridx = 2; gbc.weightx = 0;
        pnlFormInput.add(createLabel("Telepon:"), gbc);
        
        gbc.gridx = 3; gbc.weightx = 1.0;
        txtTelepon = createTextField();
        // Validasi: Telepon hanya boleh angka
        ((AbstractDocument) txtTelepon.getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
                if (string.matches("[0-9]*")) {
                    super.insertString(fb, offset, string, attr);
                } else {
                    showWarning(txtTelepon, lblWarningTelepon, "⚠ Telepon hanya boleh diisi angka!", timerWarningTelepon);
                }
            }
            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
                if (text.matches("[0-9]*")) {
                    super.replace(fb, offset, length, text, attrs);
                } else {
                    showWarning(txtTelepon, lblWarningTelepon, "⚠ Telepon hanya boleh diisi angka!", timerWarningTelepon);
                }
            }
        });
        pnlFormInput.add(txtTelepon, gbc);
        
        // === Baris 4: Warning Label untuk Telepon ===
        gbc.gridx = 3; gbc.gridy = 3; gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 8, 4, 8);
        lblWarningTelepon = createWarningLabel();
        pnlFormInput.add(lblWarningTelepon, gbc);
        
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
        
        String[] columns = {"ID Customer", "Nama Customer", "Alamat", "Nomor Telepon"};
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
        btnAdd.addActionListener(e -> insertData());
        btnUpdate.addActionListener(e -> updateData());
        btnDelete.addActionListener(e -> deleteData());
        btnClear.addActionListener(e -> clearForm());
        
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    txtId.setText(tableModel.getValueAt(row, 0).toString());
                    txtNama.setText(tableModel.getValueAt(row, 1).toString());
                    txtAlamat.setText(tableModel.getValueAt(row, 2).toString());
                    txtTelepon.setText(tableModel.getValueAt(row, 3).toString());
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
        } else {
            timerWarningTelepon = hideTimer;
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
        for (Customer c : customerDAO.getAll()) {
            tableModel.addRow(new Object[]{c.getIdCustomer(), c.getNamaCustomer(), c.getAlamat(), c.getTelepon()});
        }
    }
    
    private void loadSearchData(String keyword) {
        tableModel.setRowCount(0);
        for (Customer c : customerDAO.search(keyword)) {
            tableModel.addRow(new Object[]{c.getIdCustomer(), c.getNamaCustomer(), c.getAlamat(), c.getTelepon()});
        }
    }
    
    private void generateId() {
        txtId.setText(customerDAO.generateNextId());
    }
    
    private void insertData() {
        if (!validateForm()) return;
        Customer c = new Customer(txtId.getText(), txtNama.getText().trim(), txtAlamat.getText().trim(), txtTelepon.getText().trim());
        if (customerDAO.insert(c)) {
            JOptionPane.showMessageDialog(this, "Customer berhasil ditambahkan!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            loadData();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal menambahkan customer!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void updateData() {
        if (table.getSelectedRow() < 0) {
            JOptionPane.showMessageDialog(this, "Pilih data di tabel terlebih dahulu!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!validateForm()) return;
        Customer c = new Customer(txtId.getText(), txtNama.getText().trim(), txtAlamat.getText().trim(), txtTelepon.getText().trim());
        if (customerDAO.update(c)) {
            JOptionPane.showMessageDialog(this, "Customer berhasil diupdate!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            loadData();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal mengupdate customer!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void deleteData() {
        if (table.getSelectedRow() < 0) {
            JOptionPane.showMessageDialog(this, "Pilih data di tabel terlebih dahulu!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String nama = txtNama.getText();
        String id = txtId.getText();
        int confirm = JOptionPane.showConfirmDialog(this, "Yakin ingin menghapus customer '" + nama + "' (" + id + ")?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (customerDAO.delete(txtId.getText())) {
                JOptionPane.showMessageDialog(this, "Customer berhasil dihapus!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                loadData();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal menghapus! Customer mungkin masih memiliki riwayat transaksi.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private boolean validateForm() {
        if (txtNama.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama customer harus diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            txtNama.requestFocus();
            return false;
        }
        // Validasi tambahan: nama tidak boleh mengandung angka atau simbol aneh
        if (!txtNama.getText().trim().matches("[a-zA-Z\\s.,'-]+")) {
            JOptionPane.showMessageDialog(this, "Nama customer hanya boleh berisi huruf, spasi, titik, dan koma!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            txtNama.requestFocus();
            return false;
        }
        if (!txtTelepon.getText().trim().isEmpty()) {
            String telp = txtTelepon.getText().trim();
            if (!telp.matches("[0-9]+")) {
                JOptionPane.showMessageDialog(this, "Nomor telepon hanya boleh berisi angka!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                txtTelepon.requestFocus();
                return false;
            }
            if (telp.length() < 10 || telp.length() > 15) {
                JOptionPane.showMessageDialog(this, "Nomor telepon harus 10-15 digit!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                txtTelepon.requestFocus();
                return false;
            }
        }
        return true;
    }
    
    private void clearForm() {
        generateId();
        txtNama.setText("");
        txtAlamat.setText("");
        txtTelepon.setText("");
        table.clearSelection();
    }
}
