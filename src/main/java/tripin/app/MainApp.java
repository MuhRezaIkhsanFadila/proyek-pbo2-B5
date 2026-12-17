package tripin.app;

import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import tripin.controller.ArmadaController;
import tripin.controller.RuteController;
import tripin.dao.ArmadaDAO;
import tripin.dao.DataAksesException;
import tripin.dao.RuteDAO;
import tripin.dao.jdbc.RuteDAOJdbc;
import tripin.dao.jdbc.ArmadaDAOJdbc;
import tripin.view.ArmadaPanel;
import tripin.view.RutePanel;
import tripin.controller.LaporanController;
import tripin.dao.LaporanDAO;
import tripin.dao.jdbc.LaporanDAOJdbc;
import tripin.view.LaporanPanel;

/**
 * Titik masuk aplikasi: memasang FlatLaf, lalu merangkai view, controller, dan DAO.
 * Berpindah dari memori ke MySQL cukup dengan mengganti baris pembuatan DAO.
 */
public class MainApp {
    public static void main(String[] args) {
        FlatLightLaf.setup();
        SwingUtilities.invokeLater(MainApp::tampilkan);
    }

    private static void tampilkan() {
        JTabbedPane tab = new JTabbedPane();

        // Master Rute: view -> controller -> DAO (MySQL)
        RuteDAO ruteDao = new RuteDAOJdbc();
        RutePanel rutePanel = new RutePanel();
        RuteController ruteController = new RuteController(ruteDao, rutePanel);
        muatAwal(ruteController::muatData, "Rute");
        tab.addTab("Master Rute", rutePanel);

      // Master Armada: view -> controller -> DAO (MySQL)
      
        ArmadaDAO armadaDao = new ArmadaDAOJdbc();
        ArmadaPanel armadaPanel = new ArmadaPanel();
        ArmadaController armadaController = new ArmadaController(armadaDao, armadaPanel);
        muatAwal(armadaController::muatData, "Armada");
        tab.addTab("Master Armada", armadaPanel);
        // Laporan Pemesanan: view -> controller -> DAO (MySQL)
        LaporanDAO laporanDao = new LaporanDAOJdbc();
        LaporanPanel laporanPanel = new LaporanPanel();
        LaporanController laporanController =
        new LaporanController(laporanDao, laporanPanel);

         tab.addTab("Laporan", laporanPanel);

        JFrame frame = new JFrame("Tripin - Pemesanan Tiket Travel (MySQL)");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(tab);
        frame.setSize(860, 560);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    /**
     * Memuat data pertama kali. Bila database tidak dapat dibuka, aplikasi tetap tampil dengan tabel
     * kosong dan pengguna diberi tahu penyebabnya, sehingga dapat mencoba lagi lewat tombol Cari.
     */
    private static void muatAwal(Runnable muat, String nama) {
        try {
            muat.run();
        } catch (DataAksesException e) {
            String detail = e.getCause() == null ? "" : "\n\nDetail: " + e.getCause().getMessage();
            JOptionPane.showMessageDialog(null, e.getMessage() + detail,
                    "Data " + nama + " gagal dimuat", JOptionPane.ERROR_MESSAGE);
        }
    }
}
