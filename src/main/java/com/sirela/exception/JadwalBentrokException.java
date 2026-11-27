package com.sirela.exception;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Dilempar ketika slot yang dipesan beririsan dengan reservasi atau blokir lain
 * pada lapangan dan tanggal yang sama.
 */
public class JadwalBentrokException extends SirelaException {
    private static final long serialVersionUID = 1L;

    private static final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final DateTimeFormatter FORMAT_JAM =
            DateTimeFormatter.ofPattern("HH:mm");

    private final LocalDate tanggal;
    private final LocalTime mulaiBaru;
    private final LocalTime selesaiBaru;
    private final LocalTime mulaiLama;
    private final LocalTime selesaiLama;

    public JadwalBentrokException(LocalDate tanggal,
                                  LocalTime mulaiBaru, LocalTime selesaiBaru,
                                  LocalTime mulaiLama, LocalTime selesaiLama) {
        super(String.format(
                "Jadwal %s-%s bentrok dengan jadwal lain %s-%s pada %s. "
                        + "Silakan pilih jam atau lapangan lain.",
                formatJam(mulaiBaru), formatJam(selesaiBaru),
                formatJam(mulaiLama), formatJam(selesaiLama),
                formatTanggal(tanggal)));
        this.tanggal = tanggal;
        this.mulaiBaru = mulaiBaru;
        this.selesaiBaru = selesaiBaru;
        this.mulaiLama = mulaiLama;
        this.selesaiLama = selesaiLama;
    }

    private static String formatJam(LocalTime jam) {
        return jam == null ? "?" : jam.format(FORMAT_JAM);
    }

    private static String formatTanggal(LocalDate tanggal) {
        return tanggal == null ? "tanggal tidak diketahui" : tanggal.format(FORMAT_TANGGAL);
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public LocalTime getMulaiBaru() {
        return mulaiBaru;
    }

    public LocalTime getSelesaiBaru() {
        return selesaiBaru;
    }

    public LocalTime getMulaiLama() {
        return mulaiLama;
    }

    public LocalTime getSelesaiLama() {
        return selesaiLama;
    }
}
