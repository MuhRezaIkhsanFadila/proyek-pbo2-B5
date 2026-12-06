package tripin.app;

import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.JFrame;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import tripin.controller.RuteController;
import tripin.dao.RuteDAO;
import tripin.dao.memori.RuteDAOMemori;
import tripin.view.RutePanel;

/** Titik masuk aplikasi: memasang FlatLaf, lalu merangkai view, controller, dan DAO. */
public class MainApp {
    public static void main(String[] args) {
        FlatLightLaf.setup();
        SwingUtilities.invokeLater(MainApp::tampilkan);
    }

    private static void tampilkan() {
        JTabbedPane tab = new JTabbedPane();

        // Master Rute: view -> controller -> DAO (memori)
        RuteDAO ruteDao = new RuteDAOMemori();
        RutePanel rutePanel = new RutePanel();
        RuteController ruteController = new RuteController(ruteDao, rutePanel);
        ruteController.muatData();
        tab.addTab("Master Rute", rutePanel);

        // TODO (anggota 2): tambahkan tab "Master Armada" dengan pola yang sama seperti Rute di atas.

        JFrame frame = new JFrame("Tripin - Pemesanan Tiket Travel");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(tab);
        frame.setSize(860, 560);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
