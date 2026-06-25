package com.berkahjaya.dao;

import com.berkahjaya.config.Koneksi;
import com.berkahjaya.model.Barang;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object untuk tabel tb_barang.
 */
public class BarangDAO {
    
    /**
     * Mengambil semua data barang beserta nama kategori.
     */
    public List<Barang> getAll() {
        List<Barang> list = new ArrayList<>();
        String sql = "SELECT b.*, k.nama_kategori FROM tb_barang b " +
                     "JOIN tb_kategori k ON b.id_kategori = k.id_kategori " +
                     "ORDER BY b.id_barang";
        try (Connection conn = Koneksi.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Barang b = new Barang();
                b.setIdBarang(rs.getString("id_barang"));
                b.setIdKategori(rs.getInt("id_kategori"));
                b.setNamaBarang(rs.getString("nama_barang"));
                b.setSatuan(rs.getString("satuan"));
                b.setHargaJual(rs.getDouble("harga_jual"));
                b.setStok(rs.getInt("stok"));
                b.setNamaKategori(rs.getString("nama_kategori"));
                list.add(b);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    
    /**
     * Menambahkan barang baru.
     */
    public boolean insert(Barang barang) {
        String sql = "INSERT INTO tb_barang (id_barang, id_kategori, nama_barang, satuan, harga_jual, stok) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, barang.getIdBarang());
            ps.setInt(2, barang.getIdKategori());
            ps.setString(3, barang.getNamaBarang());
            ps.setString(4, barang.getSatuan());
            ps.setDouble(5, barang.getHargaJual());
            ps.setInt(6, barang.getStok());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Mengupdate data barang.
     */
    public boolean update(Barang barang) {
        String sql = "UPDATE tb_barang SET id_kategori=?, nama_barang=?, satuan=?, " +
                     "harga_jual=?, stok=? WHERE id_barang=?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, barang.getIdKategori());
            ps.setString(2, barang.getNamaBarang());
            ps.setString(3, barang.getSatuan());
            ps.setDouble(4, barang.getHargaJual());
            ps.setInt(5, barang.getStok());
            ps.setString(6, barang.getIdBarang());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Menghapus data barang.
     */
    public boolean delete(String idBarang) {
        String sql = "DELETE FROM tb_barang WHERE id_barang=?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idBarang);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Mencari barang berdasarkan ID.
     */
    public Barang getById(String idBarang) {
        String sql = "SELECT b.*, k.nama_kategori FROM tb_barang b " +
                     "JOIN tb_kategori k ON b.id_kategori = k.id_kategori " +
                     "WHERE b.id_barang=?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idBarang);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Barang b = new Barang();
                b.setIdBarang(rs.getString("id_barang"));
                b.setIdKategori(rs.getInt("id_kategori"));
                b.setNamaBarang(rs.getString("nama_barang"));
                b.setSatuan(rs.getString("satuan"));
                b.setHargaJual(rs.getDouble("harga_jual"));
                b.setStok(rs.getInt("stok"));
                b.setNamaKategori(rs.getString("nama_kategori"));
                return b;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    /**
     * Update stok barang (pengurangan saat transaksi).
     */
    public boolean updateStok(String idBarang, int jumlahBeli) {
        String sql = "UPDATE tb_barang SET stok = stok - ? WHERE id_barang = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, jumlahBeli);
            ps.setString(2, idBarang);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Generate ID Barang berikutnya.
     */
    public String generateNextId() {
        String sql = "SELECT id_barang FROM tb_barang ORDER BY id_barang DESC LIMIT 1";
        try (Connection conn = Koneksi.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                String lastId = rs.getString("id_barang");
                int num = Integer.parseInt(lastId.substring(3)) + 1;
                return String.format("BRG%03d", num);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "BRG001";
    }
    
    /**
     * Mencari barang berdasarkan keyword.
     */
    public List<Barang> search(String keyword) {
        List<Barang> list = new ArrayList<>();
        String sql = "SELECT b.*, k.nama_kategori FROM tb_barang b " +
                     "JOIN tb_kategori k ON b.id_kategori = k.id_kategori " +
                     "WHERE b.id_barang LIKE ? OR b.nama_barang LIKE ? " +
                     "ORDER BY b.id_barang";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String kw = "%" + keyword + "%";
            ps.setString(1, kw);
            ps.setString(2, kw);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Barang b = new Barang();
                b.setIdBarang(rs.getString("id_barang"));
                b.setIdKategori(rs.getInt("id_kategori"));
                b.setNamaBarang(rs.getString("nama_barang"));
                b.setSatuan(rs.getString("satuan"));
                b.setHargaJual(rs.getDouble("harga_jual"));
                b.setStok(rs.getInt("stok"));
                b.setNamaKategori(rs.getString("nama_kategori"));
                list.add(b);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
