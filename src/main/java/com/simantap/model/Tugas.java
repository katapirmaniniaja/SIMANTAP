package com.simantap.model;

import com.simantap.exception.TugasKedaluwarsaException;
import com.simantap.exception.ValidasiTugasException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Tugas {
    private int idTugas;
    private String judul;
    private String deskripsi;
    private KategoriProduktivitas kategori;
    private Prioritas prioritas;
    private StatusTugas status;
    private int streak;
    private final List<RiwayatPenyelesaian> riwayat = new ArrayList<>();

    protected Tugas(String judul, String deskripsi, Prioritas prioritas,
                    KategoriProduktivitas kategori) throws ValidasiTugasException {
        if (judul == null || judul.isBlank()) {
            throw new ValidasiTugasException("judul", "Judul tugas wajib diisi.");
        }
        if (kategori == null) {
            throw new ValidasiTugasException("kategori", "Pilih kategori terlebih dahulu.");
        }
        if (prioritas == null) {
            throw new ValidasiTugasException("prioritas", "Pilih prioritas tugas.");
        }

        this.judul = judul.trim();
        this.deskripsi = deskripsi == null ? "" : deskripsi.trim();
        this.prioritas = prioritas;
        this.kategori = kategori;
        this.streak = 0;
        this.status = StatusTugas.BELUM_SELESAI;
    }

    protected void validasiWaktuSelesai(LocalDateTime waktuSelesai)
            throws TugasKedaluwarsaException {
        // Default: tugas tanpa deadline tidak perlu validasi.
    }
    public abstract int hitungPoinDasar();
    public abstract String getJenisTugas();

    public int hitungPoin(){
        return hitungPoinDasar();
    }

    /**
     * Menyelesaikan tugas pada waktu tertentu.     *
     * <p>Urutan prosesnya: validasi input, panggil hook {@link #validasiWaktuSelesai}
     * (sehingga tugas yang melewati deadline ditolak), ubah status, tambah streak,
     * tambah poin kategori, lalu simpan riwayat.</p>
     *
     * @throws ValidasiTugasException jika waktu selesai null atau tugas sudah selesai
     * @throws TugasKedaluwarsaException jika waktu selesai melewati deadline
     */
    public RiwayatPenyelesaian selesaikan(LocalDateTime waktuSelesai)
            throws ValidasiTugasException, TugasKedaluwarsaException {
        if (waktuSelesai == null) {
            throw new ValidasiTugasException("waktuSelesai",
                    "Waktu penyelesaian wajib diisi.");
        }
        if (status == StatusTugas.SELESAI) {
            throw new ValidasiTugasException("status",
                    "Tugas ini sudah ditandai selesai.");
        }

        validasiWaktuSelesai(waktuSelesai);

        status = StatusTugas.SELESAI;
        tambahStreak();
        int poin = hitungPoin();
        kategori.tambahPoin(poin);

        RiwayatPenyelesaian catatanRiwayat = new RiwayatPenyelesaian(
                this, waktuSelesai, getBatasWaktuSnapshot(), poin);
        riwayat.add(catatanRiwayat);
        return catatanRiwayat;
    }

    public List<RiwayatPenyelesaian> getRiwayat() {
        return Collections.unmodifiableList(riwayat);
    }

    /**
     * Mengembalikan tugas ke kondisi belum selesai. Dipakai rutinitas harian
     * agar bisa dicatat lagi pada hari berikutnya. Riwayat tidak dihapus.
     */
    public void bukaKembali() {
        this.status = StatusTugas.BELUM_SELESAI;
    }

    public LocalDateTime getBatasWaktuSnapshot() {
        return null;
    }
    public void tambahStreak() {
        streak++;
    }
    public int getIdTugas() {
        return idTugas;
    }
    public String getJudul() {
        return judul;
    }
    public String getDeskripsi() {
        return deskripsi;
    }
    public KategoriProduktivitas getKategori() {
        return kategori;
    }
    public Prioritas getPrioritas() {
        return prioritas;
    }
    public StatusTugas getStatus() {
        return status;
    }
    public int getStreak() {
        return streak;
    }
    public void setIdTugas(int idTugas) {
        this.idTugas = idTugas;
    }
    public void setJudul(String judul) {
        this.judul = judul;
    }
    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }
    public void setKategori(KategoriProduktivitas kategori) {
        this.kategori = kategori;
    }
    public void setPrioritas(Prioritas prioritas) {
        this.prioritas = prioritas;
    }
    public void setStatus(StatusTugas status) {
        this.status = status;
    }
    public void setStreak(int streak) {
        this.streak = streak;
    }
}
