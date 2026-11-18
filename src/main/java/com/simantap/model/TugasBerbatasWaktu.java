package com.simantap.model;

import com.simantap.exception.TugasKedaluwarsaException;
import com.simantap.exception.ValidasiTugasException;

import java.time.Duration;
import java.time.LocalDateTime;

public class TugasBerbatasWaktu extends Tugas implements BatasWaktu {
    private LocalDateTime deadline;
    private int estimasiMenit;

    public TugasBerbatasWaktu(String namaTugas, String deskripsi, Prioritas prioritas,
                              KategoriProduktivitas kategori, int estimasiMenit,
                              LocalDateTime deadline) throws ValidasiTugasException {
        super(namaTugas, deskripsi, prioritas, kategori);

        if (deadline == null) {
            throw new ValidasiTugasException("deadline",
                    "Tugas berbatas waktu wajib memiliki deadline.");
        }
        if (estimasiMenit < 0) {
            throw new ValidasiTugasException("estimasiMenit",
                    "Estimasi menit tidak boleh negatif.");
        }

        this.deadline = deadline;
        this.estimasiMenit = estimasiMenit;
    }

    @Override
    protected void validasiWaktuSelesai(LocalDateTime waktuSelesai)
            throws TugasKedaluwarsaException {
        if (waktuSelesai.isAfter(deadline)) {
            throw new TugasKedaluwarsaException(getJudul(), deadline, waktuSelesai);
        }
    }
    @Override 
    public int hitungPoinDasar() {
        int blokDurasi = Math.min(estimasiMenit / 30, 4);
        return 10 + (getPrioritas().getBobot() * 5) + (blokDurasi * 2);
    }
    @Override 
    public String getJenisTugas() {
        return "BERBATAS_WAKTU";
    }

    @Override 
    public LocalDateTime getBatasWaktuSnapshot() {
        return deadline;
    }

    @Override
    public LocalDateTime getDeadline() {
        return deadline;
    }

    @Override
    public Duration sisaWaktu() {
        return Duration.between(LocalDateTime.now(), deadline);
    }

    @Override
    public boolean isKedaluwarsa() {
        return LocalDateTime.now().isAfter(deadline);
    }
    
}
