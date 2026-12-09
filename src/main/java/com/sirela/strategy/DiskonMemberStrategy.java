package com.sirela.strategy;

import com.sirela.model.Reservasi;

/**
 * Potongan harga 10% untuk pelanggan member.
 */
public class DiskonMemberStrategy implements StrategiBiaya {

    private static final int DISKON_PERSEN = 10;

    @Override
    public int hitungBiaya(Reservasi reservasi) {
        return reservasi.hitungTarifDasar() * (100 - DISKON_PERSEN) / 100;
    }

    @Override
    public String getNama() {
        return "Diskon Member 10%";
    }
}
