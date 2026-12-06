package com.sirela.dao.impl;

import com.sirela.config.DatabaseConnection;
import com.sirela.dao.LapanganDAO;
import com.sirela.exception.DataTidakDitemukanException;
import com.sirela.exception.DatabaseException;
import com.sirela.exception.SirelaException;
import com.sirela.model.JenisLapangan;
import com.sirela.model.Lapangan;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class LapanganDAOImpl implements LapanganDAO {

    private static final String SQL_INSERT =
            "INSERT INTO lapangan (nama, jenis, tarif_per_jam, aktif) VALUES (?, ?, ?, ?)";
    private static final String SQL_UPDATE =
            "UPDATE lapangan SET nama = ?, jenis = ?, tarif_per_jam = ?, aktif = ? WHERE id_lapangan = ?";
    private static final String SQL_DELETE =
            "DELETE FROM lapangan WHERE id_lapangan = ?";
    private static final String SQL_SELECT_ALL =
            "SELECT id_lapangan, nama, jenis, tarif_per_jam, aktif FROM lapangan ORDER BY id_lapangan";
    private static final String SQL_SELECT_BY_ID =
            "SELECT id_lapangan, nama, jenis, tarif_per_jam, aktif FROM lapangan WHERE id_lapangan = ?";
    private static final String SQL_SELECT_BY_JENIS =
            "SELECT id_lapangan, nama, jenis, tarif_per_jam, aktif FROM lapangan WHERE jenis = ? ORDER BY id_lapangan";

    @Override
    public void insertLapangan(Lapangan lapangan) throws SirelaException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {

            preparedStatement.setString(1, lapangan.getNama());
            preparedStatement.setString(2, lapangan.getJenis().name());
            preparedStatement.setInt(3, lapangan.getTarifPerJam());
            preparedStatement.setBoolean(4, lapangan.isAktif());
            preparedStatement.executeUpdate();

            try (ResultSet generatedKeys = preparedStatement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    lapangan.setIdLapangan(generatedKeys.getInt(1));
                } else {
                    throw new DatabaseException("Gagal mendapatkan ID lapangan yang dihasilkan.", null);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menambahkan lapangan ke database.", e);
        }
    }

    @Override
    public void updateLapangan(Lapangan lapangan) throws SirelaException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(SQL_UPDATE)) {

            preparedStatement.setString(1, lapangan.getNama());
            preparedStatement.setString(2, lapangan.getJenis().name());
            preparedStatement.setInt(3, lapangan.getTarifPerJam());
            preparedStatement.setBoolean(4, lapangan.isAktif());
            preparedStatement.setInt(5, lapangan.getIdLapangan());

            int rows = preparedStatement.executeUpdate();
            if (rows == 0) {
                throw new DataTidakDitemukanException("Lapangan", lapangan.getIdLapangan());
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memperbarui data lapangan.", e);
        }
    }

    @Override
    public void deleteLapangan(int id) throws SirelaException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(SQL_DELETE)) {

            preparedStatement.setInt(1, id);

            int rows = preparedStatement.executeUpdate();
            if (rows == 0) {
                throw new DataTidakDitemukanException("Lapangan", id);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menghapus data lapangan.", e);
        }
    }

    @Override
    public List<Lapangan> getAllLapangan() throws SirelaException {
        List<Lapangan> daftarLapangan = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(SQL_SELECT_ALL);
             ResultSet rs = preparedStatement.executeQuery()) {

            while (rs.next()) {
                daftarLapangan.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memuat daftar lapangan dari database.", e);
        }
        return daftarLapangan;
    }

    @Override
    public Lapangan getLapanganById(int id) throws SirelaException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(SQL_SELECT_BY_ID)) {

            preparedStatement.setInt(1, id);
            try (ResultSet rs = preparedStatement.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
            throw new DataTidakDitemukanException("Lapangan", id);
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mencari data lapangan.", e);
        }
    }

    @Override
    public List<Lapangan> getLapanganByJenis(JenisLapangan jenis) throws SirelaException {
        List<Lapangan> daftarLapangan = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(SQL_SELECT_BY_JENIS)) {

            preparedStatement.setString(1, jenis.name());
            try (ResultSet rs = preparedStatement.executeQuery()) {
                while (rs.next()) {
                    daftarLapangan.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menyaring daftar lapangan berdasarkan jenis.", e);
        }
        return daftarLapangan;
    }

    private Lapangan mapRow(ResultSet rs) throws SQLException {
        // Sesuaikan pemanggilan konstruktor/setter ini dengan konstruktor yang tersedia di Lapangan.java milikmu
        Lapangan lapangan = new Lapangan(
                rs.getString("nama"),
                JenisLapangan.valueOf(rs.getString("jenis")),
                rs.getInt("tarif_per_jam"),
                rs.getBoolean("aktif")
        );
        lapangan.setIdLapangan(rs.getInt("id_lapangan"));
        lapangan.setAktif(rs.getBoolean("aktif"));
        return lapangan;
    }
}