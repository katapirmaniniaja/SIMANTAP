package com.sirela.model;

import com.sirela.exception.ValidasiReservasiException;
import com.sirela.strategy.DiskonMemberStrategy;
import com.sirela.strategy.StrategiBiaya;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Reservasi pelanggan member: tarif normal dikurangi diskon 10%.
 *
 * <p>Kelas ini memvalidasi bahwa pelanggan benar-benar bertipe MEMBER, sehingga
 * diskon tidak bisa dipakai hanya dengan memilih subclass yang salah.
 * Perhitungan didelegasikan ke {@link DiskonMemberStrategy}.</p>
 */
public class ReservasiMember extends Reservasi {

    private static final StrategiBiaya STRATEGI = new DiskonMemberStrategy();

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
        return STRATEGI.hitungBiaya(this);
    }

    @Override
    public String getJenisReservasi() {
        return "MEMBER";
    }
}
