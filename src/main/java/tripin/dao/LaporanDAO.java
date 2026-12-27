/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package tripin.dao;

import java.time.LocalDate;
import java.util.List;
import tripin.model.LaporanPemesanan;
import tripin.model.LaporanPendapatan;

/** Kontrak pembacaan data laporan. Implementasi: dao.jdbc (MySQL). */
public interface LaporanDAO {
    /** Nilai saringan status pembayaran yang berarti tanpa saringan. */
    String SEMUA = "Semua";

    /**
     * Laporan pemesanan pada rentang tanggal pemesanan (kedua ujung ikut dihitung).
     *
     * @param statusPembayaran "Lunas", "Belum Lunas", atau "Semua" (null juga berarti semua)
     */
    List<LaporanPemesanan> laporanPemesanan(LocalDate dari, LocalDate sampai, String statusPembayaran);

    /**
     * Ringkasan pendapatan per rute pada rentang tanggal pemesanan (kedua ujung ikut dihitung),
     * diurutkan dari pendapatan terbesar. Hanya pemesanan Lunas dan Aktif yang dihitung.
     */
    List<LaporanPendapatan> laporanPendapatan(LocalDate dari, LocalDate sampai);
}
