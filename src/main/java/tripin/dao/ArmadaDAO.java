package tripin.dao;

import java.util.List;
import tripin.model.Armada;

/** Kontrak akses data Armada. Implementasi: dao.memori (sekarang), dao.jdbc (tahap database). */
public interface ArmadaDAO {
    void tambah(Armada armada);

    void ubah(Armada armada);

    void hapus(int idArmada);

    Armada cariById(int idArmada);

    List<Armada> semua();
}