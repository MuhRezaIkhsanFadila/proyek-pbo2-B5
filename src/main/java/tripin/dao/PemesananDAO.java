package tripin.dao;

import java.sql.Connection;
import java.util.List;
import tripin.model.DetailPemesanan;
import tripin.model.Pemesanan;

/**
 * Kontrak akses data pemesanan. Method yang menerima Connection dipakai di dalam transaksi:
 * koneksi dibuka, di-commit, di-rollback, dan ditutup oleh PemesananService, bukan oleh DAO.
 */
public interface PemesananDAO {
    /** Mengunci baris jadwal (SELECT ... FOR UPDATE) agar dua pemesanan pada jadwal yang sama berjalan bergiliran. */
    void kunciJadwal(Connection conn, int idJadwal);

    /** Nomor kursi milik pemesanan berstatus Aktif pada jadwal tersebut. */
    List<String> kursiTerpesan(Connection conn, int idJadwal);

    /** Kode pemesanan terbesar yang diawali awalan (contoh "TRP-20261217-"), null bila belum ada. */
    String kodeTerakhir(Connection conn, String awalan);

    /** Menyimpan baris pemesanan dan mengisi idPemesanan pada object yang diberikan. */
    void tambah(Connection conn, Pemesanan pemesanan);

    /** Menyimpan satu kursi dan mengisi idDetail pada object yang diberikan. */
    void tambahDetail(Connection conn, DetailPemesanan detail);

    /** Semua pemesanan (terbaru di atas) beserta nama pelanggan, jadwal, dan kursinya. Membuka koneksi sendiri. */
    List<Pemesanan> semua();
}
