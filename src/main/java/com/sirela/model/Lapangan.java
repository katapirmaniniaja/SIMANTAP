package com.sirela.model;

import java.util.Objects;

/**
 * Lapangan futsal yang dapat dipesan.
 *
 * <p>Validasi di kelas ini memakai {@link IllegalArgumentException} karena
 * pelanggaran yang mungkin terjadi adalah kesalahan pemrograman/data master,
 * bukan input pengguna pada alur reservasi. Validasi input pengguna memakai
 * {@code ValidasiReservasiException} di kelas {@link Reservasi}.</p>
 */
public class Lapangan {
    private int idLapangan;
    private String nama;
    private JenisLapangan jenis;
    private int tarifPerJam;
    private boolean aktif;

    public Lapangan(String nama, JenisLapangan jenis, int tarifPerJam, boolean aktif) {
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama lapangan wajib diisi");
        }
        if (jenis == null) {
            throw new IllegalArgumentException("Jenis lapangan wajib dipilih");
        }
        if (tarifPerJam <= 0) {
            throw new IllegalArgumentException("Tarif per jam harus lebih dari 0");
        }
        this.nama = nama.trim();
        this.jenis = jenis;
        this.tarifPerJam = tarifPerJam;
        this.aktif = aktif;
    }

    public Lapangan(int idLapangan, String nama, JenisLapangan jenis,
                    int tarifPerJam, boolean aktif) {
        this(nama, jenis, tarifPerJam, aktif);
        this.idLapangan = idLapangan;
    }

    public int getIdLapangan() {
        return idLapangan;
    }

    public void setIdLapangan(int idLapangan) {
        this.idLapangan = idLapangan;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama lapangan wajib diisi");
        }
        this.nama = nama.trim();
    }

    public JenisLapangan getJenis() {
        return jenis;
    }

    public void setJenis(JenisLapangan jenis) {
        this.jenis = Objects.requireNonNull(jenis, "Jenis lapangan tidak boleh null");
    }

    public int getTarifPerJam() {
        return tarifPerJam;
    }

    public void setTarifPerJam(int tarifPerJam) {
        if (tarifPerJam <= 0) {
            throw new IllegalArgumentException("Tarif per jam harus lebih dari 0");
        }
        this.tarifPerJam = tarifPerJam;
    }

    public boolean isAktif() {
        return aktif;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }

    @Override
    public String toString() {
        return nama + " (" + jenis.getLabel() + ", Rp" + tarifPerJam + "/jam)";
    }
}
