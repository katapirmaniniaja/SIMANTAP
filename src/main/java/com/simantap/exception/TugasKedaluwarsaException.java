package com.simantap.exception;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// 1. Memperbaiki typo pada nama kelas (hilangkan 'a' yang berlebih)
public class TugasKedaluwarsaException extends SimantapException {

    private static final long serialVersionUID = 1L;

    private LocalDateTime deadline;
    private LocalDateTime waktuSelesai;

    public TugasKedaluwarsaException(String judul, LocalDateTime deadline, LocalDateTime waktuSelesai) {
        super(String.format("Gagal menyelesaikan: '%s'. Tugas ini sudah kedaluwarsa! (Tenggat: %s, Waktu Selesai: %s)", 
              judul, 
              formatWaktu(deadline), 
              formatWaktu(waktuSelesai)));
              
        // 2. Mengisi nilai atribut agar tidak null
        this.deadline = deadline;
        this.waktuSelesai = waktuSelesai;
    }

    public TugasKedaluwarsaException(String message) {
        super(message);
    }

    // 3. Menambahkan method pembantu yang sebelumnya terlupakan
    private static String formatWaktu(LocalDateTime waktu) {
        if (waktu == null) return "Tidak diketahui";
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");
        return waktu.format(formatter);
    }

    // (Opsional) Menambahkan getter jika sewaktu-waktu kelas lain butuh data waktunya
    public LocalDateTime getDeadline() {
        return deadline;
    }

    public LocalDateTime getWaktuSelesai() {
        return waktuSelesai;
    }
}