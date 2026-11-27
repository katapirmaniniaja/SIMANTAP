package com.sirela;

import com.sirela.exception.DataTidakDitemukanException;
import com.sirela.exception.JadwalBentrokException;
import com.sirela.exception.SirelaException;
import com.sirela.exception.ValidasiReservasiException;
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
import com.sirela.util.JadwalCollections;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Demo Checkpoint 1: menjalankan domain SIRELA tanpa GUI dan tanpa database.
 */
public final class DemoCheckpoint1 {

    private static final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private DemoCheckpoint1() {
    }

    public static void main(String[] args) {
        jalankan();
    }

    public static void jalankan() {
        garis("DEMO CHECKPOINT 1 - SIRELA");
        try {
            LocalDate besok = LocalDate.now().plusDays(1);

            Lapangan lapanganA = new Lapangan(1, "Lapangan A",
                    JenisLapangan.SINTETIS, 120_000, true);
            Lapangan lapanganB = new Lapangan(2, "Lapangan B",
                    JenisLapangan.RUMPUT, 100_000, true);
            Lapangan lapanganC = new Lapangan(3, "Lapangan C",
                    JenisLapangan.VINYL, 90_000, true);

            Pelanggan budi = new Pelanggan(1, "Budi", "081200000001",
                    "budi@example.com", TipePelanggan.REGULER);
            Pelanggan sari = new Pelanggan(2, "Sari", "081200000002",
                    "sari@example.com", TipePelanggan.MEMBER);
            Pelanggan andi = new Pelanggan(3, "Andi", "081200000003",
                    "", TipePelanggan.REGULER);

            List<Reservasi> daftarReservasi = new ArrayList<>();
            Reservasi reservasiBudi = new ReservasiReguler(budi, lapanganA, besok,
                    LocalTime.of(19, 0), LocalTime.of(21, 0), "Latihan rutin");
            Reservasi reservasiSari = new ReservasiMember(sari, lapanganA, besok,
                    LocalTime.of(21, 0), LocalTime.of(23, 0), "Member");
            Reservasi reservasiAndi = new ReservasiReguler(andi, lapanganB, besok,
                    LocalTime.of(18, 0), LocalTime.of(20, 0), "");
            daftarReservasi.add(reservasiBudi);
            daftarReservasi.add(reservasiSari);
            daftarReservasi.add(reservasiAndi);

            List<Jadwal> daftarBlokir = new ArrayList<>();
            daftarBlokir.add(new BlokirJadwal(lapanganC, besok,
                    LocalTime.of(8, 0), LocalTime.of(10, 0), "Perawatan permukaan"));

            bagian("1. POLIMORFISME: satu method, dua aturan biaya");
            for (Reservasi reservasi : daftarReservasi) {
                System.out.printf("- %-8s %-12s %d menit -> Rp%d%n",
                        reservasi.getJenisReservasi(),
                        reservasi.getLapangan().getNama(),
                        reservasi.getDurasiMenit(),
                        reservasi.hitungTotalBiaya());
            }
            System.out.println("Total pendapatan (tanpa yang dibatalkan) = Rp"
                    + JadwalCollections.totalPendapatan(daftarReservasi));

            bagian("2. INTERFACE Jadwal dipakai Reservasi dan BlokirJadwal");
            List<Jadwal> jadwalAktif = JadwalCollections.jadwalAktif(
                    daftarReservasi, daftarBlokir);
            for (Jadwal jadwal : jadwalAktif) {
                System.out.printf("- %-8s %-12s %s %s-%s (%d menit)%n",
                        jadwal.getSumber(),
                        jadwal.getLapangan().getNama(),
                        FORMAT_TANGGAL.format(jadwal.getTanggal()),
                        jadwal.getJamMulai(), jadwal.getJamSelesai(),
                        jadwal.getDurasiMenit());
            }

            bagian("3. EXCEPTION: jadwal bentrok ditolak");
            Reservasi calonBentrok = new ReservasiReguler(andi, lapanganA, besok,
                    LocalTime.of(20, 0), LocalTime.of(22, 0), "");
            try {
                JadwalCollections.cekTidakBentrok(calonBentrok, jadwalAktif);
                System.out.println("- TIDAK TERJADI APA-APA (salah)");
            } catch (JadwalBentrokException e) {
                System.out.println("- Ditangkap: " + e.getPesanPengguna());
            }

            bagian("4. BATAS: jadwal bersambung tetap diterima");
            Reservasi calonBersambung = new ReservasiReguler(andi, lapanganA, besok,
                    LocalTime.of(17, 0), LocalTime.of(19, 0), "Tepat sebelum Budi");
            JadwalCollections.cekTidakBentrok(calonBersambung, jadwalAktif);
            daftarReservasi.add(calonBersambung);
            jadwalAktif = JadwalCollections.jadwalAktif(daftarReservasi, daftarBlokir);
            System.out.println("- Diterima: 17:00-19:00 bersambung dengan 19:00-21:00");

            bagian("5. EXCEPTION: reservasi bentrok dengan blokir lapangan");
            Reservasi calonBlokir = new ReservasiReguler(budi, lapanganC, besok,
                    LocalTime.of(9, 0), LocalTime.of(11, 0), "");
            try {
                JadwalCollections.cekTidakBentrok(calonBlokir, jadwalAktif);
                System.out.println("- TIDAK TERJADI APA-APA (salah)");
            } catch (JadwalBentrokException e) {
                System.out.println("- Ditangkap: " + e.getPesanPengguna());
            }

            bagian("6. COMPARATOR: urut jadwal harian");
            for (Jadwal jadwal : JadwalCollections.urutkanJadwal(jadwalAktif)) {
                System.out.printf("- %-12s %s-%s  %s%n",
                        jadwal.getLapangan().getNama(),
                        jadwal.getJamMulai(), jadwal.getJamSelesai(),
                        jadwal.getSumber());
            }

            bagian("7. MAP: kelompokkan reservasi per lapangan");
            Map<Lapangan, List<Reservasi>> perLapangan =
                    JadwalCollections.kelompokkanPerLapangan(daftarReservasi);
            perLapangan.forEach((lapangan, reservasiLapangan) -> {
                System.out.println("- " + lapangan.getNama()
                        + " (" + reservasiLapangan.size() + " reservasi)");
                for (Reservasi reservasi : reservasiLapangan) {
                    System.out.println("    * " + reservasi.getPelanggan().getNama()
                            + " " + reservasi.getJamMulai() + "-"
                            + reservasi.getJamSelesai()
                            + " Rp" + reservasi.hitungTotalBiaya());
                }
            });

            bagian("8. STATUS: konfirmasi, selesai, dan pembatalan");
            reservasiBudi.konfirmasi();
            reservasiBudi.selesaikan();
            reservasiAndi.batalkan();
            System.out.println("- Budi  : " + reservasiBudi.getStatus().getLabel());
            System.out.println("- Sari  : " + reservasiSari.getStatus().getLabel());
            System.out.println("- Andi  : " + reservasiAndi.getStatus().getLabel());
            System.out.println("- Pendapatan setelah Andi batal = Rp"
                    + JadwalCollections.totalPendapatan(daftarReservasi));

            bagian("9. EXCEPTION: validasi input");
            try {
                new ReservasiReguler(budi, lapanganB, besok,
                        LocalTime.of(21, 0), LocalTime.of(20, 0), "");
            } catch (ValidasiReservasiException e) {
                System.out.println("- Field: " + e.getNamaField()
                        + " -> " + e.getPesanPengguna());
            }
            try {
                new ReservasiMember(budi, lapanganB, besok,
                        LocalTime.of(20, 0), LocalTime.of(21, 0), "");
            } catch (ValidasiReservasiException e) {
                System.out.println("- Field: " + e.getNamaField()
                        + " -> " + e.getPesanPengguna());
            }

            bagian("10. POLIMORFISME EXCEPTION: ditangani lewat induk");
            try {
                throw new DataTidakDitemukanException("Reservasi", 99);
            } catch (SirelaException e) {
                System.out.println("- " + e.getClass().getSimpleName()
                        + ": " + e.getPesanPengguna());
            }

            bagian("RINGKASAN");
            System.out.println("- Jumlah reservasi: " + daftarReservasi.size());
            System.out.println("- Reservasi selesai: "
                    + JadwalCollections.filterStatus(daftarReservasi,
                            StatusReservasi.SELESAI).size());
            System.out.println("- Reservasi dibatalkan: "
                    + JadwalCollections.filterStatus(daftarReservasi,
                            StatusReservasi.DIBATALKAN).size());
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
