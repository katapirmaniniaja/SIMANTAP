package com.simantap.model;

public enum StatusTugas {
    BELUM_SELESAI("Belum Selesai"),
    SELESAI("Selesai");

    private final String label;
    
    StatusTugas(String label) {
        this.label = label;
    }
    
    public String getLabel() {
        return label;
    }
}
