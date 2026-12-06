package tripin.model;

/** Data master armada (mobil travel). */
public class Armada {
    public static final String STATUS_AKTIF = "Aktif";
    public static final String STATUS_PERBAIKAN = "Perbaikan";

    private int idArmada;
    private String noPolisi;
    private String jenisKendaraan;
    private int kapasitasKursi;
    private String statusArmada;

    public Armada() {
        this.statusArmada = STATUS_AKTIF;
    }

    public Armada(int idArmada, String noPolisi, String jenisKendaraan, int kapasitasKursi, String statusArmada) {
        this.idArmada = idArmada;
        this.noPolisi = noPolisi;
        this.jenisKendaraan = jenisKendaraan;
        this.kapasitasKursi = kapasitasKursi;
        this.statusArmada = statusArmada;
    }

    public int getIdArmada() { return idArmada; }
    public void setIdArmada(int idArmada) { this.idArmada = idArmada; }

    public String getNoPolisi() { return noPolisi; }
    public void setNoPolisi(String noPolisi) { this.noPolisi = noPolisi; }

    public String getJenisKendaraan() { return jenisKendaraan; }
    public void setJenisKendaraan(String jenisKendaraan) { this.jenisKendaraan = jenisKendaraan; }

    public int getKapasitasKursi() { return kapasitasKursi; }
    public void setKapasitasKursi(int kapasitasKursi) { this.kapasitasKursi = kapasitasKursi; }

    public String getStatusArmada() { return statusArmada; }
    public void setStatusArmada(String statusArmada) { this.statusArmada = statusArmada; }

    @Override
    public String toString() {
        return noPolisi + " (" + kapasitasKursi + " kursi)";
    }
}