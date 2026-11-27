package com.sirela.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JadwalTest {

    private Lapangan lapanganA;
    private Lapangan lapanganB;
    private Pelanggan pelanggan;
    private LocalDate tanggal;

    @BeforeEach
    void siapkan() {
        lapanganA = new Lapangan(1, "Lapangan A",
                JenisLapangan.SINTETIS, 120_000, true);
        lapanganB = new Lapangan(2, "Lapangan B",
                JenisLapangan.RUMPUT, 100_000, true);
        pelanggan = new Pelanggan(1, "Budi", "081200000001",
                "", TipePelanggan.REGULER);
        tanggal = LocalDate.of(2026, 11, 28);
    }

    private Reservasi buat(Lapangan lapangan, LocalDate date,
                           LocalTime mulai, LocalTime selesai) throws Exception {
        return new ReservasiReguler(pelanggan, lapangan, date,
                mulai, selesai, "");
    }

    @Test
    @DisplayName("Dua slot yang beririsan dianggap bentrok")
    void beririsanBentrok() throws Exception {
        Jadwal pertama = buat(lapanganA, tanggal,
                LocalTime.of(19, 0), LocalTime.of(21, 0));
        Jadwal kedua = buat(lapanganA, tanggal,
                LocalTime.of(20, 0), LocalTime.of(22, 0));

        assertTrue(pertama.bentrokDengan(kedua));
        assertTrue(kedua.bentrokDengan(pertama));
    }

    @Test
    @DisplayName("Slot dengan jam mulai sama dianggap bentrok")
    void mulaiSamaBentrok() throws Exception {
        Jadwal pertama = buat(lapanganA, tanggal,
                LocalTime.of(19, 0), LocalTime.of(21, 0));
        Jadwal kedua = buat(lapanganA, tanggal,
                LocalTime.of(19, 0), LocalTime.of(20, 0));

        assertTrue(pertama.bentrokDengan(kedua));
    }

    @Test
    @DisplayName("Slot yang hanya bersambung tidak bentrok")
    void bersambungTidakBentrok() throws Exception {
        Jadwal pertama = buat(lapanganA, tanggal,
                LocalTime.of(19, 0), LocalTime.of(21, 0));
        Jadwal kedua = buat(lapanganA, tanggal,
                LocalTime.of(21, 0), LocalTime.of(22, 0));

        assertFalse(pertama.bentrokDengan(kedua));
        assertFalse(kedua.bentrokDengan(pertama));
    }

    @Test
    @DisplayName("Slot yang sepenuhnya berada di dalam slot lain dianggap bentrok")
    void mengandungBentrok() throws Exception {
        Jadwal panjang = buat(lapanganA, tanggal,
                LocalTime.of(18, 0), LocalTime.of(23, 0));
        Jadwal pendek = buat(lapanganA, tanggal,
                LocalTime.of(20, 0), LocalTime.of(21, 0));

        assertTrue(panjang.bentrokDengan(pendek));
    }

    @Test
    @DisplayName("Lapangan berbeda tidak bentrok")
    void lapanganBerbedaTidakBentrok() throws Exception {
        Jadwal pertama = buat(lapanganA, tanggal,
                LocalTime.of(19, 0), LocalTime.of(21, 0));
        Jadwal kedua = buat(lapanganB, tanggal,
                LocalTime.of(19, 0), LocalTime.of(21, 0));

        assertFalse(pertama.bentrokDengan(kedua));
    }

    @Test
    @DisplayName("Tanggal berbeda tidak bentrok")
    void tanggalBerbedaTidakBentrok() throws Exception {
        Jadwal pertama = buat(lapanganA, tanggal,
                LocalTime.of(19, 0), LocalTime.of(21, 0));
        Jadwal kedua = buat(lapanganA, tanggal.plusDays(1),
                LocalTime.of(19, 0), LocalTime.of(21, 0));

        assertFalse(pertama.bentrokDengan(kedua));
    }

    @Test
    @DisplayName("Reservasi bentrok dengan blokir lapangan")
    void reservasiBentrokDenganBlokir() throws Exception {
        Jadwal reservasi = buat(lapanganA, tanggal,
                LocalTime.of(9, 0), LocalTime.of(11, 0));
        Jadwal blokir = new BlokirJadwal(lapanganA, tanggal,
                LocalTime.of(8, 0), LocalTime.of(10, 0), "Perawatan");

        assertTrue(reservasi.bentrokDengan(blokir));
        assertTrue(blokir.bentrokDengan(reservasi));
    }

    @Test
    @DisplayName("Durasi slot dihitung dalam menit")
    void durasiMenit() throws Exception {
        Jadwal jadwal = buat(lapanganA, tanggal,
                LocalTime.of(19, 0), LocalTime.of(20, 30));

        assertEquals(90, jadwal.getDurasiMenit());
    }
}
