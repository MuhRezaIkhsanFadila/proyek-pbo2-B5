/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package tripin.dao.jdbc;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import tripin.config.Database;
import tripin.dao.DataAksesException;
import tripin.dao.LaporanDAO;
import tripin.model.LaporanPemesanan;

/** Implementasi LaporanDAO dengan MySQL. Seluruh SQL laporan berada di kelas ini. */
public class LaporanDAOJdbc implements LaporanDAO {

    @Override
    public List<LaporanPemesanan> laporanPemesanan(LocalDate dari, LocalDate sampai, String statusPembayaran) {
        boolean saringStatus = statusPembayaran != null && !LaporanDAO.SEMUA.equals(statusPembayaran);
        // Satu pemesanan punya beberapa kursi, jadi kursi digabung per pemesanan dengan GROUP BY.
        String sql = "SELECT p.kode_pemesanan, p.tanggal_pemesanan, pl.nama_pelanggan, "
                + "r.kota_asal, r.kota_tujuan, j.tanggal_berangkat, "
                + "p.status_pembayaran, p.status_pemesanan, p.total_bayar, "
                + "COUNT(d.id_detail) AS jumlah_kursi, "
                + "COALESCE(GROUP_CONCAT(d.nomor_kursi ORDER BY d.nomor_kursi SEPARATOR ', '), '') AS daftar_kursi "
                + "FROM pemesanan p "
                + "JOIN pelanggan pl ON pl.id_pelanggan = p.id_pelanggan "
                + "JOIN jadwal j ON j.id_jadwal = p.id_jadwal "
                + "JOIN rute r ON r.id_rute = j.id_rute "
                + "LEFT JOIN detail_pemesanan d ON d.id_pemesanan = p.id_pemesanan "
                + "WHERE p.tanggal_pemesanan BETWEEN ? AND ? "
                + (saringStatus ? "AND p.status_pembayaran = ? " : "")
                + "GROUP BY p.id_pemesanan, p.kode_pemesanan, p.tanggal_pemesanan, pl.nama_pelanggan, "
                + "r.kota_asal, r.kota_tujuan, j.tanggal_berangkat, p.status_pembayaran, "
                + "p.status_pemesanan, p.total_bayar "
                + "ORDER BY p.tanggal_pemesanan, p.kode_pemesanan";
        try (Connection conn = Database.buka();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(dari));
            ps.setDate(2, Date.valueOf(sampai));
            if (saringStatus) {
                ps.setString(3, statusPembayaran);
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<LaporanPemesanan> hasil = new ArrayList<>();
                while (rs.next()) {
                    hasil.add(keLaporan(rs));
                }
                return hasil;
            }
        } catch (SQLException e) {
            throw new DataAksesException("Laporan pemesanan gagal dibaca.", e);
        }
    }

    private static LaporanPemesanan keLaporan(ResultSet rs) throws SQLException {
        return new LaporanPemesanan(
                rs.getString("kode_pemesanan"),
                rs.getDate("tanggal_pemesanan").toLocalDate(),
                rs.getString("nama_pelanggan"),
                rs.getString("kota_asal") + " - " + rs.getString("kota_tujuan"),
                rs.getDate("tanggal_berangkat").toLocalDate(),
                rs.getString("daftar_kursi"),
                rs.getInt("jumlah_kursi"),
                rs.getString("status_pembayaran"),
                rs.getString("status_pemesanan"),
                rs.getDouble("total_bayar"));
    }
}