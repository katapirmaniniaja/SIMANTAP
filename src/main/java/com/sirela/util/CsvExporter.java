package com.sirela.util;

import com.sirela.model.BlokirJadwal;
import com.sirela.model.Jadwal;
import com.sirela.model.Reservasi;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.IntConsumer;

/**
 * Penulis CSV jadwal. Dipisahkan dari Swing agar bisa diuji tanpa GUI dan
 * dipanggil dari {@code SwingWorker}.
 */
public final class CsvExporter {

    private static final String PEMISAH = ";";
    private static final String BARIS_BARU = System.lineSeparator();
    private static final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private CsvExporter() {
    }

    /**
     * Menulis daftar jadwal ke file CSV.
     *
     * @param daftar  jadwal yang akan ditulis
     * @param tujuan  file keluaran
     * @param progres dipanggil setiap baris selesai, menerima jumlah baris
     * @throws IOException bila file tidak bisa ditulis
     */
    public static void tulis(List<Jadwal> daftar, Path tujuan, IntConsumer progres)
            throws IOException {
        try (BufferedWriter penulis = Files.newBufferedWriter(
                tujuan, StandardCharsets.UTF_8)) {
            penulis.write("Tanggal;Jam Mulai;Jam Selesai;Lapangan;Sumber;"
                    + "Keterangan;Status;Biaya");
            penulis.write(BARIS_BARU);

            int selesai = 0;
            for (Jadwal jadwal : daftar) {
                penulis.write(baris(jadwal));
                penulis.write(BARIS_BARU);
                selesai++;
                if (progres != null) {
                    progres.accept(selesai);
                }
            }
        }
    }

    private static String baris(Jadwal jadwal) {
        String sumber = jadwal.getSumber();
        String keterangan = "";
        String status = "BLOKIR";
        int biaya = 0;

        if (jadwal instanceof Reservasi reservasi) {
            keterangan = reservasi.getPelanggan().getNama();
            status = reservasi.getStatus().getLabel();
            biaya = reservasi.hitungTotalBiaya();
        } else if (jadwal instanceof BlokirJadwal blokir) {
            keterangan = blokir.getAlasan();
        }

        return String.join(PEMISAH,
                jadwal.getTanggal().format(FORMAT_TANGGAL),
                jadwal.getJamMulai().toString(),
                jadwal.getJamSelesai().toString(),
                escape(jadwal.getLapangan().getNama()),
                escape(sumber),
                escape(keterangan),
                escape(status),
                String.valueOf(biaya));
    }

    /**
     * Membungkus nilai yang mengandung pemisah, tanda kutip, atau baris baru.
     */
    static String escape(String nilai) {
        if (nilai == null) {
            return "";
        }
        boolean perluKutip = nilai.contains(PEMISAH)
                || nilai.contains("\"")
                || nilai.contains("\n")
                || nilai.contains("\r");
        if (!perluKutip) {
            return nilai;
        }
        return "\"" + nilai.replace("\"", "\"\"") + "\"";
    }
}
