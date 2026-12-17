package tripin.dao;

import java.util.List;
import tripin.model.Pelanggan;

/** Kontrak baca data pelanggan yang dibutuhkan halaman pemesanan. */
public interface PelangganDAO {
    Pelanggan cariById(int idPelanggan);

    List<Pelanggan> semua();
}
