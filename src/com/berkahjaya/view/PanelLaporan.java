package com.berkahjaya.view;

import com.berkahjaya.dao.PenjualanDAO;
import com.berkahjaya.model.Penjualan;
import com.berkahjaya.model.DetailPenjualan;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Panel Laporan Penjualan dengan fitur:
 * - Filter tanggal manual (dari-sampai)
 * - Filter cepat (Minggu Ini, Bulan Ini, Tahun Ini)
 * - Export ke CSV
 * - Tampilan detail per item (JOIN tb_detail_penjualan)
 */
public class PanelLaporan extends JPanel implements Refreshable {
    
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtDari, txtSampai;
    private JComboBox<String> cmbFilterCepat;
    private JButton btnFilter, btnShowAll, btnExportCSV;
    private JLabel lblTotalRecord, lblTotalPendapatan;
    private PenjualanDAO penjualanDAO = new PenjualanDAO();
    
    private final Color PRIMARY = new Color(41, 128, 185);
    private final Color SECONDARY = new Color(52, 152, 219);
    private final Color SUCCESS = new Color(39, 174, 96);
    private final Color BG_COLOR = new Color(245, 247, 250);
    private final Color TEXT_COLOR = new Color(44, 62, 80);
    
    // Track current data for export
    private List<Object[]> currentData;
    
    public PanelLaporan() {
        initComponents();
        loadAllData();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(20, 20));
        setBackground(BG_COLOR);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // --- HEADER SECTION ---
        JPanel pnlHeader = new JPanel(new BorderLayout(0, 10));
        pnlHeader.setOpaque(false);
        
        JLabel lblTitle = new JLabel("Laporan Penjualan");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(TEXT_COLOR);
        pnlHeader.add(lblTitle, BorderLayout.NORTH);
        
        // Filter panel
        JPanel filterCard = new JPanel();
        filterCard.setLayout(new BoxLayout(filterCard, BoxLayout.X_AXIS));
        filterCard.setBackground(Color.WHITE);
        filterCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(223, 228, 234)),
            BorderFactory.createEmptyBorder(12, 15, 12, 15)));
        
        // Filter Cepat
        filterCard.add(createLabel("Filter Cepat:"));
        filterCard.add(Box.createHorizontalStrut(8));
        cmbFilterCepat = new JComboBox<>(new String[]{
            "-- Pilih --", "Minggu Ini", "Bulan Ini", "Tahun Ini"
        });
        cmbFilterCepat.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cmbFilterCepat.setMaximumSize(new Dimension(150, 38));
        filterCard.add(cmbFilterCepat);
        
        filterCard.add(Box.createHorizontalStrut(20));
        
        // Separator
        JSeparator sep = new JSeparator(SwingConstants.VERTICAL);
        sep.setMaximumSize(new Dimension(1, 30));
        filterCard.add(sep);
        filterCard.add(Box.createHorizontalStrut(20));
        
        // Manual date filter
        filterCard.add(createLabel("Dari:"));
        filterCard.add(Box.createHorizontalStrut(8));
        txtDari = createFilterTextField(12);
        txtDari.setToolTipText("Format: yyyy-MM-dd (contoh: 2026-05-01)");
        filterCard.add(txtDari);
        
        filterCard.add(Box.createHorizontalStrut(10));
        filterCard.add(createLabel("Sampai:"));
        filterCard.add(Box.createHorizontalStrut(8));
        txtSampai = createFilterTextField(12);
        txtSampai.setToolTipText("Format: yyyy-MM-dd (contoh: 2026-05-31)");
        filterCard.add(txtSampai);
        
        filterCard.add(Box.createHorizontalStrut(15));
        
        btnFilter = createStyledButton("Filter", SECONDARY);
        filterCard.add(btnFilter);
        filterCard.add(Box.createHorizontalStrut(8));
        btnShowAll = createStyledButton("Semua", new Color(149, 165, 166));
        filterCard.add(btnShowAll);
        
        filterCard.add(Box.createHorizontalGlue());
        
        // Export button
        btnExportCSV = createStyledButton("📥 Export CSV", SUCCESS);
        btnExportCSV.setPreferredSize(new Dimension(140, 38));
        btnExportCSV.setMaximumSize(new Dimension(140, 38));
        filterCard.add(btnExportCSV);
        
        pnlHeader.add(filterCard, BorderLayout.CENTER);
        
        // --- TABLE SECTION ---
        JPanel pnlTableCard = new JPanel(new BorderLayout());
        pnlTableCard.setBackground(Color.WHITE);
        pnlTableCard.setBorder(BorderFactory.createLineBorder(new Color(223, 228, 234), 1));
        
        String[] cols = {"No", "No. Faktur", "Tanggal", "Customer", "Nama Barang", 
                         "Harga Satuan", "Qty", "Subtotal", "Kasir"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        styleTable(table);
        JScrollPane sp = new JScrollPane(table);
        sp.getViewport().setBackground(Color.WHITE);
        sp.setBorder(BorderFactory.createEmptyBorder());
        pnlTableCard.add(sp, BorderLayout.CENTER);
        
        // Summary panel
        JPanel summaryPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 30, 15));
        summaryPanel.setBackground(Color.WHITE);
        summaryPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(223, 228, 234)),
            BorderFactory.createEmptyBorder(5, 20, 5, 20)));
        
        lblTotalRecord = new JLabel("Total Record: 0");
        lblTotalRecord.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTotalRecord.setForeground(TEXT_COLOR);
        
        lblTotalPendapatan = new JLabel("Total Pendapatan: Rp 0");
        lblTotalPendapatan.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTotalPendapatan.setForeground(SUCCESS);
        
        summaryPanel.add(lblTotalRecord);
        summaryPanel.add(lblTotalPendapatan);
        
        // --- MAIN LAYOUT ASSEMBLY ---
        add(pnlHeader, BorderLayout.NORTH);
        add(pnlTableCard, BorderLayout.CENTER);
        add(summaryPanel, BorderLayout.SOUTH);
        
        // --- EVENT HANDLERS ---
        btnFilter.addActionListener(e -> filterData());
        btnShowAll.addActionListener(e -> loadAllData());
        btnExportCSV.addActionListener(e -> exportToCSV());
        
        cmbFilterCepat.addActionListener(e -> {
            int idx = cmbFilterCepat.getSelectedIndex();
            if (idx <= 0) return;
            
            Calendar cal = Calendar.getInstance();
            java.sql.Date dateTo = new java.sql.Date(cal.getTimeInMillis());
            java.sql.Date dateFrom;
            
            switch (idx) {
                case 1: // Minggu Ini
                    cal.set(Calendar.DAY_OF_WEEK, cal.getFirstDayOfWeek());
                    dateFrom = new java.sql.Date(cal.getTimeInMillis());
                    break;
                case 2: // Bulan Ini
                    cal.set(Calendar.DAY_OF_MONTH, 1);
                    dateFrom = new java.sql.Date(cal.getTimeInMillis());
                    break;
                case 3: // Tahun Ini
                    cal.set(Calendar.MONTH, Calendar.JANUARY);
                    cal.set(Calendar.DAY_OF_MONTH, 1);
                    dateFrom = new java.sql.Date(cal.getTimeInMillis());
                    break;
                default:
                    return;
            }
            
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            txtDari.setText(sdf.format(dateFrom));
            txtSampai.setText(sdf.format(dateTo));
            loadFilteredData(dateFrom, dateTo);
        });
    }
    
    // ========== METHODS ==========
    
    @Override
    public void refreshData() {
        loadAllData();
    }
    
    public void loadAllData() {
        currentData = penjualanDAO.getLaporanFlat();
        populateTable(currentData);
        txtDari.setText("");
        txtSampai.setText("");
        cmbFilterCepat.setSelectedIndex(0);
    }
    
    private void filterData() {
        String dari = txtDari.getText().trim();
        String sampai = txtSampai.getText().trim();
        
        if (dari.isEmpty() || sampai.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Masukkan tanggal Dari dan Sampai!\nFormat: yyyy-MM-dd", 
                "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            java.sql.Date dateFrom = java.sql.Date.valueOf(dari);
            java.sql.Date dateTo = java.sql.Date.valueOf(sampai);
            loadFilteredData(dateFrom, dateTo);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, "Format tanggal salah!\nGunakan format: yyyy-MM-dd", 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadFilteredData(java.sql.Date from, java.sql.Date to) {
        currentData = penjualanDAO.getLaporanFlatByDateRange(from, to);
        populateTable(currentData);
    }
    
    private void populateTable(List<Object[]> data) {
        tableModel.setRowCount(0);
        NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        double totalPendapatan = 0;
        int no = 1;
        
        for (Object[] row : data) {
            String noFaktur = (String) row[0];
            Date tgl = (Date) row[1];
            String customer = (String) row[2];
            String namaBarang = (String) row[3];
            double hargaSatuan = (Double) row[4];
            int qty = (Integer) row[5];
            double subtotal = (Double) row[6];
            String kasir = (String) row[7];
            
            tableModel.addRow(new Object[]{
                no++, noFaktur, sdf.format(tgl), customer, namaBarang,
                nf.format(hargaSatuan), qty, nf.format(subtotal), kasir
            });
            totalPendapatan += subtotal;
        }
        
        lblTotalRecord.setText("Total Record: " + data.size());
        lblTotalPendapatan.setText("Total Pendapatan: " + nf.format(totalPendapatan));
    }
    
    // ========== EXPORT CSV ==========
    
    private void exportToCSV() {
        if (currentData == null || currentData.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tidak ada data untuk diexport!", 
                "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Simpan Laporan CSV");
        
        // Default filename
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String defaultName = "Laporan_Penjualan_" + timestamp + ".csv";
        fileChooser.setSelectedFile(new File(defaultName));
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("CSV Files (*.csv)", "csv"));
        
        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".csv")) {
                file = new File(file.getAbsolutePath() + ".csv");
            }
            
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
                // Write header
                writer.write("No,No. Faktur,Tanggal,Customer,Nama Barang,Harga Satuan,Qty,Subtotal,Kasir");
                writer.newLine();
                
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                int no = 1;
                
                for (Object[] row : currentData) {
                    StringBuilder sb = new StringBuilder();
                    sb.append(no++).append(",");
                    sb.append("\"").append(row[0]).append("\","); // no_faktur
                    sb.append(sdf.format((Date) row[1])).append(","); // tanggal
                    sb.append("\"").append(row[2]).append("\","); // customer
                    sb.append("\"").append(row[3]).append("\","); // nama_barang
                    sb.append(row[4]).append(","); // harga_satuan
                    sb.append(row[5]).append(","); // qty
                    sb.append(row[6]).append(","); // subtotal
                    sb.append("\"").append(row[7]).append("\""); // kasir
                    writer.write(sb.toString());
                    writer.newLine();
                }
                
                JOptionPane.showMessageDialog(this, 
                    "Laporan berhasil diekspor ke:\n" + file.getAbsolutePath() + 
                    "\n\nTotal " + currentData.size() + " record.", 
                    "Export Berhasil", JOptionPane.INFORMATION_MESSAGE);
                    
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, 
                    "Gagal menyimpan file!\n" + e.getMessage(), 
                    "Error", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
    }
    
    // ========== UI HELPERS ==========
    
    private JLabel createLabel(String t) {
        JLabel l = new JLabel(t);
        l.setFont(new Font("Segoe UI", Font.BOLD, 14));
        l.setForeground(TEXT_COLOR);
        return l;
    }
    
    private JTextField createFilterTextField(int cols) {
        JTextField tf = new JTextField(cols);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tf.setMaximumSize(new Dimension(150, 38));
        tf.setPreferredSize(new Dimension(150, 38));
        tf.setMargin(new Insets(5, 10, 5, 10));
        return tf;
    }
    
    private JButton createStyledButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setBackground(bgColor);
        btn.setPreferredSize(new Dimension(110, 38));
        btn.setMaximumSize(new Dimension(140, 38));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setContentAreaFilled(true);
        btn.setOpaque(true);
        return btn;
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
        header.setPreferredSize(new Dimension(0, 38));
        header.setOpaque(true); 
        ((DefaultTableCellRenderer)header.getDefaultRenderer()).setOpaque(true);
    }
}
