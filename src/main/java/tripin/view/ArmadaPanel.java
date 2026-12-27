package tripin.view;

import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import tripin.controller.ArmadaController;
import tripin.model.Armada;

/**
 * Halaman master Armada (JPanel Form NetBeans). Bagian tampilan dibuat dengan GUI Builder
 * (berkas ArmadaPanel.form); logika bisnis ada di ArmadaController.
 */
public class ArmadaPanel extends javax.swing.JPanel {

    private ArmadaController controller;
    private int idTerpilih = 0; // 0 = mode tambah, > 0 = mode ubah
    private String petunjukAwal;

    public ArmadaPanel() {
        initComponents();
        pengaturanTambahan();
    }

    /** Pengaturan yang tidak diatur lewat Design view. */
    private void pengaturanTambahan() {
        setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));
        panelBawah.setBorder(javax.swing.BorderFactory.createTitledBorder("Data Armada"));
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

    public void setController(ArmadaController controller) {
        this.controller = controller;
    }

    public void tampilkanData(List<Armada> daftar) {
        DefaultTableModel modelTabel = (DefaultTableModel) tabel.getModel();
        modelTabel.setRowCount(0);
        for (Armada a : daftar) {
            modelTabel.addRow(new Object[]{a.getIdArmada(), a.getNoPolisi(), a.getJenisKendaraan(),
                a.getKapasitasKursi(), a.getStatusArmada()});
        }
    }

    /** Membaca isian form. Mengembalikan null (dan menampilkan pesan) bila jumlah kursi bukan angka. */
    public Armada ambilInput() {
        try {
            Armada a = new Armada();
            a.setIdArmada(idTerpilih);
            a.setNoPolisi(tfNoPolisi.getText().trim());
            a.setJenisKendaraan(tfJenis.getText().trim());
            a.setKapasitasKursi(Integer.parseInt(tfKursi.getText().trim()));
            // Pilihan pertama ("Pilih status") berarti belum memilih; dicek oleh controller.
            a.setStatusArmada(cbStatus.getSelectedIndex() <= 0 ? "" : cbStatus.getSelectedItem().toString());
            return a;
        } catch (NumberFormatException ex) {
            tampilkanKesalahan("Jumlah kursi harus berupa angka bulat (contoh: 7).");
            tfKursi.requestFocusInWindow();
            return null;
        }
    }

    public void kosongkanForm() {
        idTerpilih = 0;
        tfNoPolisi.setText("");
        tfJenis.setText("");
        tfKursi.setText("");
        cbStatus.setSelectedIndex(0);
        tabel.clearSelection();
        lblPetunjuk.setText(petunjukAwal);
        tfNoPolisi.requestFocusInWindow();
    }

    /** Pesan galat (validasi gagal atau kegagalan database) dengan ikon galat. */
    public void tampilkanKesalahan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Armada", JOptionPane.ERROR_MESSAGE);
    }

    public void tampilkanPesan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Armada", JOptionPane.INFORMATION_MESSAGE);
    }

    private void isiFormDariBaris(int baris) {
        if (baris < 0) return;
        idTerpilih = (Integer) tabel.getModel().getValueAt(baris, 0);
        Armada a = controller == null ? null : controller.cariById(idTerpilih);
        if (a == null) return;
        tfNoPolisi.setText(a.getNoPolisi());
        tfJenis.setText(a.getJenisKendaraan());
        tfKursi.setText(String.valueOf(a.getKapasitasKursi()));
        cbStatus.setSelectedItem(a.getStatusArmada());
        lblPetunjuk.setText("Mengubah armada " + a.getNoPolisi()
                + ": ubah isian atau statusnya, lalu klik Simpan. Klik Baru untuk batal.");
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
        lblNoPolisi = new javax.swing.JLabel();
        tfNoPolisi = new javax.swing.JTextField();
        lblJenis = new javax.swing.JLabel();
        tfJenis = new javax.swing.JTextField();
        lblKursi = new javax.swing.JLabel();
        tfKursi = new javax.swing.JTextField();
        lblStatus = new javax.swing.JLabel();
        cbStatus = new javax.swing.JComboBox<>();
        panelTombol = new javax.swing.JPanel();
        btnBaru = new javax.swing.JButton();
        btnHapus = new javax.swing.JButton();
        btnSimpan = new javax.swing.JButton();

        setLayout(new java.awt.BorderLayout());
        panelAtas.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));
        lblCari.setText("Cari nomor polisi (tekan Enter):");
        panelAtas.add(lblCari);

        tfCari.setColumns(18);
        panelAtas.add(tfCari);

        add(panelAtas, java.awt.BorderLayout.NORTH);

        tabel.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Nomor Polisi", "Jenis Kendaraan", "Jumlah Kursi", "Status"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });

        scrollTabel.setViewportView(tabel);

        add(scrollTabel, java.awt.BorderLayout.CENTER);

        panelBawah.setLayout(new java.awt.BorderLayout());
        lblPetunjuk.setText("Untuk mengubah atau menghapus, klik baris armada di tabel. Armada baru: isi semua kolom, lalu klik Simpan.");
        panelBawah.add(lblPetunjuk, java.awt.BorderLayout.NORTH);

        panelIsian.setLayout(new java.awt.GridLayout(0, 4, 8, 8));
        lblNoPolisi.setText("Nomor polisi");
        panelIsian.add(lblNoPolisi);

        tfNoPolisi.setColumns(16);
        panelIsian.add(tfNoPolisi);

        lblJenis.setText("Jenis kendaraan");
        panelIsian.add(lblJenis);

        tfJenis.setColumns(16);
        panelIsian.add(tfJenis);

        lblKursi.setText("Jumlah kursi");
        panelIsian.add(lblKursi);

        tfKursi.setColumns(8);
        panelIsian.add(tfKursi);

        lblStatus.setText("Status");
        panelIsian.add(lblStatus);

        cbStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Pilih status", "Aktif", "Perbaikan" }));
        panelIsian.add(cbStatus);

        panelBawah.add(panelIsian, java.awt.BorderLayout.CENTER);

        panelTombol.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));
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
        Armada a = ambilInput();
        if (a != null) {
            controller.simpan(a);
        }
    }//GEN-LAST:event_btnSimpanActionPerformed

    private void btnBaruActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBaruActionPerformed
        kosongkanForm();
    }//GEN-LAST:event_btnBaruActionPerformed

    private void btnHapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusActionPerformed
        if (idTerpilih == 0) {
            tampilkanPesan("Pilih armada pada tabel terlebih dahulu.");
        } else if (javax.swing.JOptionPane.showConfirmDialog(this, "Hapus armada terpilih?", "Konfirmasi",
                javax.swing.JOptionPane.YES_NO_OPTION) == javax.swing.JOptionPane.YES_OPTION) {
            controller.hapus(idTerpilih);
        }
    }//GEN-LAST:event_btnHapusActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBaru;
    private javax.swing.JButton btnHapus;
    private javax.swing.JButton btnSimpan;
    private javax.swing.JComboBox<String> cbStatus;
    private javax.swing.JLabel lblCari;
    private javax.swing.JLabel lblJenis;
    private javax.swing.JLabel lblKursi;
    private javax.swing.JLabel lblNoPolisi;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblPetunjuk;
    private javax.swing.JPanel panelAtas;
    private javax.swing.JPanel panelBawah;
    private javax.swing.JPanel panelIsian;
    private javax.swing.JPanel panelTombol;
    private javax.swing.JScrollPane scrollTabel;
    private javax.swing.JTable tabel;
    private javax.swing.JTextField tfCari;
    private javax.swing.JTextField tfJenis;
    private javax.swing.JTextField tfKursi;
    private javax.swing.JTextField tfNoPolisi;
    // End of variables declaration//GEN-END:variables
}
