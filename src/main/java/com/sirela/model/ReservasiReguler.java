package com.sirela.model;

import com.sirela.exception.ValidasiReservasiException;
import com.sirela.strategy.StrategiBiaya;
import com.sirela.strategy.TarifRegulerStrategy;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Reservasi tarif normal: total biaya = tarif lapangan x durasi.
 *
 * <p>Perhitungan didelegasikan ke {@link TarifRegulerStrategy} agar aturan
 * harga terpusat di satu tempat (Strategy Pattern, CP4).</p>
 */
public class ReservasiReguler extends Reservasi {

    private static final StrategiBiaya STRATEGI = new TarifRegulerStrategy();

    public ReservasiReguler(Pelanggan pelanggan, Lapangan lapangan,
                            LocalDate tanggal, LocalTime jamMulai,
                            LocalTime jamSelesai, String catatan)
            throws ValidasiReservasiException {
        super(pelanggan, lapangan, tanggal, jamMulai, jamSelesai, catatan);
    }

    @Override
    public int hitungTotalBiaya() {
        return STRATEGI.hitungBiaya(this);
    }

    @Override
    public String getJenisReservasi() {
        return "REGULER";
    }
}
