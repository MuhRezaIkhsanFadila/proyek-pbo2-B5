package tripin.view;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import tripin.controller.PendapatanController;
import tripin.model.LaporanPendapatan;

/**
 * Halaman laporan pendapatan per rute (JPanel Form NetBeans). Hanya pemesanan Lunas dan Aktif
 * yang dihitung; perhitungannya dikerjakan query GROUP BY di LaporanDAOJdbc.
 */
public class PendapatanPanel extends javax.swing.JPanel {

    private PendapatanController controller;

    public PendapatanPanel() {
        initComponents();
        setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));
        tabel.setRowHeight(24);
        // Periode awal: bulan berjalan, sekaligus contoh format tanggal.
        LocalDate hariIni = LocalDate.now();
        tfDari.setText(hariIni.withDayOfMonth(1).toString());
        tfSampai.setText(hariIni.withDayOfMonth(hariIni.lengthOfMonth()).toString());
    }

    public void setController(PendapatanController controller) {
        this.controller = controller;
    }

    public void tampilkanData(List<LaporanPendapatan> daftar) {
        DefaultTableModel model = (DefaultTableModel) tabel.getModel();
        model.setRowCount(0);
        double total = 0;
        for (LaporanPendapatan p : daftar) {
            model.addRow(new Object[]{p.getRute(), p.getJumlahPemesanan(), p.getJumlahKursi(),
                String.format("Rp %,.0f", p.getTotalPendapatan())});
            total += p.getTotalPendapatan();
        }
        lblTotal.setText("Total pendapatan: " + String.format("Rp %,.0f", total));
    }

    public void tampilkanInfo(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Laporan Pendapatan", JOptionPane.INFORMATION_MESSAGE);
    }

    public void tampilkanKesalahan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Laporan Pendapatan", JOptionPane.ERROR_MESSAGE);
    }

    /** Dibuat oleh GUI Builder: jangan ubah isi blok ini secara manual, ubah lewat Design view. */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        panelAtas = new javax.swing.JPanel();
        labelDari = new javax.swing.JLabel();
        tfDari = new javax.swing.JTextField();
        labelSampai = new javax.swing.JLabel();
        tfSampai = new javax.swing.JTextField();
        scrollTabel = new javax.swing.JScrollPane();
        tabel = new javax.swing.JTable();
        panelBawah = new javax.swing.JPanel();
        lblTotal = new javax.swing.JLabel();
        btnCari = new javax.swing.JButton();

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

        add(panelAtas, java.awt.BorderLayout.NORTH);

        tabel.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Rute", "Jumlah Pemesanan", "Jumlah Kursi", "Total Pendapatan"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrollTabel.setViewportView(tabel);

        add(scrollTabel, java.awt.BorderLayout.CENTER);

        panelBawah.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));

        lblTotal.setText("Total pendapatan: Rp 0");
        panelBawah.add(lblTotal);

        btnCari.setText("Tampilkan Laporan");
        btnCari.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCariActionPerformed(evt);
            }
        });
        panelBawah.add(btnCari);

        add(panelBawah, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    private void btnCariActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCariActionPerformed
        try {
            controller.cari(LocalDate.parse(tfDari.getText().trim()), LocalDate.parse(tfSampai.getText().trim()));
        } catch (DateTimeParseException e) {
            tampilkanKesalahan("Format tanggal harus yyyy-MM-dd. Contoh: 2026-12-17.");
        }
    }//GEN-LAST:event_btnCariActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCari;
    private javax.swing.JLabel labelDari;
    private javax.swing.JLabel labelSampai;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JPanel panelAtas;
    private javax.swing.JPanel panelBawah;
    private javax.swing.JScrollPane scrollTabel;
    private javax.swing.JTable tabel;
    private javax.swing.JTextField tfDari;
    private javax.swing.JTextField tfSampai;
    // End of variables declaration//GEN-END:variables
}
