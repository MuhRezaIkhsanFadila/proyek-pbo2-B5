package tripin.controller;

import java.time.LocalDate;
import java.util.List;
import tripin.dao.DataAksesException;
import tripin.dao.LaporanDAO;
import tripin.model.LaporanPendapatan;
import tripin.view.PendapatanPanel;

/** Penghubung PendapatanPanel dan LaporanDAO (laporan ringkasan pendapatan per rute). */
public class PendapatanController {

    private final LaporanDAO dao;
    private final PendapatanPanel view;

    public PendapatanController(LaporanDAO dao, PendapatanPanel view) {
        this.dao = dao;
        this.view = view;
        this.view.setController(this);
    }

    /** Memuat ringkasan pendapatan pada periode tanggal pemesanan. */
    public void cari(LocalDate dari, LocalDate sampai) {
        if (dari == null || sampai == null) {
            view.tampilkanKesalahan("Tanggal awal dan akhir wajib diisi.");
            return;
        }
        if (dari.isAfter(sampai)) {
            view.tampilkanKesalahan("Tanggal awal tidak boleh melewati tanggal akhir.");
            return;
        }
        try {
            List<LaporanPendapatan> hasil = dao.laporanPendapatan(dari, sampai);
            view.tampilkanData(hasil);
            if (hasil.isEmpty()) {
                view.tampilkanInfo("Tidak ada pendapatan pada periode tersebut.");
            }
        } catch (DataAksesException e) {
            view.tampilkanKesalahan(e.getMessage());
        }
    }
}
