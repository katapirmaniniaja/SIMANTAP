package com.sirela.model;

/**
 * Siklus hidup sebuah reservasi.
 *
 * <pre>
 * MENUNGGU --konfirmasi--> DIKONFIRMASI --selesaikan--> SELESAI
 *    |                          |
 *    +-------batalkan-----------+---> DIBATALKAN
 * </pre>
 */
public enum StatusReservasi {
    MENUNGGU("Menunggu"),
    DIKONFIRMASI("Dikonfirmasi"),
    SELESAI("Selesai"),
    DIBATALKAN("Dibatalkan");

    private final String label;

    StatusReservasi(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
