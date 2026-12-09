package com.sirela.view.panel;

import com.sirela.controller.PelangganController;
import com.sirela.exception.SirelaException;
import com.sirela.model.Pelanggan;
import com.sirela.model.TipePelanggan;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.List;

/**
 * Panel CRUD pelanggan.
 */
public class PelangganPanel extends JPanel {

    private final PelangganController controller;
    private final DefaultTableModel model;
    private final JTable tabel;
    private List<Pelanggan> daftar = List.of();

    public PelangganPanel(PelangganController controller) {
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
                new Object[]{"ID", "Nama", "No. HP", "Email", "Tipe"}, 0) {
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
            for (Pelanggan pelanggan : daftar) {
                model.addRow(new Object[]{
                        pelanggan.getIdPelanggan(),
                        pelanggan.getNama(),
                        pelanggan.getNoHp(),
                        pelanggan.getEmail(),
                        pelanggan.getTipe().getLabel()
                });
            }
        } catch (SirelaException e) {
            tampilkanError("Gagal memuat pelanggan", e);
        }
    }

    private void aksiTambah() {
        Pelanggan baru = tampilkanForm(null);
        if (baru == null) {
            return;
        }
        try {
            controller.simpan(baru);
            muatData();
        } catch (SirelaException e) {
            tampilkanError("Gagal menyimpan pelanggan", e);
        }
    }

    private void aksiUbah() {
        Pelanggan dipilih = ambilBarisTerpilih();
        if (dipilih == null) {
            return;
        }
        Pelanggan hasil = tampilkanForm(dipilih);
        if (hasil == null) {
            return;
        }
        try {
            controller.perbarui(hasil);
            muatData();
        } catch (SirelaException e) {
            tampilkanError("Gagal memperbarui pelanggan", e);
        }
    }

    private void aksiHapus() {
        Pelanggan dipilih = ambilBarisTerpilih();
        if (dipilih == null) {
            return;
        }
        int jawab = JOptionPane.showConfirmDialog(this,
                "Hapus pelanggan \"" + dipilih.getNama() + "\"?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (jawab != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            controller.hapus(dipilih.getIdPelanggan());
            muatData();
        } catch (SirelaException e) {
            tampilkanError("Gagal menghapus pelanggan", e);
        }
    }

    private Pelanggan ambilBarisTerpilih() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            JOptionPane.showMessageDialog(this, "Pilih pelanggan terlebih dahulu.",
                    "Belum dipilih", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        int barisModel = tabel.convertRowIndexToModel(baris);
        int id = (int) model.getValueAt(barisModel, 0);
        for (Pelanggan pelanggan : daftar) {
            if (pelanggan.getIdPelanggan() == id) {
                return pelanggan;
            }
        }
        return null;
    }

    private Pelanggan tampilkanForm(Pelanggan awal) {
        JTextField nama = new JTextField(awal == null ? "" : awal.getNama(), 18);
        JTextField noHp = new JTextField(awal == null ? "" : awal.getNoHp(), 18);
        JTextField email = new JTextField(awal == null ? "" : awal.getEmail(), 18);
        JComboBox<TipePelanggan> tipe = new JComboBox<>(TipePelanggan.values());
        tipe.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean selected, boolean focus) {
                Component komponen = super.getListCellRendererComponent(
                        list, value, index, selected, focus);
                if (value instanceof TipePelanggan t) {
                    setText(t.getLabel());
                }
                return komponen;
            }
        });
        if (awal != null) {
            tipe.setSelectedItem(awal.getTipe());
        }

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Nama"));
        form.add(nama);
        form.add(new JLabel("No. HP"));
        form.add(noHp);
        form.add(new JLabel("Email (opsional)"));
        form.add(email);
        form.add(new JLabel("Tipe"));
        form.add(tipe);

        String judul = awal == null ? "Tambah Pelanggan" : "Ubah Pelanggan";
        while (true) {
            int pilihan = JOptionPane.showConfirmDialog(this, form, judul,
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (pilihan != JOptionPane.OK_OPTION) {
                return null;
            }
            try {
                Pelanggan hasil = new Pelanggan(nama.getText(), noHp.getText(),
                        email.getText(), (TipePelanggan) tipe.getSelectedItem());
                if (awal != null) {
                    hasil.setIdPelanggan(awal.getIdPelanggan());
                }
                return hasil;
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
