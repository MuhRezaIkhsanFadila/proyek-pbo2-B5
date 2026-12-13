package tripin.config;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Satu-satunya tempat yang mengetahui cara membuka koneksi database.
 * Alamat, user, dan kata sandi dibaca dari config.properties di folder proyek.
 */
public final class Database {
    private static final Path FILE_KONFIGURASI = Path.of("config.properties");

    private Database() {
        // kelas utilitas, tidak perlu dibuat object-nya
    }

    /** Membuka koneksi baru. Pemanggil wajib menutupnya dengan try-with-resources. */
    public static Connection buka() throws SQLException {
        Properties konfigurasi = bacaKonfigurasi();
        String url = konfigurasi.getProperty("db.url");
        if (url == null || url.isBlank()) {
            throw new SQLException("db.url belum diisi pada config.properties.");
        }
        return DriverManager.getConnection(
                url,
                konfigurasi.getProperty("db.user"),
                konfigurasi.getProperty("db.password", ""));
    }

    private static Properties bacaKonfigurasi() throws SQLException {
        if (!Files.exists(FILE_KONFIGURASI)) {
            throw new SQLException("File config.properties tidak ditemukan. "
                    + "Salin config.example.properties menjadi config.properties.");
        }
        Properties konfigurasi = new Properties();
        try (Reader reader = Files.newBufferedReader(FILE_KONFIGURASI)) {
            konfigurasi.load(reader);
        } catch (IOException e) {
            throw new SQLException("Gagal membaca config.properties", e);
        }
        return konfigurasi;
    }
}
