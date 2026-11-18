package com.simantap.exception;

public class ValidasiTugasException extends SimantapException {
    private static final long serialVersionUID = 1L;

    private final String namaField;

    public ValidasiTugasException(String namaField, String pesan) {
        super("Input " + namaField + " belum benar. " + pesan);
        this.namaField = namaField;
    }
    public String getNamaField(){
        return namaField;
    }
}
