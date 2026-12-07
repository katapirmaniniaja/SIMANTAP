package com.sirela.dao;

import com.sirela.config.DatabaseConnection;
import com.sirela.dao.impl.BlokirJadwalDAOImpl;
import com.sirela.dao.impl.LapanganDAOImpl;
import com.sirela.dao.impl.PelangganDAOImpl;
import com.sirela.dao.impl.ReservasiDAOImpl;
import com.sirela.exception.JadwalBentrokException;
import com.sirela.model.BlokirJadwal;
import com.sirela.model.JenisLapangan;
import com.sirela.model.Lapangan;
import com.sirela.model.Pelanggan;
import com.sirela.model.Reservasi;
import com.sirela.model.ReservasiMember;
import com.sirela.model.ReservasiReguler;
import com.sirela.model.TipePelanggan;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReservasiDAOTest {

    /** Penanda data uji supaya aman dihapus dan tidak mengganggu data seed. */
    private static final String PREFIX = "uji-cp2-";
    private static final LocalDate TANGGAL = LocalDate.now().plusDays(60);

    private static ReservasiDAO reservasiDao;
    private static BlokirJadwalDAO blokirDao;
    private static Lapangan lapangan;
    private static Pelanggan pelangganReguler;
    private static Pelanggan pelangganMember;

    @BeforeAll
    static void siapkan() throws Exception {
        reservasiDao = new ReservasiDAOImpl();
        blokirDao = new BlokirJadwalDAOImpl();

        // Lapangan & pelanggan khusus test, bukan milik data seed.
        lapangan = new Lapangan("Uji CP2 " + System.nanoTime(),
                JenisLapangan.VINYL, 100_000, true);
        new LapanganDAOImpl().insertLapangan(lapangan);

        String nomor = "0899" + (System.nanoTime() % 100_000_000L);
        pelangganReguler = new Pelanggan("Uji Reguler", nomor,
                "", TipePelanggan.REGULER);
        pelangganMember = new Pelanggan("Uji Member", nomor + "1",
                "", TipePelanggan.MEMBER);

        PelangganDAO pelangganDao = new PelangganDAOImpl();
        pelangganDao.insertPelanggan(pelangganReguler);
        pelangganDao.insertPelanggan(pelangganMember);
    }

    @AfterEach
    void bersihkanDataUji() throws Exception {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement reservasi = connection.prepareStatement(
                     "DELETE FROM reservasi WHERE catatan LIKE ?");
             PreparedStatement blokir = connection.prepareStatement(
                     "DELETE FROM blokir_jadwal WHERE alasan LIKE ?")) {

            reservasi.setString(1, PREFIX + "%");
            reservasi.executeUpdate();

            blokir.setString(1, PREFIX + "%");
            blokir.executeUpdate();
        }
    }

    @AfterAll
    static void hapusFixture() throws Exception {
        bersihkanSisa();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement hapusLapangan = connection.prepareStatement(
                     "DELETE FROM lapangan WHERE id_lapangan = ?");
             PreparedStatement hapusPelanggan = connection.prepareStatement(
                     "DELETE FROM pelanggan WHERE id_pelanggan = ?")) {

            hapusLapangan.setInt(1, lapangan.getIdLapangan());
            hapusLapangan.executeUpdate();

            hapusPelanggan.setInt(1, pelangganReguler.getIdPelanggan());
            hapusPelanggan.executeUpdate();

            hapusPelanggan.setInt(1, pelangganMember.getIdPelanggan());
            hapusPelanggan.executeUpdate();
        }
    }

    @Test
    @DisplayName("Reservasi pada slot kosong tersimpan dan dapat dibaca kembali")
    void simpanSlotKosong() throws Exception {
        Reservasi reservasi = new ReservasiReguler(pelangganReguler, lapangan,
                TANGGAL, LocalTime.of(8, 0), LocalTime.of(10, 0), PREFIX + "kosong");

        reservasiDao.buatReservasi(reservasi);

        assertTrue(reservasi.getIdReservasi() > 0,
                "ID seharusnya terisi setelah insert");

        Reservasi dibaca = reservasiDao.getReservasiById(reservasi.getIdReservasi());
        assertEquals(TANGGAL, dibaca.getTanggal());
        assertEquals(LocalTime.of(8, 0), dibaca.getJamMulai());
        assertEquals(LocalTime.of(10, 0), dibaca.getJamSelesai());
        assertEquals(200_000, dibaca.hitungTotalBiaya());
        // Snapshot harga yang benar-benar tersimpan di kolom total_biaya.
        assertEquals(200_000, totalBiayaDiDatabase(reservasi.getIdReservasi()));
    }

    @Test
    @DisplayName("Reservasi yang bentrok ditolak dan tidak menambah baris")
    void bentrokDenganReservasiDitolak() throws Exception {
        Reservasi pertama = new ReservasiReguler(pelangganReguler, lapangan,
                TANGGAL, LocalTime.of(10, 0), LocalTime.of(12, 0), PREFIX + "pertama");
        reservasiDao.buatReservasi(pertama);

        int sebelum = jumlahReservasi();
        Reservasi kedua = new ReservasiReguler(pelangganReguler, lapangan,
                TANGGAL, LocalTime.of(11, 0), LocalTime.of(13, 0), PREFIX + "kedua");

        assertThrows(JadwalBentrokException.class,
                () -> reservasiDao.buatReservasi(kedua));

        assertEquals(sebelum, jumlahReservasi(),
                "Rollback harus membuat jumlah baris tidak berubah");
        assertEquals(0, kedua.getIdReservasi(),
                "Reservasi yang gagal tidak boleh mendapat ID");
    }

    @Test
    @DisplayName("Reservasi yang bentrok dengan blokir jadwal ditolak")
    void bentrokDenganBlokirDitolak() throws Exception {
        BlokirJadwal blokir = new BlokirJadwal(lapangan, TANGGAL,
                LocalTime.of(8, 0), LocalTime.of(10, 0), PREFIX + "perawatan");
        blokirDao.insertBlokirJadwal(blokir);

        int sebelum = jumlahReservasi();
        Reservasi reservasi = new ReservasiReguler(pelangganReguler, lapangan,
                TANGGAL, LocalTime.of(9, 0), LocalTime.of(11, 0), PREFIX + "vs-blokir");

        assertThrows(JadwalBentrokException.class,
                () -> reservasiDao.buatReservasi(reservasi));

        assertEquals(sebelum, jumlahReservasi());
    }

    @Test
    @DisplayName("Reservasi member menyimpan total biaya setelah diskon")
    void memberMenyimpanHargaDiskon() throws Exception {
        Reservasi reservasi = new ReservasiMember(pelangganMember, lapangan,
                TANGGAL, LocalTime.of(13, 0), LocalTime.of(15, 0), PREFIX + "member");

        reservasiDao.buatReservasi(reservasi);

        // 2 jam x Rp100.000 x 90% = Rp180.000
        assertEquals(180_000, totalBiayaDiDatabase(reservasi.getIdReservasi()));
    }

    private static void bersihkanSisa() throws Exception {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement hapusReservasi = connection.prepareStatement(
                     "DELETE FROM reservasi WHERE catatan LIKE ?");
             PreparedStatement hapusBlokir = connection.prepareStatement(
                     "DELETE FROM blokir_jadwal WHERE alasan LIKE ?")) {

            hapusReservasi.setString(1, PREFIX + "%");
            hapusReservasi.executeUpdate();

            hapusBlokir.setString(1, PREFIX + "%");
            hapusBlokir.executeUpdate();
        }
    }

    private static int jumlahReservasi() throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT COUNT(*) FROM reservasi");
             ResultSet rs = statement.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private static int totalBiayaDiDatabase(int idReservasi) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT total_biaya FROM reservasi WHERE id_reservasi = ?")) {
            statement.setInt(1, idReservasi);
            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("Reservasi tidak ditemukan: " + idReservasi);
                }
                return rs.getInt(1);
            }
        }
    }
}