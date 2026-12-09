package com.sirela.strategy;

import com.sirela.model.Reservasi;

/**
 * Biaya turnamen: tarif dasar ditambah 15% untuk wasit, penataan, dan
 * pengawasan acara.
 *
 * <p>Strategi ini tidak dipakai oleh subclass reservasi mana pun; ia dipakai
 * tombol "Simulasi Biaya" di dialog reservasi. Dengan begitu, admin dapat
 * membandingkan harga sebelum memutuskan jenis penyewaan.</p>
 */
public class BiayaTurnamenStrategy implements StrategiBiaya {

    private static final int SURCHARGE_PERSEN = 15;

    @Override
    public int hitungBiaya(Reservasi reservasi) {
        int dasar = reservasi.hitungTarifDasar();
        return dasar + dasar * SURCHARGE_PERSEN / 100;
    }

    @Override
    public String getNama() {
        return "Biaya Turnamen +15%";
    }
}
