package com.sirela.controller;

import com.sirela.dao.BlokirJadwalDAO;
import com.sirela.dao.ReservasiDAO;
import com.sirela.dao.impl.BlokirJadwalDAOImpl;
import com.sirela.dao.impl.ReservasiDAOImpl;
import com.sirela.exception.SirelaException;
import com.sirela.model.BlokirJadwal;
import com.sirela.model.Jadwal;
import com.sirela.model.Reservasi;
import com.sirela.util.JadwalCollections;

import java.time.LocalDate;
import java.util.List;

/**
 * Menyatukan reservasi dan blokir jadwal untuk panel jadwal harian.
 */
public class JadwalController {

    private final ReservasiDAO reservasiDAO;
    private final BlokirJadwalDAO blokirJadwalDAO;

    public JadwalController() {
        this(new ReservasiDAOImpl(), new BlokirJadwalDAOImpl());
    }

    public JadwalController(ReservasiDAO reservasiDAO,
                            BlokirJadwalDAO blokirJadwalDAO) {
        this.reservasiDAO = reservasiDAO;
        this.blokirJadwalDAO = blokirJadwalDAO;
    }

    /**
     * Jadwal aktif pada satu tanggal: reservasi yang tidak dibatalkan digabung
     * dengan blokir, lalu diurutkan berdasarkan jam mulai.
     */
    public List<Jadwal> muatJadwal(LocalDate tanggal) throws SirelaException {
        List<Reservasi> reservasi = reservasiDAO.getReservasiByTanggal(tanggal);
        List<BlokirJadwal> blokir = blokirJadwalDAO.getBlokirJadwalByTanggal(tanggal);
        List<Jadwal> aktif = JadwalCollections.jadwalAktif(reservasi, blokir);
        return JadwalCollections.urutkanJadwal(aktif);
    }

    /**
     * Menambah blokir baru. Slot yang beririsan dengan reservasi aktif atau
     * blokir lain ditolak agar jadwal tidak pernah punya dua pemilik.
     *
     * <p>Pemeriksaan dilakukan di controller sebelum insert. Untuk aplikasi
     * admin tunggal ini memadai; bila kelak dipakai banyak admin, pemeriksaan
     * perlu dipindahkan ke transaksi DAO dengan penguncian baris.</p>
     */
    public void tambahBlokir(BlokirJadwal blokir) throws SirelaException {
        List<Jadwal> jadwalAktif = muatJadwal(blokir.getTanggal());
        JadwalCollections.cekTidakBentrok(blokir, jadwalAktif);
        blokirJadwalDAO.insertBlokirJadwal(blokir);
    }

    public void hapusBlokir(int idBlokir) throws SirelaException {
        blokirJadwalDAO.deleteBlokirJadwal(idBlokir);
    }
}
