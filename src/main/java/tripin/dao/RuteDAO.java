package tripin.dao;

import java.util.List;
import tripin.model.Rute;

/** Kontrak akses data Rute. Implementasi: dao.memori (sekarang), dao.jdbc (tahap database). */
public interface RuteDAO {
    void tambah(Rute rute);

    void ubah(Rute rute);

    void hapus(int idRute);

    Rute cariById(int idRute);

    List<Rute> semua();
}
