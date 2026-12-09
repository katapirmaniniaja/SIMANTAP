package com.sirela.strategy;

import com.sirela.model.Reservasi;

/**
 * Strategy Pattern untuk perhitungan biaya reservasi.
 *
 * <p>Alasan pemisahan: aturan harga (reguler, diskon member, biaya turnamen)
 * berubah lebih sering daripada data reservasi. Dengan pola ini, aturan baru
 * dapat ditambahkan sebagai kelas baru tanpa menyentuh kelas {@link Reservasi}.
 * Dua skenario nyata: (1) pelanggan member mendapat diskon 10%, (2) penyelenggara
 * turnamen dikenai biaya tambahan 15% untuk wasit dan penataan lapangan.</p>
 */
public interface StrategiBiaya {

    /**
     * Menghitung total biaya untuk satu reservasi.
     *
     * @param reservasi reservasi yang sudah valid
     * @return total biaya dalam rupiah
     */
    int hitungBiaya(Reservasi reservasi);

    /**
     * Nama strategi untuk ditampilkan di antarmuka.
     */
    String getNama();
}
