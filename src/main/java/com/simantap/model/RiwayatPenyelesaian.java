package com.simantap.model;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Catatan satu kali penyelesaian tugas. Menyimpan snapshot deadline agar status
 * tepat waktu dapat diaudit meskipun data tugas berubah di kemudian hari.
 *
 * <p>Kelas ini juga mengimplementasikan {@link BatasWaktu}, sehingga riwayat
 * dapat diperlakukan sama seperti tugas berbatas waktu saat dihitung
 * keterlambatannya.</p>
 */
public class RiwayatPenyelesaian implements BatasWaktu {
    private long idRiwayat;
    private final Tugas tugas;
    private final LocalDateTime waktuSelesai;
    private final LocalDateTime batasWaktu;
    private final StatusKetepatan statusKetepatan;
    private final int poinDasar;
    private int poinBonus;
    private String catatan;

    public RiwayatPenyelesaian(Tugas tugas, LocalDateTime waktuSelesai,
                               LocalDateTime batasWaktu, int poinDasar,
                               int poinBonus, String catatan) {
        this.tugas = Objects.requireNonNull(tugas, "Tugas tidak boleh null");
        this.waktuSelesai = Objects.requireNonNull(waktuSelesai,
                "Waktu selesai tidak boleh null");
        this.batasWaktu = batasWaktu;
        this.poinDasar = poinDasar;
        this.poinBonus = poinBonus;
        this.catatan = catatan == null ? "" : catatan;
        this.statusKetepatan = tentukanStatusKetepatan();
    }

    public RiwayatPenyelesaian(Tugas tugas, LocalDateTime waktuSelesai,
                               LocalDateTime batasWaktu, int poinDasar) {
        this(tugas, waktuSelesai, batasWaktu, poinDasar, 0, "");
    }

    private StatusKetepatan tentukanStatusKetepatan() {
        if (batasWaktu == null) {
            return StatusKetepatan.TANPA_DEADLINE;
        }
        return waktuSelesai.isAfter(batasWaktu)
                ? StatusKetepatan.TERLAMBAT
                : StatusKetepatan.TEPAT_WAKTU;
    }

    public int getTotalPoin() {
        return poinDasar + poinBonus;
    }

    @Override
    public LocalDateTime getDeadline() {
        return batasWaktu;
    }

    /**
     * Selisih antara waktu selesai dan deadline. Nilai positif berarti selesai
     * lebih awal, nilai negatif berarti terlambat.
     */
    @Override
    public Duration sisaWaktu() {
        if (batasWaktu == null) {
            return Duration.ZERO;
        }
        return Duration.between(waktuSelesai, batasWaktu);
    }

    @Override
    public boolean isKedaluwarsa() {
        return statusKetepatan == StatusKetepatan.TERLAMBAT;
    }

    public long getIdRiwayat() {
        return idRiwayat;
    }

    public void setIdRiwayat(long idRiwayat) {
        this.idRiwayat = idRiwayat;
    }

    public Tugas getTugas() {
        return tugas;
    }

    public LocalDateTime getWaktuSelesai() {
        return waktuSelesai;
    }

    public LocalDateTime getBatasWaktu() {
        return batasWaktu;
    }

    public StatusKetepatan getStatusKetepatan() {
        return statusKetepatan;
    }

    public int getPoinDasar() {
        return poinDasar;
    }

    public int getPoinBonus() {
        return poinBonus;
    }

    public void setPoinBonus(int poinBonus) {
        if (poinBonus < 0) {
            throw new IllegalArgumentException("Poin bonus tidak boleh negatif");
        }
        this.poinBonus = poinBonus;
    }

    public String getCatatan() {
        return catatan;
    }

    public void setCatatan(String catatan) {
        this.catatan = catatan == null ? "" : catatan;
    }

    @Override
    public String toString() {
        return "RiwayatPenyelesaian{"
                + "tugas='" + tugas.getJudul() + '\''
                + ", waktuSelesai=" + waktuSelesai
                + ", status=" + statusKetepatan.getLabel()
                + ", poin=" + getTotalPoin()
                + '}';
    }
}
