package tripin.controller;

import java.util.ArrayList;
import java.util.List;
import tripin.dao.RuteDAO;
import tripin.model.Rute;
import tripin.view.RutePanel;

/** Penghubung RutePanel dan RuteDAO. Validasi input dilakukan di sini, bukan di view. */
public class RuteController {
    private final RuteDAO dao;
    private final RutePanel view;

    public RuteController(RuteDAO dao, RutePanel view) {
        this.dao = dao;
        this.view = view;
        this.view.setController(this);
    }

    public void muatData() {
        view.tampilkanData(dao.semua());
    }

    public Rute cariById(int idRute) {
        return dao.cariById(idRute);
    }

    public void cari(String kata) {
        String k = kata == null ? "" : kata.trim().toLowerCase();
        List<Rute> hasil = new ArrayList<>();
        for (Rute r : dao.semua()) {
            if (r.getKotaAsal().toLowerCase().contains(k) || r.getKotaTujuan().toLowerCase().contains(k)) {
                hasil.add(r);
            }
        }
        view.tampilkanData(hasil);
    }

    /** Menambah rute baru (id = 0) atau mengubah rute yang sudah ada. */
    public void simpan(Rute rute) {
        String galat = validasi(rute);
        if (galat != null) {
            view.tampilkanPesan(galat);
            return;
        }
        if (rute.getIdRute() == 0) {
            dao.tambah(rute);
            view.tampilkanPesan("Rute berhasil ditambahkan.");
        } else {
            dao.ubah(rute);
            view.tampilkanPesan("Rute berhasil diubah.");
        }
        view.kosongkanForm();
        muatData();
    }

    public void hapus(int idRute) {
        dao.hapus(idRute);
        view.tampilkanPesan("Rute berhasil dihapus.");
        view.kosongkanForm();
        muatData();
    }

    private String validasi(Rute r) {
        if (r.getKotaAsal().isBlank() || r.getKotaTujuan().isBlank()) {
            return "Kota asal dan kota tujuan wajib diisi.";
        }
        if (r.getKotaAsal().equalsIgnoreCase(r.getKotaTujuan())) {
            return "Kota asal dan kota tujuan tidak boleh sama.";
        }
        if (r.getJarakKm() <= 0) {
            return "Jarak harus lebih dari 0 km.";
        }
        if (r.getHargaTiket() < 0) {
            return "Harga tiket tidak boleh negatif.";
        }
        return null;
    }
}
