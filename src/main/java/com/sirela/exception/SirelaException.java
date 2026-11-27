package com.sirela.exception;

import java.io.Serializable;

/**
 * Induk seluruh exception aplikasi SIRELA.
 *
 * <p>Semua turunan menyimpan pesan yang aman ditampilkan langsung ke pengguna
 * melalui {@link #getPesanPengguna()}.</p>
 */
public abstract class SirelaException extends Exception implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String pesanPengguna;

    protected SirelaException(String pesanPengguna) {
        super(pesanPengguna);
        this.pesanPengguna = pesanPengguna;
    }

    public final String getPesanPengguna() {
        return pesanPengguna;
    }
}
