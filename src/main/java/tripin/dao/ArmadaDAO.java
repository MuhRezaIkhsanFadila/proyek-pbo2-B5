package tripin.dao;

import java.util.List;
import tripin.model.Armada;

/** Kontrak akses data Armada. Implementasi: dao.memori (pengujian) dan dao.jdbc (MySQL). */
public interface ArmadaDAO {
    /** Menyimpan armada baru dan mengisi idArmada pada object yang diberikan. */
    void tambah(Armada armada);

    void ubah(Armada armada);

    void hapus(int idArmada);

    Armada cariById(int idArmada);

    /** Mencari armada berdasarkan nomor polisi, spasi dan huruf besar kecil diabaikan. Null jika tidak ada. */
    Armada cariByNoPolisi(String noPolisi);

    /** Mencari armada yang nomor polisi atau jenis kendaraannya memuat kata kunci. */
    List<Armada> cari(String kataKunci);

    List<Armada> semua();
}
