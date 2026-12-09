package com.sirela.controller;

import com.sirela.dao.ReservasiDAO;
import com.sirela.dao.impl.ReservasiDAOImpl;
import com.sirela.exception.SirelaException;
import com.sirela.model.Reservasi;

import java.time.LocalDate;
import java.util.List;

/**
 * Penghubung antara panel reservasi dan DAO.
 *
 * <p>Pembuatan reservasi memakai {@link ReservasiDAO#buatReservasi(Reservasi)}
 * agar pengecekan bentrok dan insert berjalan dalam satu transaksi.</p>
 */
public class ReservasiController {

    private final ReservasiDAO reservasiDAO;

    public ReservasiController() {
        this(new ReservasiDAOImpl());
    }

    public ReservasiController(ReservasiDAO reservasiDAO) {
        this.reservasiDAO = reservasiDAO;
    }

    public List<Reservasi> muatSemua() throws SirelaException {
        return reservasiDAO.getAllReservasi();
    }

    public List<Reservasi> muatTanggal(LocalDate tanggal) throws SirelaException {
        return reservasiDAO.getReservasiByTanggal(tanggal);
    }

    public Reservasi cari(int id) throws SirelaException {
        return reservasiDAO.getReservasiById(id);
    }

    /**
     * Menyimpan reservasi baru. Bila slot bentrok, DAO melempar
     * {@code JadwalBentrokException} dan tidak ada data yang tersimpan.
     */
    public void buat(Reservasi reservasi) throws SirelaException {
        reservasiDAO.buatReservasi(reservasi);
    }

    public void konfirmasi(int id) throws SirelaException {
        Reservasi reservasi = reservasiDAO.getReservasiById(id);
        reservasi.konfirmasi();
        reservasiDAO.updateReservasi(reservasi);
    }

    public void selesaikan(int id) throws SirelaException {
        Reservasi reservasi = reservasiDAO.getReservasiById(id);
        reservasi.selesaikan();
        reservasiDAO.updateReservasi(reservasi);
    }

    public void batalkan(int id) throws SirelaException {
        Reservasi reservasi = reservasiDAO.getReservasiById(id);
        reservasi.batalkan();
        reservasiDAO.updateReservasi(reservasi);
    }
}
