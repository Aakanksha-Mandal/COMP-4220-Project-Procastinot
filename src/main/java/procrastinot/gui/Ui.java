package procrastinot.gui;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;

public final class Ui {
    private Ui() {
    }

    /**
     * Makes every default font bigger, so the whole app is easier to read. All the fonts are read first and
     * only then replaced, so each one is scaled exactly once. (Some looks, such as Nimbus, build one font from
     * another; replacing while reading would scale those fonts twice, and in a different order on each start.)
     */
    public static void scaleFonts(float factor) {
        Map<Object, FontUIResource> fonts = new LinkedHashMap<>();
        for (Object key : Collections.list(UIManager.getDefaults().keys())) {
            Object value = UIManager.get(key);
            if (value instanceof FontUIResource) {
                fonts.put(key, (FontUIResource) value);
            }
        }
        for (Map.Entry<Object, FontUIResource> entry : fonts.entrySet()) {
            FontUIResource font = entry.getValue();
            FontUIResource bigger = new FontUIResource(font.deriveFont(font.getSize2D() * factor));
            UIManager.put(entry.getKey(), bigger);
            // Nimbus reads its fonts from the look and feel's own table, so the new font goes there too.
            UIManager.getLookAndFeelDefaults().put(entry.getKey(), bigger);
        }
    }
}
