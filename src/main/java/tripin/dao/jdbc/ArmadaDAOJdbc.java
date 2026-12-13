/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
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
import tripin.dao.ArmadaDAO;
import tripin.dao.DataAksesException;
import tripin.model.Armada;

/** Implementasi ArmadaDAO dengan MySQL. Seluruh SQL tabel armada berada di kelas ini. */
public class ArmadaDAOJdbc implements ArmadaDAO {
    private static final String SELECT =
            "SELECT id_armada, no_polisi, jenis_kendaraan, kapasitas_kursi, status_armada FROM armada";

    @Override
    public List<Armada> semua() {
        return query(SELECT + " ORDER BY no_polisi");
    }

    @Override
    public List<Armada> cari(String kataKunci) {
        String pola = "%" + kataKunci + "%";
        return query(SELECT + " WHERE no_polisi LIKE ? OR jenis_kendaraan LIKE ? ORDER BY no_polisi",
                pola, pola);
    }

    @Override
    public Armada cariById(int idArmada) {
        List<Armada> hasil = query(SELECT + " WHERE id_armada = ?", idArmada);
        return hasil.isEmpty() ? null : hasil.get(0);
    }

    @Override
    public Armada cariByNoPolisi(String noPolisi) {
        // Spasi diabaikan di kedua sisi; huruf besar kecil diabaikan oleh kolisi utf8mb4_unicode_ci.
        String tanpaSpasi = noPolisi == null ? "" : noPolisi.replace(" ", "");
        List<Armada> hasil = query(SELECT + " WHERE REPLACE(no_polisi, ' ', '') = ?", tanpaSpasi);
        return hasil.isEmpty() ? null : hasil.get(0);
    }

    @Override
    public void tambah(Armada armada) {
        String sql = "INSERT INTO armada (no_polisi, jenis_kendaraan, kapasitas_kursi, status_armada) "
                + "VALUES (?, ?, ?, ?)";
        try (Connection conn = Database.buka();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            isiParameter(ps, armada.getNoPolisi(), armada.getJenisKendaraan(),
                    armada.getKapasitasKursi(), armada.getStatusArmada());
            ps.executeUpdate();
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                if (kunci.next()) {
                    armada.setIdArmada(kunci.getInt(1));
                }
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new DataAksesException("Nomor polisi " + armada.getNoPolisi() + " sudah terdaftar.", e);
        } catch (SQLException e) {
            throw new DataAksesException("Armada " + armada.getNoPolisi() + " gagal disimpan.", e);
        }
    }

    @Override
    public void ubah(Armada armada) {
        String sql = "UPDATE armada SET no_polisi = ?, jenis_kendaraan = ?, kapasitas_kursi = ?, "
                + "status_armada = ? WHERE id_armada = ?";
        try (Connection conn = Database.buka();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            isiParameter(ps, armada.getNoPolisi(), armada.getJenisKendaraan(),
                    armada.getKapasitasKursi(), armada.getStatusArmada(), armada.getIdArmada());
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new DataAksesException("Nomor polisi " + armada.getNoPolisi() + " sudah terdaftar.", e);
        } catch (SQLException e) {
            throw new DataAksesException("Armada " + armada.getNoPolisi() + " gagal diubah.", e);
        }
    }

    @Override
    public void hapus(int idArmada) {
        try (Connection conn = Database.buka();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM armada WHERE id_armada = ?")) {
            ps.setInt(1, idArmada);
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            // Ditolak foreign key: armada masih dipakai tabel jadwal
            throw new DataAksesException("Armada tidak dapat dihapus karena sudah dipakai pada jadwal.", e);
        } catch (SQLException e) {
            throw new DataAksesException("Armada gagal dihapus.", e);
        }
    }

    /** Menjalankan SELECT dengan parameter lalu mengubah setiap baris menjadi object Armada. */
    private List<Armada> query(String sql, Object... parameter) {
        try (Connection conn = Database.buka();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            isiParameter(ps, parameter);
            try (ResultSet rs = ps.executeQuery()) {
                List<Armada> hasil = new ArrayList<>();
                while (rs.next()) {
                    hasil.add(keArmada(rs));
                }
                return hasil;
            }
        } catch (SQLException e) {
            throw new DataAksesException("Data armada gagal dibaca.", e);
        }
    }

    /** Mengisi tanda tanya pada SQL secara berurutan, dimulai dari nomor 1. */
    private static void isiParameter(PreparedStatement ps, Object... nilai) throws SQLException {
        for (int i = 0; i < nilai.length; i++) {
            ps.setObject(i + 1, nilai[i]);
        }
    }

    private static Armada keArmada(ResultSet rs) throws SQLException {
        return new Armada(rs.getInt("id_armada"), rs.getString("no_polisi"),
                rs.getString("jenis_kendaraan"), rs.getInt("kapasitas_kursi"),
                rs.getString("status_armada"));
    }
}