package tripin.model;

/** Data master rute perjalanan antarkota. */
public class Rute {
    private int idRute;
    private String kotaAsal;
    private String kotaTujuan;
    private double jarakKm;
    private double hargaTiket;
    private boolean statusAktif;

    public Rute() {
        this.statusAktif = true;
    }

    public Rute(int idRute, String kotaAsal, String kotaTujuan,
                double jarakKm, double hargaTiket, boolean statusAktif) {
        this.idRute = idRute;
        this.kotaAsal = kotaAsal;
        this.kotaTujuan = kotaTujuan;
        this.jarakKm = jarakKm;
        this.hargaTiket = hargaTiket;
        this.statusAktif = statusAktif;
    }

    public int getIdRute() { return idRute; }
    public void setIdRute(int idRute) { this.idRute = idRute; }

    public String getKotaAsal() { return kotaAsal; }
    public void setKotaAsal(String kotaAsal) { this.kotaAsal = kotaAsal; }

    public String getKotaTujuan() { return kotaTujuan; }
    public void setKotaTujuan(String kotaTujuan) { this.kotaTujuan = kotaTujuan; }

    public double getJarakKm() { return jarakKm; }
    public void setJarakKm(double jarakKm) { this.jarakKm = jarakKm; }

    public double getHargaTiket() { return hargaTiket; }
    public void setHargaTiket(double hargaTiket) { this.hargaTiket = hargaTiket; }

    public boolean isStatusAktif() { return statusAktif; }
    public void setStatusAktif(boolean statusAktif) { this.statusAktif = statusAktif; }

    @Override
    public String toString() {
        return kotaAsal + " - " + kotaTujuan;
    }
}
