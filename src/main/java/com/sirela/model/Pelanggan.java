package com.sirela.model;

/**
 * Pelanggan yang melakukan reservasi.
 */
public class Pelanggan {
    private int idPelanggan;
    private String nama;
    private String noHp;
    private String email;
    private TipePelanggan tipe;

    public Pelanggan(String nama, String noHp, String email, TipePelanggan tipe) {
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama pelanggan wajib diisi");
        }
        if (noHp == null || noHp.isBlank()) {
            throw new IllegalArgumentException("Nomor HP wajib diisi");
        }
        if (tipe == null) {
            throw new IllegalArgumentException("Tipe pelanggan wajib dipilih");
        }
        this.nama = nama.trim();
        this.noHp = noHp.trim();
        this.email = email == null ? "" : email.trim();
        this.tipe = tipe;
    }

    public Pelanggan(int idPelanggan, String nama, String noHp,
                     String email, TipePelanggan tipe) {
        this(nama, noHp, email, tipe);
        this.idPelanggan = idPelanggan;
    }

    public boolean isMember() {
        return tipe == TipePelanggan.MEMBER;
    }

    public int getIdPelanggan() {
        return idPelanggan;
    }

    public void setIdPelanggan(int idPelanggan) {
        this.idPelanggan = idPelanggan;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama pelanggan wajib diisi");
        }
        this.nama = nama.trim();
    }

    public String getNoHp() {
        return noHp;
    }

    public void setNoHp(String noHp) {
        if (noHp == null || noHp.isBlank()) {
            throw new IllegalArgumentException("Nomor HP wajib diisi");
        }
        this.noHp = noHp.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email == null ? "" : email.trim();
    }

    public TipePelanggan getTipe() {
        return tipe;
    }

    public void setTipe(TipePelanggan tipe) {
        this.tipe = tipe == null ? TipePelanggan.REGULER : tipe;
    }

    @Override
    public String toString() {
        return nama + " (" + tipe.getLabel() + ")";
    }
}
