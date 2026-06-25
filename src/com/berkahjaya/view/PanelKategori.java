package com.berkahjaya.view;

import com.berkahjaya.dao.KategoriDAO;
import com.berkahjaya.model.Kategori;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;

public class PanelKategori extends JPanel implements Refreshable {
    
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtId, txtNama;
    private JButton btnAdd, btnUpdate, btnDelete, btnClear;
    private KategoriDAO kategoriDAO = new KategoriDAO();
    
    // Modern Color Palette
    private final Color PRIMARY = new Color(41, 128, 185);
    private final Color SECONDARY = new Color(52, 152, 219);
    private final Color SUCCESS = new Color(39, 174, 96);
    private final Color DANGER = new Color(231, 76, 60);
    private final Color BG_COLOR = new Color(245, 247, 250);
    private final Color TEXT_COLOR = new Color(44, 62, 80);
    
    public PanelKategori() {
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
        
        JLabel lblTitle = new JLabel("Data Kategori");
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
        
        JPanel pnlFormInput = new JPanel(new GridLayout(2, 2, 15, 15));
        pnlFormInput.setOpaque(false);
        
        // Baris 1
        pnlFormInput.add(createLabel("ID Kategori (Auto):"));
        txtId = createTextField(); 
        txtId.setEditable(false);
        txtId.setBackground(new Color(236, 240, 241));
        pnlFormInput.add(txtId);
        
        // Baris 2
        pnlFormInput.add(createLabel("Nama Kategori:"));
        txtNama = createTextField();
        pnlFormInput.add(txtNama);
        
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
        
        String[] columns = {"ID Kategori", "Nama Kategori"};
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
            Kategori k = new Kategori(0, txtNama.getText().trim());
            if (kategoriDAO.insert(k)) {
                JOptionPane.showMessageDialog(this, "Kategori berhasil ditambahkan!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                loadData(); clearForm();
            }
        });
        
        btnUpdate.addActionListener(e -> {
            if (table.getSelectedRow() < 0 || txtId.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Pilih data di tabel!", "Peringatan", JOptionPane.WARNING_MESSAGE); return;
            }
            if (!validateForm()) return;
            Kategori k = new Kategori(Integer.parseInt(txtId.getText()), txtNama.getText().trim());
            if (kategoriDAO.update(k)) {
                JOptionPane.showMessageDialog(this, "Kategori berhasil diupdate!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                loadData(); clearForm();
            }
        });
        
        btnDelete.addActionListener(e -> {
            if (table.getSelectedRow() < 0) {
                JOptionPane.showMessageDialog(this, "Pilih data di tabel!", "Peringatan", JOptionPane.WARNING_MESSAGE); return;
            }
            String nama = txtNama.getText();
            int confirm = JOptionPane.showConfirmDialog(this, "Yakin hapus kategori '" + nama + "'?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                if (kategoriDAO.delete(Integer.parseInt(txtId.getText()))) {
                    JOptionPane.showMessageDialog(this, "Kategori berhasil dihapus!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                    loadData(); clearForm();
                } else {
                    JOptionPane.showMessageDialog(this, "Gagal menghapus! Kategori digunakan di tabel barang.", "Error", JOptionPane.ERROR_MESSAGE);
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
                    txtNama.setText(tableModel.getValueAt(row, 1).toString());
                }
            }
        });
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
        for (Kategori k : kategoriDAO.getAll()) {
            tableModel.addRow(new Object[]{k.getIdKategori(), k.getNamaKategori()});
        }
    }
    
    private boolean validateForm() {
        if (txtNama.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama Kategori harus diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }
    
    private void clearForm() {
        txtId.setText(""); txtNama.setText(""); table.clearSelection();
    }
}
