package com.sirela.dao.impl;
    
import com.sirela.config.DatabaseConnection;
import com.sirela.dao.BlokirJadwalDAO;
import com.sirela.exception.DataTidakDitemukanException;
import com.sirela.exception.DatabaseException;
import com.sirela.exception.SirelaException;
import com.sirela.exception.ValidasiReservasiException;
import com.sirela.model.BlokirJadwal;
import com.sirela.model.JenisLapangan;
import com.sirela.model.Lapangan;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BlokirJadwalDAOImpl implements BlokirJadwalDAO {

    private static final String SQL_INSERT =
            "INSERT INTO blokir_jadwal (id_lapangan, tanggal, jam_mulai, jam_selesai, alasan) "
                    + "VALUES (?, ?, ?, ?, ?)";
    private static final String SQL_UPDATE =
            "UPDATE blokir_jadwal SET id_lapangan = ?, tanggal = ?, jam_mulai = ?, "
                    + "jam_selesai = ?, alasan = ? WHERE id_blokir = ?";
    private static final String SQL_DELETE =
            "DELETE FROM blokir_jadwal WHERE id_blokir = ?";
    private static final String SQL_SELECT_ALL =
            "SELECT b.id_blokir, b.id_lapangan, b.tanggal, b.jam_mulai, b.jam_selesai, b.alasan, "
                    + "l.nama AS lapangan_nama, l.jenis AS lapangan_jenis, "
                    + "l.tarif_per_jam, l.aktif "
                    + "FROM blokir_jadwal b JOIN lapangan l ON l.id_lapangan = b.id_lapangan "
                    + "ORDER BY b.tanggal, b.jam_mulai, b.id_blokir";
    private static final String SQL_SELECT_BY_TANGGAL =
            "SELECT b.id_blokir, b.id_lapangan, b.tanggal, b.jam_mulai, b.jam_selesai, b.alasan, "
                    + "l.nama AS lapangan_nama, l.jenis AS lapangan_jenis, "
                    + "l.tarif_per_jam, l.aktif "
                    + "FROM blokir_jadwal b JOIN lapangan l ON l.id_lapangan = b.id_lapangan "
                    + "WHERE b.tanggal = ? ORDER BY b.jam_mulai, b.id_blokir";

    @Override
    public void insertBlokirJadwal(BlokirJadwal blokirJadwal) throws SirelaException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {

            preparedStatement.setInt(1, blokirJadwal.getLapangan().getIdLapangan());
            preparedStatement.setDate(2, java.sql.Date.valueOf(blokirJadwal.getTanggal()));
            preparedStatement.setTime(3, java.sql.Time.valueOf(blokirJadwal.getJamMulai()));
            preparedStatement.setTime(4, java.sql.Time.valueOf(blokirJadwal.getJamSelesai()));
            preparedStatement.setString(5, blokirJadwal.getAlasan());
            preparedStatement.executeUpdate();

            try (ResultSet generatedKeys = preparedStatement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    blokirJadwal.setIdBlokir(generatedKeys.getInt(1));
                } else {
                    throw new DatabaseException("Gagal mendapatkan ID blokir jadwal yang dihasilkan.", null);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menambahkan blokir jadwal ke database.", e);
        }
    }

    @Override
    public void updateBlokirJadwal(BlokirJadwal blokirJadwal) throws SirelaException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(SQL_UPDATE)) {

            preparedStatement.setInt(1, blokirJadwal.getLapangan().getIdLapangan());
            preparedStatement.setDate(2, java.sql.Date.valueOf(blokirJadwal.getTanggal()));
            preparedStatement.setTime(3, java.sql.Time.valueOf(blokirJadwal.getJamMulai()));
            preparedStatement.setTime(4, java.sql.Time.valueOf(blokirJadwal.getJamSelesai()));
            preparedStatement.setString(5, blokirJadwal.getAlasan());
            preparedStatement.setInt(6, blokirJadwal.getIdBlokir());

            int rows = preparedStatement.executeUpdate();
            if (rows == 0) {
                throw new DataTidakDitemukanException("Blokir jadwal", blokirJadwal.getIdBlokir());
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memperbarui blokir jadwal.", e);
        }
    }

    @Override
    public void deleteBlokirJadwal(int id) throws SirelaException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(SQL_DELETE)) {

            preparedStatement.setInt(1, id);

            int rows = preparedStatement.executeUpdate();
            if (rows == 0) {
                throw new DataTidakDitemukanException("Blokir jadwal", id);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menghapus blokir jadwal.", e);
        }
    }

    @Override
    public List<BlokirJadwal> getAllBlokirJadwal() throws SirelaException {
        List<BlokirJadwal> daftarBlokir = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(SQL_SELECT_ALL);
             ResultSet rs = preparedStatement.executeQuery()) {

            while (rs.next()) {
                daftarBlokir.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memuat daftar blokir jadwal dari database.", e);
        }
        return daftarBlokir;
    }

    @Override
    public List<BlokirJadwal> getBlokirJadwalByTanggal(LocalDate tanggal) throws SirelaException {
        List<BlokirJadwal> daftarBlokir = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(SQL_SELECT_BY_TANGGAL)) {

            preparedStatement.setDate(1, java.sql.Date.valueOf(tanggal));
            try (ResultSet rs = preparedStatement.executeQuery()) {
                while (rs.next()) {
                    daftarBlokir.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memuat blokir jadwal berdasarkan tanggal.", e);
        }
        return daftarBlokir;
    }

    private BlokirJadwal mapRow(ResultSet rs) throws SQLException, ValidasiReservasiException {
        Lapangan lapangan = new Lapangan(
                rs.getInt("id_lapangan"),
                rs.getString("lapangan_nama"),
                JenisLapangan.valueOf(rs.getString("lapangan_jenis")),
                rs.getInt("tarif_per_jam"),
                rs.getBoolean("aktif")
        );
        BlokirJadwal blokir = new BlokirJadwal(
                lapangan,
                rs.getDate("tanggal").toLocalDate(),
                rs.getTime("jam_mulai").toLocalTime(),
                rs.getTime("jam_selesai").toLocalTime(),
                rs.getString("alasan")
        );
        blokir.setIdBlokir(rs.getInt("id_blokir"));
        return blokir;
    }
}
