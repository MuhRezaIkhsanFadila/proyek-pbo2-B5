package tripin.view;

import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import tripin.controller.PemesananController;
import tripin.model.Jadwal;
import tripin.model.Pelanggan;
import tripin.model.Pemesanan;

/**
 * Halaman Pesan Tiket (JPanel Form NetBeans). Bagian tampilan dibuat dengan GUI Builder
 * (berkas PemesananPanel.form); aturan pemesanan ada di PemesananService dan PemesananController.
 */
public class PemesananPanel extends javax.swing.JPanel {

    private static final String PILIH_JADWAL = "Pilih jadwal";
    private static final String PILIH_PELANGGAN = "Pilih pelanggan";

    private PemesananController controller;

    public PemesananPanel() {
        initComponents();
        pengaturanTambahan();
    }

    /** Pengaturan yang tidak diatur lewat Design view. */
    private void pengaturanTambahan() {
        setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));
        scrollTabel.setBorder(javax.swing.BorderFactory.createTitledBorder("Daftar Pemesanan"));
        panelBawah.setBorder(javax.swing.BorderFactory.createTitledBorder("Pesan Tiket"));
        tabel.setRowHeight(24);
        tabel.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tfKursi.setToolTipText("Pisahkan beberapa kursi dengan koma, contoh: A1, A2");
        // Enter pada kolom kursi sama dengan menekan tombol Pesan.
        tfKursi.addActionListener(e -> btnPesan.doClick());
    }

    public void setController(PemesananController controller) {
        this.controller = controller;
    }

    public void tampilkanJadwal(List<Jadwal> daftar) {
        DefaultComboBoxModel<Object> model = new DefaultComboBoxModel<>();
        model.addElement(PILIH_JADWAL);
        for (Jadwal j : daftar) {
            model.addElement(j);
        }
        cbJadwal.setModel(model);
    }

    public void tampilkanPelanggan(List<Pelanggan> daftar) {
        DefaultComboBoxModel<Object> model = new DefaultComboBoxModel<>();
        model.addElement(PILIH_PELANGGAN);
        for (Pelanggan p : daftar) {
            model.addElement(p);
        }
        cbPelanggan.setModel(model);
    }

    public void tampilkanData(List<Pemesanan> daftar) {
        DefaultTableModel modelTabel = (DefaultTableModel) tabel.getModel();
        modelTabel.setRowCount(0);
        for (Pemesanan p : daftar) {
            modelTabel.addRow(new Object[]{p.getKodePemesanan(), p.getTanggalPemesanan(), p.getNamaPelanggan(),
                p.getKeteranganJadwal(), p.getDaftarKursi(), String.format("Rp %,.0f", p.getTotalBayar()),
                p.getStatusPembayaran(), p.getStatusPemesanan()});
        }
    }

    /** Teks di atas form: kursi yang sudah terpesan pada jadwal yang dipilih. */
    public void tampilkanInfo(String teks) {
        lblInfo.setText(teks);
    }

    /** Jadwal yang dipilih, atau null bila masih "Pilih jadwal". */
    public Jadwal getJadwalTerpilih() {
        Object o = cbJadwal.getSelectedItem();
        return o instanceof Jadwal ? (Jadwal) o : null;
    }

    public Pelanggan getPelangganTerpilih() {
        Object o = cbPelanggan.getSelectedItem();
        return o instanceof Pelanggan ? (Pelanggan) o : null;
    }

    public String getKursiTeks() {
        return tfKursi.getText();
    }

    /** Status pembayaran terpilih; kosong bila masih "Pilih status" (dicek oleh service). */
    public String getStatusBayar() {
        return cbBayar.getSelectedIndex() <= 0 ? "" : cbBayar.getSelectedItem().toString();
    }

    public void kosongkanForm() {
        cbJadwal.setSelectedIndex(0);
        cbPelanggan.setSelectedIndex(0);
        tfKursi.setText("");
        cbBayar.setSelectedIndex(0);
        lblInfo.setText("Pilih jadwal untuk melihat kursi yang sudah terpesan.");
        cbJadwal.requestFocusInWindow();
    }

    /** Pesan galat (validasi gagal atau kegagalan database) dengan ikon galat. */
    public void tampilkanKesalahan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Pesan Tiket", JOptionPane.ERROR_MESSAGE);
    }

    public void tampilkanPesan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Pesan Tiket", JOptionPane.INFORMATION_MESSAGE);
    }

    /** Dibuat oleh GUI Builder: jangan ubah isi blok ini secara manual, ubah lewat Design view. */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        scrollTabel = new javax.swing.JScrollPane();
        tabel = new javax.swing.JTable();
        panelBawah = new javax.swing.JPanel();
        lblInfo = new javax.swing.JLabel();
        panelIsian = new javax.swing.JPanel();
        lblJadwal = new javax.swing.JLabel();
        cbJadwal = new javax.swing.JComboBox<>();
        lblPelanggan = new javax.swing.JLabel();
        cbPelanggan = new javax.swing.JComboBox<>();
        lblKursi = new javax.swing.JLabel();
        tfKursi = new javax.swing.JTextField();
        lblBayar = new javax.swing.JLabel();
        cbBayar = new javax.swing.JComboBox<>();
        panelTombol = new javax.swing.JPanel();
        btnMuatUlang = new javax.swing.JButton();
        btnKosongkan = new javax.swing.JButton();
        btnPesan = new javax.swing.JButton();

        setLayout(new java.awt.BorderLayout());

        tabel.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Kode", "Tanggal", "Pelanggan", "Jadwal", "Kursi", "Total", "Pembayaran", "Status"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrollTabel.setViewportView(tabel);

        add(scrollTabel, java.awt.BorderLayout.CENTER);

        panelBawah.setLayout(new java.awt.BorderLayout());

        lblInfo.setText("Pilih jadwal untuk melihat kursi yang sudah terpesan.");
        panelBawah.add(lblInfo, java.awt.BorderLayout.NORTH);

        panelIsian.setLayout(new java.awt.GridLayout(0, 4, 8, 8));

        lblJadwal.setText("Jadwal");
        panelIsian.add(lblJadwal);

        cbJadwal.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Pilih jadwal" }));
        cbJadwal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cbJadwalActionPerformed(evt);
            }
        });
        panelIsian.add(cbJadwal);

        lblPelanggan.setText("Pelanggan");
        panelIsian.add(lblPelanggan);

        cbPelanggan.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Pilih pelanggan" }));
        panelIsian.add(cbPelanggan);

        lblKursi.setText("Nomor kursi (contoh: A1, A2)");
        panelIsian.add(lblKursi);

        tfKursi.setColumns(16);
        panelIsian.add(tfKursi);

        lblBayar.setText("Status pembayaran");
        panelIsian.add(lblBayar);

        cbBayar.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Pilih status", "Lunas", "Belum Lunas" }));
        panelIsian.add(cbBayar);

        panelBawah.add(panelIsian, java.awt.BorderLayout.CENTER);

        panelTombol.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));

        btnMuatUlang.setText("Muat Ulang");
        btnMuatUlang.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMuatUlangActionPerformed(evt);
            }
        });
        panelTombol.add(btnMuatUlang);

        btnKosongkan.setText("Kosongkan");
        btnKosongkan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnKosongkanActionPerformed(evt);
            }
        });
        panelTombol.add(btnKosongkan);

        btnPesan.setText("Pesan");
        btnPesan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPesanActionPerformed(evt);
            }
        });
        panelTombol.add(btnPesan);

        panelBawah.add(panelTombol, java.awt.BorderLayout.SOUTH);

        add(panelBawah, java.awt.BorderLayout.SOUTH);

    }// </editor-fold>//GEN-END:initComponents

    private void btnPesanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPesanActionPerformed
        controller.pesan(getPelangganTerpilih(), getJadwalTerpilih(), getKursiTeks(), getStatusBayar());
    }//GEN-LAST:event_btnPesanActionPerformed

    private void btnKosongkanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnKosongkanActionPerformed
        kosongkanForm();
    }//GEN-LAST:event_btnKosongkanActionPerformed

    private void btnMuatUlangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMuatUlangActionPerformed
        controller.muatUlang();
    }//GEN-LAST:event_btnMuatUlangActionPerformed

    private void cbJadwalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbJadwalActionPerformed
        if (controller != null) {
            controller.pilihJadwal(getJadwalTerpilih());
        }
    }//GEN-LAST:event_cbJadwalActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnKosongkan;
    private javax.swing.JButton btnMuatUlang;
    private javax.swing.JButton btnPesan;
    private javax.swing.JComboBox<String> cbBayar;
    private javax.swing.JComboBox<Object> cbJadwal;
    private javax.swing.JComboBox<Object> cbPelanggan;
    private javax.swing.JLabel lblBayar;
    private javax.swing.JLabel lblInfo;
    private javax.swing.JLabel lblJadwal;
    private javax.swing.JLabel lblKursi;
    private javax.swing.JLabel lblPelanggan;
    private javax.swing.JPanel panelBawah;
    private javax.swing.JPanel panelIsian;
    private javax.swing.JPanel panelTombol;
    private javax.swing.JScrollPane scrollTabel;
    private javax.swing.JTable tabel;
    private javax.swing.JTextField tfKursi;
    // End of variables declaration//GEN-END:variables
}
