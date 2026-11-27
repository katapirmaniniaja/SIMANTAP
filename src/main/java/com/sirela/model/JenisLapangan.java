package com.sirela.model;

/**
 * Jenis permukaan lapangan futsal.
 */
public enum JenisLapangan {
    SINTETIS("Sintetis"),
    RUMPUT("Rumput"),
    VINYL("Vinyl");

    private final String label;

    JenisLapangan(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
