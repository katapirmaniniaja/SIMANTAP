package com.simantap.util;

import com.simantap.model.Tugas;

import java.time.LocalDateTime;
import java.util.Comparator;

/**
 * Comparator untuk mengurutkan tugas berdasarkan deadline.
 *
 * <p>Tugas yang tidak punya deadline (misalnya {@code RutinitasHarian})
 * selalu diletakkan di akhir. Comparator ini membaca
 * {@link Tugas#getBatasWaktuSnapshot()} yang bersifat polimorfik, sehingga
 * tidak diperlukan {@code instanceof}.</p>
 */
public class TugasComparator implements Comparator<Tugas> {

    @Override
    public int compare(Tugas kiri, Tugas kanan) {
        LocalDateTime deadlineKiri = kiri.getBatasWaktuSnapshot();
        LocalDateTime deadlineKanan = kanan.getBatasWaktuSnapshot();

        if (deadlineKiri == null && deadlineKanan == null) {
            return kiri.getJudul().compareToIgnoreCase(kanan.getJudul());
        }
        if (deadlineKiri == null) {
            return 1;
        }
        if (deadlineKanan == null) {
            return -1;
        }
        return deadlineKiri.compareTo(deadlineKanan);
    }
}
