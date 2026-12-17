/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package tripin.model;

import java.time.LocalDate;

/** Satu baris Laporan Pemesanan: hasil gabungan pemesanan, pelanggan, jadwal, rute, dan kursi. */
public class LaporanPemesanan {
    private final String kodePemesanan;
    private final LocalDate tanggalPemesanan;
    private final String namaPelanggan;
    private final String rute;
    private final LocalDate tanggalBerangkat;
    private final String daftarKursi;
    private final int jumlahKursi;
    private final String statusPembayaran;
    private final String statusPemesanan;
    private final double totalBayar;

    public LaporanPemesanan(String kodePemesanan, LocalDate tanggalPemesanan, String namaPelanggan,
                            String rute, LocalDate tanggalBerangkat, String daftarKursi, int jumlahKursi,
                            String statusPembayaran, String statusPemesanan, double totalBayar) {
        this.kodePemesanan = kodePemesanan;
        this.tanggalPemesanan = tanggalPemesanan;
        this.namaPelanggan = namaPelanggan;
        this.rute = rute;
        this.tanggalBerangkat = tanggalBerangkat;
        this.daftarKursi = daftarKursi;
        this.jumlahKursi = jumlahKursi;
        this.statusPembayaran = statusPembayaran;
        this.statusPemesanan = statusPemesanan;
        this.totalBayar = totalBayar;
    }

    public String getKodePemesanan() { return kodePemesanan; }
    public LocalDate getTanggalPemesanan() { return tanggalPemesanan; }
    public String getNamaPelanggan() { return namaPelanggan; }
    public String getRute() { return rute; }
    public LocalDate getTanggalBerangkat() { return tanggalBerangkat; }
    public String getDaftarKursi() { return daftarKursi; }
    public int getJumlahKursi() { return jumlahKursi; }
    public String getStatusPembayaran() { return statusPembayaran; }
    public String getStatusPemesanan() { return statusPemesanan; }
    public double getTotalBayar() { return totalBayar; }
}