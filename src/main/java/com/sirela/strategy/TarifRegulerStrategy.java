package com.sirela.strategy;

import com.sirela.model.Reservasi;

/**
 * Tarif normal: tarif lapangan per jam dikali durasi, tanpa penyesuaian.
 */
public class TarifRegulerStrategy implements StrategiBiaya {

    @Override
    public int hitungBiaya(Reservasi reservasi) {
        return reservasi.hitungTarifDasar();
    }

    @Override
    public String getNama() {
        return "Tarif Reguler";
    }
}
