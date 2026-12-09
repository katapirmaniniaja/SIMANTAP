package com.sirela.view;

import com.sirela.controller.JadwalController;
import com.sirela.controller.LapanganController;
import com.sirela.controller.PelangganController;
import com.sirela.controller.ReservasiController;
import com.sirela.view.panel.JadwalPanel;
import com.sirela.view.panel.LapanganPanel;
import com.sirela.view.panel.PelangganPanel;
import com.sirela.view.panel.ReservasiPanel;

import javax.swing.*;
import java.awt.*;

/**
 * Jendela utama SIRELA. Satu instance controller dipakai bersama oleh panel
 * yang membutuhkannya agar semua tab memakai koneksi dan aturan yang sama.
 */
public class MainFrame extends JFrame {

    public MainFrame() {
        super("SIRELA - Sistem Informasi Reservasi Lapangan");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 600));
        setSize(1000, 650);
        setLocationRelativeTo(null);

        LapanganController lapanganController = new LapanganController();
        PelangganController pelangganController = new PelangganController();
        ReservasiController reservasiController = new ReservasiController();
        JadwalController jadwalController = new JadwalController();

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Lapangan", new LapanganPanel(lapanganController));
        tabs.addTab("Pelanggan", new PelangganPanel(pelangganController));
        tabs.addTab("Reservasi", new ReservasiPanel(
                reservasiController, lapanganController, pelangganController));
        tabs.addTab("Jadwal Harian", new JadwalPanel(
                jadwalController, lapanganController));
        add(tabs);
    }
}
