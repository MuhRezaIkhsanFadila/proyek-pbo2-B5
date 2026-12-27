package tripin.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class EksporCsvTest {

    @TempDir
    Path folder;

    @Test
    @DisplayName("Kolom dipisah titik koma dan berkas diawali penanda UTF-8")
    void pemisahTitikKoma() throws Exception {
        Path f = folder.resolve("a.csv");
        EksporCsv.tulis(f, List.of("Kode", "Kursi"), List.of(List.of("TRP-1", "A1, A2")));
        assertEquals("\uFEFFKode;Kursi\r\nTRP-1;A1, A2\r\n", Files.readString(f));
    }

    @Test
    @DisplayName("Nilai yang memuat titik koma atau tanda petik diapit tanda petik")
    void nilaiKhususDiapitPetik() throws Exception {
        Path f = folder.resolve("b.csv");
        EksporCsv.tulis(f, List.of("Nama"), List.of(List.of("Budi; \"Bos\"")));
        assertEquals("\uFEFFNama\r\n\"Budi; \"\"Bos\"\"\"\r\n", Files.readString(f));
    }
}
