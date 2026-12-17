package tripin.service;

/** Pemesanan ditolak karena aturan bisnis (data kosong, kursi terpesan, melebihi kapasitas, dan sebagainya). */
public class PemesananException extends RuntimeException {
    public PemesananException(String pesan) {
        super(pesan);
    }
}
