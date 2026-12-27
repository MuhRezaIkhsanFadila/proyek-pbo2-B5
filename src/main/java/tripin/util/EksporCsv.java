package tripin.util;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Menulis isi tabel ke berkas CSV (UTF-8 dengan BOM agar terbaca baik di Excel). */
public final class EksporCsv {

    /** Excel dan WPS berwilayah Indonesia memakai titik koma sebagai pemisah kolom. */
    private static final String PEMISAH = ";";

    private EksporCsv() {
    }

    public static void tulis(Path berkas, List<String> judulKolom, List<List<String>> baris)
            throws IOException {
        try (BufferedWriter out = Files.newBufferedWriter(berkas, StandardCharsets.UTF_8)) {
            out.write('\uFEFF');
            tulisBaris(out, judulKolom);
            for (List<String> isi : baris) {
                tulisBaris(out, isi);
            }
        }
    }

    private static void tulisBaris(BufferedWriter out, List<String> sel) throws IOException {
        for (int i = 0; i < sel.size(); i++) {
            if (i > 0) {
                out.write(PEMISAH);
            }
            out.write(amankan(sel.get(i)));
        }
        out.write("\r\n");
    }

    /** Nilai yang memuat pemisah, tanda petik, atau baris baru diapit tanda petik. */
    private static String amankan(String nilai) {
        if (nilai == null) {
            return "";
        }
        if (nilai.contains(PEMISAH) || nilai.contains("\"")
                || nilai.contains("\n") || nilai.contains("\r")) {
            return "\"" + nilai.replace("\"", "\"\"") + "\"";
        }
        return nilai;
    }
}