package com.simantap;

import com.simantap.exception.SimantapException;
import com.simantap.exception.TugasKedaluwarsaException;
import com.simantap.exception.ValidasiTugasException;
import com.simantap.model.KategoriProduktivitas;
import com.simantap.model.Prioritas;
import com.simantap.model.RiwayatPenyelesaian;
import com.simantap.model.RutinitasHarian;
import com.simantap.model.StatusTugas;
import com.simantap.model.Tugas;
import com.simantap.model.TugasBerbatasWaktu;
import com.simantap.util.TugasCollections;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Demo Checkpoint 1: menjalankan seluruh kemampuan domain model tanpa GUI dan
 * tanpa database.
 */
public final class DemoCheckpoint1 {

    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private DemoCheckpoint1() {
    }

    public static void main(String[] args) {
        jalankan();
    }

    public static void jalankan() {
        garis("DEMO CHECKPOINT 1 - SIMANTAP");
        try {
            KategoriProduktivitas akademik =
                    new KategoriProduktivitas("Akademik", "Tugas kuliah dan laporan");
            KategoriProduktivitas kesehatan =
                    new KategoriProduktivitas("Kesehatan", "Kebiasaan sehat harian");

            List<Tugas> daftarTugas = new ArrayList<>();
            daftarTugas.add(new TugasBerbatasWaktu(
                    "Kumpul Laporan Basis Data", "Laporan praktikum minggu 11",
                    Prioritas.TINGGI, akademik, 120,
                    LocalDateTime.now().plusDays(2)));
            daftarTugas.add(new TugasBerbatasWaktu(
                    "Review Materi UML", "Membaca ulang class diagram",
                    Prioritas.SEDANG, akademik, 60,
                    LocalDateTime.now().plusDays(1)));
            daftarTugas.add(new RutinitasHarian(
                    "Olahraga Pagi", "Jalan cepat keliling kompleks",
                    Prioritas.RENDAH, 30, 1, kesehatan));
            daftarTugas.add(new RutinitasHarian(
                    "Membaca Buku", "Minimal 20 halaman per hari",
                    Prioritas.SEDANG, 60, 2, akademik));

            bagian("1. POLIMORFISME: satu loop, dua rumus poin");
            for (Tugas tugas : daftarTugas) {
                System.out.printf("- %-26s [%s] poin=%d%n",
                        tugas.getJudul(), tugas.getJenisTugas(), tugas.hitungPoin());
            }
            System.out.println("Total poin seluruh tugas = "
                    + TugasCollections.totalPoin(daftarTugas));

            bagian("2. INTERFACE BatasWaktu");
            for (Tugas tugas : daftarTugas) {
                if (tugas.getBatasWaktuSnapshot() == null) {
                    System.out.println("- " + tugas.getJudul() + ": tanpa deadline");
                } else {
                    // Dibaca lewat kontrak Tugas, bukan instanceof.
                    System.out.println("- " + tugas.getJudul() + ": deadline "
                            + FORMAT.format(tugas.getBatasWaktuSnapshot()));
                }
            }

            bagian("3. COMPARATOR: urut deadline, yang tanpa deadline di akhir");
            for (Tugas tugas : TugasCollections.urutkanBerdasarkanDeadline(daftarTugas)) {
                String deadline = tugas.getBatasWaktuSnapshot() == null
                        ? "-"
                        : FORMAT.format(tugas.getBatasWaktuSnapshot());
                System.out.printf("- %-26s deadline=%s%n", tugas.getJudul(), deadline);
            }

            bagian("4. MAP: kelompokkan tugas per kategori");
            Map<KategoriProduktivitas, List<Tugas>> perKategori =
                    TugasCollections.kelompokkanPerKategori(daftarTugas);
            perKategori.forEach((kategori, tugasKategori) -> {
                System.out.println("- " + kategori.getNamaKategori()
                        + " (" + tugasKategori.size() + " tugas)");
                for (Tugas tugas : tugasKategori) {
                    System.out.println("    * " + tugas.getJudul());
                }
            });

            bagian("5. EXCEPTION: tugas selesai tepat waktu");
            Tugas laporan = daftarTugas.get(0);
            RiwayatPenyelesaian riwayat = laporan.selesaikan(LocalDateTime.now());
            System.out.println("- " + riwayat);
            System.out.println("- Status tugas  : " + laporan.getStatus().getLabel());
            System.out.println("- Streak tugas  : " + laporan.getStreak());
            System.out.println("- Poin kategori : " + akademik.getTotalPoin());

            bagian("6. EXCEPTION: tugas yang sudah lewat deadline ditolak");
            Tugas terlambat = new TugasBerbatasWaktu(
                    "Tugas Kedaluwarsa", "Sengaja dibuat lewat deadline",
                    Prioritas.TINGGI, akademik, 45,
                    LocalDateTime.now().minusHours(2));
            try {
                terlambat.selesaikan(LocalDateTime.now());
                System.out.println("- TIDAK TERJADI APA-APA (salah)");
            } catch (TugasKedaluwarsaException e) {
                System.out.println("- Ditangkap: " + e.getPesanPengguna());
                System.out.println("- Status tetap: "
                        + terlambat.getStatus().getLabel()
                        + " (poin kategori tidak bertambah)");
            }

            bagian("7. EXCEPTION: validasi input");
            try {
                new TugasBerbatasWaktu("   ", "Judul kosong",
                        Prioritas.RENDAH, akademik, 30,
                        LocalDateTime.now().plusDays(1));
            } catch (ValidasiTugasException e) {
                System.out.println("- Field bermasalah: " + e.getNamaField());
                System.out.println("- Pesan: " + e.getPesanPengguna());
            }

            bagian("8. POLIMORFISME EXCEPTION: ditangani lewat induk");
            try {
                new RutinitasHarian("Tidur", "Durasi tidak valid",
                        Prioritas.RENDAH, 0, 1, kesehatan);
            } catch (SimantapException e) {
                System.out.println("- " + e.getClass().getSimpleName()
                        + ": " + e.getPesanPengguna());
            }

            bagian("RINGKASAN");
            System.out.println("- Tugas selesai: " + laporan.getStatus().getLabel());
            System.out.println("- Riwayat laporan: " + laporan.getRiwayat().size());
            System.out.println("- Total poin seluruh tugas (termasuk yang belum selesai): "
                    + TugasCollections.totalPoin(daftarTugas));
            System.out.println("- Demo selesai tanpa crash.");
        } catch (Exception e) {
            System.err.println("Demo gagal: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void garis(String judul) {
        System.out.println();
        System.out.println("=================================================");
        System.out.println(judul);
        System.out.println("=================================================");
    }

    private static void bagian(String judul) {
        System.out.println();
        System.out.println("--- " + judul + " ---");
    }
}
