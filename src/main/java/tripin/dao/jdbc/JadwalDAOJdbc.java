package tripin.dao.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import tripin.config.Database;
import tripin.dao.DataAksesException;
import tripin.dao.JadwalDAO;
import tripin.model.Jadwal;

/** Implementasi JadwalDAO dengan MySQL: jadwal di-JOIN dengan rute dan armada. */
public class JadwalDAOJdbc implements JadwalDAO {
    private static final String SELECT =
            "SELECT j.id_jadwal, j.id_rute, r.kota_asal, r.kota_tujuan, r.harga_tiket, "
            + "j.id_armada, a.no_polisi, a.kapasitas_kursi, j.tanggal_berangkat, j.waktu_berangkat, j.status_jadwal "
            + "FROM jadwal j "
            + "JOIN rute r ON r.id_rute = j.id_rute "
            + "JOIN armada a ON a.id_armada = j.id_armada";

    @Override
    public Jadwal cariById(int idJadwal) {
        List<Jadwal> hasil = query(SELECT + " WHERE j.id_jadwal = ?", idJadwal);
        return hasil.isEmpty() ? null : hasil.get(0);
    }

    @Override
    public List<Jadwal> semuaTerjadwal() {
        return query(SELECT + " WHERE j.status_jadwal = ? AND j.tanggal_berangkat >= CURDATE() "
                + "ORDER BY j.tanggal_berangkat, j.waktu_berangkat", Jadwal.STATUS_TERJADWAL);
    }

    private List<Jadwal> query(String sql, Object... parameter) {
        try (Connection conn = Database.buka();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < parameter.length; i++) {
                ps.setObject(i + 1, parameter[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<Jadwal> hasil = new ArrayList<>();
                while (rs.next()) {
                    hasil.add(keJadwal(rs));
                }
                return hasil;
            }
        } catch (SQLException e) {
            throw new DataAksesException("Data jadwal gagal dibaca.", e);
        }
    }

    private static Jadwal keJadwal(ResultSet rs) throws SQLException {
        Jadwal j = new Jadwal();
        j.setIdJadwal(rs.getInt("id_jadwal"));
        j.setIdRute(rs.getInt("id_rute"));
        j.setKotaAsal(rs.getString("kota_asal"));
        j.setKotaTujuan(rs.getString("kota_tujuan"));
        j.setHargaTiket(rs.getDouble("harga_tiket"));
        j.setIdArmada(rs.getInt("id_armada"));
        j.setNoPolisi(rs.getString("no_polisi"));
        j.setKapasitasKursi(rs.getInt("kapasitas_kursi"));
        j.setTanggalBerangkat(rs.getDate("tanggal_berangkat").toLocalDate());
        j.setWaktuBerangkat(rs.getTime("waktu_berangkat").toLocalTime());
        j.setStatusJadwal(rs.getString("status_jadwal"));
        return j;
    }
}
