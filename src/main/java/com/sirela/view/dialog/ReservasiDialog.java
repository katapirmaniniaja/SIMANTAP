package com.sirela.view.dialog;

import com.sirela.exception.ValidasiReservasiException;
import com.sirela.model.Lapangan;
import com.sirela.model.Pelanggan;
import com.sirela.model.Reservasi;
import com.sirela.model.ReservasiMember;
import com.sirela.model.ReservasiReguler;
import com.sirela.strategy.BiayaTurnamenStrategy;
import com.sirela.strategy.DiskonMemberStrategy;
import com.sirela.strategy.StrategiBiaya;
import com.sirela.strategy.TarifRegulerStrategy;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

/**
 * Dialog pembuatan reservasi baru dengan pratinjau biaya otomatis.
 */
public class ReservasiDialog extends JDialog {

    private final JComboBox<Pelanggan> pilihanPelanggan;
    private final JComboBox<Lapangan> pilihanLapangan;
    private final JSpinner spinnerTanggal;
    private final JSpinner spinnerMulai;
    private final JSpinner spinnerSelesai;
    private final JTextField catatan;
    private final JLabel labelBiaya;
    private Reservasi hasil;

    public ReservasiDialog(Frame pemilik, List<Pelanggan> pelanggan,
                           List<Lapangan> lapangan) {
        super(pemilik, "Tambah Reservasi", true);

        pilihanPelanggan = new JComboBox<>(pelanggan.toArray(new Pelanggan[0]));
        pilihanLapangan = new JComboBox<>(lapangan.toArray(new Lapangan[0]));
        spinnerTanggal = new JSpinner(new SpinnerDateModel(
                keDate(LocalDate.now().plusDays(1)), null, null, java.util.Calendar.DAY_OF_MONTH));
        spinnerTanggal.setEditor(new JSpinner.DateEditor(spinnerTanggal, "dd-MM-yyyy"));
        spinnerMulai = spinnerWaktu(LocalTime.of(8, 0));
        spinnerSelesai = spinnerWaktu(LocalTime.of(10, 0));
        catatan = new JTextField(20);
        labelBiaya = new JLabel("-");
        labelBiaya.setFont(labelBiaya.getFont().deriveFont(Font.BOLD, 14f));

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Pelanggan"));
        form.add(pilihanPelanggan);
        form.add(new JLabel("Lapangan"));
        form.add(pilihanLapangan);
        form.add(new JLabel("Tanggal"));
        form.add(spinnerTanggal);
        form.add(new JLabel("Jam mulai"));
        form.add(spinnerMulai);
        form.add(new JLabel("Jam selesai"));
        form.add(spinnerSelesai);
        form.add(new JLabel("Catatan"));
        form.add(catatan);
        form.add(new JLabel("Perkiraan biaya"));
        form.add(labelBiaya);

        JButton simulasi = new JButton("Simulasi Strategi Biaya");
        JButton simpan = new JButton("Simpan");
        JButton batal = new JButton("Batal");

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        tombol.add(simulasi);
        tombol.add(batal);
        tombol.add(simpan);

        setLayout(new BorderLayout(8, 8));
        add(form, BorderLayout.CENTER);
        add(tombol, BorderLayout.SOUTH);
        ((JComponent) getContentPane()).setBorder(
                BorderFactory.createEmptyBorder(10, 10, 10, 10));

        javax.swing.event.ChangeListener pembaru = e -> perbaruiBiaya();
        spinnerTanggal.addChangeListener(pembaru);
        spinnerMulai.addChangeListener(pembaru);
        spinnerSelesai.addChangeListener(pembaru);
        pilihanPelanggan.addActionListener(e -> perbaruiBiaya());
        pilihanLapangan.addActionListener(e -> perbaruiBiaya());

        simulasi.addActionListener(e -> tampilkanSimulasi());
        simpan.addActionListener(e -> simpan());
        batal.addActionListener(e -> {
            hasil = null;
            dispose();
        });
        getRootPane().setDefaultButton(simpan);

        perbaruiBiaya();
        pack();
        setMinimumSize(new Dimension(420, getHeight()));
        setLocationRelativeTo(pemilik);
    }

    private JSpinner spinnerWaktu(LocalTime awal) {
        JSpinner spinner = new JSpinner(new SpinnerDateModel(
                keDate(awal), null, null, java.util.Calendar.MINUTE));
        spinner.setEditor(new JSpinner.DateEditor(spinner, "HH:mm"));
        return spinner;
    }

    private void perbaruiBiaya() {
        try {
            Reservasi calon = bangunReservasi("");
            labelBiaya.setText(formatRupiah(calon.hitungTotalBiaya()));
            if (calon instanceof ReservasiMember) {
                labelBiaya.setToolTipText("Termasuk diskon member 10%");
            } else {
                labelBiaya.setToolTipText("Tarif reguler");
            }
        } catch (ValidasiReservasiException e) {
            labelBiaya.setText("-");
            labelBiaya.setToolTipText(e.getPesanPengguna());
        }
    }

    private void tampilkanSimulasi() {
        try {
            Reservasi calon = bangunReservasi("");
            StrategiBiaya[] strategi = {
                    new TarifRegulerStrategy(),
                    new DiskonMemberStrategy(),
                    new BiayaTurnamenStrategy()
            };
            StringBuilder pesan = new StringBuilder();
            for (StrategiBiaya s : strategi) {
                pesan.append(String.format("%-22s : %s%n",
                        s.getNama(), formatRupiah(s.hitungBiaya(calon))));
            }
            JOptionPane.showMessageDialog(this, pesan.toString(),
                    "Simulasi Biaya", JOptionPane.INFORMATION_MESSAGE);
        } catch (ValidasiReservasiException e) {
            JOptionPane.showMessageDialog(this, e.getPesanPengguna(),
                    "Input belum lengkap", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void simpan() {
        try {
            hasil = bangunReservasi(catatan.getText());
            dispose();
        } catch (ValidasiReservasiException e) {
            JOptionPane.showMessageDialog(this, e.getPesanPengguna(),
                    "Input salah", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Reservasi bangunReservasi(String catatanReservasi)
            throws ValidasiReservasiException {
        Pelanggan pelanggan = (Pelanggan) pilihanPelanggan.getSelectedItem();
        Lapangan lapangan = (Lapangan) pilihanLapangan.getSelectedItem();
        LocalDate tanggal = keTanggal((Date) spinnerTanggal.getValue());
        LocalTime mulai = keWaktu((Date) spinnerMulai.getValue());
        LocalTime selesai = keWaktu((Date) spinnerSelesai.getValue());

        if (pelanggan == null) {
            throw new ValidasiReservasiException("pelanggan",
                    "Belum ada pelanggan yang dipilih.");
        }
        if (lapangan == null) {
            throw new ValidasiReservasiException("lapangan",
                    "Belum ada lapangan yang dipilih.");
        }
        if (pelanggan.isMember()) {
            return new ReservasiMember(pelanggan, lapangan, tanggal,
                    mulai, selesai, catatanReservasi);
        }
        return new ReservasiReguler(pelanggan, lapangan, tanggal,
                mulai, selesai, catatanReservasi);
    }

    /**
     * @return reservasi yang akan disimpan, atau {@code null} bila dibatalkan
     */
    public Reservasi getHasil() {
        return hasil;
    }

    private static String formatRupiah(int nilai) {
        return String.format("Rp%,d", nilai).replace(',', '.');
    }

    private static Date keDate(LocalDate tanggal) {
        return Date.from(tanggal.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    private static Date keDate(LocalTime waktu) {
        return Date.from(waktu.atDate(LocalDate.now())
                .atZone(ZoneId.systemDefault()).toInstant());
    }

    private static LocalDate keTanggal(Date tanggal) {
        return tanggal.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private static LocalTime keWaktu(Date tanggal) {
        return tanggal.toInstant().atZone(ZoneId.systemDefault()).toLocalTime();
    }
}
