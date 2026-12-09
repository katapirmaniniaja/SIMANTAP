package com.sirela.util;

import com.sirela.model.BlokirJadwal;
import com.sirela.model.Jadwal;
import com.sirela.model.JenisLapangan;
import com.sirela.model.Lapangan;
import com.sirela.model.Pelanggan;
import com.sirela.model.ReservasiReguler;
import com.sirela.model.TipePelanggan;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CsvExporterTest {

    @TempDir
    Path folderSementara;

    private Lapangan lapangan;
    private LocalDate tanggal;
    private Pelanggan pelanggan;

    @BeforeEach
    void siapkan() {
        lapangan = new Lapangan(1, "Lapangan A; Utama",
                JenisLapangan.SINTETIS, 120_000, true);
        pelanggan = new Pelanggan(1, "Budi \"Kiper\"",
                "081200000001", "", TipePelanggan.REGULER);
        tanggal = LocalDate.of(2026, 12, 10);
    }

    private List<Jadwal> contohJadwal() throws Exception {
        List<Jadwal> daftar = new ArrayList<>();
        daftar.add(new ReservasiReguler(pelanggan, lapangan, tanggal,
                LocalTime.of(19, 0), LocalTime.of(21, 0), ""));
        daftar.add(new BlokirJadwal(lapangan, tanggal,
                LocalTime.of(8, 0), LocalTime.of(10, 0), "Perawatan; ganti rumput"));
        return daftar;
    }

    @Test
    @DisplayName("File CSV berisi header, dua baris data, dan progres 1..2")
    void tulisHeaderDanBarisData() throws Exception {
        Path tujuan = folderSementara.resolve("jadwal.csv");
        List<Integer> progres = new ArrayList<>();

        CsvExporter.tulis(contohJadwal(), tujuan, progres::add);

        List<String> baris = Files.readAllLines(tujuan, StandardCharsets.UTF_8);
        assertEquals(3, baris.size());
        assertTrue(baris.get(0).startsWith("Tanggal;Jam Mulai;Jam Selesai"));
        assertEquals(List.of(1, 2), progres);
        assertTrue(baris.get(1).contains("\"Lapangan A; Utama\""));
        assertTrue(baris.get(1).contains("240000"));
        assertTrue(baris.get(2).contains("\"Perawatan; ganti rumput\""));
    }

    @Test
    @DisplayName("Nilai yang mengandung kutip dan titik koma dikutip ganda")
    void escapeNilaiKhusus() {
        assertEquals("\"a;b\"", CsvExporter.escape("a;b"));
        assertEquals("\"Budi \"\"Kiper\"\"\"", CsvExporter.escape("Budi \"Kiper\""));
        assertEquals("", CsvExporter.escape(null));
        assertEquals("biasa", CsvExporter.escape("biasa"));
    }

    @Test
    @DisplayName("Gagal menulis ke folder yang tidak ada melempar IOException")
    void gagalMenulisMelemparIOException() throws Exception {
        Path tujuan = folderSementara.resolve("tidak-ada").resolve("jadwal.csv");

        IOException e = assertThrows(IOException.class,
                () -> CsvExporter.tulis(contohJadwal(), tujuan, null));

        assertTrue(e.getMessage() != null);
    }
}
