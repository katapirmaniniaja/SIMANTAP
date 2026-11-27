package com.sirela.util;

import com.sirela.exception.JadwalBentrokException;
import com.sirela.model.BlokirJadwal;
import com.sirela.model.Jadwal;
import com.sirela.model.JenisLapangan;
import com.sirela.model.Lapangan;
import com.sirela.model.Pelanggan;
import com.sirela.model.Reservasi;
import com.sirela.model.ReservasiMember;
import com.sirela.model.ReservasiReguler;
import com.sirela.model.StatusReservasi;
import com.sirela.model.TipePelanggan;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JadwalCollectionsTest {

    private Lapangan lapanganA;
    private Lapangan lapanganB;
    private Pelanggan budi;
    private Pelanggan sari;
    private LocalDate tanggal;
    private List<Reservasi> daftar;

    @BeforeEach
    void siapkan() throws Exception {
        lapanganA = new Lapangan(1, "Lapangan A",
                JenisLapangan.SINTETIS, 120_000, true);
        lapanganB = new Lapangan(2, "Lapangan B",
                JenisLapangan.RUMPUT, 100_000, true);
        budi = new Pelanggan(1, "Budi", "081200000001",
                "", TipePelanggan.REGULER);
        sari = new Pelanggan(2, "Sari", "081200000002",
                "", TipePelanggan.MEMBER);
        tanggal = LocalDate.of(2026, 11, 28);

        daftar = new ArrayList<>();
        daftar.add(new ReservasiReguler(budi, lapanganA, tanggal,
                LocalTime.of(19, 0), LocalTime.of(21, 0), ""));
        daftar.add(new ReservasiMember(sari, lapanganA, tanggal,
                LocalTime.of(21, 0), LocalTime.of(23, 0), ""));
        daftar.add(new ReservasiReguler(budi, lapanganB, tanggal,
                LocalTime.of(18, 0), LocalTime.of(20, 0), ""));
    }

    @Test
    @DisplayName("Cek bentrok melempar exception saat slot beririsan")
    void cekBentrokMelemparException() throws Exception {
        Reservasi calon = new ReservasiReguler(budi, lapanganA, tanggal,
                LocalTime.of(20, 0), LocalTime.of(22, 0), "");

        JadwalBentrokException e = assertThrows(JadwalBentrokException.class,
                () -> JadwalCollections.cekTidakBentrok(calon, daftar));

        assertEquals(LocalTime.of(20, 0), e.getMulaiBaru());
        assertEquals(LocalTime.of(22, 0), e.getSelesaiBaru());
    }

    @Test
    @DisplayName("Cek bentrok lolos untuk slot bersambung")
    void cekBentrokLolosUntukBersambung() throws Exception {
        Reservasi calon = new ReservasiReguler(budi, lapanganA, tanggal,
                LocalTime.of(17, 0), LocalTime.of(19, 0), "");

        JadwalCollections.cekTidakBentrok(calon, daftar);
    }

    @Test
    @DisplayName("Cek bentrok mengabaikan objek yang sama")
    void cekBentrokMengabaikanDiriSendiri() throws Exception {
        Reservasi calon = daftar.get(0);

        JadwalCollections.cekTidakBentrok(calon, daftar);
    }

    @Test
    @DisplayName("Urut jadwal berdasarkan jam mulai")
    void urutJadwal() throws Exception {
        List<Jadwal> semua = new ArrayList<>(daftar);
        semua.add(new BlokirJadwal(lapanganB, tanggal,
                LocalTime.of(8, 0), LocalTime.of(10, 0), "Perawatan"));

        List<Jadwal> hasil = JadwalCollections.urutkanJadwal(semua);

        assertEquals(LocalTime.of(8, 0), hasil.get(0).getJamMulai());
        assertEquals(LocalTime.of(18, 0), hasil.get(1).getJamMulai());
        assertEquals(LocalTime.of(19, 0), hasil.get(2).getJamMulai());
        assertEquals(LocalTime.of(21, 0), hasil.get(3).getJamMulai());
    }

    @Test
    @DisplayName("Pengelompokan per lapangan menghasilkan dua grup")
    void kelompokkanPerLapangan() {
        Map<Lapangan, List<Reservasi>> peta =
                JadwalCollections.kelompokkanPerLapangan(daftar);

        assertEquals(2, peta.size());
        assertEquals(2, peta.get(lapanganA).size());
        assertEquals(1, peta.get(lapanganB).size());
    }

    @Test
    @DisplayName("Total pendapatan mengabaikan reservasi yang dibatalkan")
    void totalPendapatanMengabaikanPembatalan() throws Exception {
        daftar.get(2).batalkan();

        // 240.000 (Budi) + 216.000 (Sari); 200.000 batal tidak dihitung.
        assertEquals(456_000, JadwalCollections.totalPendapatan(daftar));
    }

    @Test
    @DisplayName("Filter tanggal dan status bekerja")
    void filterTanggalDanStatus() throws Exception {
        daftar.get(0).konfirmasi();

        assertEquals(3, JadwalCollections.filterTanggal(daftar, tanggal).size());
        assertEquals(0, JadwalCollections
                .filterTanggal(daftar, tanggal.plusDays(1)).size());
        assertEquals(1, JadwalCollections
                .filterStatus(daftar, StatusReservasi.DIKONFIRMASI).size());
    }

    @Test
    @DisplayName("Jadwal aktif membuang reservasi batal dan menyertakan blokir")
    void jadwalAktif() throws Exception {
        daftar.get(0).batalkan();
        List<Jadwal> blokir = List.of(new BlokirJadwal(lapanganB, tanggal,
                LocalTime.of(8, 0), LocalTime.of(10, 0), "Perawatan"));

        List<Jadwal> hasil = JadwalCollections.jadwalAktif(daftar, blokir);

        assertEquals(3, hasil.size());
    }
}
