package tripin.controller;

import java.util.List;
import tripin.dao.ArmadaDAO;
import tripin.dao.DataAksesException;
import tripin.model.Armada;
import tripin.view.ArmadaPanel;

/** Penghubung ArmadaPanel dan ArmadaDAO. Validasi input dilakukan di sini, bukan di view. */
public class ArmadaController {
    private final ArmadaDAO dao;
    private final ArmadaPanel view;

    public ArmadaController(ArmadaDAO dao, ArmadaPanel view) {
        this.dao = dao;
        this.view = view;
        this.view.setController(this);
    }

    /**
     * Memuat semua data ke tabel. Galat database sengaja dilempar ke pemanggil (MainApp) agar
     * ditampilkan satu kali saat aplikasi dibuka.
     */
    public void muatData() {
        view.tampilkanData(dao.semua());
    }

    public Armada cariById(int idArmada) {
        Armada[] hasil = new Armada[1];
        jalankan(() -> hasil[0] = dao.cariById(idArmada));
        return hasil[0];
    }

    /** Mencari armada berdasarkan nomor polisi atau jenis kendaraan (kata kunci kosong = tampilkan semua). */
    public void cari(String kata) {
        jalankan(() -> {
            String k = kata == null ? "" : kata.trim();
            List<Armada> hasil = k.isEmpty() ? dao.semua() : dao.cari(k);
            view.tampilkanData(hasil);
            if (hasil.isEmpty() && !k.isEmpty()) {
                view.tampilkanPesan("Tidak ada armada yang cocok dengan \"" + k + "\".");
            }
        });
    }

    /** Menambah armada baru (id = 0) atau mengubah armada yang sudah ada. */
    public void simpan(Armada armada) {
        armada.setNoPolisi(rapikan(armada.getNoPolisi()));
        armada.setJenisKendaraan(armada.getJenisKendaraan() == null ? "" : armada.getJenisKendaraan().trim());
        jalankan(() -> {
            String galat = validasi(armada);
            if (galat != null) {
                view.tampilkanKesalahan(galat);
                return;
            }
            if (armada.getIdArmada() == 0) {
                dao.tambah(armada);
                view.tampilkanPesan("Armada " + armada.getNoPolisi() + " berhasil ditambahkan.");
            } else {
                dao.ubah(armada);
                view.tampilkanPesan("Armada " + armada.getNoPolisi() + " berhasil diubah.");
            }
            view.kosongkanForm();
            muatData();
        });
    }

    public void hapus(int idArmada) {
        jalankan(() -> {
            dao.hapus(idArmada);
            view.tampilkanPesan("Armada berhasil dihapus.");
            view.kosongkanForm();
            muatData();
        });
    }

    /** Menjalankan aksi; kegagalan database ditampilkan sebagai pesan, bukan membuat aplikasi berhenti. */
    private void jalankan(Runnable aksi) {
        try {
            aksi.run();
        } catch (DataAksesException e) {
            view.tampilkanKesalahan(pesanGalat(e));
        }
    }

    private String validasi(Armada a) {
        if (a.getNoPolisi().isBlank()) {
            return "Nomor polisi wajib diisi.";
        }
        if (nomorPolisiSudahAda(a)) {
            return "Nomor polisi " + a.getNoPolisi() + " sudah terdaftar. Gunakan nomor polisi lain.";
        }
        if (a.getJenisKendaraan().isBlank()) {
            return "Jenis kendaraan wajib diisi (contoh: Toyota Hiace).";
        }
        if (a.getKapasitasKursi() <= 0) {
            return "Jumlah kursi harus lebih dari 0.";
        }
        String s = a.getStatusArmada();
        if (!Armada.STATUS_AKTIF.equals(s) && !Armada.STATUS_PERBAIKAN.equals(s)) {
            return "Status wajib dipilih (Aktif atau Perbaikan).";
        }
        return null;
    }

    /** Cek dobel lewat DAO (spasi dan huruf besar kecil diabaikan). Armada yang sedang diubah tidak dihitung dobel. */
    private boolean nomorPolisiSudahAda(Armada a) {
        Armada lain = dao.cariByNoPolisi(a.getNoPolisi());
        return lain != null && lain.getIdArmada() != a.getIdArmada();
    }

    /** Rapikan: hapus spasi berlebih dan jadikan huruf besar (da 1234 ab -> DA 1234 AB). */
    private String rapikan(String nopol) {
        return nopol == null ? "" : nopol.trim().replaceAll("\\s+", " ").toUpperCase();
    }

    /** Pesan galat database yang mudah dibaca, beserta detail penyebabnya bila ada. */
    private String pesanGalat(DataAksesException e) {
        String detail = e.getCause() == null ? "" : "\n\nDetail: " + e.getCause().getMessage();
        return e.getMessage() + detail;
    }
}
