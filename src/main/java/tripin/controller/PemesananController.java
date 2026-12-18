package tripin.controller;

import java.util.ArrayList;
import java.util.List;
import tripin.dao.DataAksesException;
import tripin.dao.JadwalDAO;
import tripin.dao.PelangganDAO;
import tripin.model.Jadwal;
import tripin.model.Pelanggan;
import tripin.model.Pemesanan;
import tripin.service.PemesananException;
import tripin.service.PemesananService;
import tripin.view.PemesananPanel;

/**
 * Penghubung PemesananPanel dan PemesananService. Controller hanya menyiapkan input dari layar
 * dan menampilkan hasilnya; aturan pemesanan (kursi terpesan, kapasitas, total, transaksi) ada di service.
 */
public class PemesananController {
    private final PemesananService service;
    private final JadwalDAO jadwalDao;
    private final PelangganDAO pelangganDao;
    private final PemesananPanel view;
    private final int idPetugas;

    /**
     * @param idPetugas petugas yang tercatat pada pemesanan; aplikasi belum memiliki login,
     *                  sehingga MainApp memberi id petugas bawaan dari data contoh
     */
    public PemesananController(PemesananService service, JadwalDAO jadwalDao, PelangganDAO pelangganDao,
                               PemesananPanel view, int idPetugas) {
        this.service = service;
        this.jadwalDao = jadwalDao;
        this.pelangganDao = pelangganDao;
        this.view = view;
        this.idPetugas = idPetugas;
        this.view.setController(this);
    }

    /**
     * Memuat daftar jadwal, pelanggan, dan pemesanan. Galat database sengaja dilempar ke pemanggil
     * (MainApp) agar ditampilkan satu kali saat aplikasi dibuka.
     */
    public void muatData() {
        view.tampilkanJadwal(jadwalDao.semuaTerjadwal());
        view.tampilkanPelanggan(pelangganDao.semua());
        view.tampilkanData(service.semua());
    }

    /** Untuk tombol Muat Ulang: galat ditampilkan sebagai pesan, bukan membuat aplikasi berhenti. */
    public void muatUlang() {
        jalankan(this::muatData);
    }

    /** Menampilkan kursi yang sudah terpesan pada jadwal yang dipilih. */
    public void pilihJadwal(Jadwal jadwal) {
        if (jadwal == null) {
            view.tampilkanInfo("Pilih jadwal untuk melihat kursi yang sudah terpesan.");
            return;
        }
        jalankan(() -> {
            List<String> terpesan = service.kursiTerpesan(jadwal.getIdJadwal());
            int sisa = Math.max(jadwal.getKapasitasKursi() - terpesan.size(), 0);
            String daftar = terpesan.isEmpty() ? "belum ada" : String.join(", ", terpesan);
            view.tampilkanInfo("Kapasitas " + jadwal.getKapasitasKursi() + " kursi, sisa " + sisa
                    + ". Kursi terpesan: " + daftar + ". Harga per kursi: "
                    + String.format("Rp %,.0f", jadwal.getHargaTiket()) + ".");
        });
    }

    /** Memesan tiket. Isian yang kurang atau melanggar aturan ditolak service dengan pesan yang jelas. */
    public void pesan(Pelanggan pelanggan, Jadwal jadwal, String kursiTeks, String statusBayar) {
        jalankan(() -> {
            int idPelanggan = pelanggan == null ? 0 : pelanggan.getIdPelanggan();
            int idJadwal = jadwal == null ? 0 : jadwal.getIdJadwal();
            Pemesanan hasil = service.pesanTiket(idPelanggan, idJadwal, pecahKursi(kursiTeks),
                    statusBayar, idPetugas);
            view.tampilkanPesan("Pemesanan berhasil.\n\nKode: " + hasil.getKodePemesanan()
                    + "\nKursi: " + hasil.getDaftarKursi()
                    + "\nTotal: " + String.format("Rp %,.0f", hasil.getTotalBayar())
                    + "\nPembayaran: " + hasil.getStatusPembayaran());
            view.kosongkanForm();
            muatData();
        });
    }

    /** Memecah isian kursi ("A1, A2; A3") menjadi daftar; rapikan huruf dan cek ganda dilakukan service. */
    static List<String> pecahKursi(String teks) {
        List<String> hasil = new ArrayList<>();
        if (teks == null) {
            return hasil;
        }
        for (String bagian : teks.split("[,;\\s]+")) {
            if (!bagian.isBlank()) {
                hasil.add(bagian);
            }
        }
        return hasil;
    }

    /** Menjalankan aksi; penolakan aturan dan kegagalan database ditampilkan sebagai pesan. */
    private void jalankan(Runnable aksi) {
        try {
            aksi.run();
        } catch (PemesananException e) {
            view.tampilkanKesalahan(e.getMessage());
        } catch (DataAksesException e) {
            String detail = e.getCause() == null ? "" : "\n\nDetail: " + e.getCause().getMessage();
            view.tampilkanKesalahan(e.getMessage() + detail);
        }
    }
}
