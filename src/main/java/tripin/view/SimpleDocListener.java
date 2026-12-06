package tripin.view;

import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/** Pembungkus DocumentListener agar cukup satu lambda untuk semua jenis perubahan teks. */
class SimpleDocListener implements DocumentListener {
    private final Runnable aksi;

    SimpleDocListener(Runnable aksi) {
        this.aksi = aksi;
    }

    @Override public void insertUpdate(DocumentEvent e) { aksi.run(); }
    @Override public void removeUpdate(DocumentEvent e) { aksi.run(); }
    @Override public void changedUpdate(DocumentEvent e) { aksi.run(); }
}
