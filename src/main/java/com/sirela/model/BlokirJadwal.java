package com.sirela.model;

import com.sirela.exception.ValidasiReservasiException;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Slot waktu yang diblokir untuk perawatan, acara, atau keperluan internal.
 * Implementasi {@link Jadwal} ini ikut diperhitungkan saat mengecek bentrok.
 */
public class BlokirJadwal implements Jadwal {
    private int idBlokir;
    private final Lapangan lapangan;
    private final LocalDate tanggal;
    private final LocalTime jamMulai;
    private final LocalTime jamSelesai;
    private final String alasan;

    public BlokirJadwal(Lapangan lapangan, LocalDate tanggal,
                        LocalTime jamMulai, LocalTime jamSelesai, String alasan)
            throws ValidasiReservasiException {
        if (lapangan == null) {
            throw new ValidasiReservasiException("lapangan",
                    "Lapangan blokir wajib dipilih.");
        }
        if (tanggal == null) {
            throw new ValidasiReservasiException("tanggal",
                    "Tanggal blokir wajib diisi.");
        }
        if (jamMulai == null || jamSelesai == null) {
            throw new ValidasiReservasiException("jam",
                    "Jam blokir wajib diisi.");
        }
        if (!jamSelesai.isAfter(jamMulai)) {
            throw new ValidasiReservasiException("jamSelesai",
                    "Jam selesai blokir harus lebih lambat dari jam mulai.");
        }
        if (alasan == null || alasan.isBlank()) {
            throw new ValidasiReservasiException("alasan",
                    "Alasan blokir wajib diisi.");
        }

        this.lapangan = lapangan;
        this.tanggal = tanggal;
        this.jamMulai = jamMulai;
        this.jamSelesai = jamSelesai;
        this.alasan = alasan.trim();
    }

    public int getIdBlokir() {
        return idBlokir;
    }

    public void setIdBlokir(int idBlokir) {
        this.idBlokir = idBlokir;
    }

    @Override
    public Lapangan getLapangan() {
        return lapangan;
    }

    @Override
    public LocalDate getTanggal() {
        return tanggal;
    }

    @Override
    public LocalTime getJamMulai() {
        return jamMulai;
    }

    @Override
    public LocalTime getJamSelesai() {
        return jamSelesai;
    }

    public String getAlasan() {
        return alasan;
    }

    @Override
    public String getSumber() {
        return "BLOKIR";
    }

    @Override
    public String toString() {
        return String.format("BLOKIR | %s | %s %s-%s | %s",
                lapangan.getNama(), tanggal, jamMulai, jamSelesai, alasan);
    }
}
