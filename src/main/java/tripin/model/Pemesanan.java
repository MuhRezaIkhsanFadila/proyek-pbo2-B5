package tripin.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Transaksi pemesanan tiket (tabel pemesanan) beserta kursi yang dipesan (tabel detail_pemesanan).
 * Nama pelanggan dan rute ikut dibawa untuk ditampilkan di tabel daftar pemesanan.
 */
public class Pemesanan {
    public static final String BAYAR_LUNAS = "Lunas";
    public static final String BAYAR_BELUM_LUNAS = "Belum Lunas";
    public static final String STATUS_AKTIF = "Aktif";
    public static final String STATUS_BATAL = "Batal";

    private int idPemesanan;
    private String kodePemesanan;
    private int idPelanggan;
    private String namaPelanggan;
    private int idJadwal;
    private String keteranganJadwal;
    private int idPetugas;
    private LocalDate tanggalPemesanan;
    private double totalBayar;
    private String statusPembayaran;
    private String statusPemesanan;
    private final List<DetailPemesanan> daftarDetail = new ArrayList<>();

    public Pemesanan() {
        this.statusPembayaran = BAYAR_BELUM_LUNAS;
        this.statusPemesanan = STATUS_AKTIF;
    }

    public int getIdPemesanan() { return idPemesanan; }
    public void setIdPemesanan(int idPemesanan) { this.idPemesanan = idPemesanan; }

    public String getKodePemesanan() { return kodePemesanan; }
    public void setKodePemesanan(String kodePemesanan) { this.kodePemesanan = kodePemesanan; }

    public int getIdPelanggan() { return idPelanggan; }
    public void setIdPelanggan(int idPelanggan) { this.idPelanggan = idPelanggan; }

    public String getNamaPelanggan() { return namaPelanggan; }
    public void setNamaPelanggan(String namaPelanggan) { this.namaPelanggan = namaPelanggan; }

    public int getIdJadwal() { return idJadwal; }
    public void setIdJadwal(int idJadwal) { this.idJadwal = idJadwal; }

    public String getKeteranganJadwal() { return keteranganJadwal; }
    public void setKeteranganJadwal(String keteranganJadwal) { this.keteranganJadwal = keteranganJadwal; }

    public int getIdPetugas() { return idPetugas; }
    public void setIdPetugas(int idPetugas) { this.idPetugas = idPetugas; }

    public LocalDate getTanggalPemesanan() { return tanggalPemesanan; }
    public void setTanggalPemesanan(LocalDate tanggalPemesanan) { this.tanggalPemesanan = tanggalPemesanan; }

    public double getTotalBayar() { return totalBayar; }
    public void setTotalBayar(double totalBayar) { this.totalBayar = totalBayar; }

    public String getStatusPembayaran() { return statusPembayaran; }
    public void setStatusPembayaran(String statusPembayaran) { this.statusPembayaran = statusPembayaran; }

    public String getStatusPemesanan() { return statusPemesanan; }
    public void setStatusPemesanan(String statusPemesanan) { this.statusPemesanan = statusPemesanan; }

    public List<DetailPemesanan> getDaftarDetail() { return daftarDetail; }

    public void tambahDetail(DetailPemesanan detail) {
        daftarDetail.add(detail);
    }

    /** Nomor kursi dipisah koma, contoh "A1, A2". */
    public String getDaftarKursi() {
        return daftarDetail.stream().map(DetailPemesanan::getNomorKursi).collect(Collectors.joining(", "));
    }

    @Override
    public String toString() {
        return kodePemesanan;
    }
}
