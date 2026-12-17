
package tripin.view;

import java.time.LocalDate;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import tripin.controller.LaporanController;
import tripin.model.LaporanPemesanan;

public class LaporanPanel extends JPanel {

    private LaporanController controller;

    private final JTextField tfDari = new JTextField(10);
    private final JTextField tfSampai = new JTextField(10);
    private final JComboBox<String> cbStatus = new JComboBox<>(
            new String[]{"Semua", "Lunas", "Belum Lunas"});
    private final JButton btnCari = new JButton("Tampilkan Laporan");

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

    private final JTable tabel = new JTable(model);

    public LaporanPanel() {
        setLayout(new java.awt.BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel panelAtas = new JPanel(new java.awt.FlowLayout(
                java.awt.FlowLayout.LEFT));

        panelAtas.add(new JLabel("Dari (yyyy-MM-dd):"));
        panelAtas.add(tfDari);

        panelAtas.add(new JLabel("Sampai (yyyy-MM-dd):"));
        panelAtas.add(tfSampai);

        panelAtas.add(new JLabel("Status Pembayaran:"));
        panelAtas.add(cbStatus);
        panelAtas.add(btnCari);

        add(panelAtas, java.awt.BorderLayout.NORTH);

        tabel.setRowHeight(24);
        tabel.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        add(new JScrollPane(tabel), java.awt.BorderLayout.CENTER);

        btnCari.addActionListener(e -> cariLaporan());
    }

    public void setController(LaporanController controller) {
        this.controller = controller;
    }

    private void cariLaporan() {
        try {
            LocalDate dari = LocalDate.parse(tfDari.getText().trim());
            LocalDate sampai = LocalDate.parse(tfSampai.getText().trim());

            controller.cari(
                    dari,
                    sampai,
                    (String) cbStatus.getSelectedItem()
            );

        } catch (java.time.format.DateTimeParseException e) {
            tampilkanKesalahan(
                    "Format tanggal harus yyyy-MM-dd. Contoh: 2026-12-17.");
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

    public void tampilkanKesalahan(String pesan) {
        JOptionPane.showMessageDialog(
                this, pesan, "Laporan",
                JOptionPane.ERROR_MESSAGE);
    }
}
