package tripin.service;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Sumber koneksi untuk service. Aplikasi memakai Database::buka; unit test memakai koneksi palsu
 * sehingga transaksi (commit dan rollback) dapat diperiksa tanpa MySQL.
 */
@FunctionalInterface
public interface PenyediaKoneksi {
    Connection buka() throws SQLException;
}
