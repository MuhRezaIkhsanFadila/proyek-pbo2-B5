package tripin.controller;

import tripin.dao.DataAksesException;
import tripin.dao.RuteDAO;
import tripin.model.Rute;
import tripin.view.RutePanel;

/** Penghubung RutePanel dan RuteDAO. Validasi input dilakukan di sini, bukan di view. */
public class RuteController {
    /** Batas dari tabel rute: VARCHAR(50), DECIMAL(7,2), DECIMAL(12,2). */
    private static final int PANJANG_KOTA_MAKS = 50;
    private static final double JARAK_MAKS = 99_999.99;
    private static final double HARGA_MAKS = 9_999_999_999.99;

    private final RuteDAO dao;
    private final RutePanel view;

    public RuteController(RuteDAO dao, RutePanel view) {
        this.dao = dao;
        this.view = view;
        this.view.setController(this);
    }

    /**
     * Memuat semua rute ke tabel. Tidak dibungkus jalankan() karena saat aplikasi dibuka
     * kegagalannya ditangani MainApp.muatAwal().
     */
    public void muatData() {
        view.tampilkanData(dao.semua());
    }

    public Rute cariById(int idRute) {
        Rute[] hasil = new Rute[1];
        jalankan(() -> hasil[0] = dao.cariById(idRute));
        return hasil[0];
    }

    /** Pencarian dikerjakan database lewat DAO; kata kunci kosong menampilkan semua rute. */
    public void cari(String kataKunci) {
        String k = kataKunci == null ? "" : kataKunci.trim();
        jalankan(() -> view.tampilkanData(k.isEmpty() ? dao.semua() : dao.cari(k)));
    }

    /** Menambah rute baru (id = 0) atau mengubah rute yang sudah ada. */
    public void simpan(Rute rute) {
        rute.setKotaAsal(rapikan(rute.getKotaAsal()));
        rute.setKotaTujuan(rapikan(rute.getKotaTujuan()));

        String galat = validasi(rute);
        if (galat != null) {
            view.tampilkanKesalahan(galat);
            return;
        }
        jalankan(() -> {
            if (ruteSudahAda(rute)) {
                view.tampilkanKesalahan("Rute " + rute.getKotaAsal() + " - " + rute.getKotaTujuan()
                        + " sudah terdaftar.");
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
        });
    }

    public void hapus(int idRute) {
        jalankan(() -> {
            dao.hapus(idRute);
            view.tampilkanPesan("Rute berhasil dihapus.");
            view.kosongkanForm();
            muatData();
        });
    }

    /**
     * Menjalankan aksi yang memakai database. Bila gagal (MySQL mati, data dipakai jadwal,
     * data ganda), pengguna mendapat pesan yang jelas dan aplikasi tidak berhenti.
     */
    private void jalankan(Runnable aksi) {
        try {
            aksi.run();
        } catch (DataAksesException e) {
            view.tampilkanKesalahan(e.getMessage());
        }
    }

    private String validasi(Rute r) {
        if (r.getKotaAsal().isEmpty() || r.getKotaTujuan().isEmpty()) {
            return "Kota asal dan kota tujuan wajib diisi.";
        }
        if (!formatKotaBenar(r.getKotaAsal()) || !formatKotaBenar(r.getKotaTujuan())) {
            return "Nama kota hanya boleh berisi huruf, spasi, titik, atau tanda hubung.";
        }
        if (r.getKotaAsal().length() > PANJANG_KOTA_MAKS || r.getKotaTujuan().length() > PANJANG_KOTA_MAKS) {
            return "Nama kota paling banyak " + PANJANG_KOTA_MAKS + " karakter.";
        }
        if (r.getKotaAsal().equalsIgnoreCase(r.getKotaTujuan())) {
            return "Kota asal dan kota tujuan tidak boleh sama.";
        }
        if (r.getJarakKm() <= 0) {
            return "Jarak harus lebih dari 0 km.";
        }
        if (r.getJarakKm() > JARAK_MAKS) {
            return "Jarak terlalu besar (maksimal 99.999,99 km).";
        }
        if (r.getHargaTiket() < 0) {
            return "Harga tiket tidak boleh negatif.";
        }
        if (r.getHargaTiket() > HARGA_MAKS) {
            return "Harga tiket terlalu besar.";
        }
        return null;
    }

    /** Cek rute ganda. Rute yang sedang diubah tidak dihitung ganda dengan dirinya sendiri. */
    private boolean ruteSudahAda(Rute r) {
        Rute lama = dao.cariByKota(r.getKotaAsal(), r.getKotaTujuan());
        return lama != null && lama.getIdRute() != r.getIdRute();
    }

    private boolean formatKotaBenar(String kota) {
        return kota.matches("[\\p{L} .\\-]+");
    }

    /** Hapus spasi di awal/akhir dan spasi ganda di tengah. */
    private String rapikan(String teks) {
        return teks == null ? "" : teks.trim().replaceAll("\\s+", " ");
    }
}
