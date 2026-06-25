package com.berkahjaya.model;

/**
 * Model class untuk tabel tb_kategori.
 */
public class Kategori {
    
    private int idKategori;
    private String namaKategori;
    
    public Kategori() {}
    
    public Kategori(int idKategori, String namaKategori) {
        this.idKategori = idKategori;
        this.namaKategori = namaKategori;
    }

    // Getter & Setter
    public int getIdKategori() { return idKategori; }
    public void setIdKategori(int idKategori) { this.idKategori = idKategori; }
    
    public String getNamaKategori() { return namaKategori; }
    public void setNamaKategori(String namaKategori) { this.namaKategori = namaKategori; }
    
    @Override
    public String toString() {
        return namaKategori;
    }
}
