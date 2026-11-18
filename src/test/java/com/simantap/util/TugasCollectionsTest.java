package com.simantap.util;

import com.simantap.model.KategoriProduktivitas;
import com.simantap.model.Prioritas;
import com.simantap.model.RutinitasHarian;
import com.simantap.model.Tugas;
import com.simantap.model.TugasBerbatasWaktu;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TugasCollectionsTest {

    private KategoriProduktivitas akademik;
    private KategoriProduktivitas kesehatan;
    private List<Tugas> daftar;
    private LocalDateTime acuan;

    @BeforeEach
    void siapkan() throws Exception {
        akademik = new KategoriProduktivitas("Akademik", "Tugas kuliah");
        kesehatan = new KategoriProduktivitas("Kesehatan", "Kebiasaan");
        acuan = LocalDateTime.of(2026, 11, 18, 12, 0);

        Tugas cepat = new TugasBerbatasWaktu("Review UML", "Baca ulang",
                Prioritas.SEDANG, akademik, 60, acuan.plusDays(1));
        Tugas lewat = new TugasBerbatasWaktu("Laporan Lama", "Sudah lewat",
                Prioritas.TINGGI, akademik, 120, acuan.minusDays(1));
        Tugas rutin = new RutinitasHarian("Olahraga", "Jalan cepat",
                Prioritas.RENDAH, 30, 1, kesehatan);

        daftar = List.of(cepat, rutin, lewat);
    }

    @Test
    @DisplayName("Urut deadline menaik, tugas tanpa deadline di akhir")
    void urutBerdasarkanDeadline() {
        List<Tugas> hasil = TugasCollections.urutkanBerdasarkanDeadline(daftar);

        assertEquals("Laporan Lama", hasil.get(0).getJudul());
        assertEquals("Review UML", hasil.get(1).getJudul());
        assertEquals("Olahraga", hasil.get(2).getJudul());
    }

    @Test
    @DisplayName("Total poin dihitung polimorfik dari dua jenis tugas")
    void totalPoinPolimorfik() {
        // TINGGI 120 = 10 + 15 + 8 = 33, SEDANG 60 = 24, RENDAH 30/1 = 15
        assertEquals(72, TugasCollections.totalPoin(daftar));
    }

    @Test
    @DisplayName("Pengelompokan per kategori menghasilkan dua grup")
    void kelompokkanPerKategori() {
        Map<KategoriProduktivitas, List<Tugas>> peta =
                TugasCollections.kelompokkanPerKategori(daftar);

        assertEquals(2, peta.size());
        assertEquals(2, peta.get(akademik).size());
        assertEquals(1, peta.get(kesehatan).size());
    }

    @Test
    @DisplayName("Filter kedaluwarsa hanya mengembalikan tugas berdeadline yang lewat")
    void filterKedaluwarsa() {
        List<Tugas> hasil = TugasCollections.filterKedaluwarsa(daftar, acuan);

        assertEquals(1, hasil.size());
        assertEquals("Laporan Lama", hasil.get(0).getJudul());
    }

    @Test
    @DisplayName("Urut poin menurun")
    void urutBerdasarkanPoin() {
        List<Tugas> hasil = TugasCollections.urutkanBerdasarkanPoin(daftar);

        assertEquals("Laporan Lama", hasil.get(0).getJudul());
        assertEquals(33, hasil.get(0).hitungPoin());
        assertTrue(hasil.get(1).hitungPoin() >= hasil.get(2).hitungPoin());
    }
}
