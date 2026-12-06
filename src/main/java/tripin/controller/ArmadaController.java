package tripin.controller;

import java.util.ArrayList;
import java.util.List;
import tripin.dao.ArmadaDAO;
import tripin.model.Armada;
import tripin.view.ArmadaPanel;

/**
 * Penghubung ArmadaPanel dan ArmadaDAO.
 * Validasi input dilakukan di sini, bukan di view.
 */
public class ArmadaController implements ArmadaPanel.Listener {
    private final ArmadaDAO dao;
    private final ArmadaPanel view;

    public ArmadaController(ArmadaDAO dao, ArmadaPanel view) {
        this.dao = dao;
        this.view = view;
        this.view.setListener(this);
    }

    /** Memuat semua data armada ke tabel. */
    public void muatData() {
        tampilkan(dao.semua());
    }

    public Armada cariById(int idArmada) {
        return dao.cariById(idArmada);
    }

    @Override
    public void onCari(String kataKunci) {
        String k = kataKunci == null ? "" : kataKunci.trim().toLowerCase();
        List<Armada> hasil = new ArrayList<>();
        for (Armada a : dao.semua()) {
            if (a.getNoPolisi().toLowerCase().contains(k)) {
                hasil.add(a);
            }
        }
        tampilkan(hasil);
    }

    /** Menambah armada baru (id = 0) atau mengubah armada yang sudah ada. */
    @Override
    public void onSimpan(int id, String nomorPolisi, String jenisKendaraan, int jumlahKursi, String status) {
        String jenis = jenisKendaraan == null ? "" : jenisKendaraan.trim();
        Armada armada = new Armada(id, rapikan(nomorPolisi), jenis, jumlahKursi, status);

        String galat = validasi(armada);
        if (galat != null) {
            view.tampilkanPesan(galat);
            return;
        }
        if (armada.getIdArmada() == 0) {
            dao.tambah(armada);
            view.tampilkanPesan("Armada berhasil ditambahkan.");
        } else {
            dao.ubah(armada);
            view.tampilkanPesan("Armada berhasil diubah.");
        }
        view.kosongkanForm();
        muatData();
    }

    @Override
    public void onHapus(int id) {
        dao.hapus(id);
        view.tampilkanPesan("Armada berhasil dihapus.");
        view.kosongkanForm();
        muatData();
    }

    private String validasi(Armada a) {
        if (a.getNoPolisi().isBlank()) {
            return "Nomor polisi wajib diisi.";
        }
        if (nomorPolisiSudahAda(a)) {
            return "Nomor polisi sudah terdaftar.";
        }
        if (a.getJenisKendaraan().isBlank()) {
            return "Jenis kendaraan wajib diisi.";
        }
        if (a.getKapasitasKursi() <= 0) {
            return "Jumlah kursi harus lebih dari 0.";
        }
        String s = a.getStatusArmada();
        if (!Armada.STATUS_AKTIF.equals(s) && !Armada.STATUS_PERBAIKAN.equals(s)) {
            return "Status wajib dipilih.";
        }
        return null;
    }

    /** Cek dobel. Armada yang sedang diubah tidak dihitung dobel dengan dirinya sendiri. */
    private boolean nomorPolisiSudahAda(Armada a) {
        String baru = tanpaSpasi(a.getNoPolisi());
        for (Armada lain : dao.semua()) {
            if (lain.getIdArmada() != a.getIdArmada()
                    && tanpaSpasi(lain.getNoPolisi()).equals(baru)) {
                return true;
            }
        }
        return false;
    }

    /** Rapikan: hapus spasi berlebih dan jadikan huruf besar. */
    private String rapikan(String nopol) {
        return nopol == null ? "" : nopol.trim().replaceAll("\\s+", " ").toUpperCase();
    }

    /** Untuk membandingkan: "DA1234AB" dan "DA 1234 AB" dianggap sama. */
    private String tanpaSpasi(String nopol) {
        return nopol == null ? "" : nopol.replaceAll("\\s+", "").toUpperCase();
    }

    /** Ubah List<Armada> ke baris tabel ArmadaPanel: [id, nopol, jenis, kursi, status]. */
    private void tampilkan(List<Armada> daftar) {
        List<Object[]> baris = new ArrayList<>();
        for (Armada a : daftar) {
            baris.add(new Object[]{
                a.getIdArmada(), a.getNoPolisi(), a.getJenisKendaraan(), a.getKapasitasKursi(), a.getStatusArmada()
            });
        }
        view.tampilkanData(baris);
    }
}