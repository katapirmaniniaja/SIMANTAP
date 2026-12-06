package com.sirela.dao.impl;
import com.sirela.config.DatabaseConnection;
import com.sirela.dao.PelangganDAO;
import com.sirela.exception.DataTidakDitemukanException;
import com.sirela.exception.DatabaseException;
import com.sirela.exception.SirelaException;
import com.sirela.model.Pelanggan;
import com.sirela.model.TipePelanggan;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PelangganDAOImpl implements PelangganDAO {

    private static final String SQL_INSERT =
            "INSERT INTO pelanggan (nama, no_hp, email, tipe) VALUES (?, ?, ?, ?)";
    private static final String SQL_UPDATE =
            "UPDATE pelanggan SET nama = ?, no_hp = ?, email = ?, tipe = ? WHERE id_pelanggan = ?";
    private static final String SQL_DELETE =
            "DELETE FROM pelanggan WHERE id_pelanggan = ?";
    private static final String SQL_SELECT_ALL =
            "SELECT id_pelanggan, nama, no_hp, email, tipe FROM pelanggan ORDER BY id_pelanggan";
    private static final String SQL_SELECT_BY_ID =
            "SELECT id_pelanggan, nama, no_hp, email, tipe FROM pelanggan WHERE id_pelanggan = ?";
    private static final String SQL_SELECT_BY_TIPE =
            "SELECT id_pelanggan, nama, no_hp, email, tipe FROM pelanggan WHERE tipe = ? ORDER BY id_pelanggan";
    private static final String SQL_SEARCH_BY_NAMA =
            "SELECT id_pelanggan, nama, no_hp, email, tipe FROM pelanggan WHERE nama LIKE ? ORDER BY id_pelanggan";

    @Override
    public void insertPelanggan(Pelanggan pelanggan) throws SirelaException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {

            preparedStatement.setString(1, pelanggan.getNama());
            preparedStatement.setString(2, pelanggan.getNoHp());
            preparedStatement.setString(3, pelanggan.getEmail());
            preparedStatement.setString(4, pelanggan.getTipe().name());
            preparedStatement.executeUpdate();

            try (ResultSet generatedKeys = preparedStatement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    pelanggan.setIdPelanggan(generatedKeys.getInt(1));
                } else {
                    throw new DatabaseException("Gagal mendapatkan ID pelanggan yang dihasilkan.", null);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menambahkan pelanggan ke database.", e);
        }
    }

    @Override
    public void updatePelanggan(Pelanggan pelanggan) throws SirelaException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(SQL_UPDATE)) {

            preparedStatement.setString(1, pelanggan.getNama());
            preparedStatement.setString(2, pelanggan.getNoHp());
            preparedStatement.setString(3, pelanggan.getEmail());
            preparedStatement.setString(4, pelanggan.getTipe().name());
            preparedStatement.setInt(5, pelanggan.getIdPelanggan());

            int rows = preparedStatement.executeUpdate();
            if (rows == 0) {
                throw new DataTidakDitemukanException("Pelanggan", pelanggan.getIdPelanggan());
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memperbarui data pelanggan.", e);
        }
    }

    @Override
    public void deletePelanggan(int id) throws SirelaException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(SQL_DELETE)) {

            preparedStatement.setInt(1, id);

            int rows = preparedStatement.executeUpdate();
            if (rows == 0) {
                throw new DataTidakDitemukanException("Pelanggan", id);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menghapus data pelanggan.", e);
        }
    }

    @Override
    public List<Pelanggan> getAllPelanggan() throws SirelaException {
        List<Pelanggan> daftarPelanggan = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(SQL_SELECT_ALL);
             ResultSet rs = preparedStatement.executeQuery()) {

            while (rs.next()) {
                daftarPelanggan.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memuat daftar pelanggan dari database.", e);
        }
        return daftarPelanggan;
    }

    @Override
    public Pelanggan getPelangganById(int id) throws SirelaException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(SQL_SELECT_BY_ID)) {

            preparedStatement.setInt(1, id);
            try (ResultSet rs = preparedStatement.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
            throw new DataTidakDitemukanException("Pelanggan", id);
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mencari data pelanggan.", e);
        }
    }

    @Override
    public List<Pelanggan> getPelangganByTipe(TipePelanggan tipe) throws SirelaException {
        List<Pelanggan> daftarPelanggan = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(SQL_SELECT_BY_TIPE)) {

            preparedStatement.setString(1, tipe.name());
            try (ResultSet rs = preparedStatement.executeQuery()) {
                while (rs.next()) {
                    daftarPelanggan.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menyaring daftar pelanggan berdasarkan tipe.", e);
        }
        return daftarPelanggan;
    }

    @Override
    public List<Pelanggan> searchPelangganByNama(String keyword) throws SirelaException {
        List<Pelanggan> daftarPelanggan = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(SQL_SEARCH_BY_NAMA)) {

            preparedStatement.setString(1, "%" + keyword + "%");
            try (ResultSet rs = preparedStatement.executeQuery()) {
                while (rs.next()) {
                    daftarPelanggan.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mencari pelanggan berdasarkan nama.", e);
        }
        return daftarPelanggan;
    }

    private Pelanggan mapRow(ResultSet rs) throws SQLException {
        return new Pelanggan(
                rs.getInt("id_pelanggan"),
                rs.getString("nama"),
                rs.getString("no_hp"),
                rs.getString("email"),
                TipePelanggan.valueOf(rs.getString("tipe"))
        );
    }
}
