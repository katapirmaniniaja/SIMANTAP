package com.sirela.model;

import com.sirela.exception.ValidasiReservasiException;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Reservasi pelanggan member: tarif normal dikurangi diskon 10%.
 *
 * <p>Kelas ini memvalidasi bahwa pelanggan benar-benar bertipe MEMBER, sehingga
 * diskon tidak bisa dipakai hanya dengan memilih subclass yang salah.</p>
 */
public class ReservasiMember extends Reservasi {
    private static final int DISKON_PERSEN = 10;

    public ReservasiMember(Pelanggan pelanggan, Lapangan lapangan,
                           LocalDate tanggal, LocalTime jamMulai,
                           LocalTime jamSelesai, String catatan)
            throws ValidasiReservasiException {
        super(pelanggan, lapangan, tanggal, jamMulai, jamSelesai, catatan);

        if (!pelanggan.isMember()) {
            throw new ValidasiReservasiException("pelanggan",
                    "Reservasi member hanya untuk pelanggan bertipe Member.");
        }
    }

    @Override
    public int hitungTotalBiaya() {
        return hitungTarifDasar() * (100 - DISKON_PERSEN) / 100;
    }

    @Override
    public String getJenisReservasi() {
        return "MEMBER";
    }
}
