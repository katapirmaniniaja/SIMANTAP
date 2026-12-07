package com.sirela.dao;

import com.sirela.exception.SirelaException;
import com.sirela.model.BlokirJadwal;

import java.time.LocalDate;
import java.util.List;

public interface BlokirJadwalDAO {
    void insertBlokirJadwal(BlokirJadwal blokirJadwal) throws SirelaException;

    void deleteBlokirJadwal(int id) throws SirelaException;

    List<BlokirJadwal> getAllBlokirJadwal() throws SirelaException;

    List<BlokirJadwal> getBlokirJadwalByTanggal(LocalDate tanggal) throws SirelaException;

    void updateBlokirJadwal(BlokirJadwal blokirJadwal) throws SirelaException;
}
