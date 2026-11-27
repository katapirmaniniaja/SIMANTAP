package com.sirela.util;

import com.sirela.exception.JadwalBentrokException;
import com.sirela.model.Jadwal;
import com.sirela.model.Lapangan;
import com.sirela.model.Reservasi;
import com.sirela.model.StatusReservasi;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Operasi koleksi untuk jadwal dan reservasi.
 *
 * <p>Pemeriksaan bentrok bekerja pada {@link Jadwal}, sehingga reservasi dan
 * blokir jadwal diperlakukan sama tanpa {@code instanceof}.</p>
 */
public final class JadwalCollections {

    private JadwalCollections() {
        // Kelas utilitas.
    }

    /**
     * Memastikan calon jadwal tidak beririsan dengan jadwal lain.
     *
     * @param calon       slot yang akan dipesan
     * @param jadwalAktif daftar jadwal yang masih berlaku; reservasi berstatus
     *                    DIBATALKAN sebaiknya tidak dimasukkan
     * @throws JadwalBentrokException jika ada irisan
     */
    public static void cekTidakBentrok(Jadwal calon,
                                       Collection<? extends Jadwal> jadwalAktif)
            throws JadwalBentrokException {
        for (Jadwal lain : jadwalAktif) {
            if (lain == calon) {
                continue;
            }
            if (calon.bentrokDengan(lain)) {
                throw new JadwalBentrokException(
                        calon.getTanggal(),
                        calon.getJamMulai(), calon.getJamSelesai(),
                        lain.getJamMulai(), lain.getJamSelesai());
            }
        }
    }

    public static List<Jadwal> urutkanJadwal(Collection<? extends Jadwal> daftar) {
        List<Jadwal> hasil = new ArrayList<>(daftar);
        hasil.sort(new JadwalComparator());
        return hasil;
    }

    /**
     * Mengelompokkan reservasi per lapangan. Urutan mengikuti kemunculan
     * pertama di daftar masukan.
     */
    public static Map<Lapangan, List<Reservasi>> kelompokkanPerLapangan(
            Collection<? extends Reservasi> daftar) {
        Map<Lapangan, List<Reservasi>> peta = new LinkedHashMap<>();
        for (Reservasi reservasi : daftar) {
            peta.computeIfAbsent(reservasi.getLapangan(),
                            kunci -> new ArrayList<>())
                    .add(reservasi);
        }
        return peta;
    }

    /**
     * Total pendapatan dari reservasi yang tidak dibatalkan, dihitung
     * polimorfik lewat {@link Reservasi#hitungTotalBiaya()}.
     */
    public static int totalPendapatan(Collection<? extends Reservasi> daftar) {
        int total = 0;
        for (Reservasi reservasi : daftar) {
            if (reservasi.getStatus() != StatusReservasi.DIBATALKAN) {
                total += reservasi.hitungTotalBiaya();
            }
        }
        return total;
    }

    public static List<Jadwal> filterTanggal(Collection<? extends Jadwal> daftar,
                                             LocalDate tanggal) {
        return daftar.stream()
                .filter(jadwal -> jadwal.getTanggal().equals(tanggal))
                .collect(Collectors.toList());
    }

    public static List<Reservasi> filterStatus(Collection<? extends Reservasi> daftar,
                                               StatusReservasi status) {
        return daftar.stream()
                .filter(reservasi -> reservasi.getStatus() == status)
                .collect(Collectors.toList());
    }

    public static List<Jadwal> jadwalAktif(Collection<? extends Reservasi> reservasi,
                                           Collection<? extends Jadwal> blokir) {
        List<Jadwal> hasil = reservasi.stream()
                .filter(r -> r.getStatus() != StatusReservasi.DIBATALKAN)
                .collect(Collectors.toList());
        hasil.addAll(blokir);
        return hasil;
    }
}
