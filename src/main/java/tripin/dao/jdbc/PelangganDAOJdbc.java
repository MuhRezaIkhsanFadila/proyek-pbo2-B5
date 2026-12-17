package tripin.dao.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import tripin.config.Database;
import tripin.dao.DataAksesException;
import tripin.dao.PelangganDAO;
import tripin.model.Pelanggan;

/** Implementasi PelangganDAO dengan MySQL. */
public class PelangganDAOJdbc implements PelangganDAO {
    private static final String SELECT =
            "SELECT id_pelanggan, nama_pelanggan, no_identitas, no_telepon, alamat FROM pelanggan";

    @Override
    public Pelanggan cariById(int idPelanggan) {
        List<Pelanggan> hasil = query(SELECT + " WHERE id_pelanggan = ?", idPelanggan);
        return hasil.isEmpty() ? null : hasil.get(0);
    }

    @Override
    public List<Pelanggan> semua() {
        return query(SELECT + " ORDER BY nama_pelanggan");
    }

    private List<Pelanggan> query(String sql, Object... parameter) {
        try (Connection conn = Database.buka();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < parameter.length; i++) {
                ps.setObject(i + 1, parameter[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<Pelanggan> hasil = new ArrayList<>();
                while (rs.next()) {
                    hasil.add(new Pelanggan(rs.getInt("id_pelanggan"), rs.getString("nama_pelanggan"),
                            rs.getString("no_identitas"), rs.getString("no_telepon"), rs.getString("alamat")));
                }
                return hasil;
            }
        } catch (SQLException e) {
            throw new DataAksesException("Data pelanggan gagal dibaca.", e);
        }
    }
}
