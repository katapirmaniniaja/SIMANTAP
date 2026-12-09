package com.sirela.model;

import com.sirela.exception.ValidasiReservasiException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;

/**
 * Reservasi lapangan. Kelas ini abstrak karena aturan biaya berbeda per jenis
 * reservasi; subclasses wajib mengimplementasikan {@link #hitungTotalBiaya()}
 * dan {@link #getJenisReservasi()}.
 */
public abstract class Reservasi implements Jadwal {
    private int idReservasi;
    private final Pelanggan pelanggan;
    private final Lapangan lapangan;
    private final LocalDate tanggal;
    private final LocalTime jamMulai;
    private final LocalTime jamSelesai;
    private StatusReservasi status;
    private String catatan;

    protected Reservasi(Pelanggan pelanggan, Lapangan lapangan, LocalDate tanggal,
                        LocalTime jamMulai, LocalTime jamSelesai, String catatan)
            throws ValidasiReservasiException {
        if (pelanggan == null) {
            throw new ValidasiReservasiException("pelanggan",
                    "Pilih pelanggan terlebih dahulu.");
        }
        if (lapangan == null) {
            throw new ValidasiReservasiException("lapangan",
                    "Pilih lapangan terlebih dahulu.");
        }
        if (!lapangan.isAktif()) {
            throw new ValidasiReservasiException("lapangan",
                    "Lapangan " + lapangan.getNama() + " sedang tidak aktif.");
        }
        if (tanggal == null) {
            throw new ValidasiReservasiException("tanggal",
                    "Tanggal reservasi wajib diisi.");
        }
        if (jamMulai == null || jamSelesai == null) {
            throw new ValidasiReservasiException("jam",
                    "Jam mulai dan jam selesai wajib diisi.");
        }
        if (!jamSelesai.isAfter(jamMulai)) {
            throw new ValidasiReservasiException("jamSelesai",
                    "Jam selesai harus lebih lambat dari jam mulai.");
        }

        this.pelanggan = pelanggan;
        this.lapangan = lapangan;
        this.tanggal = tanggal;
        this.jamMulai = jamMulai;
        this.jamSelesai = jamSelesai;
        this.catatan = catatan == null ? "" : catatan.trim();
        this.status = StatusReservasi.MENUNGGU;
    }

    /**
     * Total biaya sesuai aturan jenis reservasi.
     */
    public abstract int hitungTotalBiaya();

    /**
     * Nilai diskriminator yang dipakai saat pemetaan database.
     */
    public abstract String getJenisReservasi();

    @Override
    public String getSumber() {
        return getJenisReservasi();
    }

    /**
     * Tarif dasar sebelum diskon: tarif lapangan per jam dikali durasi.
     *
     * <p>Dibuat publik agar implementasi {@link com.sirela.strategy.StrategiBiaya}
     * dapat memakainya tanpa menduplikasi rumus.</p>
     */
    public int hitungTarifDasar() {
        long total = (long) lapangan.getTarifPerJam() * getDurasiMenit() / 60;
        return (int) total;
    }

    public void konfirmasi() throws ValidasiReservasiException {
        if (status != StatusReservasi.MENUNGGU) {
            throw new ValidasiReservasiException("status",
                    "Hanya reservasi berstatus Menunggu yang dapat dikonfirmasi.");
        }
        status = StatusReservasi.DIKONFIRMASI;
    }

    public void selesaikan() throws ValidasiReservasiException {
        if (status != StatusReservasi.DIKONFIRMASI) {
            throw new ValidasiReservasiException("status",
                    "Reservasi harus dikonfirmasi sebelum ditandai selesai.");
        }
        status = StatusReservasi.SELESAI;
    }

    public void batalkan() throws ValidasiReservasiException {
        if (status == StatusReservasi.SELESAI
                || status == StatusReservasi.DIBATALKAN) {
            throw new ValidasiReservasiException("status",
                    "Reservasi yang sudah selesai atau dibatalkan tidak dapat dibatalkan lagi.");
        }
        status = StatusReservasi.DIBATALKAN;
    }

    public int getIdReservasi() {
        return idReservasi;
    }

    public void setIdReservasi(int idReservasi) {
        this.idReservasi = idReservasi;
    }

    public Pelanggan getPelanggan() {
        return pelanggan;
    }

    @Override
    public Lapangan getLapangan() {
        return lapangan;
    }

    @Override
    public LocalDate getTanggal() {
        return tanggal;
    }

    @Override
    public LocalTime getJamMulai() {
        return jamMulai;
    }

    @Override
    public LocalTime getJamSelesai() {
        return jamSelesai;
    }

    public StatusReservasi getStatus() {
        return status;
    }

    public void setStatus(StatusReservasi status) {
        this.status = Objects.requireNonNull(status,
                "Status reservasi tidak boleh null");
    }

    public String getCatatan() {
        return catatan;
    }

    public void setCatatan(String catatan) {
        this.catatan = catatan == null ? "" : catatan.trim();
    }

    @Override
    public String toString() {
        return String.format("%s | %s | %s %s-%s | Rp%d | %s",
                getJenisReservasi(),
                lapangan.getNama(),
                tanggal,
                jamMulai,
                jamSelesai,
                hitungTotalBiaya(),
                status.getLabel());
    }
}
