package com.sirela.model;

/**
 * Tipe pelanggan. Member mendapat potongan harga 10% pada setiap reservasi.
 */
public enum TipePelanggan {
    REGULER("Reguler"),
    MEMBER("Member");

    private final String label;

    TipePelanggan(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
