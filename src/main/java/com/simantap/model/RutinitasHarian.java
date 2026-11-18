package com.simantap.model;

import com.simantap.exception.ValidasiTugasException;

public class RutinitasHarian extends Tugas {
    private int durasiMenit;
    private int targetPerHari;

    public RutinitasHarian(String namaTugas, String deskripsi, Prioritas prioritas,
                           int durasiMenit, int targetPerHari,
                           KategoriProduktivitas kategori) throws ValidasiTugasException {
        super(namaTugas, deskripsi, prioritas, kategori);

        if (durasiMenit <= 0) {
            throw new ValidasiTugasException("durasiMenit",
                    "Durasi rutinitas harus lebih dari 0 menit.");
        }
        if (targetPerHari <= 0) {
            throw new ValidasiTugasException("targetPerHari",
                    "Target per hari minimal 1 kali.");
        }

        this.durasiMenit = durasiMenit;
        this.targetPerHari = targetPerHari;
    }

    @Override
    public int hitungPoinDasar() {
        int blokDurasi = Math.min(durasiMenit / 30, 4);
        return 10 + (blokDurasi * 2) + (targetPerHari * 3);
    }

    @Override
    public String getJenisTugas() {
        return "RUTINITAS_HARIAN";
    }

    public int getDurasiMenit() {
        return durasiMenit;
    }

    public int getTargetPerHari() {
        return targetPerHari;
    }
}
