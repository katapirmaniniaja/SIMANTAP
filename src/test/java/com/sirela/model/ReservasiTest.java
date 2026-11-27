package com.sirela.model;

import com.sirela.exception.ValidasiReservasiException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ReservasiTest {

    private Lapangan lapanganA;
    private Lapangan lapanganNonaktif;
    private Pelanggan reguler;
    private Pelanggan member;
    private LocalDate tanggal;

    @BeforeEach
    void siapkan() {
        lapanganA = new Lapangan(1, "Lapangan A",
                JenisLapangan.SINTETIS, 120_000, true);
        lapanganNonaktif = new Lapangan(2, "Lapangan Lama",
                JenisLapangan.RUMPUT, 100_000, false);
        reguler = new Pelanggan(1, "Budi", "081200000001",
                "budi@example.com", TipePelanggan.REGULER);
        member = new Pelanggan(2, "Sari", "081200000002",
                "sari@example.com", TipePelanggan.MEMBER);
        tanggal = LocalDate.of(2026, 11, 28);
    }

    private ReservasiReguler buatReguler(Lapangan lapangan,
                                     LocalTime mulai, LocalTime selesai)
            throws ValidasiReservasiException {
        return new ReservasiReguler(reguler, lapangan, tanggal, mulai, selesai, "");
    }

    @Test
    @DisplayName("Reguler 2 jam x Rp120.000 = Rp240.000")
    void biayaRegulerDuaJam() throws Exception {
        Reservasi reservasi = buatReguler(lapanganA,
                LocalTime.of(19, 0), LocalTime.of(21, 0));

        assertEquals(240_000, reservasi.hitungTotalBiaya());
        assertEquals("REGULER", reservasi.getJenisReservasi());
        assertEquals(120, reservasi.getDurasiMenit());
    }

    @Test
    @DisplayName("Reguler 90 menit x Rp100.000 = Rp150.000")
    void biayaRegulerSembilanPuluhMenit() throws Exception {
        Lapangan lapanganB = new Lapangan(3, "Lapangan B",
                JenisLapangan.VINYL, 100_000, true);

        Reservasi reservasi = buatReguler(lapanganB,
                LocalTime.of(18, 0), LocalTime.of(19, 30));

        assertEquals(150_000, reservasi.hitungTotalBiaya());
        assertEquals(90, reservasi.getDurasiMenit());
    }

    @Test
    @DisplayName("Member 2 jam mendapat diskon 10% = Rp216.000")
    void biayaMemberDenganDiskon() throws Exception {
        Reservasi reservasi = new ReservasiMember(member, lapanganA, tanggal,
                LocalTime.of(21, 0), LocalTime.of(23, 0), "");

        assertEquals(216_000, reservasi.hitungTotalBiaya());
        assertEquals("MEMBER", reservasi.getJenisReservasi());
    }

    @Test
    @DisplayName("Reservasi member menolak pelanggan reguler")
    void memberMenolakPelangganReguler() {
        ValidasiReservasiException e = assertThrows(ValidasiReservasiException.class,
                () -> new ReservasiMember(reguler, lapanganA, tanggal,
                        LocalTime.of(19, 0), LocalTime.of(20, 0), ""));
        assertEquals("pelanggan", e.getNamaField());
    }

    @Test
    @DisplayName("Jam selesai harus lebih lambat dari jam mulai")
    void jamSelesaiTidakValid() {
        ValidasiReservasiException sama = assertThrows(ValidasiReservasiException.class,
                () -> buatReguler(lapanganA, LocalTime.of(19, 0), LocalTime.of(19, 0)));
        assertEquals("jamSelesai", sama.getNamaField());

        ValidasiReservasiException mundur = assertThrows(ValidasiReservasiException.class,
                () -> buatReguler(lapanganA, LocalTime.of(21, 0), LocalTime.of(20, 0)));
        assertEquals("jamSelesai", mundur.getNamaField());
    }

    @Test
    @DisplayName("Lapangan tidak aktif ditolak")
    void lapanganTidakAktifDitolak() {
        ValidasiReservasiException e = assertThrows(ValidasiReservasiException.class,
                () -> buatReguler(lapanganNonaktif,
                        LocalTime.of(19, 0), LocalTime.of(20, 0)));
        assertEquals("lapangan", e.getNamaField());
    }

    @Test
    @DisplayName("Tanggal null ditolak")
    void tanggalNullDitolak() {
        ValidasiReservasiException e = assertThrows(ValidasiReservasiException.class,
                () -> new ReservasiReguler(reguler, lapanganA, null,
                        LocalTime.of(19, 0), LocalTime.of(20, 0), ""));
        assertEquals("tanggal", e.getNamaField());
    }

    @Test
    @DisplayName("Alur status: Menunggu -> Dikonfirmasi -> Selesai")
    void alurStatusNormal() throws Exception {
        Reservasi reservasi = buatReguler(lapanganA,
                LocalTime.of(19, 0), LocalTime.of(21, 0));

        assertEquals(StatusReservasi.MENUNGGU, reservasi.getStatus());
        reservasi.konfirmasi();
        assertEquals(StatusReservasi.DIKONFIRMASI, reservasi.getStatus());
        reservasi.selesaikan();
        assertEquals(StatusReservasi.SELESAI, reservasi.getStatus());
    }

    @Test
    @DisplayName("Tidak bisa selesai sebelum dikonfirmasi")
    void selesaiTanpaKonfirmasiDitolak() throws Exception {
        Reservasi reservasi = buatReguler(lapanganA,
                LocalTime.of(19, 0), LocalTime.of(21, 0));

        ValidasiReservasiException e = assertThrows(ValidasiReservasiException.class,
                reservasi::selesaikan);
        assertEquals("status", e.getNamaField());
    }

    @Test
    @DisplayName("Reservasi selesai tidak bisa dibatalkan")
    void selesaiTidakBisaDibatalkan() throws Exception {
        Reservasi reservasi = buatReguler(lapanganA,
                LocalTime.of(19, 0), LocalTime.of(21, 0));
        reservasi.konfirmasi();
        reservasi.selesaikan();

        ValidasiReservasiException e = assertThrows(ValidasiReservasiException.class,
                reservasi::batalkan);
        assertEquals("status", e.getNamaField());
    }

    @Test
    @DisplayName("Pembatalan dari status Menunggu berhasil dan tidak bisa diulang")
    void pembatalanBerhasilSekali() throws Exception {
        Reservasi reservasi = buatReguler(lapanganA,
                LocalTime.of(19, 0), LocalTime.of(21, 0));

        reservasi.batalkan();
        assertEquals(StatusReservasi.DIBATALKAN, reservasi.getStatus());

        assertThrows(ValidasiReservasiException.class, reservasi::batalkan);
    }
}
