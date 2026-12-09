package com.sirela.view.panel;

import com.sirela.controller.LapanganController;
import com.sirela.controller.PelangganController;
import com.sirela.controller.ReservasiController;
import com.sirela.exception.JadwalBentrokException;
import com.sirela.exception.SirelaException;
import com.sirela.model.Lapangan;
import com.sirela.model.Pelanggan;
import com.sirela.model.Reservasi;
import com.sirela.view.dialog.ReservasiDialog;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Panel daftar reservasi dan aksi perubahan status.
 */
public class ReservasiPanel extends JPanel {

    private static final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private final ReservasiController reservasiController;
    private final LapanganController lapanganController;
    private final PelangganController pelangganController;

    private final DefaultTableModel model;
    private final JTable tabel;
    private List<Reservasi> daftar = List.of();

    public ReservasiPanel(ReservasiController reservasiController,
                          LapanganController lapanganController,
                          PelangganController pelangganController) {
        this.reservasiController = reservasiController;
        this.lapanganController = lapanganController;
        this.pelangganController = pelangganController;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton tambah = new JButton("Tambah Reservasi");
        JButton konfirmasi = new JButton("Konfirmasi");
        JButton selesai = new JButton("Selesaikan");
        JButton batal = new JButton("Batalkan");
        JButton muat = new JButton("Muat Ulang");
        toolbar.add(tambah);
        toolbar.add(konfirmasi);
        toolbar.add(selesai);
        toolbar.add(batal);
        toolbar.add(muat);
        add(toolbar, BorderLayout.NORTH);

        model = new DefaultTableModel(
                new Object[]{"ID", "Tanggal", "Jam", "Lapangan", "Pelanggan",
                        "Jenis", "Status", "Biaya"}, 0) {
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

        tambah.addActionListener(e -> aksiTambah());
        konfirmasi.addActionListener(e -> aksiStatus("konfirmasi"));
        selesai.addActionListener(e -> aksiStatus("selesaikan"));
        batal.addActionListener(e -> aksiStatus("batalkan"));
        muat.addActionListener(e -> muatData());

        muatData();
    }

    private void muatData() {
        try {
            daftar = reservasiController.muatSemua();
            model.setRowCount(0);
            for (Reservasi reservasi : daftar) {
                model.addRow(new Object[]{
                        reservasi.getIdReservasi(),
                        reservasi.getTanggal().format(FORMAT_TANGGAL),
                        reservasi.getJamMulai() + "-" + reservasi.getJamSelesai(),
                        reservasi.getLapangan().getNama(),
                        reservasi.getPelanggan().getNama(),
                        reservasi.getJenisReservasi(),
                        reservasi.getStatus().getLabel(),
                        formatRupiah(reservasi.hitungTotalBiaya())
                });
            }
        } catch (SirelaException e) {
            tampilkanError("Gagal memuat reservasi", e);
        }
    }

    private void aksiTambah() {
        try {
            List<Pelanggan> pelanggan = pelangganController.muatSemua();
            List<Lapangan> lapangan = lapanganController.muatSemua();
            if (pelanggan.isEmpty() || lapangan.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Tambahkan data pelanggan dan lapangan terlebih dahulu.",
                        "Data belum lengkap", JOptionPane.WARNING_MESSAGE);
                return;
            }
            ReservasiDialog dialog = new ReservasiDialog(
                    (Frame) SwingUtilities.getWindowAncestor(this), pelanggan, lapangan);
            dialog.setVisible(true);
            Reservasi hasil = dialog.getHasil();
            if (hasil == null) {
                return;
            }
            reservasiController.buat(hasil);
            muatData();
        } catch (JadwalBentrokException e) {
            JOptionPane.showMessageDialog(this, e.getPesanPengguna(),
                    "Jadwal Bentrok", JOptionPane.WARNING_MESSAGE);
        } catch (SirelaException e) {
            tampilkanError("Gagal menyimpan reservasi", e);
        }
    }

    private void aksiStatus(String aksi) {
        Reservasi dipilih = ambilBarisTerpilih();
        if (dipilih == null) {
            return;
        }
        if (!"konfirmasi".equals(aksi)) {
            int jawab = JOptionPane.showConfirmDialog(this,
                    "Ubah status reservasi #" + dipilih.getIdReservasi()
                            + " menjadi " + labelAksi(aksi) + "?",
                    "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (jawab != JOptionPane.YES_OPTION) {
                return;
            }
        }
        try {
            switch (aksi) {
                case "konfirmasi" -> reservasiController.konfirmasi(dipilih.getIdReservasi());
                case "selesaikan" -> reservasiController.selesaikan(dipilih.getIdReservasi());
                case "batalkan" -> reservasiController.batalkan(dipilih.getIdReservasi());
                default -> throw new IllegalArgumentException("Aksi tidak dikenal: " + aksi);
            }
            muatData();
        } catch (SirelaException e) {
            tampilkanError("Gagal mengubah status reservasi", e);
        }
    }

    private static String labelAksi(String aksi) {
        return switch (aksi) {
            case "konfirmasi" -> "Dikonfirmasi";
            case "selesaikan" -> "Selesai";
            case "batalkan" -> "Dibatalkan";
            default -> aksi;
        };
    }

    private Reservasi ambilBarisTerpilih() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            JOptionPane.showMessageDialog(this, "Pilih reservasi terlebih dahulu.",
                    "Belum dipilih", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        int barisModel = tabel.convertRowIndexToModel(baris);
        int id = (int) model.getValueAt(barisModel, 0);
        for (Reservasi reservasi : daftar) {
            if (reservasi.getIdReservasi() == id) {
                return reservasi;
            }
        }
        return null;
    }

    private void tampilkanError(String judul, SirelaException e) {
        JOptionPane.showMessageDialog(this, e.getPesanPengguna(),
                judul, JOptionPane.ERROR_MESSAGE);
    }

    private static String formatRupiah(int nilai) {
        return String.format("Rp%,d", nilai).replace(',', '.');
    }
}
