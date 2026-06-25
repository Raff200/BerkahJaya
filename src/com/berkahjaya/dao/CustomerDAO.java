package com.berkahjaya.dao;

import com.berkahjaya.config.Koneksi;
import com.berkahjaya.model.Customer;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object untuk tabel tb_customer.
 */
public class CustomerDAO {
    
    /**
     * Mengambil semua data customer.
     */
    public List<Customer> getAll() {
        List<Customer> list = new ArrayList<>();
        String sql = "SELECT * FROM tb_customer ORDER BY id_customer";
        try (Connection conn = Koneksi.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Customer c = new Customer();
                c.setIdCustomer(rs.getString("id_customer"));
                c.setNamaCustomer(rs.getString("nama_customer"));
                c.setAlamat(rs.getString("alamat"));
                c.setTelepon(rs.getString("telepon"));
                list.add(c);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    
    /**
     * Menambahkan customer baru.
     */
    public boolean insert(Customer customer) {
        String sql = "INSERT INTO tb_customer (id_customer, nama_customer, alamat, telepon) " +
                     "VALUES (?, ?, ?, ?)";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, customer.getIdCustomer());
            ps.setString(2, customer.getNamaCustomer());
            ps.setString(3, customer.getAlamat());
            ps.setString(4, customer.getTelepon());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Mengupdate data customer.
     */
    public boolean update(Customer customer) {
        String sql = "UPDATE tb_customer SET nama_customer=?, alamat=?, telepon=? " +
                     "WHERE id_customer=?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, customer.getNamaCustomer());
            ps.setString(2, customer.getAlamat());
            ps.setString(3, customer.getTelepon());
            ps.setString(4, customer.getIdCustomer());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Menghapus data customer.
     */
    public boolean delete(String idCustomer) {
        String sql = "DELETE FROM tb_customer WHERE id_customer=?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idCustomer);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Generate ID Customer berikutnya.
     */
    public String generateNextId() {
        String sql = "SELECT id_customer FROM tb_customer ORDER BY id_customer DESC LIMIT 1";
        try (Connection conn = Koneksi.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                String lastId = rs.getString("id_customer");
                int num = Integer.parseInt(lastId.substring(3)) + 1;
                return String.format("CST%03d", num);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "CST001";
    }
    
    /**
     * Mencari customer berdasarkan keyword.
     */
    public List<Customer> search(String keyword) {
        List<Customer> list = new ArrayList<>();
        String sql = "SELECT * FROM tb_customer WHERE id_customer LIKE ? OR " +
                     "nama_customer LIKE ? ORDER BY id_customer";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String kw = "%" + keyword + "%";
            ps.setString(1, kw);
            ps.setString(2, kw);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Customer c = new Customer();
                c.setIdCustomer(rs.getString("id_customer"));
                c.setNamaCustomer(rs.getString("nama_customer"));
                c.setAlamat(rs.getString("alamat"));
                c.setTelepon(rs.getString("telepon"));
                list.add(c);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
