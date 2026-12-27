package tripin.model;

/** Satu baris laporan pendapatan: ringkasan pemesanan Lunas dan Aktif pada satu rute. */
public class LaporanPendapatan {
    private final String rute;
    private final int jumlahPemesanan;
    private final int jumlahKursi;
    private final double totalPendapatan;

    public LaporanPendapatan(String rute, int jumlahPemesanan, int jumlahKursi, double totalPendapatan) {
        this.rute = rute;
        this.jumlahPemesanan = jumlahPemesanan;
        this.jumlahKursi = jumlahKursi;
        this.totalPendapatan = totalPendapatan;
    }

    public String getRute() {
        return rute;
    }

    public int getJumlahPemesanan() {
        return jumlahPemesanan;
    }

    public int getJumlahKursi() {
        return jumlahKursi;
    }

    public double getTotalPendapatan() {
        return totalPendapatan;
    }
}
