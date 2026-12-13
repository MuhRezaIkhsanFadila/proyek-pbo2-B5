package tripin.dao.memori;

import java.util.ArrayList;
import java.util.List;
import tripin.dao.RuteDAO;
import tripin.model.Rute;

/** Implementasi sementara RuteDAO: data disimpan di memori (hilang saat aplikasi ditutup). */
public class RuteDAOMemori implements RuteDAO {
    private final List<Rute> data = new ArrayList<>();
    private int idBerikut = 1;

    public RuteDAOMemori() {
        // Data contoh agar tabel tidak kosong saat pertama dijalankan.
        tambah(new Rute(0, "Banjarmasin", "Banjarbaru", 35, 40000, true));
        tambah(new Rute(0, "Banjarmasin", "Martapura", 42, 45000, true));
        tambah(new Rute(0, "Banjarmasin", "Kandangan", 135, 100000, true));
    }

    @Override
    public void tambah(Rute rute) {
        rute.setIdRute(idBerikut++);
        data.add(rute);
    }

    @Override
    public void ubah(Rute rute) {
        for (int i = 0; i < data.size(); i++) {
            if (data.get(i).getIdRute() == rute.getIdRute()) {
                data.set(i, rute);
                return;
            }
        }
    }

    @Override
    public void hapus(int idRute) {
        data.removeIf(r -> r.getIdRute() == idRute);
    }

    @Override
    public Rute cariById(int idRute) {
        for (Rute r : data) {
            if (r.getIdRute() == idRute) return r;
        }
        return null;
    }

    @Override
    public Rute cariByKota(String kotaAsal, String kotaTujuan) {
        for (Rute r : data) {
            if (r.getKotaAsal().equalsIgnoreCase(kotaAsal) && r.getKotaTujuan().equalsIgnoreCase(kotaTujuan)) {
                return r;
            }
        }
        return null;
    }

    @Override
    public List<Rute> cari(String kataKunci) {
        String k = kataKunci == null ? "" : kataKunci.trim().toLowerCase();
        List<Rute> hasil = new ArrayList<>();
        for (Rute r : data) {
            if (r.getKotaAsal().toLowerCase().contains(k) || r.getKotaTujuan().toLowerCase().contains(k)) {
                hasil.add(r);
            }
        }
        return hasil;
    }

    @Override
    public List<Rute> semua() {
        return new ArrayList<>(data);
    }
}
