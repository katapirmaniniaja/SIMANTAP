package com.sirela.strategy;

import com.sirela.model.JenisLapangan;
import com.sirela.model.Lapangan;
import com.sirela.model.Pelanggan;
import com.sirela.model.Reservasi;
import com.sirela.model.ReservasiMember;
import com.sirela.model.ReservasiReguler;
import com.sirela.model.TipePelanggan;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class StrategiBiayaTest {

    private Lapangan lapangan;
    private Pelanggan reguler;
    private Pelanggan member;
    private LocalDate tanggal;

    @BeforeEach
    void siapkan() {
        lapangan = new Lapangan(1, "Lapangan A",
                JenisLapangan.SINTETIS, 120_000, true);
        reguler = new Pelanggan(1, "Budi", "081200000001",
                "", TipePelanggan.REGULER);
        member = new Pelanggan(2, "Sari", "081200000002",
                "", TipePelanggan.MEMBER);
        tanggal = LocalDate.of(2026, 12, 10);
    }

    private Reservasi reservasiReguler(int jamMulai, int jamSelesai)
            throws Exception {
        return new ReservasiReguler(reguler, lapangan, tanggal,
                LocalTime.of(jamMulai, 0), LocalTime.of(jamSelesai, 0), "");
    }

    @Test
    @DisplayName("Tarif reguler: 2 jam x Rp120.000 = Rp240.000")
    void tarifRegulerDuaJam() throws Exception {
        Reservasi reservasi = reservasiReguler(19, 21);
        StrategiBiaya strategi = new TarifRegulerStrategy();

        assertEquals(240_000, strategi.hitungBiaya(reservasi));
        assertEquals("Tarif Reguler", strategi.getNama());
    }

    @Test
    @DisplayName("Diskon member: 90 menit x Rp120.000 - 10% = Rp162.000")
    void diskonMemberSembilanPuluhMenit() throws Exception {
        Reservasi reservasi = new ReservasiMember(member, lapangan, tanggal,
                LocalTime.of(18, 0), LocalTime.of(19, 30), "");
        StrategiBiaya strategi = new DiskonMemberStrategy();

        assertEquals(162_000, strategi.hitungBiaya(reservasi));
        assertEquals("Diskon Member 10%", strategi.getNama());
    }

    @Test
    @DisplayName("Biaya turnamen: Rp240.000 + 15% = Rp276.000")
    void biayaTurnamenDuaJam() throws Exception {
        Reservasi reservasi = reservasiReguler(19, 21);
        StrategiBiaya strategi = new BiayaTurnamenStrategy();

        assertEquals(276_000, strategi.hitungBiaya(reservasi));
        assertEquals("Biaya Turnamen +15%", strategi.getNama());
    }

    @Test
    @DisplayName("Tiga strategi memberi hasil berbeda untuk reservasi yang sama")
    void strategiBerbedaMemberiHasilBerbeda() throws Exception {
        Reservasi reservasi = reservasiReguler(19, 21);

        int regulerBiaya = new TarifRegulerStrategy().hitungBiaya(reservasi);
        int memberBiaya = new DiskonMemberStrategy().hitungBiaya(reservasi);
        int turnamenBiaya = new BiayaTurnamenStrategy().hitungBiaya(reservasi);

        assertNotEquals(regulerBiaya, memberBiaya);
        assertNotEquals(regulerBiaya, turnamenBiaya);
        assertNotEquals(memberBiaya, turnamenBiaya);
    }

    @Test
    @DisplayName("ReservasiMember memakai strategi diskon, bukan tarif penuh")
    void reservasiMemberMemakaiStrategiDiskon() throws Exception {
        Reservasi reservasi = new ReservasiMember(member, lapangan, tanggal,
                LocalTime.of(19, 0), LocalTime.of(21, 0), "");

        assertEquals(new DiskonMemberStrategy().hitungBiaya(reservasi),
                reservasi.hitungTotalBiaya());
        assertEquals(216_000, reservasi.hitungTotalBiaya());
    }
}
