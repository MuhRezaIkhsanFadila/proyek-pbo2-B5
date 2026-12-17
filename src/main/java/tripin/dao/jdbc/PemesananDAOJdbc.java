package tripin.dao.jdbc;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import tripin.config.Database;
import tripin.dao.DataAksesException;
import tripin.dao.PemesananDAO;
import tripin.model.DetailPemesanan;
import tripin.model.Pemesanan;

/**
 * Implementasi PemesananDAO dengan MySQL. Method yang menerima Connection TIDAK menutup koneksi
 * dan tidak melakukan commit: keduanya diatur oleh PemesananService.
 */
public class PemesananDAOJdbc implements PemesananDAO {

    @Override
    public void kunciJadwal(Connection conn, int idJadwal) {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT id_jadwal FROM jadwal WHERE id_jadwal = ? FOR UPDATE")) {
            ps.setInt(1, idJadwal);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new DataAksesException("Jadwal tidak ditemukan.");
                }
            }
        } catch (SQLException e) {
            throw new DataAksesException("Jadwal gagal dikunci untuk pemesanan.", e);
        }
    }

    @Override
    public List<String> kursiTerpesan(Connection conn, int idJadwal) {
        String sql = "SELECT d.nomor_kursi FROM detail_pemesanan d "
                + "JOIN pemesanan p ON p.id_pemesanan = d.id_pemesanan "
                + "WHERE d.id_jadwal = ? AND p.status_pemesanan = ? ORDER BY d.nomor_kursi";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idJadwal);
            ps.setString(2, Pemesanan.STATUS_AKTIF);
            try (ResultSet rs = ps.executeQuery()) {
                List<String> hasil = new ArrayList<>();
                while (rs.next()) {
                    hasil.add(rs.getString(1));
                }
                return hasil;
            }
        } catch (SQLException e) {
            throw new DataAksesException("Data kursi terpesan gagal dibaca.", e);
        }
    }

    @Override
    public String kodeTerakhir(Connection conn, String awalan) {
        // Diurutkan panjang dulu agar nomor 1000 tetap dianggap lebih besar dari 999.
        String sql = "SELECT kode_pemesanan FROM pemesanan WHERE kode_pemesanan LIKE ? "
                + "ORDER BY CHAR_LENGTH(kode_pemesanan) DESC, kode_pemesanan DESC LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, awalan + "%");
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        } catch (SQLException e) {
            throw new DataAksesException("Kode pemesanan terakhir gagal dibaca.", e);
        }
    }

    @Override
    public void tambah(Connection conn, Pemesanan p) {
        String sql = "INSERT INTO pemesanan (kode_pemesanan, id_pelanggan, id_jadwal, id_petugas, "
                + "tanggal_pemesanan, total_bayar, status_pembayaran, status_pemesanan) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getKodePemesanan());
            ps.setInt(2, p.getIdPelanggan());
            ps.setInt(3, p.getIdJadwal());
            ps.setInt(4, p.getIdPetugas());
            ps.setDate(5, Date.valueOf(p.getTanggalPemesanan()));
            ps.setDouble(6, p.getTotalBayar());
            ps.setString(7, p.getStatusPembayaran());
            ps.setString(8, p.getStatusPemesanan());
            ps.executeUpdate();
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                if (kunci.next()) {
                    p.setIdPemesanan(kunci.getInt(1));
                }
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new DataAksesException("Pemesanan " + p.getKodePemesanan()
                    + " gagal disimpan: kode sudah dipakai atau pelanggan/jadwal/petugas tidak ada.", e);
        } catch (SQLException e) {
            throw new DataAksesException("Pemesanan gagal disimpan.", e);
        }
    }

    @Override
    public void tambahDetail(Connection conn, DetailPemesanan d) {
        String sql = "INSERT INTO detail_pemesanan (id_pemesanan, id_jadwal, nomor_kursi, harga_tiket) "
                + "VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, d.getIdPemesanan());
            ps.setInt(2, d.getIdJadwal());
            ps.setString(3, d.getNomorKursi());
            ps.setDouble(4, d.getHargaTiket());
            ps.executeUpdate();
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                if (kunci.next()) {
                    d.setIdDetail(kunci.getInt(1));
                }
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            // Ditolak uq_detail_kursi (id_jadwal, nomor_kursi)
            throw new DataAksesException("Kursi " + d.getNomorKursi() + " sudah terpesan pada jadwal ini.", e);
        } catch (SQLException e) {
            throw new DataAksesException("Kursi " + d.getNomorKursi() + " gagal disimpan.", e);
        }
    }

    @Override
    public List<Pemesanan> semua() {
        String sql = "SELECT p.id_pemesanan, p.kode_pemesanan, p.id_pelanggan, pl.nama_pelanggan, p.id_jadwal, "
                + "r.kota_asal, r.kota_tujuan, j.tanggal_berangkat, j.waktu_berangkat, p.id_petugas, "
                + "p.tanggal_pemesanan, p.total_bayar, p.status_pembayaran, p.status_pemesanan, "
                + "d.id_detail, d.nomor_kursi, d.harga_tiket "
                + "FROM pemesanan p "
                + "JOIN pelanggan pl ON pl.id_pelanggan = p.id_pelanggan "
                + "JOIN jadwal j ON j.id_jadwal = p.id_jadwal "
                + "JOIN rute r ON r.id_rute = j.id_rute "
                + "LEFT JOIN detail_pemesanan d ON d.id_pemesanan = p.id_pemesanan "
                + "ORDER BY p.id_pemesanan DESC, d.nomor_kursi";
        try (Connection conn = Database.buka();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            // Satu pemesanan muncul di beberapa baris (satu baris per kursi), digabung lewat id.
            Map<Integer, Pemesanan> hasil = new LinkedHashMap<>();
            while (rs.next()) {
                int id = rs.getInt("id_pemesanan");
                Pemesanan p = hasil.get(id);
                if (p == null) {
                    p = kePemesanan(rs);
                    hasil.put(id, p);
                }
                String kursi = rs.getString("nomor_kursi");
                if (kursi != null) {
                    p.tambahDetail(new DetailPemesanan(rs.getInt("id_detail"), id, p.getIdJadwal(),
                            kursi, rs.getDouble("harga_tiket")));
                }
            }
            return new ArrayList<>(hasil.values());
        } catch (SQLException e) {
            throw new DataAksesException("Data pemesanan gagal dibaca.", e);
        }
    }

    private static Pemesanan kePemesanan(ResultSet rs) throws SQLException {
        Pemesanan p = new Pemesanan();
        p.setIdPemesanan(rs.getInt("id_pemesanan"));
        p.setKodePemesanan(rs.getString("kode_pemesanan"));
        p.setIdPelanggan(rs.getInt("id_pelanggan"));
        p.setNamaPelanggan(rs.getString("nama_pelanggan"));
        p.setIdJadwal(rs.getInt("id_jadwal"));
        p.setKeteranganJadwal(rs.getString("kota_asal") + " - " + rs.getString("kota_tujuan") + ", "
                + rs.getDate("tanggal_berangkat").toLocalDate() + " "
                + rs.getTime("waktu_berangkat").toLocalTime());
        p.setIdPetugas(rs.getInt("id_petugas"));
        p.setTanggalPemesanan(rs.getDate("tanggal_pemesanan").toLocalDate());
        p.setTotalBayar(rs.getDouble("total_bayar"));
        p.setStatusPembayaran(rs.getString("status_pembayaran"));
        p.setStatusPemesanan(rs.getString("status_pemesanan"));
        return p;
    }
}
