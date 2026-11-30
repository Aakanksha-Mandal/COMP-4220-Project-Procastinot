package procrastinot.gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import javax.swing.Icon;
import javax.swing.ImageIcon;

/** The app icon, drawn in code (a rounded square with a check mark), so no image file is needed. */
public final class AppIcon {
    private AppIcon() {
    }

    public static BufferedImage image(int size) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            int arc = Math.round(size * 0.24f);
            g.setPaint(new GradientPaint(0, 0, new Color(0x5B8DEF), size, size, new Color(0x2F55C9)));
            g.fillRoundRect(0, 0, size, size, arc, arc);

            Path2D check = new Path2D.Float();
            check.moveTo(size * 0.26, size * 0.54);
            check.lineTo(size * 0.43, size * 0.70);
            check.lineTo(size * 0.75, size * 0.32);
            g.setColor(Color.WHITE);
            g.setStroke(new BasicStroke(size * 0.11f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(check);
        } finally {
            g.dispose();
        }
        return img;
    }

    public static Icon icon(int size) {
        return new ImageIcon(image(size));
    }
}
