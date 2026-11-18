package com.simantap.model;

public enum Prioritas {
    RENDAH(1, "Rendah"),
    SEDANG(2, "Sedang"),
    TINGGI(3, "Tinggi");

    private final int bobot;
    private final String label;

    Prioritas(int bobot, String label) {
        this.bobot = bobot;
        this.label = label;
    }

    public int getBobot() {
        return bobot;
    }

    public String getLabel() {
        return label;
    }
}
