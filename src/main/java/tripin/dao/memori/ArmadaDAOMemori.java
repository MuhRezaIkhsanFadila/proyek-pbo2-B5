package tripin.dao.memori;

import java.util.ArrayList;
import java.util.List;
import tripin.dao.ArmadaDAO;
import tripin.model.Armada;

/** Implementasi sementara ArmadaDAO: data disimpan di memori (hilang saat aplikasi ditutup). */
public class ArmadaDAOMemori implements ArmadaDAO {
    private final List<Armada> data = new ArrayList<>();
    private int idBerikut = 1;

    public ArmadaDAOMemori() {
        // Data contoh agar tabel tidak kosong saat pertama dijalankan.
        tambah(new Armada(0, "DA 1234 AB", "Toyota Avanza", 7, Armada.STATUS_AKTIF));
        tambah(new Armada(0, "DA 5678 CD", "Toyota HiAce", 10, Armada.STATUS_AKTIF));
        tambah(new Armada(0, "DA 9012 EF", "Daihatsu Xenia", 7, Armada.STATUS_PERBAIKAN));
    }

    @Override
    public void tambah(Armada armada) {
        armada.setIdArmada(idBerikut++);
        data.add(armada);
    }

    @Override
    public void ubah(Armada armada) {
        for (int i = 0; i < data.size(); i++) {
            if (data.get(i).getIdArmada() == armada.getIdArmada()) {
                data.set(i, armada);
                return;
            }
        }
    }

    @Override
    public void hapus(int idArmada) {
        data.removeIf(a -> a.getIdArmada() == idArmada);
    }

    @Override
    public Armada cariById(int idArmada) {
        for (Armada a : data) {
            if (a.getIdArmada() == idArmada) return a;
        }
        return null;
    }

    @Override
    public Armada cariByNoPolisi(String noPolisi) {
        String dicari = noPolisi == null ? "" : noPolisi.replaceAll("\\s+", "");
        for (Armada a : data) {
            if (a.getNoPolisi().replaceAll("\\s+", "").equalsIgnoreCase(dicari)) {
                return a;
            }
        }
        return null;
    }

    @Override
    public List<Armada> cari(String kataKunci) {
        String k = kataKunci == null ? "" : kataKunci.trim().toLowerCase();
        List<Armada> hasil = new ArrayList<>();
        for (Armada a : data) {
            if (a.getNoPolisi().toLowerCase().contains(k) || a.getJenisKendaraan().toLowerCase().contains(k)) {
                hasil.add(a);
            }
        }
        return hasil;
    }

    @Override
    public List<Armada> semua() {
        return new ArrayList<>(data);
    }
}