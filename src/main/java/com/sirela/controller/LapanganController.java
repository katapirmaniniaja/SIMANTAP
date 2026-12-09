package com.sirela.controller;

import com.sirela.dao.LapanganDAO;
import com.sirela.dao.impl.LapanganDAOImpl;
import com.sirela.exception.SirelaException;
import com.sirela.model.Lapangan;

import java.util.List;

/**
 * Penghubung antara panel lapangan dan DAO. Panel tidak pernah menyentuh SQL.
 */
public class LapanganController {

    private final LapanganDAO lapanganDAO;

    public LapanganController() {
        this(new LapanganDAOImpl());
    }

    public LapanganController(LapanganDAO lapanganDAO) {
        this.lapanganDAO = lapanganDAO;
    }

    public List<Lapangan> muatSemua() throws SirelaException {
        return lapanganDAO.getAllLapangan();
    }

    public void simpan(Lapangan lapangan) throws SirelaException {
        lapanganDAO.insertLapangan(lapangan);
    }

    public void perbarui(Lapangan lapangan) throws SirelaException {
        lapanganDAO.updateLapangan(lapangan);
    }

    public void hapus(int idLapangan) throws SirelaException {
        lapanganDAO.deleteLapangan(idLapangan);
    }
}
