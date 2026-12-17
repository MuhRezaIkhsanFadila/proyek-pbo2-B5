package tripin.dao;

import java.util.List;
import tripin.model.Jadwal;

/** Kontrak baca data jadwal, lengkap dengan rute (harga) dan armada (kapasitas) hasil JOIN. */
public interface JadwalDAO {
    /** Null bila jadwal tidak ada. */
    Jadwal cariById(int idJadwal);

    /** Jadwal berstatus Terjadwal yang belum lewat tanggalnya, urut tanggal dan jam. */
    List<Jadwal> semuaTerjadwal();
}
