package tripin.view;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import tripin.controller.LaporanController;
import tripin.model.LaporanPemesanan;
import tripin.util.EksporCsv;

public class LaporanPanel extends javax.swing.JPanel {

    private LaporanController controller;

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{
                "Kode Pemesanan", "Tanggal Pesan", "Pelanggan",
                "Rute", "Tanggal Berangkat", "Daftar Kursi",
                "Jumlah Kursi", "Status Pembayaran",
                "Status Pemesanan", "Total Bayar"
            }, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public LaporanPanel() {
        initComponents();
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        tabel.setModel(model);
        tabel.setRowHeight(24);
        tabel.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        panelAtas = new javax.swing.JPanel();
        labelDari = new javax.swing.JLabel();
        tfDari = new javax.swing.JTextField();
        labelSampai = new javax.swing.JLabel();
        tfSampai = new javax.swing.JTextField();
        labelStatus = new javax.swing.JLabel();
        cbStatus = new javax.swing.JComboBox<>();
        scrollTabel = new javax.swing.JScrollPane();
        tabel = new javax.swing.JTable();
        panelBawah = new javax.swing.JPanel();
        btnCari = new javax.swing.JButton();
        btnEkspor = new javax.swing.JButton();

        setLayout(new java.awt.BorderLayout());

        panelAtas.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        labelDari.setText("Dari (yyyy-MM-dd):");
        panelAtas.add(labelDari);

        tfDari.setColumns(10);
        panelAtas.add(tfDari);

        labelSampai.setText("Sampai (yyyy-MM-dd):");
        panelAtas.add(labelSampai);

        tfSampai.setColumns(10);
        panelAtas.add(tfSampai);

        labelStatus.setText("Status Pembayaran:");
        panelAtas.add(labelStatus);

        cbStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Semua", "Lunas", "Belum Lunas" }));
        panelAtas.add(cbStatus);

        add(panelAtas, java.awt.BorderLayout.NORTH);

        scrollTabel.setViewportView(tabel);

        add(scrollTabel, java.awt.BorderLayout.CENTER);

        panelBawah.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));

        btnCari.setText("Tampilkan Laporan");
        btnCari.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCariActionPerformed(evt);
            }
        });
        panelBawah.add(btnCari);

        btnEkspor.setText("Ekspor CSV");
        btnEkspor.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEksporActionPerformed(evt);
            }
        });
        panelBawah.add(btnEkspor);

        add(panelBawah, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    private void btnCariActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCariActionPerformed
        cariLaporan();
    }//GEN-LAST:event_btnCariActionPerformed

    private void btnEksporActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEksporActionPerformed
        eksporCsv();
    }//GEN-LAST:event_btnEksporActionPerformed

    public void setController(LaporanController controller) {
        this.controller = controller;
    }

    private void cariLaporan() {
        try {
            LocalDate dari = LocalDate.parse(tfDari.getText().trim());
            LocalDate sampai = LocalDate.parse(tfSampai.getText().trim());
            controller.cari(dari, sampai, (String) cbStatus.getSelectedItem());
        } catch (java.time.format.DateTimeParseException e) {
            tampilkanKesalahan("Format tanggal harus yyyy-MM-dd. Contoh: 2026-12-17.");
        }
    }

    /** Menyimpan isi tabel yang sedang tampil ke berkas CSV pilihan pengguna. */
    private void eksporCsv() {
        if (model.getRowCount() == 0) {
            tampilkanKesalahan("Tidak ada data untuk diekspor. Tampilkan laporan dulu.");
            return;
        }

        JFileChooser pemilih = new JFileChooser();
        pemilih.setSelectedFile(new File("laporan-pemesanan.csv"));
        if (pemilih.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File pilihan = pemilih.getSelectedFile();
        if (!pilihan.getName().toLowerCase().endsWith(".csv")) {
            pilihan = new File(pilihan.getPath() + ".csv");
        }
        Path berkas = pilihan.toPath();
        if (Files.exists(berkas) && JOptionPane.showConfirmDialog(this,
                "File sudah ada. Timpa?", "Ekspor CSV",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }

        List<String> judul = new ArrayList<>();
        for (int k = 0; k < model.getColumnCount(); k++) {
            judul.add(model.getColumnName(k));
        }
        List<List<String>> isi = new ArrayList<>();
        for (int b = 0; b < model.getRowCount(); b++) {
            List<String> baris = new ArrayList<>();
            for (int k = 0; k < model.getColumnCount(); k++) {
                baris.add(String.valueOf(model.getValueAt(b, k)));
            }
            isi.add(baris);
        }

        try {
            EksporCsv.tulis(berkas, judul, isi);
            JOptionPane.showMessageDialog(this, "Berhasil disimpan di:\n" + berkas,
                    "Ekspor CSV", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException e) {
            tampilkanKesalahan("File gagal disimpan. Tutup file itu kalau sedang dibuka, lalu coba lagi.");
        }
    }

    public void tampilkanData(List<LaporanPemesanan> daftar) {
        model.setRowCount(0);
        for (LaporanPemesanan p : daftar) {
            model.addRow(new Object[]{
                p.getKodePemesanan(),
                p.getTanggalPemesanan(),
                p.getNamaPelanggan(),
                p.getRute(),
                p.getTanggalBerangkat(),
                p.getDaftarKursi(),
                p.getJumlahKursi(),
                p.getStatusPembayaran(),
                p.getStatusPemesanan(),
                String.format("Rp %,.0f", p.getTotalBayar())
            });
        }
    }

    public void tampilkanInfo(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Laporan", JOptionPane.INFORMATION_MESSAGE);
    }

    public void tampilkanKesalahan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Laporan", JOptionPane.ERROR_MESSAGE);
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCari;
    private javax.swing.JButton btnEkspor;
    private javax.swing.JComboBox<String> cbStatus;
    private javax.swing.JLabel labelDari;
    private javax.swing.JLabel labelSampai;
    private javax.swing.JLabel labelStatus;
    private javax.swing.JPanel panelAtas;
    private javax.swing.JPanel panelBawah;
    private javax.swing.JScrollPane scrollTabel;
    private javax.swing.JTable tabel;
    private javax.swing.JTextField tfDari;
    private javax.swing.JTextField tfSampai;
    // End of variables declaration//GEN-END:variables
}