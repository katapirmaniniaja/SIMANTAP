package com.simantap.model;
import java.time.Duration;
import java.time.LocalDateTime;
public interface BatasWaktu {
    LocalDateTime getDeadline();
    Duration sisaWaktu();
    boolean isKedaluwarsa();
}
