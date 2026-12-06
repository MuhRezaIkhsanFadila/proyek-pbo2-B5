package tripin.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Halaman Master Armada.
 * Tampilan dibuat langsung dengan Java Swing agar tidak bergantung pada file .form.
 * Integrasi penyimpanan dilakukan melalui Listener setelah ArmadaDAO tersedia.
 */
public class ArmadaPanel extends JPanel {

    public interface Listener {
        void onCari(String kataKunci);
        void onSimpan(int id, String nomorPolisi, String jenisKendaraan, int jumlahKursi, String status);
        void onHapus(int id);
    }

    private Listener listener;
    private int idTerpilih = 0;

    private final JTextField tfCari = new JTextField(20);
    private final JTable tabel;
    private final JTextField tfNomorPolisi = new JTextField(18);
    private final JTextField tfJenisKendaraan = new JTextField(18);
    private final JTextField tfJumlahKursi = new JTextField(8);
    private final JComboBox<String> cbStatus = new JComboBox<>(new String[]{"Pilih status", "Aktif", "Perbaikan"});
    private final JButton btnBaru = new JButton("Baru");
    private final JButton btnSimpan = new JButton("Simpan");
    private final JButton btnHapus = new JButton("Hapus");

    public ArmadaPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel panelAtas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelAtas.add(new JLabel("Cari nomor polisi:"));
        panelAtas.add(tfCari);
        add(panelAtas, BorderLayout.NORTH);

        tabel = new JTable(new DefaultTableModel(
                new Object[][]{},
                new String[]{"ID", "Nomor Polisi", "Jenis Kendaraan", "Jumlah Kursi", "Status"}) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setRowHeight(24);
        add(new JScrollPane(tabel), BorderLayout.CENTER);

        JPanel panelBawah = new JPanel(new BorderLayout(8, 8));
        panelBawah.setBorder(BorderFactory.createTitledBorder("Data Armada"));

        JPanel panelIsian = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 8, 6, 8);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;

        tambahIsian(panelIsian, c, 0, "Nomor Polisi", tfNomorPolisi);
        tambahIsian(panelIsian, c, 1, "Jenis Kendaraan", tfJenisKendaraan);
        tambahIsian(panelIsian, c, 2, "Jumlah Kursi", tfJumlahKursi);
        tambahIsian(panelIsian, c, 3, "Status", cbStatus);
        panelBawah.add(panelIsian, BorderLayout.CENTER);

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelTombol.add(btnBaru);
        panelTombol.add(btnHapus);
        panelTombol.add(btnSimpan);
        panelBawah.add(panelTombol, BorderLayout.SOUTH);
        add(panelBawah, BorderLayout.SOUTH);

        pasangAksi();
    }

    private void tambahIsian(JPanel panel, GridBagConstraints c, int baris, String teks, java.awt.Component input) {
        c.gridx = 0;
        c.gridy = baris;
        c.weightx = 0;
        panel.add(new JLabel(teks + ":"), c);
        c.gridx = 1;
        c.weightx = 1;
        panel.add(input, c);
    }

    private void pasangAksi() {
        btnBaru.addActionListener(e -> kosongkanForm());

        btnSimpan.addActionListener(e -> {
            String nomorPolisi = tfNomorPolisi.getText().trim();
            String jenisKendaraan = tfJenisKendaraan.getText().trim();
            String kursiText = tfJumlahKursi.getText().trim();
            Object statusDipilih = cbStatus.getSelectedItem();

            if (nomorPolisi.isEmpty()) {
                tampilkanPesan("Nomor polisi wajib diisi.");
                tfNomorPolisi.requestFocusInWindow();
                return;
            }
            if (jenisKendaraan.isEmpty()) {
                tampilkanPesan("Jenis kendaraan wajib diisi.");
                tfJenisKendaraan.requestFocusInWindow();
                return;
            }
            if (kursiText.isEmpty()) {
                tampilkanPesan("Jumlah kursi wajib diisi.");
                tfJumlahKursi.requestFocusInWindow();
                return;
            }

            int jumlahKursi;
            try {
                jumlahKursi = Integer.parseInt(kursiText);
            } catch (NumberFormatException ex) {
                tampilkanPesan("Jumlah kursi harus berupa angka.");
                tfJumlahKursi.requestFocusInWindow();
                return;
            }
            if (jumlahKursi <= 0) {
                tampilkanPesan("Jumlah kursi harus lebih dari 0.");
                tfJumlahKursi.requestFocusInWindow();
                return;
            }
            if (statusDipilih == null || "Pilih status".equals(statusDipilih.toString())) {
                tampilkanPesan("Status wajib dipilih.");
                cbStatus.requestFocusInWindow();
                return;
            }
            if (listener != null) {
                listener.onSimpan(idTerpilih, nomorPolisi, jenisKendaraan, jumlahKursi, statusDipilih.toString());
            } else {
                tampilkanPesan("Tampilan siap. Menunggu Controller dan DAO Armada untuk menyimpan data.");
            }
        });

        btnHapus.addActionListener(e -> {
            if (idTerpilih == 0) {
                tampilkanPesan("Pilih data armada pada tabel terlebih dahulu.");
                return;
            }
            int jawab = JOptionPane.showConfirmDialog(this,
                    "Hapus data armada terpilih?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (jawab == JOptionPane.YES_OPTION && listener != null) {
                listener.onHapus(idTerpilih);
            }
        });

        tfCari.getDocument().addDocumentListener(new DocumentListener() {
            private void berubah() {
                if (listener != null) listener.onCari(tfCari.getText());
            }
            @Override public void insertUpdate(DocumentEvent e) { berubah(); }
            @Override public void removeUpdate(DocumentEvent e) { berubah(); }
            @Override public void changedUpdate(DocumentEvent e) { berubah(); }
        });

        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) isiFormDariBaris(tabel.getSelectedRow());
        });
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    /** Data baris: [id, nomorPolisi, jenisKendaraan, jumlahKursi, status]. */
    public void tampilkanData(List<Object[]> daftar) {
        DefaultTableModel model = (DefaultTableModel) tabel.getModel();
        model.setRowCount(0);
        for (Object[] baris : daftar) model.addRow(baris);
    }

    public void tambahBaris(Object id, String nomorPolisi, String jenisKendaraan, int jumlahKursi, String status) {
        ((DefaultTableModel) tabel.getModel()).addRow(
                new Object[]{id, nomorPolisi, jenisKendaraan, jumlahKursi, status});
    }

    private void isiFormDariBaris(int baris) {
        if (baris < 0) return;
        idTerpilih = Integer.parseInt(tabel.getValueAt(baris, 0).toString());
        tfNomorPolisi.setText(tabel.getValueAt(baris, 1).toString());
        tfJenisKendaraan.setText(tabel.getValueAt(baris, 2).toString());
        tfJumlahKursi.setText(tabel.getValueAt(baris, 3).toString());
        cbStatus.setSelectedItem(tabel.getValueAt(baris, 4).toString());
    }

    public int getIdTerpilih() {
        return idTerpilih;
    }

    public void kosongkanForm() {
        idTerpilih = 0;
        tfNomorPolisi.setText("");
        tfJenisKendaraan.setText("");
        tfJumlahKursi.setText("");
        cbStatus.setSelectedIndex(0);
        tabel.clearSelection();
        tfNomorPolisi.requestFocusInWindow();
    }

    public void tampilkanPesan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Master Armada", JOptionPane.INFORMATION_MESSAGE);
    }
}