package com.sirela.dao;

import com.sirela.exception.SirelaException;
import com.sirela.model.Reservasi;
import com.sirela.model.StatusReservasi;

import java.time.LocalDate;
import java.util.List;

public interface ReservasiDAO {
    void insertReservasi(Reservasi reservasi) throws SirelaException;

    void updateReservasi(Reservasi reservasi) throws SirelaException;

    List<Reservasi> getAllReservasi() throws SirelaException;

    Reservasi getReservasiById(int id) throws SirelaException;

    List<Reservasi> getReservasiByTanggal(LocalDate tanggal) throws SirelaException;

    List<Reservasi> getReservasiByPelanggan(int idPelanggan) throws SirelaException;
    void buatReservasi(Reservasi reservasi) throws SirelaException;
    List<Reservasi> getReservasiByLapangan(int idLapangan) throws SirelaException;
    List<Reservasi> getReservasiByStatus(StatusReservasi status) throws SirelaException;
}
