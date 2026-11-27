package com.sirela.util;

import com.sirela.model.Jadwal;

import java.util.Comparator;

/**
 * Urut jadwal berdasarkan tanggal, lalu jam mulai, lalu nama lapangan.
 */
public class JadwalComparator implements Comparator<Jadwal> {

    @Override
    public int compare(Jadwal kiri, Jadwal kanan) {
        int hasil = kiri.getTanggal().compareTo(kanan.getTanggal());
        if (hasil != 0) {
            return hasil;
        }
        hasil = kiri.getJamMulai().compareTo(kanan.getJamMulai());
        if (hasil != 0) {
            return hasil;
        }
        return kiri.getLapangan().getNama()
                .compareToIgnoreCase(kanan.getLapangan().getNama());
    }
}
