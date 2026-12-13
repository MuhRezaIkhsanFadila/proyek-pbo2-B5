package tripin.dao;

import java.util.List;
import tripin.model.Rute;

/** Kontrak akses data Rute. Implementasi: dao.memori (pengujian) dan dao.jdbc (MySQL). */
public interface RuteDAO {
    /** Menyimpan rute baru dan mengisi idRute pada object yang diberikan. */
    void tambah(Rute rute);

    void ubah(Rute rute);

    void hapus(int idRute);

    Rute cariById(int idRute);

    /** Mencari rute berdasarkan pasangan kota asal dan tujuan (tanpa membedakan huruf besar kecil). Null jika tidak ada. */
    Rute cariByKota(String kotaAsal, String kotaTujuan);

    /** Mencari rute yang kota asal atau kota tujuannya memuat kata kunci. */
    List<Rute> cari(String kataKunci);

    List<Rute> semua();
}
