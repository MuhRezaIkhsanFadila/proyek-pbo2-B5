package tripin.dao.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import tripin.config.Database;
import tripin.dao.DataAksesException;
import tripin.dao.RuteDAO;
import tripin.model.Rute;

/** Implementasi RuteDAO dengan MySQL. Seluruh SQL tabel rute berada di kelas ini. */
public class RuteDAOJdbc implements RuteDAO {
    private static final String SELECT =
            "SELECT id_rute, kota_asal, kota_tujuan, jarak_km, harga_tiket, status_aktif FROM rute";

    @Override
    public List<Rute> semua() {
        return query(SELECT + " ORDER BY kota_asal, kota_tujuan");
    }

    @Override
    public List<Rute> cari(String kataKunci) {
        String pola = "%" + kataKunci + "%";
        return query(SELECT + " WHERE kota_asal LIKE ? OR kota_tujuan LIKE ? ORDER BY kota_asal, kota_tujuan",
                pola, pola);
    }

    @Override
    public Rute cariById(int idRute) {
        List<Rute> hasil = query(SELECT + " WHERE id_rute = ?", idRute);
        return hasil.isEmpty() ? null : hasil.get(0);
    }

    @Override
    public Rute cariByKota(String kotaAsal, String kotaTujuan) {
        // Kolisi bawaan MySQL (utf8mb4_unicode_ci) tidak membedakan huruf besar dan kecil.
        List<Rute> hasil = query(SELECT + " WHERE kota_asal = ? AND kota_tujuan = ?", kotaAsal, kotaTujuan);
        return hasil.isEmpty() ? null : hasil.get(0);
    }

    @Override
    public void tambah(Rute rute) {
        String sql = "INSERT INTO rute (kota_asal, kota_tujuan, jarak_km, harga_tiket, status_aktif) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = Database.buka();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            isiParameter(ps, rute.getKotaAsal(), rute.getKotaTujuan(), rute.getJarakKm(),
                    rute.getHargaTiket(), rute.isStatusAktif());
            ps.executeUpdate();
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                if (kunci.next()) {
                    rute.setIdRute(kunci.getInt(1));
                }
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new DataAksesException("Rute " + rute + " sudah terdaftar.", e);
        } catch (SQLException e) {
            throw new DataAksesException("Rute " + rute + " gagal disimpan.", e);
        }
    }

    @Override
    public void ubah(Rute rute) {
        String sql = "UPDATE rute SET kota_asal = ?, kota_tujuan = ?, jarak_km = ?, harga_tiket = ?, "
                + "status_aktif = ? WHERE id_rute = ?";
        try (Connection conn = Database.buka();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            isiParameter(ps, rute.getKotaAsal(), rute.getKotaTujuan(), rute.getJarakKm(),
                    rute.getHargaTiket(), rute.isStatusAktif(), rute.getIdRute());
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new DataAksesException("Rute " + rute + " sudah terdaftar.", e);
        } catch (SQLException e) {
            throw new DataAksesException("Rute " + rute + " gagal diubah.", e);
        }
    }

    @Override
    public void hapus(int idRute) {
        try (Connection conn = Database.buka();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM rute WHERE id_rute = ?")) {
            ps.setInt(1, idRute);
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            // Ditolak foreign key: rute masih dipakai tabel jadwal
            throw new DataAksesException("Rute tidak dapat dihapus karena sudah dipakai pada jadwal.", e);
        } catch (SQLException e) {
            throw new DataAksesException("Rute gagal dihapus.", e);
        }
    }

    /** Menjalankan SELECT dengan parameter lalu mengubah setiap baris menjadi object Rute. */
    private List<Rute> query(String sql, Object... parameter) {
        try (Connection conn = Database.buka();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            isiParameter(ps, parameter);
            try (ResultSet rs = ps.executeQuery()) {
                List<Rute> hasil = new ArrayList<>();
                while (rs.next()) {
                    hasil.add(keRute(rs));
                }
                return hasil;
            }
        } catch (SQLException e) {
            throw new DataAksesException("Data rute gagal dibaca.", e);
        }
    }

    /** Mengisi tanda tanya pada SQL secara berurutan, dimulai dari nomor 1. */
    private static void isiParameter(PreparedStatement ps, Object... nilai) throws SQLException {
        for (int i = 0; i < nilai.length; i++) {
            ps.setObject(i + 1, nilai[i]);
        }
    }

    private static Rute keRute(ResultSet rs) throws SQLException {
        return new Rute(rs.getInt("id_rute"), rs.getString("kota_asal"), rs.getString("kota_tujuan"),
                rs.getDouble("jarak_km"), rs.getDouble("harga_tiket"), rs.getBoolean("status_aktif"));
    }
}
