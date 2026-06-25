package com.berkahjaya.model;

import java.util.Date;
import java.util.List;
import java.util.ArrayList;

/**
 * Model class untuk tabel tb_penjualan (HEADER transaksi).
 * Satu Penjualan bisa memiliki banyak DetailPenjualan.
 */
public class Penjualan {
    
    private int idJual;
    private String noFaktur;
    private Date tglTransaksi;
    private String idCustomer;
    private double totalBayar;
    private int idUser;
    
    // Extra fields untuk display
    private String namaCustomer;
    private String namaUser;
    
    // Detail items (one-to-many)
    private List<DetailPenjualan> details = new ArrayList<>();
    
    public Penjualan() {}

    // Getter & Setter
    public int getIdJual() { return idJual; }
    public void setIdJual(int idJual) { this.idJual = idJual; }
    
    public String getNoFaktur() { return noFaktur; }
    public void setNoFaktur(String noFaktur) { this.noFaktur = noFaktur; }
    
    public Date getTglTransaksi() { return tglTransaksi; }
    public void setTglTransaksi(Date tglTransaksi) { this.tglTransaksi = tglTransaksi; }
    
    public String getIdCustomer() { return idCustomer; }
    public void setIdCustomer(String idCustomer) { this.idCustomer = idCustomer; }
    
    public double getTotalBayar() { return totalBayar; }
    public void setTotalBayar(double totalBayar) { this.totalBayar = totalBayar; }
    
    public int getIdUser() { return idUser; }
    public void setIdUser(int idUser) { this.idUser = idUser; }
    
    public String getNamaCustomer() { return namaCustomer; }
    public void setNamaCustomer(String namaCustomer) { this.namaCustomer = namaCustomer; }
    
    public String getNamaUser() { return namaUser; }
    public void setNamaUser(String namaUser) { this.namaUser = namaUser; }
    
    public List<DetailPenjualan> getDetails() { return details; }
    public void setDetails(List<DetailPenjualan> details) { this.details = details; }
    
    public void addDetail(DetailPenjualan detail) { this.details.add(detail); }
}
