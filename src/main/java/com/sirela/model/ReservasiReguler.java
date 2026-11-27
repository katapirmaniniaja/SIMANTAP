package com.sirela.model;

import com.sirela.exception.ValidasiReservasiException;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Reservasi tarif normal: total biaya = tarif lapangan x durasi.
 */
public class ReservasiReguler extends Reservasi {

    public ReservasiReguler(Pelanggan pelanggan, Lapangan lapangan,
                            LocalDate tanggal, LocalTime jamMulai,
                            LocalTime jamSelesai, String catatan)
            throws ValidasiReservasiException {
        super(pelanggan, lapangan, tanggal, jamMulai, jamSelesai, catatan);
    }

    @Override
    public int hitungTotalBiaya() {
        return hitungTarifDasar();
    }

    @Override
    public String getJenisReservasi() {
        return "REGULER";
    }
}
