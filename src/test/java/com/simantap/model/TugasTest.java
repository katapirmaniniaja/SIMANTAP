package com.simantap.model;

import com.simantap.exception.TugasKedaluwarsaException;
import com.simantap.exception.ValidasiTugasException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TugasTest {

    private KategoriProduktivitas kategori;
    private LocalDateTime deadline;

    @BeforeEach
    void siapkan() {
        kategori = new KategoriProduktivitas("Akademik", "Tugas kuliah");
        deadline = LocalDateTime.of(2026, 11, 20, 23, 59);
    }

    private TugasBerbatasWaktu buatTugasBerbatasWaktu(Prioritas prioritas, int estimasiMenit) {
        try {
            return new TugasBerbatasWaktu("Kumpul Laporan", "Laporan praktikum",
                    prioritas, kategori, estimasiMenit, deadline);
        } catch (ValidasiTugasException e) {
            throw new IllegalStateException(e);
        }
    }

    private RutinitasHarian buatRutinitas(int durasiMenit, int targetPerHari) {
        try {
            return new RutinitasHarian("Olahraga", "Jalan cepat",
                    Prioritas.RENDAH, durasiMenit, targetPerHari, kategori);
        } catch (ValidasiTugasException e) {
            throw new IllegalStateException(e);
        }
    }

    @Test
    @DisplayName("Poin TugasBerbatasWaktu: SEDANG 120 menit = 28")
    void poinTugasBerbatasWaktu() {
        Tugas tugas = buatTugasBerbatasWaktu(Prioritas.SEDANG, 120);
        assertEquals(28, tugas.hitungPoin());
        assertEquals("BERBATAS_WAKTU", tugas.getJenisTugas());
    }

    @Test
    @DisplayName("Poin TugasBerbatasWaktu dibatasi maksimal 4 blok durasi")
    void poinTugasBerbatasWaktuDibatasi() {
        Tugas tugas = buatTugasBerbatasWaktu(Prioritas.TINGGI, 600);
        assertEquals(33, tugas.hitungPoin());
    }

    @Test
    @DisplayName("Poin RutinitasHarian: 60 menit target 1 = 17")
    void poinRutinitasHarian() {
        Tugas tugas = buatRutinitas(60, 1);
        assertEquals(17, tugas.hitungPoin());
        assertEquals("RUTINITAS_HARIAN", tugas.getJenisTugas());
    }

    @Test
    @DisplayName("Judul kosong ditolak dengan ValidasiTugasException")
    void judulKosongDitolak() {
        ValidasiTugasException e = assertThrows(ValidasiTugasException.class,
                () -> new TugasBerbatasWaktu("   ", "Deskripsi",
                        Prioritas.RENDAH, kategori, 30, deadline));
        assertEquals("judul", e.getNamaField());
    }

    @Test
    @DisplayName("Deadline null ditolak")
    void deadlineNullDitolak() {
        ValidasiTugasException e = assertThrows(ValidasiTugasException.class,
                () -> new TugasBerbatasWaktu("Tugas", "Deskripsi",
                        Prioritas.RENDAH, kategori, 30, null));
        assertEquals("deadline", e.getNamaField());
    }

    @Test
    @DisplayName("Selesai tepat pada deadline masih dianggap tepat waktu")
    void selesaiTepatPadaDeadlineDiterima() throws Exception {
        Tugas tugas = buatTugasBerbatasWaktu(Prioritas.SEDANG, 60);

        RiwayatPenyelesaian riwayat = tugas.selesaikan(deadline);

        assertEquals(StatusTugas.SELESAI, tugas.getStatus());
        assertEquals(StatusKetepatan.TEPAT_WAKTU, riwayat.getStatusKetepatan());
    }

    @Test
    @DisplayName("Selesai satu detik setelah deadline ditolak")
    void selesaiTerlambatDitolak() {
        Tugas tugas = buatTugasBerbatasWaktu(Prioritas.TINGGI, 60);
        int poinAwal = kategori.getTotalPoin();

        assertThrows(TugasKedaluwarsaException.class,
                () -> tugas.selesaikan(deadline.plusSeconds(1)));

        assertEquals(StatusTugas.BELUM_SELESAI, tugas.getStatus());
        assertEquals(poinAwal, kategori.getTotalPoin());
        assertTrue(tugas.getRiwayat().isEmpty());
    }

    @Test
    @DisplayName("Penyelesaian menambah poin kategori, streak, dan riwayat")
    void penyelesaianMencatatPoinDanRiwayat() throws Exception {
        Tugas tugas = buatTugasBerbatasWaktu(Prioritas.SEDANG, 120);

        RiwayatPenyelesaian riwayat = tugas.selesaikan(deadline.minusHours(1));

        assertEquals(28, riwayat.getPoinDasar());
        assertEquals(28, riwayat.getTotalPoin());
        assertEquals(28, kategori.getTotalPoin());
        assertEquals(1, tugas.getStreak());
        assertEquals(1, tugas.getRiwayat().size());
        assertEquals(StatusKetepatan.TEPAT_WAKTU, riwayat.getStatusKetepatan());
    }

    @Test
    @DisplayName("Tugas yang sudah selesai tidak bisa diselesaikan dua kali")
    void tidakBisaSelesaiDuaKali() throws Exception {
        Tugas tugas = buatRutinitas(30, 1);
        tugas.selesaikan(deadline.minusDays(1));

        ValidasiTugasException e = assertThrows(ValidasiTugasException.class,
                () -> tugas.selesaikan(deadline.minusDays(1)));
        assertEquals("status", e.getNamaField());
    }

    @Test
    @DisplayName("Rutinitas bisa dibuka kembali untuk dicatat hari berikutnya")
    void rutinitasBisaDibukaKembali() throws Exception {
        Tugas tugas = buatRutinitas(30, 1);
        tugas.selesaikan(deadline.minusDays(1));

        tugas.bukaKembali();
        assertEquals(StatusTugas.BELUM_SELESAI, tugas.getStatus());

        tugas.selesaikan(deadline);
        assertEquals(2, tugas.getRiwayat().size());
        assertEquals(2, tugas.getStreak());
    }

    @Test
    @DisplayName("Parameter rutinitas tidak valid ditolak")
    void parameterRutinitasDitolak() {
        assertThrows(ValidasiTugasException.class,
                () -> new RutinitasHarian("Tidur", "Durasi nol",
                        Prioritas.RENDAH, 0, 1, kategori));
        assertThrows(ValidasiTugasException.class,
                () -> new RutinitasHarian("Tidur", "Target nol",
                        Prioritas.RENDAH, 30, 0, kategori));
    }
}
