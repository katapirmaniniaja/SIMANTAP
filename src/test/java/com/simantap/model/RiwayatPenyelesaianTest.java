package com.simantap.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RiwayatPenyelesaianTest {

    private Tugas tugas;
    private LocalDateTime deadline;

    @BeforeEach
    void siapkan() throws Exception {
        KategoriProduktivitas kategori =
                new KategoriProduktivitas("Akademik", "Tugas kuliah");
        deadline = LocalDateTime.of(2026, 11, 20, 23, 59);
        tugas = new TugasBerbatasWaktu("Kumpul Laporan", "Laporan",
                Prioritas.SEDANG, kategori, 120, deadline);
    }

    @Test
    @DisplayName("Riwayat tepat waktu: sisa waktu positif dan tidak kedaluwarsa")
    void riwayatTepatWaktu() {
        RiwayatPenyelesaian riwayat = new RiwayatPenyelesaian(
                tugas, deadline.minusHours(2), deadline, 28);

        assertEquals(StatusKetepatan.TEPAT_WAKTU, riwayat.getStatusKetepatan());
        assertEquals(Duration.ofHours(2), riwayat.sisaWaktu());
        assertFalse(riwayat.isKedaluwarsa());
        assertEquals(deadline, riwayat.getDeadline());
    }

    @Test
    @DisplayName("Riwayat terlambat: sisa waktu negatif dan kedaluwarsa true")
    void riwayatTerlambat() {
        RiwayatPenyelesaian riwayat = new RiwayatPenyelesaian(
                tugas, deadline.plusMinutes(30), deadline, 28);

        assertEquals(StatusKetepatan.TERLAMBAT, riwayat.getStatusKetepatan());
        assertEquals(Duration.ofMinutes(-30), riwayat.sisaWaktu());
        assertTrue(riwayat.isKedaluwarsa());
    }

    @Test
    @DisplayName("Riwayat tanpa deadline: status TANPA_DEADLINE, sisa waktu nol")
    void riwayatTanpaDeadline() throws Exception {
        KategoriProduktivitas kategori =
                new KategoriProduktivitas("Kesehatan", "Kebiasaan");
        Tugas rutinitas = new RutinitasHarian("Olahraga", "Jalan cepat",
                Prioritas.RENDAH, 30, 1, kategori);

        RiwayatPenyelesaian riwayat = new RiwayatPenyelesaian(
                rutinitas, LocalDateTime.of(2026, 11, 18, 6, 0), null, 13);

        assertEquals(StatusKetepatan.TANPA_DEADLINE, riwayat.getStatusKetepatan());
        assertEquals(Duration.ZERO, riwayat.sisaWaktu());
        assertFalse(riwayat.isKedaluwarsa());
    }

    @Test
    @DisplayName("Poin bonus ikut dihitung ke total poin")
    void poinBonusDihitung() {
        RiwayatPenyelesaian riwayat = new RiwayatPenyelesaian(
                tugas, deadline.minusHours(1), deadline, 28, 6, "Bonus streak");

        assertEquals(34, riwayat.getTotalPoin());
        assertEquals(6, riwayat.getPoinBonus());
    }
}
