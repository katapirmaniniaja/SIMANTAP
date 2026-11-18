package com.simantap.model;

/**
 * Status ketepatan penyelesaian sebuah tugas terhadap deadline-nya.
 */
public enum StatusKetepatan {
    TEPAT_WAKTU("Tepat Waktu"),
    TERLAMBAT("Terlambat"),
    TANPA_DEADLINE("Tanpa Deadline");

    private final String label;

    StatusKetepatan(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
