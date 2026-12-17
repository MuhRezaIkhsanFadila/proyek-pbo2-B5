package tripin.model;

/** Data pelanggan yang memesan tiket. */
public class Pelanggan {
    private int idPelanggan;
    private String namaPelanggan;
    private String noIdentitas;
    private String noTelepon;
    private String alamat;

    public Pelanggan() {
    }

    public Pelanggan(int idPelanggan, String namaPelanggan, String noIdentitas, String noTelepon, String alamat) {
        this.idPelanggan = idPelanggan;
        this.namaPelanggan = namaPelanggan;
        this.noIdentitas = noIdentitas;
        this.noTelepon = noTelepon;
        this.alamat = alamat;
    }

    public int getIdPelanggan() { return idPelanggan; }
    public void setIdPelanggan(int idPelanggan) { this.idPelanggan = idPelanggan; }

    public String getNamaPelanggan() { return namaPelanggan; }
    public void setNamaPelanggan(String namaPelanggan) { this.namaPelanggan = namaPelanggan; }

    public String getNoIdentitas() { return noIdentitas; }
    public void setNoIdentitas(String noIdentitas) { this.noIdentitas = noIdentitas; }

    public String getNoTelepon() { return noTelepon; }
    public void setNoTelepon(String noTelepon) { this.noTelepon = noTelepon; }

    public String getAlamat() { return alamat; }
    public void setAlamat(String alamat) { this.alamat = alamat; }

    @Override
    public String toString() {
        return namaPelanggan + " (" + noIdentitas + ")";
    }
}
