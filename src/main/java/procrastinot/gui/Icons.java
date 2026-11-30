package procrastinot.gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;

/** Small line icons drawn with Java2D, so no image files are needed. Each one fits a square of the given size. */
final class Icons {
    enum Kind { PENCIL, TRASH, LIST, PLUS }

    private Icons() {
    }

    static void paint(Graphics2D graphics, Kind kind, int x, int y, int size, Color color) {
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            Gfx.smooth(g);
            g.translate(x, y);
            double s = size / 16.0;
            g.scale(s, s);
            g.setColor(color);
            g.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            switch (kind) {
                case PENCIL: {
                    Path2D p = new Path2D.Float();
                    p.moveTo(2.5, 13.5);
                    p.lineTo(3.2, 10.2);
                    p.lineTo(11.2, 2.2);
                    p.lineTo(13.8, 4.8);
                    p.lineTo(5.8, 12.8);
                    p.closePath();
                    g.draw(p);
                    g.drawLine(9, 4, 12, 7);
                    break;
                }
                case TRASH: {
                    g.drawLine(2, 4, 14, 4);
                    g.drawLine(6, 4, 6, 2);
                    g.drawLine(6, 2, 10, 2);
                    g.drawLine(10, 2, 10, 4);
                    Path2D p = new Path2D.Float();
                    p.moveTo(3.5, 4);
                    p.lineTo(4.3, 14);
                    p.lineTo(11.7, 14);
                    p.lineTo(12.5, 4);
                    g.draw(p);
                    g.drawLine(7, 7, 7, 11);
                    g.drawLine(9, 7, 9, 11);
                    break;
                }
                case LIST:
                    for (int i = 0; i < 3; i++) {
                        g.fillOval(2, 3 + i * 4, 2, 2);
                        g.drawLine(6, 4 + i * 4, 14, 4 + i * 4);
                    }
                    break;
                case PLUS:
                default:
                    g.drawLine(8, 3, 8, 13);
                    g.drawLine(3, 8, 13, 8);
                    break;
            }
        } finally {
            g.dispose();
        }
    }
}
