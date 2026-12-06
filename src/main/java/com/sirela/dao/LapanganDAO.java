package com.sirela.dao;
import com.sirela.model.Lapangan;
import com.sirela.model.JenisLapangan;
import com.sirela.exception.SirelaException;
import java.util.List;

public interface LapanganDAO {
    void insertLapangan(Lapangan lapangan) throws SirelaException;
    void updateLapangan(Lapangan lapangan) throws SirelaException;
    void deleteLapangan(int id) throws SirelaException;
    List<Lapangan> getAllLapangan() throws SirelaException;
    Lapangan getLapanganById(int id) throws SirelaException;
    List<Lapangan> getLapanganByJenis(JenisLapangan jenis) throws SirelaException;
    
}
