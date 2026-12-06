package tripin.model;

/** Data master armada (mobil travel). */
public class Armada {
    public static final String STATUS_AKTIF = "Aktif";
    public static final String STATUS_PERBAIKAN = "Perbaikan";

    private int idArmada;
    private String nomorPolisi;
    private int jumlahKursi;
    private String status;

    public Armada() {
        this.status = STATUS_AKTIF;
    }

    public Armada(int idArmada, String nomorPolisi, int jumlahKursi, String status) {
        this.idArmada = idArmada;
        this.nomorPolisi = nomorPolisi;
        this.jumlahKursi = jumlahKursi;
        this.status = status;
    }

    public int getIdArmada() { return idArmada; }
    public void setIdArmada(int idArmada) { this.idArmada = idArmada; }

    public String getNomorPolisi() { return nomorPolisi; }
    public void setNomorPolisi(String nomorPolisi) { this.nomorPolisi = nomorPolisi; }

    public int getJumlahKursi() { return jumlahKursi; }
    public void setJumlahKursi(int jumlahKursi) { this.jumlahKursi = jumlahKursi; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return nomorPolisi + " (" + jumlahKursi + " kursi)";
    }
}