package com.sirela.view.panel;

import com.sirela.controller.JadwalController;
import com.sirela.controller.LapanganController;
import com.sirela.exception.JadwalBentrokException;
import com.sirela.exception.SirelaException;
import com.sirela.exception.ValidasiReservasiException;
import com.sirela.model.BlokirJadwal;
import com.sirela.model.Jadwal;
import com.sirela.model.Lapangan;
import com.sirela.model.Reservasi;
import com.sirela.util.CsvExporter;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.io.File;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ExecutionException;

/**
 * Panel jadwal harian: reservasi aktif + blokir, dalam satu tabel terurut.
 * Ekspor CSV dijalankan di latar belakang memakai {@link SwingWorker}.
 */
public class JadwalPanel extends JPanel {

    private static final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private final JadwalController jadwalController;
    private final LapanganController lapanganController;

    private final DefaultTableModel model;
    private final JTable tabel;
    private final JSpinner spinnerTanggal;
    private final JButton tombolEkspor;
    private final JProgressBar progres;
    private List<Jadwal> daftar = List.of();

    public JadwalPanel(JadwalController jadwalController,
                       LapanganController lapanganController) {
        this.jadwalController = jadwalController;
        this.lapanganController = lapanganController;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        spinnerTanggal = new JSpinner(new SpinnerDateModel(
                keDate(LocalDate.now()), null, null, java.util.Calendar.DAY_OF_MONTH));
        spinnerTanggal.setEditor(new JSpinner.DateEditor(spinnerTanggal, "dd-MM-yyyy"));

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toolbar.add(new JLabel("Tanggal"));
        toolbar.add(spinnerTanggal);
        JButton tampilkan = new JButton("Tampilkan");
        JButton tambahBlokir = new JButton("Tambah Blokir");
        JButton hapusBlokir = new JButton("Hapus Blokir");
        tombolEkspor = new JButton("Ekspor CSV");
        toolbar.add(tampilkan);
        toolbar.add(tambahBlokir);
        toolbar.add(hapusBlokir);
        toolbar.add(tombolEkspor);
        add(toolbar, BorderLayout.NORTH);

        model = new DefaultTableModel(
                new Object[]{"Jam", "Lapangan", "Sumber", "Keterangan", "Status",
                        "Biaya"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabel = new JTable(model);
        tabel.setRowSorter(new TableRowSorter<>(model));
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setFillsViewportHeight(true);
        add(new JScrollPane(tabel), BorderLayout.CENTER);

        progres = new JProgressBar(0, 100);
        progres.setStringPainted(true);
        add(progres, BorderLayout.SOUTH);

        tampilkan.addActionListener(e -> muatData());
        spinnerTanggal.addChangeListener(e -> muatData());
        tambahBlokir.addActionListener(e -> aksiTambahBlokir());
        hapusBlokir.addActionListener(e -> aksiHapusBlokir());
        tombolEkspor.addActionListener(e -> eksporCsv());

        muatData();
    }

    private LocalDate tanggalTerpilih() {
        Date nilai = (Date) spinnerTanggal.getValue();
        return nilai.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private void muatData() {
        try {
            daftar = jadwalController.muatJadwal(tanggalTerpilih());
            model.setRowCount(0);
            for (Jadwal jadwal : daftar) {
                String sumber = jadwal.getSumber();
                String keterangan;
                String status;
                String biaya;
                if (jadwal instanceof Reservasi reservasi) {
                    keterangan = reservasi.getPelanggan().getNama();
                    status = reservasi.getStatus().getLabel();
                    biaya = formatRupiah(reservasi.hitungTotalBiaya());
                } else if (jadwal instanceof BlokirJadwal blokir) {
                    keterangan = blokir.getAlasan();
                    status = "Blokir";
                    biaya = "-";
                } else {
                    keterangan = "";
                    status = "";
                    biaya = "-";
                }
                model.addRow(new Object[]{
                        jadwal.getJamMulai() + "-" + jadwal.getJamSelesai(),
                        jadwal.getLapangan().getNama(),
                        sumber,
                        keterangan,
                        status,
                        biaya
                });
            }
        } catch (SirelaException e) {
            tampilkanError("Gagal memuat jadwal", e);
        }
    }

    private void aksiTambahBlokir() {
        try {
            List<Lapangan> lapangan = lapanganController.muatSemua();
            if (lapangan.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Tambahkan lapangan terlebih dahulu.",
                        "Data belum lengkap", JOptionPane.WARNING_MESSAGE);
                return;
            }
            JComboBox<Lapangan> pilihanLapangan = new JComboBox<>(
                    lapangan.toArray(new Lapangan[0]));
            JSpinner mulai = spinnerWaktu(LocalTime.of(8, 0));
            JSpinner selesai = spinnerWaktu(LocalTime.of(9, 0));
            JTextField alasan = new JTextField(18);

            JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
            form.add(new JLabel("Lapangan"));
            form.add(pilihanLapangan);
            form.add(new JLabel("Tanggal"));
            form.add(new JLabel(tanggalTerpilih().format(FORMAT_TANGGAL)));
            form.add(new JLabel("Jam mulai"));
            form.add(mulai);
            form.add(new JLabel("Jam selesai"));
            form.add(selesai);
            form.add(new JLabel("Alasan"));
            form.add(alasan);

            while (true) {
                int pilihan = JOptionPane.showConfirmDialog(this, form,
                        "Tambah Blokir Jadwal", JOptionPane.OK_CANCEL_OPTION,
                        JOptionPane.PLAIN_MESSAGE);
                if (pilihan != JOptionPane.OK_OPTION) {
                    return;
                }
                try {
                    BlokirJadwal blokir = new BlokirJadwal(
                            (Lapangan) pilihanLapangan.getSelectedItem(),
                            tanggalTerpilih(),
                            keWaktu((Date) mulai.getValue()),
                            keWaktu((Date) selesai.getValue()),
                            alasan.getText());
                    jadwalController.tambahBlokir(blokir);
                    muatData();
                    return;
                } catch (ValidasiReservasiException e) {
                    JOptionPane.showMessageDialog(this, e.getPesanPengguna(),
                            "Input salah", JOptionPane.ERROR_MESSAGE);
                } catch (JadwalBentrokException e) {
                    JOptionPane.showMessageDialog(this, e.getPesanPengguna(),
                            "Jadwal Bentrok", JOptionPane.WARNING_MESSAGE);
                    return;
                } catch (SirelaException e) {
                    tampilkanError("Gagal menyimpan blokir", e);
                    return;
                }
            }
        } catch (SirelaException e) {
            tampilkanError("Gagal memuat lapangan", e);
        }
    }

    private void aksiHapusBlokir() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            JOptionPane.showMessageDialog(this, "Pilih baris blokir terlebih dahulu.",
                    "Belum dipilih", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int barisModel = tabel.convertRowIndexToModel(baris);
        Jadwal dipilih = daftar.get(barisModel);
        if (!(dipilih instanceof BlokirJadwal blokir)) {
            JOptionPane.showMessageDialog(this,
                    "Baris yang dipilih bukan blokir jadwal.",
                    "Bukan blokir", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int jawab = JOptionPane.showConfirmDialog(this,
                "Hapus blokir \"" + blokir.getAlasan() + "\"?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (jawab != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            jadwalController.hapusBlokir(blokir.getIdBlokir());
            muatData();
        } catch (SirelaException e) {
            tampilkanError("Gagal menghapus blokir", e);
        }
    }

    private void eksporCsv() {
        if (daftar.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tidak ada jadwal untuk diekspor.",
                    "Data kosong", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("jadwal-"
                + tanggalTerpilih() + ".csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Path tujuan = chooser.getSelectedFile().toPath();
        List<Jadwal> snapshot = List.copyOf(daftar);

        tombolEkspor.setEnabled(false);
        progres.setMaximum(snapshot.size());
        progres.setValue(0);
        progres.setString("Mengekspor 0/" + snapshot.size());

        new SwingWorker<Void, Integer>() {
            @Override
            protected Void doInBackground() throws Exception {
                CsvExporter.tulis(snapshot, tujuan, nilai -> publish(nilai));
                return null;
            }

            @Override
            protected void process(List<Integer> bagian) {
                int terakhir = bagian.get(bagian.size() - 1);
                progres.setValue(terakhir);
                progres.setString("Mengekspor " + terakhir + "/" + snapshot.size());
            }

            @Override
            protected void done() {
                tombolEkspor.setEnabled(true);
                try {
                    get();
                    JOptionPane.showMessageDialog(JadwalPanel.this,
                            "Ekspor selesai:\n" + tujuan.toAbsolutePath(),
                            "Berhasil", JOptionPane.INFORMATION_MESSAGE);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    tampilkanError(new SirelaException("Ekspor dibatalkan.") {
                    });
                } catch (ExecutionException e) {
                    Throwable penyebab = e.getCause() == null ? e : e.getCause();
                    JOptionPane.showMessageDialog(JadwalPanel.this,
                            "Ekspor gagal: " + penyebab.getMessage(),
                            "Gagal mengekspor", JOptionPane.ERROR_MESSAGE);
                } finally {
                    progres.setValue(0);
                    progres.setString("");
                }
            }
        }.execute();
    }

    private JSpinner spinnerWaktu(LocalTime awal) {
        JSpinner spinner = new JSpinner(new SpinnerDateModel(
                keDate(awal), null, null, java.util.Calendar.MINUTE));
        spinner.setEditor(new JSpinner.DateEditor(spinner, "HH:mm"));
        return spinner;
    }

    private void tampilkanError(String judul, SirelaException e) {
        JOptionPane.showMessageDialog(this, e.getPesanPengguna(),
                judul, JOptionPane.ERROR_MESSAGE);
    }

    private void tampilkanError(SirelaException e) {
        tampilkanError("Terjadi kesalahan", e);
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

    private static LocalTime keWaktu(Date tanggal) {
        return tanggal.toInstant().atZone(ZoneId.systemDefault()).toLocalTime();
    }
}
