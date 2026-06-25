package com.berkahjaya.dao;

import com.berkahjaya.config.Koneksi;
import com.berkahjaya.model.DetailPenjualan;
import com.berkahjaya.model.Penjualan;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object untuk tabel tb_penjualan (Header Transaksi).
 * Mendukung arsitektur Header-Detail untuk multi-item per transaksi.
 */
public class PenjualanDAO {
    
    /**
     * Menyimpan satu transaksi lengkap (header + semua detail) dalam satu DB transaction.
     * Juga mengurangi stok barang untuk setiap item.
     * 
     * @param p Penjualan header yang sudah berisi list detail
     * @return true jika berhasil
     */
    public boolean insertTransaksi(Penjualan p) {
        String sqlHeader = "INSERT INTO tb_penjualan (no_faktur, tgl_transaksi, id_customer, total_bayar, id_user) " +
                           "VALUES (?, ?, ?, ?, ?)";
        String sqlDetail = "INSERT INTO tb_detail_penjualan (id_jual, id_barang, harga_satuan, jumlah_beli, subtotal) " +
                           "VALUES (?, ?, ?, ?, ?)";
        String sqlStok = "UPDATE tb_barang SET stok = stok - ? WHERE id_barang = ?";
        
        Connection conn = null;
        try {
            conn = Koneksi.getConnection();
            if (conn == null) return false;
            conn.setAutoCommit(false); // BEGIN TRANSACTION
            
            // 1. Insert header penjualan
            PreparedStatement psHeader = conn.prepareStatement(sqlHeader, Statement.RETURN_GENERATED_KEYS);
            psHeader.setString(1, p.getNoFaktur());
            psHeader.setDate(2, new java.sql.Date(p.getTglTransaksi().getTime()));
            psHeader.setString(3, p.getIdCustomer());
            psHeader.setDouble(4, p.getTotalBayar());
            psHeader.setInt(5, p.getIdUser());
            psHeader.executeUpdate();
            
            // Ambil generated id_jual
            ResultSet rs = psHeader.getGeneratedKeys();
            int idJual = 0;
            if (rs.next()) {
                idJual = rs.getInt(1);
            }
            rs.close();
            psHeader.close();
            
            // 2. Insert semua detail + update stok
            PreparedStatement psDetail = conn.prepareStatement(sqlDetail);
            PreparedStatement psStok = conn.prepareStatement(sqlStok);
            
            for (DetailPenjualan d : p.getDetails()) {
                // Insert detail
                psDetail.setInt(1, idJual);
                psDetail.setString(2, d.getIdBarang());
                psDetail.setDouble(3, d.getHargaSatuan());
                psDetail.setInt(4, d.getJumlahBeli());
                psDetail.setDouble(5, d.getSubtotal());
                psDetail.addBatch();
                
                // Update stok
                psStok.setInt(1, d.getJumlahBeli());
                psStok.setString(2, d.getIdBarang());
                psStok.addBatch();
            }
            
            psDetail.executeBatch();
            psStok.executeBatch();
            psDetail.close();
            psStok.close();
            
            conn.commit(); // COMMIT TRANSACTION
            return true;
            
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException e) { e.printStackTrace(); }
            }
        }
    }
    
    /**
     * Mengambil semua header penjualan beserta nama customer dan user.
     */
    public List<Penjualan> getAll() {
        List<Penjualan> list = new ArrayList<>();
        String sql = "SELECT p.*, c.nama_customer, u.nama_lengkap " +
                     "FROM tb_penjualan p " +
                     "LEFT JOIN tb_customer c ON p.id_customer = c.id_customer " +
                     "LEFT JOIN tb_user u ON p.id_user = u.id_user " +
                     "ORDER BY p.id_jual DESC";
        try (Connection conn = Koneksi.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Penjualan p = mapRow(rs);
                list.add(p);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
    
    /**
     * Mengambil penjualan berdasarkan rentang tanggal.
     */
    public List<Penjualan> getByDateRange(java.sql.Date from, java.sql.Date to) {
        List<Penjualan> list = new ArrayList<>();
        String sql = "SELECT p.*, c.nama_customer, u.nama_lengkap " +
                     "FROM tb_penjualan p " +
                     "LEFT JOIN tb_customer c ON p.id_customer = c.id_customer " +
                     "LEFT JOIN tb_user u ON p.id_user = u.id_user " +
                     "WHERE p.tgl_transaksi BETWEEN ? AND ? " +
                     "ORDER BY p.id_jual DESC";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, from);
            ps.setDate(2, to);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Penjualan p = mapRow(rs);
                list.add(p);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
    
    /**
     * Mengambil detail items untuk satu transaksi.
     */
    public List<DetailPenjualan> getDetailByIdJual(int idJual) {
        List<DetailPenjualan> list = new ArrayList<>();
        String sql = "SELECT d.*, b.nama_barang, b.satuan FROM tb_detail_penjualan d " +
                     "JOIN tb_barang b ON d.id_barang = b.id_barang " +
                     "WHERE d.id_jual = ? ORDER BY d.id_detail";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idJual);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                DetailPenjualan d = new DetailPenjualan();
                d.setIdDetail(rs.getInt("id_detail"));
                d.setIdJual(rs.getInt("id_jual"));
                d.setIdBarang(rs.getString("id_barang"));
                d.setHargaSatuan(rs.getDouble("harga_satuan"));
                d.setJumlahBeli(rs.getInt("jumlah_beli"));
                d.setSubtotal(rs.getDouble("subtotal"));
                d.setNamaBarang(rs.getString("nama_barang"));
                d.setSatuan(rs.getString("satuan"));
                list.add(d);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
    
    /**
     * Mengambil semua data laporan flat (JOIN detail) untuk export.
     */
    public List<Object[]> getLaporanFlat() {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT p.no_faktur, p.tgl_transaksi, c.nama_customer, " +
                     "b.nama_barang, d.harga_satuan, d.jumlah_beli, d.subtotal, u.nama_lengkap " +
                     "FROM tb_penjualan p " +
                     "LEFT JOIN tb_customer c ON p.id_customer = c.id_customer " +
                     "LEFT JOIN tb_detail_penjualan d ON p.id_jual = d.id_jual " +
                     "LEFT JOIN tb_barang b ON d.id_barang = b.id_barang " +
                     "LEFT JOIN tb_user u ON p.id_user = u.id_user " +
                     "ORDER BY p.id_jual DESC, d.id_detail";
        try (Connection conn = Koneksi.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Object[]{
                    rs.getString("no_faktur"),
                    rs.getDate("tgl_transaksi"),
                    rs.getString("nama_customer"),
                    rs.getString("nama_barang"),
                    rs.getDouble("harga_satuan"),
                    rs.getInt("jumlah_beli"),
                    rs.getDouble("subtotal"),
                    rs.getString("nama_lengkap")
                });
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
    
    /**
     * Mengambil data laporan flat berdasarkan rentang tanggal.
     */
    public List<Object[]> getLaporanFlatByDateRange(java.sql.Date from, java.sql.Date to) {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT p.no_faktur, p.tgl_transaksi, c.nama_customer, " +
                     "b.nama_barang, d.harga_satuan, d.jumlah_beli, d.subtotal, u.nama_lengkap " +
                     "FROM tb_penjualan p " +
                     "LEFT JOIN tb_customer c ON p.id_customer = c.id_customer " +
                     "LEFT JOIN tb_detail_penjualan d ON p.id_jual = d.id_jual " +
                     "LEFT JOIN tb_barang b ON d.id_barang = b.id_barang " +
                     "LEFT JOIN tb_user u ON p.id_user = u.id_user " +
                     "WHERE p.tgl_transaksi BETWEEN ? AND ? " +
                     "ORDER BY p.id_jual DESC, d.id_detail";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, from);
            ps.setDate(2, to);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Object[]{
                    rs.getString("no_faktur"),
                    rs.getDate("tgl_transaksi"),
                    rs.getString("nama_customer"),
                    rs.getString("nama_barang"),
                    rs.getDouble("harga_satuan"),
                    rs.getInt("jumlah_beli"),
                    rs.getDouble("subtotal"),
                    rs.getString("nama_lengkap")
                });
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
    
    public double getTotalPendapatan() {
        String sql = "SELECT COALESCE(SUM(total_bayar), 0) as total FROM tb_penjualan";
        try (Connection conn = Koneksi.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getDouble("total");
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }
    
    public int getTotalTransaksi() {
        String sql = "SELECT COUNT(*) as total FROM tb_penjualan";
        try (Connection conn = Koneksi.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt("total");
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }
    
    /**
     * Menghitung jumlah transaksi hari ini.
     */
    public int countToday() {
        String sql = "SELECT COUNT(*) as total FROM tb_penjualan WHERE DATE(tgl_transaksi) = CURDATE()";
        try (Connection conn = Koneksi.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt("total");
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }
    
    /**
     * Mengambil total pendapatan hari ini.
     */
    public double getTotalPendapatanToday() {
        String sql = "SELECT COALESCE(SUM(total_bayar), 0) as total FROM tb_penjualan WHERE DATE(tgl_transaksi) = CURDATE()";
        try (Connection conn = Koneksi.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getDouble("total");
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }
    
    /**
     * Generate nomor faktur otomatis: FKT-yyyyMMdd-NNN
     */
    public String generateNoFaktur() {
        String today = new SimpleDateFormat("yyyyMMdd").format(new java.util.Date());
        String prefix = "FKT-" + today + "-";
        String sql = "SELECT no_faktur FROM tb_penjualan WHERE no_faktur LIKE ? ORDER BY no_faktur DESC LIMIT 1";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, prefix + "%");
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String lastFaktur = rs.getString("no_faktur");
                int num = Integer.parseInt(lastFaktur.substring(lastFaktur.lastIndexOf('-') + 1)) + 1;
                return prefix + String.format("%03d", num);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return prefix + "001";
    }
    
    /**
     * Helper: map ResultSet row ke Penjualan object.
     */
    private Penjualan mapRow(ResultSet rs) throws SQLException {
        Penjualan p = new Penjualan();
        p.setIdJual(rs.getInt("id_jual"));
        p.setNoFaktur(rs.getString("no_faktur"));
        p.setTglTransaksi(rs.getDate("tgl_transaksi"));
        p.setIdCustomer(rs.getString("id_customer"));
        p.setTotalBayar(rs.getDouble("total_bayar"));
        p.setIdUser(rs.getInt("id_user"));
        p.setNamaCustomer(rs.getString("nama_customer"));
        p.setNamaUser(rs.getString("nama_lengkap"));
        return p;
    }
}
