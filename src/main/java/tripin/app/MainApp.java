package tripin.app;

import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.JFrame;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import tripin.controller.ArmadaController;
import tripin.controller.RuteController;
import tripin.dao.ArmadaDAO;
import tripin.dao.RuteDAO;
import tripin.dao.memori.ArmadaDAOMemori;
import tripin.dao.memori.RuteDAOMemori;
import tripin.view.ArmadaPanel;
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

        // Master Armada: pola yang sama dengan Rute
        ArmadaDAO armadaDao = new ArmadaDAOMemori();
        ArmadaPanel armadaPanel = new ArmadaPanel();
        ArmadaController armadaController = new ArmadaController(armadaDao, armadaPanel);
        armadaController.muatData();
        tab.addTab("Master Armada", armadaPanel);

        JFrame frame = new JFrame("Tripin - Pemesanan Tiket Travel");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(tab);
        frame.setSize(860, 560);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
