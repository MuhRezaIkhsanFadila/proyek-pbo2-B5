package tripin.view;

import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import tripin.controller.RuteController;
import tripin.model.Rute;

/**
 * Halaman master Rute (JPanel Form NetBeans). Bagian tampilan dibuat dengan GUI Builder
 * (berkas RutePanel.form); logika bisnis ada di RuteController.
 */
public class RutePanel extends javax.swing.JPanel {

    private RuteController controller;
    private int idTerpilih = 0; // 0 = mode tambah, > 0 = mode ubah
    private String petunjukAwal;

    public RutePanel() {
        initComponents();
        pengaturanTambahan();
    }

    /** Pengaturan yang tidak diatur lewat Design view. */
    private void pengaturanTambahan() {
        setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));
        panelBawah.setBorder(javax.swing.BorderFactory.createTitledBorder("Data Rute"));
        tabel.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tabel.setRowHeight(24);
        petunjukAwal = lblPetunjuk.getText();
        lblPetunjuk.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 8, 0));
        // Pencarian dijalankan dengan menekan Enter, bukan setiap ketikan, agar tidak membuka koneksi
        // database berulang kali (dan tidak memunculkan pesan galat berulang saat MySQL mati).
        tfCari.addActionListener(e -> {
            if (controller != null) controller.cari(tfCari.getText());
        });
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) isiFormDariBaris(tabel.getSelectedRow());
        });
    }

    public void setController(RuteController controller) {
        this.controller = controller;
    }

    public void tampilkanData(List<Rute> daftar) {
        DefaultTableModel modelTabel = (DefaultTableModel) tabel.getModel();
        modelTabel.setRowCount(0);
        for (Rute r : daftar) {
            modelTabel.addRow(new Object[]{r.getIdRute(), r.getKotaAsal(), r.getKotaTujuan(),
                r.getJarakKm(), String.format("Rp %,.0f", r.getHargaTiket()),
                r.isStatusAktif() ? "Ya" : "Tidak"});
        }
    }

    /** Membaca isian form. Mengembalikan null (dan menampilkan pesan) bila angka tidak valid. */
    public Rute ambilInput() {
        try {
            Rute r = new Rute();
            r.setIdRute(idTerpilih);
            r.setKotaAsal(tfKotaAsal.getText().trim());
            r.setKotaTujuan(tfKotaTujuan.getText().trim());
            r.setJarakKm(Double.parseDouble(tfJarak.getText().trim().replace(',', '.')));
            r.setHargaTiket(bacaHarga(tfHarga.getText()));
            r.setStatusAktif(cbAktif.isSelected());
            return r;
        } catch (NumberFormatException ex) {
            tampilkanPesan("Jarak dan harga tiket harus berupa angka.");
            return null;
        }
    }

    /** Harga boleh ditulis dengan titik ribuan: "200.000" dibaca 200000, bukan 200. */
    static double bacaHarga(String teks) {
        String t = teks.trim();
        if (t.matches("\\d{1,3}(\\.\\d{3})+(,\\d+)?")) {
            t = t.replace(".", "");
        }
        return Double.parseDouble(t.replace(',', '.'));
    }

    public void kosongkanForm() {
        idTerpilih = 0;
        tfKotaAsal.setText("");
        tfKotaTujuan.setText("");
        tfJarak.setText("");
        tfHarga.setText("");
        cbAktif.setSelected(true);
        tabel.clearSelection();
        lblPetunjuk.setText(petunjukAwal);
        tfKotaAsal.requestFocusInWindow();
    }

    /** Pesan galat (validasi gagal atau kegagalan database) dengan ikon galat. */
    public void tampilkanKesalahan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Rute", JOptionPane.ERROR_MESSAGE);
    }

    public void tampilkanPesan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Rute", JOptionPane.INFORMATION_MESSAGE);
    }

    private void isiFormDariBaris(int baris) {
        if (baris < 0) return;
        idTerpilih = (Integer) tabel.getModel().getValueAt(baris, 0);
        Rute r = controller == null ? null : controller.cariById(idTerpilih);
        if (r == null) return;
        tfKotaAsal.setText(r.getKotaAsal());
        tfKotaTujuan.setText(r.getKotaTujuan());
        tfJarak.setText(String.valueOf(r.getJarakKm()));
        tfHarga.setText(String.valueOf((long) r.getHargaTiket()));
        cbAktif.setSelected(r.isStatusAktif());
        lblPetunjuk.setText("Mengubah rute " + r.getKotaAsal() + " - " + r.getKotaTujuan()
                + ": ubah isiannya, lalu klik Simpan. Klik Baru untuk batal.");
    }

    /** Dibuat oleh GUI Builder: jangan ubah isi blok ini secara manual, ubah lewat Design view. */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        panelAtas = new javax.swing.JPanel();
        lblCari = new javax.swing.JLabel();
        tfCari = new javax.swing.JTextField();
        scrollTabel = new javax.swing.JScrollPane();
        tabel = new javax.swing.JTable();
        panelBawah = new javax.swing.JPanel();
        lblPetunjuk = new javax.swing.JLabel();
        panelIsian = new javax.swing.JPanel();
        lblKotaAsal = new javax.swing.JLabel();
        tfKotaAsal = new javax.swing.JTextField();
        lblKotaTujuan = new javax.swing.JLabel();
        tfKotaTujuan = new javax.swing.JTextField();
        lblJarak = new javax.swing.JLabel();
        tfJarak = new javax.swing.JTextField();
        lblHarga = new javax.swing.JLabel();
        tfHarga = new javax.swing.JTextField();
        panelTombol = new javax.swing.JPanel();
        cbAktif = new javax.swing.JCheckBox();
        btnBaru = new javax.swing.JButton();
        btnHapus = new javax.swing.JButton();
        btnSimpan = new javax.swing.JButton();

        setLayout(new java.awt.BorderLayout());
        panelAtas.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));
        lblCari.setText("Cari kota (tekan Enter):");
        panelAtas.add(lblCari);

        tfCari.setColumns(18);
        panelAtas.add(tfCari);

        add(panelAtas, java.awt.BorderLayout.NORTH);

        tabel.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Kota Asal", "Kota Tujuan", "Jarak (km)", "Harga Tiket", "Aktif"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });

        scrollTabel.setViewportView(tabel);

        add(scrollTabel, java.awt.BorderLayout.CENTER);

        panelBawah.setLayout(new java.awt.BorderLayout());
        lblPetunjuk.setText("Rute baru: isi semua kolom, lalu klik Simpan. Untuk mengubah atau menghapus, klik barisnya di tabel.");
        panelBawah.add(lblPetunjuk, java.awt.BorderLayout.NORTH);

        panelIsian.setLayout(new java.awt.GridLayout(0, 4, 8, 8));
        lblKotaAsal.setText("Kota asal");
        panelIsian.add(lblKotaAsal);

        tfKotaAsal.setColumns(16);
        panelIsian.add(tfKotaAsal);

        lblKotaTujuan.setText("Kota tujuan");
        panelIsian.add(lblKotaTujuan);

        tfKotaTujuan.setColumns(16);
        panelIsian.add(tfKotaTujuan);

        lblJarak.setText("Jarak (km)");
        panelIsian.add(lblJarak);

        tfJarak.setColumns(8);
        panelIsian.add(tfJarak);

        lblHarga.setText("Harga tiket (Rp)");
        panelIsian.add(lblHarga);

        tfHarga.setColumns(10);
        panelIsian.add(tfHarga);

        panelBawah.add(panelIsian, java.awt.BorderLayout.CENTER);

        panelTombol.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));
        cbAktif.setText("Aktif");
        cbAktif.setSelected(true);
        panelTombol.add(cbAktif);

        btnBaru.setText("Baru");
        btnBaru.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBaruActionPerformed(evt);
            }
        });
        panelTombol.add(btnBaru);

        btnHapus.setText("Hapus");
        btnHapus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHapusActionPerformed(evt);
            }
        });
        panelTombol.add(btnHapus);

        btnSimpan.setText("Simpan");
        btnSimpan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSimpanActionPerformed(evt);
            }
        });
        panelTombol.add(btnSimpan);

        panelBawah.add(panelTombol, java.awt.BorderLayout.SOUTH);

        add(panelBawah, java.awt.BorderLayout.SOUTH);

    }// </editor-fold>//GEN-END:initComponents

    private void btnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanActionPerformed
        Rute r = ambilInput();
        if (r != null) {
            controller.simpan(r);
        }
    }//GEN-LAST:event_btnSimpanActionPerformed

    private void btnBaruActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBaruActionPerformed
        kosongkanForm();
    }//GEN-LAST:event_btnBaruActionPerformed

    private void btnHapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusActionPerformed
        if (idTerpilih == 0) {
            tampilkanPesan("Pilih rute pada tabel terlebih dahulu.");
        } else if (javax.swing.JOptionPane.showConfirmDialog(this, "Hapus rute terpilih?", "Konfirmasi",
                javax.swing.JOptionPane.YES_NO_OPTION) == javax.swing.JOptionPane.YES_OPTION) {
            controller.hapus(idTerpilih);
        }
    }//GEN-LAST:event_btnHapusActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBaru;
    private javax.swing.JButton btnHapus;
    private javax.swing.JButton btnSimpan;
    private javax.swing.JCheckBox cbAktif;
    private javax.swing.JLabel lblCari;
    private javax.swing.JLabel lblHarga;
    private javax.swing.JLabel lblJarak;
    private javax.swing.JLabel lblKotaAsal;
    private javax.swing.JLabel lblKotaTujuan;
    private javax.swing.JLabel lblPetunjuk;
    private javax.swing.JPanel panelAtas;
    private javax.swing.JPanel panelBawah;
    private javax.swing.JPanel panelIsian;
    private javax.swing.JPanel panelTombol;
    private javax.swing.JScrollPane scrollTabel;
    private javax.swing.JTable tabel;
    private javax.swing.JTextField tfCari;
    private javax.swing.JTextField tfHarga;
    private javax.swing.JTextField tfJarak;
    private javax.swing.JTextField tfKotaAsal;
    private javax.swing.JTextField tfKotaTujuan;
    // End of variables declaration//GEN-END:variables
}
