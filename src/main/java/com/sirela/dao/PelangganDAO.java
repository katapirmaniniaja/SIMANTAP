package com.sirela.dao;

import com.sirela.exception.SirelaException;
import com.sirela.model.Pelanggan;
import com.sirela.model.TipePelanggan;

import java.util.List;

public interface PelangganDAO {
    void insertPelanggan(Pelanggan pelanggan) throws SirelaException;

    void updatePelanggan(Pelanggan pelanggan) throws SirelaException;

    void deletePelanggan(int id) throws SirelaException;

    List<Pelanggan> getAllPelanggan() throws SirelaException;

    Pelanggan getPelangganById(int id) throws SirelaException;

    List<Pelanggan> getPelangganByTipe(TipePelanggan tipe) throws SirelaException;

    List<Pelanggan> searchPelangganByNama(String keyword) throws SirelaException;
}
