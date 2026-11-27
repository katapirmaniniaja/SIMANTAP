package com.sirela.exception;

/**
 * Dipakai ketika input reservasi tidak memenuhi aturan bisnis.
 */
public class ValidasiReservasiException extends SirelaException {
    private static final long serialVersionUID = 1L;

    private final String namaField;

    public ValidasiReservasiException(String namaField, String pesan) {
        super("Input " + namaField + " belum benar. " + pesan);
        this.namaField = namaField;
    }

    public String getNamaField() {
        return namaField;
    }
}
