package com.berkahjaya.view;

import com.berkahjaya.dao.BarangDAO;
import com.berkahjaya.dao.KategoriDAO;
import com.berkahjaya.model.Barang;
import com.berkahjaya.model.Kategori;
import javax.swing.*;
import javax.swing.table.*;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.*;
import java.text.NumberFormat;
import java.util.Locale;

public class PanelBarang extends JPanel implements Refreshable {
    
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtId, txtNama, txtSatuan, txtHarga, txtStok, txtSearch;
    private JComboBox<Kategori> cmbKategori;
    private JButton btnAdd, btnUpdate, btnDelete, btnClear, btnTambahKategori;
    private BarangDAO barangDAO = new BarangDAO();
    private KategoriDAO kategoriDAO = new KategoriDAO();
    
    // Warning labels
    private JLabel lblWarningHarga, lblWarningStok;
    private Timer timerWarningHarga, timerWarningStok;
    
    // Modern Color Palette
    private final Color PRIMARY = new Color(41, 128, 185);
    private final Color SECONDARY = new Color(52, 152, 219);
    private final Color SUCCESS = new Color(39, 174, 96);
    private final Color DANGER = new Color(231, 76, 60);
    private final Color WARNING = new Color(241, 196, 15);
    private final Color BG_COLOR = new Color(245, 247, 250);
    private final Color TEXT_COLOR = new Color(44, 62, 80);
    
    public PanelBarang() {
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
        
        JLabel lblTitle = new JLabel("Data Barang");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(TEXT_COLOR);
        pnlHeader.add(lblTitle, BorderLayout.WEST);
        
        // Search Box
        JPanel pnlSearch = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pnlSearch.setOpaque(false);
        JLabel lblSearch = new JLabel("Cari Barang: ");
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
        
        // === Baris 1: ID Barang + Kategori ===
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        pnlFormInput.add(createLabel("ID Barang:"), gbc);
        
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtId = createTextField(); 
        txtId.setEditable(false);
        txtId.setBackground(new Color(236, 240, 241));
        pnlFormInput.add(txtId, gbc);
        
        gbc.gridx = 2; gbc.weightx = 0;
        pnlFormInput.add(createLabel("Kategori:"), gbc);
        
        gbc.gridx = 3; gbc.weightx = 1.0;
        // Panel untuk ComboBox + Tombol Tambah Kategori
        JPanel pnlKategoriRow = new JPanel(new BorderLayout(8, 0));
        pnlKategoriRow.setOpaque(false);
        cmbKategori = new JComboBox<>();
        cmbKategori.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        loadKategori();
        
        btnTambahKategori = new JButton("+ Baru");
        btnTambahKategori.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnTambahKategori.setBackground(new Color(52, 152, 219));
        btnTambahKategori.setForeground(Color.WHITE);
        btnTambahKategori.setFocusPainted(false);
        btnTambahKategori.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnTambahKategori.setContentAreaFilled(true);
        btnTambahKategori.setOpaque(true);
        btnTambahKategori.setPreferredSize(new Dimension(80, 30));
        btnTambahKategori.setToolTipText("Tambah kategori baru tanpa pindah halaman");
        btnTambahKategori.addActionListener(e -> tambahKategoriBaru());
        
        pnlKategoriRow.add(cmbKategori, BorderLayout.CENTER);
        pnlKategoriRow.add(btnTambahKategori, BorderLayout.EAST);
        pnlFormInput.add(pnlKategoriRow, gbc);
        
        // === Baris 2: Nama Barang + Satuan ===
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        pnlFormInput.add(createLabel("Nama Barang:"), gbc);
        
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtNama = createTextField();
        pnlFormInput.add(txtNama, gbc);
        
        gbc.gridx = 2; gbc.weightx = 0;
        pnlFormInput.add(createLabel("Satuan:"), gbc);
        
        gbc.gridx = 3; gbc.weightx = 1.0;
        txtSatuan = createTextField();
        pnlFormInput.add(txtSatuan, gbc);
        
        // === Baris 3: Harga Jual + Stok Awal ===
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        pnlFormInput.add(createLabel("Harga Jual (Rp):"), gbc);
        
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtHarga = createTextField();
        // Validasi: Harga hanya boleh angka dan titik desimal
        ((AbstractDocument) txtHarga.getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
                if (string.matches("[0-9.]*")) {
                    super.insertString(fb, offset, string, attr);
                } else {
                    showWarning(txtHarga, lblWarningHarga, "⚠ Harga hanya boleh diisi angka!", timerWarningHarga);
                }
            }
            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
                if (text.matches("[0-9.]*")) {
                    super.replace(fb, offset, length, text, attrs);
                } else {
                    showWarning(txtHarga, lblWarningHarga, "⚠ Harga hanya boleh diisi angka!", timerWarningHarga);
                }
            }
        });
        pnlFormInput.add(txtHarga, gbc);
        
        gbc.gridx = 2; gbc.weightx = 0;
        pnlFormInput.add(createLabel("Stok Awal:"), gbc);
        
        gbc.gridx = 3; gbc.weightx = 1.0;
        txtStok = createTextField();
        // Validasi: Stok hanya boleh angka
        ((AbstractDocument) txtStok.getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
                if (string.matches("[0-9]*")) {
                    super.insertString(fb, offset, string, attr);
                } else {
                    showWarning(txtStok, lblWarningStok, "⚠ Stok hanya boleh diisi angka!", timerWarningStok);
                }
            }
            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
                if (text.matches("[0-9]*")) {
                    super.replace(fb, offset, length, text, attrs);
                } else {
                    showWarning(txtStok, lblWarningStok, "⚠ Stok hanya boleh diisi angka!", timerWarningStok);
                }
            }
        });
        pnlFormInput.add(txtStok, gbc);
        
        // === Baris 4: Warning Labels ===
        gbc.gridx = 1; gbc.gridy = 3; gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 8, 4, 8);
        lblWarningHarga = createWarningLabel();
        pnlFormInput.add(lblWarningHarga, gbc);
        
        gbc.gridx = 3;
        lblWarningStok = createWarningLabel();
        pnlFormInput.add(lblWarningStok, gbc);
        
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
        
        String[] columns = {"ID Barang", "Kategori", "Nama Barang", "Satuan", "Harga Jual", "Stok"};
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
                    selectKategori(tableModel.getValueAt(row, 1).toString());
                    txtNama.setText(tableModel.getValueAt(row, 2).toString());
                    txtSatuan.setText(tableModel.getValueAt(row, 3).toString());
                    txtHarga.setText(tableModel.getValueAt(row, 4).toString().replaceAll("[^0-9.]", ""));
                    txtStok.setText(tableModel.getValueAt(row, 5).toString());
                }
            }
        });
    }
    
    // --- TAMBAH KATEGORI BARU INLINE ---
    
    private void tambahKategoriBaru() {
        // Custom input dialog agar lebih modern
        JPanel dialogPanel = new JPanel(new BorderLayout(0, 10));
        dialogPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        
        JLabel lblInfo = new JLabel("<html><b>Masukkan nama kategori baru:</b><br>" +
            "<span style='color: gray; font-size: 11px;'>Kategori akan langsung tersimpan ke database</span></html>");
        lblInfo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        
        JTextField txtKategoriBaru = new JTextField();
        txtKategoriBaru.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtKategoriBaru.setPreferredSize(new Dimension(300, 35));
        txtKategoriBaru.setMargin(new Insets(5, 10, 5, 10));
        
        dialogPanel.add(lblInfo, BorderLayout.NORTH);
        dialogPanel.add(txtKategoriBaru, BorderLayout.CENTER);
        
        int result = JOptionPane.showConfirmDialog(
            this, dialogPanel, "Tambah Kategori Baru", 
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );
        
        if (result == JOptionPane.OK_OPTION) {
            String namaKategori = txtKategoriBaru.getText().trim();
            
            if (namaKategori.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "Nama kategori tidak boleh kosong!", 
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // Cek duplikat
            for (int i = 0; i < cmbKategori.getItemCount(); i++) {
                if (cmbKategori.getItemAt(i).getNamaKategori().equalsIgnoreCase(namaKategori)) {
                    JOptionPane.showMessageDialog(this,
                        "Kategori '" + namaKategori + "' sudah ada!",
                        "Peringatan", JOptionPane.WARNING_MESSAGE);
                    cmbKategori.setSelectedIndex(i);
                    return;
                }
            }
            
            // Simpan ke database
            Kategori kBaru = new Kategori(0, namaKategori);
            if (kategoriDAO.insert(kBaru)) {
                JOptionPane.showMessageDialog(this,
                    "Kategori '" + namaKategori + "' berhasil ditambahkan!",
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
                
                // Reload combo box
                loadKategori();
                
                // Auto-select kategori yang baru ditambahkan
                for (int i = 0; i < cmbKategori.getItemCount(); i++) {
                    if (cmbKategori.getItemAt(i).getNamaKategori().equalsIgnoreCase(namaKategori)) {
                        cmbKategori.setSelectedIndex(i);
                        break;
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this,
                    "Gagal menambahkan kategori!",
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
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
        if (warningLabel == lblWarningHarga) {
            timerWarningHarga = hideTimer;
        } else {
            timerWarningStok = hideTimer;
        }
        
        // Beep audio feedback
        Toolkit.getDefaultToolkit().beep();
    }
    
    // --- HELPER METHODS ---
    
    @Override
    public void refreshData() {
        loadKategori();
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
        // Margin internal untuk teks agar tidak menempel ke border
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
        // Memaksa Windows Look and Feel untuk render background color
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
        // Mengatasi isu L&F Windows pada Header
        header.setOpaque(true); 
        ((DefaultTableCellRenderer)header.getDefaultRenderer()).setOpaque(true);
    }
    
    private void selectKategori(String nama) {
        for (int i = 0; i < cmbKategori.getItemCount(); i++) {
            if (cmbKategori.getItemAt(i).getNamaKategori().equals(nama)) {
                cmbKategori.setSelectedIndex(i);
                break;
            }
        }
    }
    
    private void loadKategori() {
        cmbKategori.removeAllItems();
        for (Kategori k : kategoriDAO.getAll()) {
            cmbKategori.addItem(k);
        }
    }
    
    private void loadData() {
        tableModel.setRowCount(0);
        NumberFormat nf = NumberFormat.getInstance(new Locale("id", "ID"));
        for (Barang b : barangDAO.getAll()) {
            tableModel.addRow(new Object[]{
                b.getIdBarang(), b.getNamaKategori(), b.getNamaBarang(),
                b.getSatuan(), nf.format(b.getHargaJual()), b.getStok()
            });
        }
    }
    
    private void loadSearchData(String keyword) {
        tableModel.setRowCount(0);
        NumberFormat nf = NumberFormat.getInstance(new Locale("id", "ID"));
        for (Barang b : barangDAO.search(keyword)) {
            tableModel.addRow(new Object[]{
                b.getIdBarang(), b.getNamaKategori(), b.getNamaBarang(),
                b.getSatuan(), nf.format(b.getHargaJual()), b.getStok()
            });
        }
    }
    
    private void generateId() {
        txtId.setText(barangDAO.generateNextId());
    }
    
    private void insertData() {
        if (!validateForm()) return;
        Barang b = getFormData();
        if (barangDAO.insert(b)) {
            JOptionPane.showMessageDialog(this, "Data barang berhasil ditambahkan!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            loadData();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal menambahkan data!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void updateData() {
        if (table.getSelectedRow() < 0) {
            JOptionPane.showMessageDialog(this, "Pilih data di tabel terlebih dahulu!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!validateForm()) return;
        Barang b = getFormData();
        if (barangDAO.update(b)) {
            JOptionPane.showMessageDialog(this, "Data barang berhasil diupdate!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            loadData();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal mengupdate data!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void deleteData() {
        if (table.getSelectedRow() < 0) {
            JOptionPane.showMessageDialog(this, "Pilih data di tabel terlebih dahulu!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String namaBarang = txtNama.getText();
        String idBarang = txtId.getText();
        int confirm = JOptionPane.showConfirmDialog(this, "Yakin ingin menghapus barang '" + namaBarang + "' (" + idBarang + ")?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (barangDAO.delete(txtId.getText())) {
                JOptionPane.showMessageDialog(this, "Data berhasil dihapus!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                loadData();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal menghapus! Barang mungkin masih digunakan di transaksi.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private Barang getFormData() {
        Barang b = new Barang();
        b.setIdBarang(txtId.getText());
        Kategori selKat = (Kategori) cmbKategori.getSelectedItem();
        b.setIdKategori(selKat.getIdKategori());
        b.setNamaBarang(txtNama.getText().trim());
        b.setSatuan(txtSatuan.getText().trim());
        String hargaStr = txtHarga.getText().trim().replace(".", "");
        b.setHargaJual(Double.parseDouble(hargaStr));
        b.setStok(Integer.parseInt(txtStok.getText().trim()));
        return b;
    }
    
    private boolean validateForm() {
        if (txtNama.getText().trim().isEmpty() || txtSatuan.getText().trim().isEmpty() ||
            txtHarga.getText().trim().isEmpty() || txtStok.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua kolom harus diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        try {
            String hargaStr = txtHarga.getText().trim().replace(".", "");
            Double.parseDouble(hargaStr);
            Integer.parseInt(txtStok.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Harga dan Stok harus berupa angka yang valid!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }
    
    private void clearForm() {
        generateId();
        txtNama.setText("");
        txtSatuan.setText("");
        txtHarga.setText("");
        txtStok.setText("");
        if (cmbKategori.getItemCount() > 0) cmbKategori.setSelectedIndex(0);
        table.clearSelection();
    }
}
