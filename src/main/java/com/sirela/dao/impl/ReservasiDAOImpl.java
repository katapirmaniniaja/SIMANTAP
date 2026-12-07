package com.sirela.dao.impl;

import com.sirela.config.DatabaseConnection;
import com.sirela.dao.ReservasiDAO;
import com.sirela.exception.DataTidakDitemukanException;
import com.sirela.exception.DatabaseException;
import com.sirela.exception.SirelaException;
import com.sirela.exception.ValidasiReservasiException;
import com.sirela.model.JenisLapangan;
import com.sirela.model.Lapangan;
import com.sirela.model.Pelanggan;
import com.sirela.model.Reservasi;
import com.sirela.model.ReservasiMember;
import com.sirela.model.ReservasiReguler;
import com.sirela.model.StatusReservasi;
import com.sirela.model.TipePelanggan;
import com.sirela.exception.JadwalBentrokException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReservasiDAOImpl implements ReservasiDAO {

    private static final String SQL_INSERT =
            "INSERT INTO reservasi "
                    + "(id_pelanggan, id_lapangan, tanggal, jam_mulai, jam_selesai, "
                    + "jenis_reservasi, status, total_biaya, catatan) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_UPDATE =
            "UPDATE reservasi SET status = ?, catatan = ? WHERE id_reservasi = ?";
    private static final String SQL_EXISTS_BY_ID =
            "SELECT 1 FROM reservasi WHERE id_reservasi = ?";
    private static final String SQL_SELECT_BASE =
            "SELECT r.id_reservasi, r.tanggal, r.jam_mulai, r.jam_selesai, "
                    + "r.jenis_reservasi, r.status, r.catatan, "
                    + "p.id_pelanggan, p.nama AS pelanggan_nama, p.no_hp AS pelanggan_no_hp, "
                    + "p.email AS pelanggan_email, p.tipe AS pelanggan_tipe, "
                    + "l.id_lapangan, l.nama AS lapangan_nama, l.jenis AS lapangan_jenis, "
                    + "l.tarif_per_jam, l.aktif "
                    + "FROM reservasi r "
                    + "JOIN pelanggan p ON p.id_pelanggan = r.id_pelanggan "
                    + "JOIN lapangan l ON l.id_lapangan = r.id_lapangan ";
    private static final String SQL_SELECT_ALL =
            SQL_SELECT_BASE + "ORDER BY r.tanggal, r.jam_mulai, r.id_reservasi";
    private static final String SQL_SELECT_BY_ID =
            SQL_SELECT_BASE + "WHERE r.id_reservasi = ?";
    private static final String SQL_SELECT_BY_TANGGAL =
            SQL_SELECT_BASE + "WHERE r.tanggal = ? ORDER BY r.jam_mulai, r.id_reservasi";
    private static final String SQL_SELECT_BY_PELANGGAN =
            SQL_SELECT_BASE + "WHERE r.id_pelanggan = ? "
                    + "ORDER BY r.tanggal, r.jam_mulai, r.id_reservasi";
        private static final String SQL_SELECT_BY_LAPANGAN =
            SQL_SELECT_BASE + "WHERE r.id_lapangan = ? "
                + "ORDER BY r.tanggal, r.jam_mulai, r.id_reservasi";
        private static final String SQL_SELECT_BY_STATUS =
            SQL_SELECT_BASE + "WHERE r.status = ? "
                + "ORDER BY r.tanggal, r.jam_mulai, r.id_reservasi";
    private static final String SQL_CEK_BENTROK =
        "SELECT jam_mulai, jam_selesai FROM reservasi "
                + "WHERE id_lapangan = ? AND tanggal = ? "
                + "AND status <> 'DIBATALKAN' "
                + "AND jam_mulai < ? AND jam_selesai > ? "
                + "UNION ALL "
                + "SELECT jam_mulai, jam_selesai FROM blokir_jadwal "
                + "WHERE id_lapangan = ? AND tanggal = ? "
                + "AND jam_mulai < ? AND jam_selesai > ? "
                + "LIMIT 1";
                
    
    @Override
    public void insertReservasi(Reservasi reservasi) throws SirelaException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            simpan(connection, reservasi);
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menambahkan reservasi ke database.", e);
        }
    }
    private void simpan(Connection connection, Reservasi reservasi)
        throws SQLException, SirelaException {
    try (PreparedStatement preparedStatement =
                 connection.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {

        preparedStatement.setInt(1, reservasi.getPelanggan().getIdPelanggan());
        preparedStatement.setInt(2, reservasi.getLapangan().getIdLapangan());
        preparedStatement.setDate(3, java.sql.Date.valueOf(reservasi.getTanggal()));
        preparedStatement.setTime(4, java.sql.Time.valueOf(reservasi.getJamMulai()));
        preparedStatement.setTime(5, java.sql.Time.valueOf(reservasi.getJamSelesai()));
        preparedStatement.setString(6, reservasi.getJenisReservasi());
        preparedStatement.setString(7, reservasi.getStatus().name());
        preparedStatement.setInt(8, reservasi.hitungTotalBiaya());
        preparedStatement.setString(9, reservasi.getCatatan());
        preparedStatement.executeUpdate();

        try (ResultSet generatedKeys = preparedStatement.getGeneratedKeys()) {
            if (generatedKeys.next()) {
                reservasi.setIdReservasi(generatedKeys.getInt(1));
            } else {
                throw new DatabaseException("Gagal mendapatkan ID reservasi yang dihasilkan.", null);
            }
        }
    }
}

    @Override
    public void updateReservasi(Reservasi reservasi) throws SirelaException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(SQL_UPDATE)) {

            preparedStatement.setString(1, reservasi.getStatus().name());
            preparedStatement.setString(2, reservasi.getCatatan());
            preparedStatement.setInt(3, reservasi.getIdReservasi());

            int rows = preparedStatement.executeUpdate();
            if (rows == 0) {
                try (PreparedStatement existsStatement = connection.prepareStatement(SQL_EXISTS_BY_ID)) {
                    existsStatement.setInt(1, reservasi.getIdReservasi());
                    try (ResultSet rs = existsStatement.executeQuery()) {
                        if (!rs.next()) {
                            throw new DataTidakDitemukanException("Reservasi", reservasi.getIdReservasi());
                        }
                    }
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memperbarui data reservasi.", e);
        }
    }

    @Override
    public List<Reservasi> getAllReservasi() throws SirelaException {
        List<Reservasi> daftarReservasi = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(SQL_SELECT_ALL);
             ResultSet rs = preparedStatement.executeQuery()) {

            while (rs.next()) {
                daftarReservasi.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memuat daftar reservasi dari database.", e);
        }
        return daftarReservasi;
    }

    @Override
    public Reservasi getReservasiById(int id) throws SirelaException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(SQL_SELECT_BY_ID)) {

            preparedStatement.setInt(1, id);
            try (ResultSet rs = preparedStatement.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
            throw new DataTidakDitemukanException("Reservasi", id);
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mencari data reservasi.", e);
        }
    }

    @Override
    public List<Reservasi> getReservasiByTanggal(LocalDate tanggal) throws SirelaException {
        List<Reservasi> daftarReservasi = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(SQL_SELECT_BY_TANGGAL)) {

            preparedStatement.setDate(1, java.sql.Date.valueOf(tanggal));
            try (ResultSet rs = preparedStatement.executeQuery()) {
                while (rs.next()) {
                    daftarReservasi.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memuat reservasi berdasarkan tanggal.", e);
        }
        return daftarReservasi;
    }

    @Override
    public List<Reservasi> getReservasiByPelanggan(int idPelanggan) throws SirelaException {
        List<Reservasi> daftarReservasi = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(SQL_SELECT_BY_PELANGGAN)) {

            preparedStatement.setInt(1, idPelanggan);
            try (ResultSet rs = preparedStatement.executeQuery()) {
                while (rs.next()) {
                    daftarReservasi.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memuat reservasi berdasarkan pelanggan.", e);
        }
        return daftarReservasi;
    }

    @Override
    public List<Reservasi> getReservasiByLapangan(int idLapangan) throws SirelaException {
        List<Reservasi> daftarReservasi = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(SQL_SELECT_BY_LAPANGAN)) {

            preparedStatement.setInt(1, idLapangan);
            try (ResultSet rs = preparedStatement.executeQuery()) {
                while (rs.next()) {
                    daftarReservasi.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memuat reservasi berdasarkan lapangan.", e);
        }
        return daftarReservasi;
    }

    @Override
    public List<Reservasi> getReservasiByStatus(StatusReservasi status) throws SirelaException {
        List<Reservasi> daftarReservasi = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(SQL_SELECT_BY_STATUS)) {

            preparedStatement.setString(1, status.name());
            try (ResultSet rs = preparedStatement.executeQuery()) {
                while (rs.next()) {
                    daftarReservasi.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memuat reservasi berdasarkan status.", e);
        }
        return daftarReservasi;
    }

    private Reservasi mapRow(ResultSet rs) throws SQLException, ValidasiReservasiException {
        Pelanggan pelanggan = new Pelanggan(
                rs.getInt("id_pelanggan"),
                rs.getString("pelanggan_nama"),
                rs.getString("pelanggan_no_hp"),
                rs.getString("pelanggan_email"),
                TipePelanggan.valueOf(rs.getString("pelanggan_tipe"))
        );
        Lapangan lapangan = new Lapangan(
                rs.getInt("id_lapangan"),
                rs.getString("lapangan_nama"),
                JenisLapangan.valueOf(rs.getString("lapangan_jenis")),
                rs.getInt("tarif_per_jam"),
                rs.getBoolean("aktif")
        );

        LocalDate tanggal = rs.getDate("tanggal").toLocalDate();
        Reservasi reservasi;
        switch (rs.getString("jenis_reservasi")) {
            case "REGULER":
                reservasi = new ReservasiReguler(
                        pelanggan,
                        lapangan,
                        tanggal,
                        rs.getTime("jam_mulai").toLocalTime(),
                        rs.getTime("jam_selesai").toLocalTime(),
                        rs.getString("catatan")
                );
                break;
            case "MEMBER":
                reservasi = new ReservasiMember(
                        pelanggan,
                        lapangan,
                        tanggal,
                        rs.getTime("jam_mulai").toLocalTime(),
                        rs.getTime("jam_selesai").toLocalTime(),
                        rs.getString("catatan")
                );
                break;
            default:
                throw new SQLException("Jenis reservasi database tidak dikenal.");
        }

        reservasi.setIdReservasi(rs.getInt("id_reservasi"));
        reservasi.setStatus(StatusReservasi.valueOf(rs.getString("status")));
        return reservasi;
    }
@Override
public void buatReservasi(Reservasi reservasi) throws SirelaException {
    try (Connection connection = DatabaseConnection.getConnection()) {
        connection.setAutoCommit(false);
        try {
            cekBentrok(connection, reservasi);
            simpan(connection, reservasi);
            connection.commit();
        } catch (SirelaException | SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    } catch (SQLException e) {
        throw new DatabaseException("Gagal menyimpan reservasi.", e);
        }
    }
    private void cekBentrok(Connection connection, Reservasi reservasi)
        throws SQLException, SirelaException {
    try (PreparedStatement preparedStatement =
                 connection.prepareStatement(SQL_CEK_BENTROK)) {

        preparedStatement.setInt(1, reservasi.getLapangan().getIdLapangan());
        preparedStatement.setDate(2, java.sql.Date.valueOf(reservasi.getTanggal()));
        preparedStatement.setTime(3, java.sql.Time.valueOf(reservasi.getJamSelesai()));
        preparedStatement.setTime(4, java.sql.Time.valueOf(reservasi.getJamMulai()));
        preparedStatement.setInt(5, reservasi.getLapangan().getIdLapangan());
        preparedStatement.setDate(6, java.sql.Date.valueOf(reservasi.getTanggal()));
        preparedStatement.setTime(7, java.sql.Time.valueOf(reservasi.getJamSelesai()));
        preparedStatement.setTime(8, java.sql.Time.valueOf(reservasi.getJamMulai()));

        try (ResultSet rs = preparedStatement.executeQuery()) {
            if (rs.next()) {
                throw new JadwalBentrokException(
                        reservasi.getTanggal(),
                        reservasi.getJamMulai(),
                        reservasi.getJamSelesai(),
                        rs.getTime("jam_mulai").toLocalTime(),
                        rs.getTime("jam_selesai").toLocalTime());
                }
            }
        }
    }
}
