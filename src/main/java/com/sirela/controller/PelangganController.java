package com.sirela.controller;

import com.sirela.dao.PelangganDAO;
import com.sirela.dao.impl.PelangganDAOImpl;
import com.sirela.exception.SirelaException;
import com.sirela.model.Pelanggan;

import java.util.List;

/**
 * Penghubung antara panel pelanggan dan DAO.
 */
public class PelangganController {

    private final PelangganDAO pelangganDAO;

    public PelangganController() {
        this(new PelangganDAOImpl());
    }

    public PelangganController(PelangganDAO pelangganDAO) {
        this.pelangganDAO = pelangganDAO;
    }

    public List<Pelanggan> muatSemua() throws SirelaException {
        return pelangganDAO.getAllPelanggan();
    }

    public List<Pelanggan> cariNama(String kataKunci) throws SirelaException {
        return pelangganDAO.searchPelangganByNama(kataKunci);
    }

    public void simpan(Pelanggan pelanggan) throws SirelaException {
        pelangganDAO.insertPelanggan(pelanggan);
    }

    public void perbarui(Pelanggan pelanggan) throws SirelaException {
        pelangganDAO.updatePelanggan(pelanggan);
    }

    public void hapus(int idPelanggan) throws SirelaException {
        pelangganDAO.deletePelanggan(idPelanggan);
    }
}
