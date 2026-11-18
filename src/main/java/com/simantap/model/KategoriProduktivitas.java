package com.simantap.model;

public class KategoriProduktivitas {
    private int idKategori;
    private String namaKategori;
    private String deskripsi;
    private int totalPoin;

    public KategoriProduktivitas(int idKategori, String namaKategori, String deskripsi, int totalPoin) {
        this.idKategori = idKategori;
        this.namaKategori = namaKategori;
        this.deskripsi = deskripsi;
        this.totalPoin = totalPoin;
    }
    public KategoriProduktivitas(String namaKategori, String deskripsi) {
        this.namaKategori = namaKategori;
        this.deskripsi = deskripsi;
        this.totalPoin = 0;
    }
    public void tambahPoin(int poin) {
        if (poin < 0) {
            throw new IllegalArgumentException("Poin tidak boleh negatif");
        }
        this.totalPoin += poin;
    }


    public int getIdKategori() {
        return idKategori;
    }
    public void setIdKategori(int idKategori) {
        this.idKategori = idKategori;
    }
    public String getNamaKategori() {
        return namaKategori;
    }
    public void setNamaKategori(String namaKategori) {
        this.namaKategori = namaKategori;
    }
    public String getDeskripsi() {
        return deskripsi;
    }
    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }
    public int getTotalPoin() {
        return totalPoin;
    }   
    @Override 
    public String toString() {
         return namaKategori + " (" + totalPoin + " poin)";
    }
}
