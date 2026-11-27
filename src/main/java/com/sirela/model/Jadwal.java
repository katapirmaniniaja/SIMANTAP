package com.sirela.model;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Kontrak untuk apa pun yang menempati slot waktu pada sebuah lapangan.
 *
 * <p>Dua implementasi yang relevan adalah {@link Reservasi} (pesanan pelanggan)
 * dan {@link BlokirJadwal} (perawatan atau acara). Dengan interface ini, cek
 * bentrok dapat dilakukan seragam tanpa {@code instanceof}.</p>
 */
public interface Jadwal {

    Lapangan getLapangan();

    LocalDate getTanggal();

    LocalTime getJamMulai();

    LocalTime getJamSelesai();

    /**
     * Durasi slot dalam menit. Diwarisi oleh semua implementasi.
     */
    default int getDurasiMenit() {
        return (int) Duration.between(getJamMulai(), getJamSelesai()).toMinutes();
    }

    /**
     * Label sumber jadwal untuk ditampilkan tanpa memeriksa tipe objek.
     */
    default String getSumber() {
        return "JADWAL";
    }

    /**
     * Dua slot dianggap bentrok bila berada di lapangan dan tanggal yang sama
     * serta interval waktunya beririsan.
     *
     * <p>Interval diperlakukan setengah terbuka: reservasi 19:00-21:00 dan
     * 21:00-22:00 <strong>tidak</strong> bentrok karena hanya bersambung.</p>
     */
    default boolean bentrokDengan(Jadwal lain) {
        if (lain == null) {
            return false;
        }
        if (!getTanggal().equals(lain.getTanggal())) {
            return false;
        }
        if (!lapanganSama(getLapangan(), lain.getLapangan())) {
            return false;
        }
        return getJamMulai().isBefore(lain.getJamSelesai())
                && lain.getJamMulai().isBefore(getJamSelesai());
    }

    private static boolean lapanganSama(Lapangan kiri, Lapangan kanan) {
        if (kiri == null || kanan == null) {
            return kiri == kanan;
        }
        if (kiri == kanan) {
            return true;
        }
        return kiri.getIdLapangan() != 0
                && kiri.getIdLapangan() == kanan.getIdLapangan();
    }
}
