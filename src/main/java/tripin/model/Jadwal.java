package tripin.model;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Jadwal keberangkatan. Selain kolom tabel jadwal, kelas ini membawa data rute (kota, harga)
 * dan armada (nomor polisi, kapasitas) hasil JOIN, karena keduanya dibutuhkan saat memesan.
 */
public class Jadwal {
    public static final String STATUS_TERJADWAL = "Terjadwal";

    private int idJadwal;
    private int idRute;
    private String kotaAsal;
    private String kotaTujuan;
    private double hargaTiket;
    private int idArmada;
    private String noPolisi;
    private int kapasitasKursi;
    private LocalDate tanggalBerangkat;
    private LocalTime waktuBerangkat;
    private String statusJadwal;

    public Jadwal() {
        this.statusJadwal = STATUS_TERJADWAL;
    }

    public int getIdJadwal() { return idJadwal; }
    public void setIdJadwal(int idJadwal) { this.idJadwal = idJadwal; }

    public int getIdRute() { return idRute; }
    public void setIdRute(int idRute) { this.idRute = idRute; }

    public String getKotaAsal() { return kotaAsal; }
    public void setKotaAsal(String kotaAsal) { this.kotaAsal = kotaAsal; }

    public String getKotaTujuan() { return kotaTujuan; }
    public void setKotaTujuan(String kotaTujuan) { this.kotaTujuan = kotaTujuan; }

    public double getHargaTiket() { return hargaTiket; }
    public void setHargaTiket(double hargaTiket) { this.hargaTiket = hargaTiket; }

    public int getIdArmada() { return idArmada; }
    public void setIdArmada(int idArmada) { this.idArmada = idArmada; }

    public String getNoPolisi() { return noPolisi; }
    public void setNoPolisi(String noPolisi) { this.noPolisi = noPolisi; }

    public int getKapasitasKursi() { return kapasitasKursi; }
    public void setKapasitasKursi(int kapasitasKursi) { this.kapasitasKursi = kapasitasKursi; }

    public LocalDate getTanggalBerangkat() { return tanggalBerangkat; }
    public void setTanggalBerangkat(LocalDate tanggalBerangkat) { this.tanggalBerangkat = tanggalBerangkat; }

    public LocalTime getWaktuBerangkat() { return waktuBerangkat; }
    public void setWaktuBerangkat(LocalTime waktuBerangkat) { this.waktuBerangkat = waktuBerangkat; }

    public String getStatusJadwal() { return statusJadwal; }
    public void setStatusJadwal(String statusJadwal) { this.statusJadwal = statusJadwal; }

    /** Contoh: "2026-12-20 07:00 | Banjarmasin - Banjarbaru | DA 1234 AB". */
    @Override
    public String toString() {
        return tanggalBerangkat + " " + waktuBerangkat + " | " + kotaAsal + " - " + kotaTujuan
                + " | " + noPolisi;
    }
}
