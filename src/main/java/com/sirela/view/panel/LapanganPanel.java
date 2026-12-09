package com.sirela.view.panel;

import com.sirela.controller.LapanganController;
import com.sirela.exception.SirelaException;
import com.sirela.model.JenisLapangan;
import com.sirela.model.Lapangan;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.List;

/**
 * Panel CRUD lapangan. Seluruh akses database lewat {@link LapanganController}.
 */
public class LapanganPanel extends JPanel {

    private final LapanganController controller;
    private final DefaultTableModel model;
    private final JTable tabel;
    private List<Lapangan> daftar = List.of();

    public LapanganPanel(LapanganController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton tambah = new JButton("Tambah");
        JButton ubah = new JButton("Ubah");
        JButton hapus = new JButton("Hapus");
        JButton muat = new JButton("Muat Ulang");
        toolbar.add(tambah);
        toolbar.add(ubah);
        toolbar.add(hapus);
        toolbar.add(muat);
        add(toolbar, BorderLayout.NORTH);

        model = new DefaultTableModel(
                new Object[]{"ID", "Nama", "Jenis", "Tarif/Jam", "Aktif"}, 0) {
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
        ubah.addActionListener(e -> aksiUbah());
        hapus.addActionListener(e -> aksiHapus());
        muat.addActionListener(e -> muatData());

        muatData();
    }

    private void muatData() {
        try {
            daftar = controller.muatSemua();
            model.setRowCount(0);
            for (Lapangan lapangan : daftar) {
                model.addRow(new Object[]{
                        lapangan.getIdLapangan(),
                        lapangan.getNama(),
                        lapangan.getJenis().getLabel(),
                        lapangan.getTarifPerJam(),
                        lapangan.isAktif() ? "Ya" : "Tidak"
                });
            }
        } catch (SirelaException e) {
            tampilkanError("Gagal memuat lapangan", e);
        }
    }

    private void aksiTambah() {
        Lapangan baru = tampilkanForm(null);
        if (baru == null) {
            return;
        }
        try {
            controller.simpan(baru);
            muatData();
        } catch (SirelaException e) {
            tampilkanError("Gagal menyimpan lapangan", e);
        }
    }

    private void aksiUbah() {
        Lapangan dipilih = ambilBarisTerpilih();
        if (dipilih == null) {
            return;
        }
        Lapangan hasil = tampilkanForm(dipilih);
        if (hasil == null) {
            return;
        }
        try {
            controller.perbarui(hasil);
            muatData();
        } catch (SirelaException e) {
            tampilkanError("Gagal memperbarui lapangan", e);
        }
    }

    private void aksiHapus() {
        Lapangan dipilih = ambilBarisTerpilih();
        if (dipilih == null) {
            return;
        }
        int jawab = JOptionPane.showConfirmDialog(this,
                "Hapus lapangan \"" + dipilih.getNama() + "\"?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (jawab != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            controller.hapus(dipilih.getIdLapangan());
            muatData();
        } catch (SirelaException e) {
            tampilkanError("Gagal menghapus lapangan", e);
        }
    }

    private Lapangan ambilBarisTerpilih() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            JOptionPane.showMessageDialog(this, "Pilih lapangan terlebih dahulu.",
                    "Belum dipilih", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        int barisModel = tabel.convertRowIndexToModel(baris);
        int id = (int) model.getValueAt(barisModel, 0);
        for (Lapangan lapangan : daftar) {
            if (lapangan.getIdLapangan() == id) {
                return lapangan;
            }
        }
        return null;
    }

    private Lapangan tampilkanForm(Lapangan awal) {
        JTextField nama = new JTextField(awal == null ? "" : awal.getNama(), 18);
        JComboBox<JenisLapangan> jenis = new JComboBox<>(JenisLapangan.values());
        jenis.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean selected, boolean focus) {
                Component komponen = super.getListCellRendererComponent(
                        list, value, index, selected, focus);
                if (value instanceof JenisLapangan j) {
                    setText(j.getLabel());
                }
                return komponen;
            }
        });
        if (awal != null) {
            jenis.setSelectedItem(awal.getJenis());
        }
        JTextField tarif = new JTextField(
                awal == null ? "" : String.valueOf(awal.getTarifPerJam()), 10);
        JCheckBox aktif = new JCheckBox("Aktif", awal == null || awal.isAktif());

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Nama"));
        form.add(nama);
        form.add(new JLabel("Jenis"));
        form.add(jenis);
        form.add(new JLabel("Tarif per jam"));
        form.add(tarif);
        form.add(new JLabel("Status"));
        form.add(aktif);

        String judul = awal == null ? "Tambah Lapangan" : "Ubah Lapangan";
        while (true) {
            int pilihan = JOptionPane.showConfirmDialog(this, form, judul,
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (pilihan != JOptionPane.OK_OPTION) {
                return null;
            }
            try {
                int nilaiTarif = Integer.parseInt(tarif.getText().trim());
                Lapangan hasil = new Lapangan(nama.getText(),
                        (JenisLapangan) jenis.getSelectedItem(), nilaiTarif,
                        aktif.isSelected());
                if (awal != null) {
                    hasil.setIdLapangan(awal.getIdLapangan());
                }
                return hasil;
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Tarif harus berupa angka bulat.",
                        "Input salah", JOptionPane.ERROR_MESSAGE);
            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(),
                        "Input salah", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void tampilkanError(String judul, SirelaException e) {
        JOptionPane.showMessageDialog(this, e.getPesanPengguna(),
                judul, JOptionPane.ERROR_MESSAGE);
    }
}
