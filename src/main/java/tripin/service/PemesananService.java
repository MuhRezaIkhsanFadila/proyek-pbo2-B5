package tripin.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import tripin.config.Database;
import tripin.dao.DataAksesException;
import tripin.dao.JadwalDAO;
import tripin.dao.PelangganDAO;
import tripin.dao.PemesananDAO;
import tripin.model.DetailPemesanan;
import tripin.model.Jadwal;
import tripin.model.Pelanggan;
import tripin.model.Pemesanan;

/**
 * Aturan bisnis pemesanan tiket. Penyimpanan pemesanan dan seluruh kursinya dikerjakan dalam
 * SATU transaksi JDBC: bila satu langkah gagal, semuanya dibatalkan (rollback).
 */
public class PemesananService {
    private static final DateTimeFormatter FORMAT_TANGGAL_KODE = DateTimeFormatter.ofPattern("yyyyMMdd");
    /** Batas kolom detail_pemesanan.nomor_kursi VARCHAR(5). */
    private static final int PANJANG_KURSI_MAKS = 5;

    private final PemesananDAO pemesananDao;
    private final JadwalDAO jadwalDao;
    private final PelangganDAO pelangganDao;
    private final PenyediaKoneksi penyediaKoneksi;
    private final Clock jam;

    /** Dipakai aplikasi: koneksi dari Database dan tanggal dari jam komputer. */
    public PemesananService(PemesananDAO pemesananDao, JadwalDAO jadwalDao, PelangganDAO pelangganDao) {
        this(pemesananDao, jadwalDao, pelangganDao, Database::buka, Clock.systemDefaultZone());
    }

    /** Dipakai unit test: koneksi dan tanggal dapat dipalsukan. */
    public PemesananService(PemesananDAO pemesananDao, JadwalDAO jadwalDao, PelangganDAO pelangganDao,
                            PenyediaKoneksi penyediaKoneksi, Clock jam) {
        this.pemesananDao = pemesananDao;
        this.jadwalDao = jadwalDao;
        this.pelangganDao = pelangganDao;
        this.penyediaKoneksi = penyediaKoneksi;
        this.jam = jam;
    }

    /**
     * Memesan tiket untuk satu pelanggan pada satu jadwal.
     *
     * @return pemesanan yang sudah tersimpan (id, kode, total, dan detail kursi terisi)
     * @throws PemesananException bila data tidak memenuhi aturan pemesanan
     * @throws DataAksesException bila database gagal; seluruh perubahan sudah di-rollback
     */
    public Pemesanan pesanTiket(int idPelanggan, int idJadwal, List<String> nomorKursi,
                                String statusPembayaran, int idPetugas) {
        // 1. Validasi yang tidak memerlukan database
        if (idPelanggan <= 0) {
            throw new PemesananException("Pelanggan wajib dipilih.");
        }
        if (idJadwal <= 0) {
            throw new PemesananException("Jadwal wajib dipilih.");
        }
        if (idPetugas <= 0) {
            throw new PemesananException("Petugas yang mencatat pemesanan tidak diketahui.");
        }
        if (!Pemesanan.BAYAR_LUNAS.equals(statusPembayaran)
                && !Pemesanan.BAYAR_BELUM_LUNAS.equals(statusPembayaran)) {
            throw new PemesananException("Status pembayaran harus Lunas atau Belum Lunas.");
        }
        List<String> kursi = rapikanKursi(nomorKursi);

        // 2. Validasi data master
        Pelanggan pelanggan = pelangganDao.cariById(idPelanggan);
        if (pelanggan == null) {
            throw new PemesananException("Pelanggan tidak ditemukan.");
        }
        Jadwal jadwal = jadwalDao.cariById(idJadwal);
        if (jadwal == null) {
            throw new PemesananException("Jadwal tidak ditemukan.");
        }
        if (!Jadwal.STATUS_TERJADWAL.equals(jadwal.getStatusJadwal())) {
            throw new PemesananException("Jadwal berstatus " + jadwal.getStatusJadwal()
                    + ", tidak dapat dipesan.");
        }
        LocalDate hariIni = LocalDate.now(jam);
        if (jadwal.getTanggalBerangkat() != null && jadwal.getTanggalBerangkat().isBefore(hariIni)) {
            throw new PemesananException("Jadwal sudah lewat, tidak dapat dipesan.");
        }
        if (kursi.size() > jadwal.getKapasitasKursi()) {
            throw new PemesananException("Jumlah kursi (" + kursi.size() + ") melebihi kapasitas armada ("
                    + jadwal.getKapasitasKursi() + " kursi).");
        }

        // 3. Simpan dalam satu transaksi
        Connection conn = null;
        try {
            conn = penyediaKoneksi.buka();
            conn.setAutoCommit(false);

            pemesananDao.kunciJadwal(conn, idJadwal);
            List<String> terpesan = pemesananDao.kursiTerpesan(conn, idJadwal);
            List<String> bentrok = new ArrayList<>();
            for (String k : kursi) {
                if (berisiAbaikanHuruf(terpesan, k)) {
                    bentrok.add(k);
                }
            }
            if (!bentrok.isEmpty()) {
                throw new PemesananException("Kursi " + String.join(", ", bentrok)
                        + " sudah terpesan pada jadwal ini.");
            }
            int sisa = jadwal.getKapasitasKursi() - terpesan.size();
            if (kursi.size() > sisa) {
                throw new PemesananException("Sisa kursi pada jadwal ini hanya " + Math.max(sisa, 0)
                        + ", sedangkan yang dipesan " + kursi.size() + ".");
            }

            Pemesanan p = new Pemesanan();
            p.setKodePemesanan(buatKode(conn, hariIni));
            p.setIdPelanggan(idPelanggan);
            p.setNamaPelanggan(pelanggan.getNamaPelanggan());
            p.setIdJadwal(idJadwal);
            p.setKeteranganJadwal(jadwal.toString());
            p.setIdPetugas(idPetugas);
            p.setTanggalPemesanan(hariIni);
            p.setTotalBayar(hitungTotal(jadwal.getHargaTiket(), kursi.size()));
            p.setStatusPembayaran(statusPembayaran);
            p.setStatusPemesanan(Pemesanan.STATUS_AKTIF);
            pemesananDao.tambah(conn, p);

            for (String k : kursi) {
                DetailPemesanan d = new DetailPemesanan(0, p.getIdPemesanan(), idJadwal, k, jadwal.getHargaTiket());
                pemesananDao.tambahDetail(conn, d);
                p.tambahDetail(d);
            }

            conn.commit();
            return p;
        } catch (RuntimeException e) {
            batalkan(conn);
            throw e;
        } catch (SQLException e) {
            batalkan(conn);
            throw new DataAksesException("Pemesanan gagal disimpan, seluruh perubahan dibatalkan.", e);
        } finally {
            tutup(conn);
        }
    }

    /** Kursi terpesan (pemesanan Aktif) pada jadwal, untuk ditampilkan sebelum memesan. */
    public List<String> kursiTerpesan(int idJadwal) {
        try (Connection conn = penyediaKoneksi.buka()) {
            return pemesananDao.kursiTerpesan(conn, idJadwal);
        } catch (SQLException e) {
            throw new DataAksesException("Data kursi terpesan gagal dibaca.", e);
        }
    }

    public List<Pemesanan> semua() {
        return pemesananDao.semua();
    }

    /** Total bayar = harga tiket rute x jumlah kursi. */
    public static double hitungTotal(double hargaTiket, int jumlahKursi) {
        return hargaTiket * jumlahKursi;
    }

    /** Kode berformat TRP-yyyyMMdd-NNN; NNN melanjutkan nomor terakhir pada tanggal yang sama. */
    private String buatKode(Connection conn, LocalDate tanggal) {
        String awalan = "TRP-" + tanggal.format(FORMAT_TANGGAL_KODE) + "-";
        String terakhir = pemesananDao.kodeTerakhir(conn, awalan);
        int nomor = 1;
        if (terakhir != null && terakhir.startsWith(awalan)) {
            try {
                nomor = Integer.parseInt(terakhir.substring(awalan.length())) + 1;
            } catch (NumberFormatException e) {
                throw new PemesananException("Kode pemesanan terakhir (" + terakhir + ") tidak dikenali.");
            }
        }
        return awalan + String.format("%03d", nomor);
    }

    /** Merapikan nomor kursi (huruf besar, tanpa spasi) lalu menolak daftar kosong, ganda, dan terlalu panjang. */
    private static List<String> rapikanKursi(List<String> nomorKursi) {
        if (nomorKursi == null || nomorKursi.isEmpty()) {
            throw new PemesananException("Pilih minimal 1 kursi.");
        }
        Set<String> hasil = new LinkedHashSet<>();
        Set<String> ganda = new LinkedHashSet<>();
        for (String k : nomorKursi) {
            String rapi = k == null ? "" : k.trim().toUpperCase(Locale.ROOT);
            if (rapi.isEmpty()) {
                continue;
            }
            if (rapi.length() > PANJANG_KURSI_MAKS) {
                throw new PemesananException("Nomor kursi " + rapi + " terlalu panjang (maksimal "
                        + PANJANG_KURSI_MAKS + " karakter).");
            }
            if (!hasil.add(rapi)) {
                ganda.add(rapi);
            }
        }
        if (hasil.isEmpty()) {
            throw new PemesananException("Pilih minimal 1 kursi.");
        }
        if (!ganda.isEmpty()) {
            throw new PemesananException("Kursi " + String.join(", ", ganda)
                    + " dipilih lebih dari sekali dalam satu pemesanan.");
        }
        return new ArrayList<>(hasil);
    }

    private static boolean berisiAbaikanHuruf(List<String> daftar, String nilai) {
        for (String s : daftar) {
            if (s.equalsIgnoreCase(nilai)) {
                return true;
            }
        }
        return false;
    }

    private static void batalkan(Connection conn) {
        if (conn == null) {
            return;
        }
        try {
            conn.rollback();
        } catch (SQLException e) {
            // Koneksi sudah rusak; MySQL membatalkan sendiri transaksi yang tidak di-commit.
        }
    }

    private static void tutup(Connection conn) {
        if (conn == null) {
            return;
        }
        try (conn) {
            conn.setAutoCommit(true);
        } catch (SQLException e) {
            // Gagal mengembalikan autocommit atau menutup tidak mengubah hasil pemesanan.
        }
    }
}
