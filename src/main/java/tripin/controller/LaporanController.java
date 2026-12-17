/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package tripin.controller;

import java.time.LocalDate;
import tripin.dao.DataAksesException;
import tripin.dao.LaporanDAO;
import tripin.view.LaporanPanel;

/** Penghubung LaporanPanel dan LaporanDAO. */
public class LaporanController {

    private final LaporanDAO dao;
    private final LaporanPanel view;

    public LaporanController(LaporanDAO dao, LaporanPanel view) {
        this.dao = dao;
        this.view = view;
        this.view.setController(this);
    }

    /** Memuat laporan berdasarkan tanggal dan status pembayaran. */
    public void cari(LocalDate dari, LocalDate sampai, String statusPembayaran) {
        if (dari == null || sampai == null) {
            view.tampilkanKesalahan("Tanggal awal dan akhir wajib diisi.");
            return;
        }

        if (dari.isAfter(sampai)) {
            view.tampilkanKesalahan("Tanggal awal tidak boleh melewati tanggal akhir.");
            return;
        }

        try {
            view.tampilkanData(dao.laporanPemesanan(dari, sampai, statusPembayaran));
        } catch (DataAksesException e) {
            view.tampilkanKesalahan(e.getMessage());
        }
    }
}
