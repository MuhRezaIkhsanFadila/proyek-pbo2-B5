package tripin.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tripin.dao.DataAksesException;
import tripin.dao.JadwalDAO;
import tripin.dao.PelangganDAO;
import tripin.dao.PemesananDAO;
import tripin.model.DetailPemesanan;
import tripin.model.Jadwal;
import tripin.model.Pelanggan;
import tripin.model.Pemesanan;

/**
 * Unit test PemesananService tanpa MySQL: DAO diganti versi memori dan Connection diganti
 * koneksi palsu yang mencatat setAutoCommit, commit, rollback, dan close.
 */
class PemesananServiceTest {
    private static final ZoneId WITA = ZoneId.of("Asia/Makassar");
    private static final LocalDate HARI_INI = LocalDate.of(2026, 12, 17);
    private static final int PETUGAS = 2;

    private PemesananDAOPalsu pemesananDao;
    private KoneksiPalsu koneksi;
    private PemesananService service;

    @BeforeEach
    void siapkan() {
        pemesananDao = new PemesananDAOPalsu();
        koneksi = new KoneksiPalsu();

        Jadwal jadwal = new Jadwal();
        jadwal.setIdJadwal(1);
        jadwal.setKotaAsal("Banjarmasin");
        jadwal.setKotaTujuan("Banjarbaru");
        jadwal.setHargaTiket(40_000);
        jadwal.setNoPolisi("DA 1234 AB");
        jadwal.setKapasitasKursi(4);
        jadwal.setTanggalBerangkat(LocalDate.of(2026, 12, 20));
        jadwal.setWaktuBerangkat(LocalTime.of(7, 0));

        JadwalDAO jadwalDao = new JadwalDAO() {
            @Override public Jadwal cariById(int id) { return id == 1 ? jadwal : null; }
            @Override public List<Jadwal> semuaTerjadwal() { return List.of(jadwal); }
        };
        Pelanggan rahmat = new Pelanggan(1, "Rahmat Hidayat", "6371010101900001", "081250001111", "Banjarmasin");
        PelangganDAO pelangganDao = new PelangganDAO() {
            @Override public Pelanggan cariById(int id) { return id == 1 ? rahmat : null; }
            @Override public List<Pelanggan> semua() { return List.of(rahmat); }
        };

        Clock jam = Clock.fixed(HARI_INI.atStartOfDay(WITA).toInstant(), WITA);
        service = new PemesananService(pemesananDao, jadwalDao, pelangganDao, koneksi::buka, jam);
    }

    @Test
    @DisplayName("Pemesanan sah tersimpan beserta kursinya dalam satu transaksi yang di-commit")
    void pesanSukses() {
        Pemesanan p = service.pesanTiket(1, 1, List.of("a1", " A2 "), Pemesanan.BAYAR_LUNAS, PETUGAS);

        assertTrue(p.getIdPemesanan() > 0);
        assertEquals("A1, A2", p.getDaftarKursi());
        assertEquals(1, pemesananDao.header.size());
        assertEquals(2, pemesananDao.detail.size());
        assertEquals(p.getIdPemesanan(), pemesananDao.detail.get(0).getIdPemesanan());
        assertEquals(Pemesanan.STATUS_AKTIF, p.getStatusPemesanan());
        assertEquals(HARI_INI, p.getTanggalPemesanan());
        assertFalse(koneksi.autoCommitSaatTransaksi);
        assertEquals(1, koneksi.jumlahCommit);
        assertEquals(0, koneksi.jumlahRollback);
        assertTrue(koneksi.ditutup);
    }

    @Test
    @DisplayName("Total bayar = harga tiket rute x jumlah kursi")
    void hitungTotal() {
        Pemesanan p = service.pesanTiket(1, 1, List.of("A1", "A2", "A3"), Pemesanan.BAYAR_BELUM_LUNAS, PETUGAS);

        assertEquals(120_000, p.getTotalBayar(), 0.001);
        assertEquals(40_000, pemesananDao.detail.get(2).getHargaTiket(), 0.001);
        assertEquals(0, PemesananService.hitungTotal(40_000, 0), 0.001);
    }

    @Test
    @DisplayName("Kode pemesanan otomatis TRP-yyyyMMdd-NNN melanjutkan nomor terakhir hari itu")
    void kodeOtomatis() {
        Pemesanan pertama = service.pesanTiket(1, 1, List.of("A1"), Pemesanan.BAYAR_LUNAS, PETUGAS);
        assertEquals("TRP-20261217-001", pertama.getKodePemesanan());

        pemesananDao.kodeTerakhirPalsu = "TRP-20261217-009";
        Pemesanan berikut = service.pesanTiket(1, 1, List.of("A2"), Pemesanan.BAYAR_LUNAS, PETUGAS);
        assertEquals("TRP-20261217-010", berikut.getKodePemesanan());
    }

    @Test
    @DisplayName("Kursi yang sudah terpesan pada jadwal ditolak dan transaksi di-rollback")
    void kursiTerpesanDitolak() {
        pemesananDao.kursiAktif.add("A1");

        PemesananException e = assertThrows(PemesananException.class,
                () -> service.pesanTiket(1, 1, List.of("A1", "A2"), Pemesanan.BAYAR_LUNAS, PETUGAS));

        assertEquals("Kursi A1 sudah terpesan pada jadwal ini.", e.getMessage());
        assertTrue(pemesananDao.header.isEmpty());
        assertEquals(1, koneksi.jumlahRollback);
        assertEquals(0, koneksi.jumlahCommit);
    }

    @Test
    @DisplayName("Kursi yang sama dua kali dalam satu pemesanan ditolak")
    void kursiGandaDitolak() {
        PemesananException e = assertThrows(PemesananException.class,
                () -> service.pesanTiket(1, 1, List.of("A1", "a1"), Pemesanan.BAYAR_LUNAS, PETUGAS));

        assertEquals("Kursi A1 dipilih lebih dari sekali dalam satu pemesanan.", e.getMessage());
        assertEquals(0, koneksi.jumlahBuka, "Validasi gagal sebelum koneksi dibuka");
    }

    @Test
    @DisplayName("Jumlah kursi melebihi kapasitas armada atau sisa kursi ditolak")
    void melebihiKapasitas() {
        PemesananException e = assertThrows(PemesananException.class,
                () -> service.pesanTiket(1, 1, List.of("A1", "A2", "A3", "A4", "A5"),
                        Pemesanan.BAYAR_LUNAS, PETUGAS));
        assertEquals("Jumlah kursi (5) melebihi kapasitas armada (4 kursi).", e.getMessage());

        pemesananDao.kursiAktif.addAll(List.of("B1", "B2", "B3"));
        PemesananException sisa = assertThrows(PemesananException.class,
                () -> service.pesanTiket(1, 1, List.of("A1", "A2"), Pemesanan.BAYAR_LUNAS, PETUGAS));
        assertEquals("Sisa kursi pada jadwal ini hanya 1, sedangkan yang dipesan 2.", sisa.getMessage());
        assertEquals(1, koneksi.jumlahRollback);
        assertTrue(pemesananDao.header.isEmpty());
    }

    @Test
    @DisplayName("Pelanggan, jadwal, kursi, dan status pembayaran wajib diisi")
    void dataKosongDitolak() {
        assertEquals("Pelanggan wajib dipilih.", assertThrows(PemesananException.class,
                () -> service.pesanTiket(0, 1, List.of("A1"), Pemesanan.BAYAR_LUNAS, PETUGAS)).getMessage());
        assertEquals("Jadwal wajib dipilih.", assertThrows(PemesananException.class,
                () -> service.pesanTiket(1, 0, List.of("A1"), Pemesanan.BAYAR_LUNAS, PETUGAS)).getMessage());
        assertEquals("Pilih minimal 1 kursi.", assertThrows(PemesananException.class,
                () -> service.pesanTiket(1, 1, List.of(), Pemesanan.BAYAR_LUNAS, PETUGAS)).getMessage());
        assertEquals("Pilih minimal 1 kursi.", assertThrows(PemesananException.class,
                () -> service.pesanTiket(1, 1, List.of(" ", ""), Pemesanan.BAYAR_LUNAS, PETUGAS)).getMessage());
        assertEquals("Status pembayaran harus Lunas atau Belum Lunas.", assertThrows(PemesananException.class,
                () -> service.pesanTiket(1, 1, List.of("A1"), null, PETUGAS)).getMessage());
        assertEquals("Pelanggan tidak ditemukan.", assertThrows(PemesananException.class,
                () -> service.pesanTiket(99, 1, List.of("A1"), Pemesanan.BAYAR_LUNAS, PETUGAS)).getMessage());
        assertEquals(0, koneksi.jumlahBuka);
    }

    @Test
    @DisplayName("DAO gagal di tengah transaksi: rollback, tidak commit, koneksi ditutup")
    void rollbackSaatDaoGagal() {
        pemesananDao.gagalPadaKursi = "A2";

        DataAksesException e = assertThrows(DataAksesException.class,
                () -> service.pesanTiket(1, 1, List.of("A1", "A2"), Pemesanan.BAYAR_LUNAS, PETUGAS));

        assertEquals("Kursi A2 gagal disimpan.", e.getMessage());
        assertEquals(1, koneksi.jumlahRollback);
        assertEquals(0, koneksi.jumlahCommit);
        assertTrue(koneksi.ditutup);
        assertTrue(koneksi.autoCommitDikembalikan);
    }

    // ------------------------------------------------------------------------------------------
    // Pemalsu
    // ------------------------------------------------------------------------------------------

    /** Connection palsu (java.lang.reflect.Proxy) yang hanya mencatat pemanggilan method transaksi. */
    static class KoneksiPalsu {
        int jumlahBuka;
        int jumlahCommit;
        int jumlahRollback;
        boolean autoCommitSaatTransaksi = true;
        boolean autoCommitDikembalikan;
        boolean ditutup;

        Connection buka() {
            jumlahBuka++;
            return (Connection) Proxy.newProxyInstance(Connection.class.getClassLoader(),
                    new Class<?>[]{Connection.class}, (proxy, method, args) -> {
                        switch (method.getName()) {
                            case "setAutoCommit" -> {
                                boolean nilai = (Boolean) args[0];
                                if (nilai) autoCommitDikembalikan = true;
                                else autoCommitSaatTransaksi = false;
                            }
                            case "commit" -> jumlahCommit++;
                            case "rollback" -> jumlahRollback++;
                            case "close" -> ditutup = true;
                            case "isClosed" -> { return ditutup; }
                            default -> { }
                        }
                        return null;
                    });
        }
    }

    /** PemesananDAO di memori. Perubahan baru "berlaku" bila service memanggil commit (diperiksa lewat KoneksiPalsu). */
    static class PemesananDAOPalsu implements PemesananDAO {
        final List<String> kursiAktif = new ArrayList<>();
        final List<Pemesanan> header = new ArrayList<>();
        final List<DetailPemesanan> detail = new ArrayList<>();
        String kodeTerakhirPalsu;
        String gagalPadaKursi;
        private int idBerikut = 1;

        @Override public void kunciJadwal(Connection conn, int idJadwal) { }

        @Override public List<String> kursiTerpesan(Connection conn, int idJadwal) {
            return new ArrayList<>(kursiAktif);
        }

        @Override public String kodeTerakhir(Connection conn, String awalan) {
            if (kodeTerakhirPalsu != null) return kodeTerakhirPalsu;
            String terakhir = null;
            for (Pemesanan p : header) {
                if (p.getKodePemesanan().startsWith(awalan)) terakhir = p.getKodePemesanan();
            }
            return terakhir;
        }

        @Override public void tambah(Connection conn, Pemesanan p) {
            p.setIdPemesanan(idBerikut++);
            header.add(p);
        }

        @Override public void tambahDetail(Connection conn, DetailPemesanan d) {
            if (d.getNomorKursi().equals(gagalPadaKursi)) {
                throw new DataAksesException("Kursi " + d.getNomorKursi() + " gagal disimpan.");
            }
            detail.add(d);
            kursiAktif.add(d.getNomorKursi());
        }

        @Override public List<Pemesanan> semua() { return header; }
    }
}
