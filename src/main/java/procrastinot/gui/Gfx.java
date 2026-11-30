package procrastinot.gui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** Small drawing helpers shared by the styled components. */
final class Gfx {
    private Gfx() {
    }

    static void smooth(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }

    /** The same colour with another opacity (0 to 255). */
    static Color alpha(Color c, int alpha) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), alpha);
    }

    /** A soft ring drawn around a focused control. */
    static void focusRing(Graphics2D g, int x, int y, int w, int h, int arc) {
        g.setColor(alpha(Theme.ACCENT, 70));
        g.setStroke(new java.awt.BasicStroke(3f));
        g.drawRoundRect(x - 1, y - 1, w + 2, h + 2, arc + 2, arc + 2);
    }
}
