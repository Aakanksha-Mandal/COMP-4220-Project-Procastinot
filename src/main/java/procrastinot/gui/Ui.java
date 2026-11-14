package procrastinot.gui;

import java.util.Collections;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;

public final class Ui {
    private Ui() {
    }

    /** Makes every default font bigger, so the whole app is easier to read. */
    public static void scaleFonts(float factor) {
        for (Object key : Collections.list(UIManager.getDefaults().keys())) {
            Object value = UIManager.get(key);
            if (value instanceof FontUIResource) {
                FontUIResource font = (FontUIResource) value;
                UIManager.put(key, new FontUIResource(font.deriveFont(font.getSize2D() * factor)));
            }
        }
    }
}
