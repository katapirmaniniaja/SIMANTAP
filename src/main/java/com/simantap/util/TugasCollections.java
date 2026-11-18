package com.simantap.util;

import com.simantap.model.KategoriProduktivitas;
import com.simantap.model.Tugas;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Kumpulan operasi koleksi atas {@code List<Tugas>} dan
 * {@code Map<KategoriProduktivitas, List<Tugas>>}.
 *
 * <p>Semua perhitungan memakai polimorfisme: method seperti
 * {@link Tugas#hitungPoin()} dan {@link Tugas#getBatasWaktuSnapshot()}
 * dipanggil lewat tipe induk, tanpa {@code instanceof}.</p>
 */
public final class TugasCollections {

    private TugasCollections() {
        // Kelas utilitas tidak perlu diinstansiasi.
    }

    /** Urut naik berdasarkan deadline; tugas tanpa deadline di akhir. */
    public static List<Tugas> urutkanBerdasarkanDeadline(Collection<? extends Tugas> daftar) {
        List<Tugas> hasil = new ArrayList<>(daftar);
        hasil.sort(new TugasComparator());
        return hasil;
    }

    /** Urut menurun berdasarkan poin, lalu judul sebagai penentu akhir. */
    public static List<Tugas> urutkanBerdasarkanPoin(Collection<? extends Tugas> daftar) {
        return daftar.stream()
                .sorted(Comparator.comparingInt(Tugas::hitungPoin).reversed()
                        .thenComparing(Tugas::getJudul, String.CASE_INSENSITIVE_ORDER))
                .collect(Collectors.toList());
    }

    /**
     * Mengelompokkan tugas per kategori. Urutan kategori mengikuti kemunculan
     * pertama di daftar masukan.
     */
    public static Map<KategoriProduktivitas, List<Tugas>> kelompokkanPerKategori(
            Collection<? extends Tugas> daftar) {
        Map<KategoriProduktivitas, List<Tugas>> peta = new LinkedHashMap<>();
        for (Tugas tugas : daftar) {
            peta.computeIfAbsent(tugas.getKategori(), kunci -> new ArrayList<>())
                    .add(tugas);
        }
        return peta;
    }

    /** Total poin seluruh tugas, dihitung secara polimorfik. */
    public static int totalPoin(Collection<? extends Tugas> daftar) {
        int total = 0;
        for (Tugas tugas : daftar) {
            total += tugas.hitungPoin();
        }
        return total;
    }

    /**
     * Menyaring tugas yang deadlinenya sudah lewat pada waktu acuan tertentu.
     * Tugas tanpa deadline tidak pernah masuk hasil.
     */
    public static List<Tugas> filterKedaluwarsa(Collection<? extends Tugas> daftar,
                                                LocalDateTime acuan) {
        List<Tugas> hasil = new ArrayList<>();
        for (Tugas tugas : daftar) {
            LocalDateTime deadline = tugas.getBatasWaktuSnapshot();
            if (deadline != null && acuan.isAfter(deadline)) {
                hasil.add(tugas);
            }
        }
        return hasil;
    }
}
