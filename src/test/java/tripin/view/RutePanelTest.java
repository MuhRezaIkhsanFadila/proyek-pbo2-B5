package tripin.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class RutePanelTest {

    @Test
    @DisplayName("Harga dengan titik ribuan dibaca utuh")
    void hargaTitikRibuan() {
        assertEquals(200000, RutePanel.bacaHarga("200.000"));
        assertEquals(1500000, RutePanel.bacaHarga("1.500.000"));
        assertEquals(200000, RutePanel.bacaHarga(" 200000 "));
        assertThrows(NumberFormatException.class, () -> RutePanel.bacaHarga("dua ratus"));
    }
}
