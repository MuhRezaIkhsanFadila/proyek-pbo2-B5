package tripin.model;

/** Satu kursi di dalam pemesanan. Harga tiket disalin dari rute saat memesan. */
public class DetailPemesanan {
    private int idDetail;
    private int idPemesanan;
    private int idJadwal;
    private String nomorKursi;
    private double hargaTiket;

    public DetailPemesanan() {
    }

    public DetailPemesanan(int idDetail, int idPemesanan, int idJadwal, String nomorKursi, double hargaTiket) {
        this.idDetail = idDetail;
        this.idPemesanan = idPemesanan;
        this.idJadwal = idJadwal;
        this.nomorKursi = nomorKursi;
        this.hargaTiket = hargaTiket;
    }

    public int getIdDetail() { return idDetail; }
    public void setIdDetail(int idDetail) { this.idDetail = idDetail; }

    public int getIdPemesanan() { return idPemesanan; }
    public void setIdPemesanan(int idPemesanan) { this.idPemesanan = idPemesanan; }

    public int getIdJadwal() { return idJadwal; }
    public void setIdJadwal(int idJadwal) { this.idJadwal = idJadwal; }

    public String getNomorKursi() { return nomorKursi; }
    public void setNomorKursi(String nomorKursi) { this.nomorKursi = nomorKursi; }

    public double getHargaTiket() { return hargaTiket; }
    public void setHargaTiket(double hargaTiket) { this.hargaTiket = hargaTiket; }
}
