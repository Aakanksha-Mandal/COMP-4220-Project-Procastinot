package procrastinot.gui;

import java.awt.BorderLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.JPanel;

/**
 * A white surface with rounded corners, a thin border and a soft shadow. Whatever is put inside is clipped to the
 * rounded shape, so tables and lists keep the same corners as the card.
 */
public class Card extends JPanel {
    private static final int SHADOW = 3;

    public Card() {
        this(new BorderLayout());
    }

    public Card(LayoutManager layout) {
        super(layout);
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(1, 1, SHADOW + 1, 1));
    }

    private RoundRectangle2D.Float shape() {
        return new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - SHADOW - 1f,
                Theme.RADIUS, Theme.RADIUS);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            Gfx.smooth(g);
            g.setColor(Theme.SHADOW);
            g.fill(new RoundRectangle2D.Float(1.5f, 2.5f, getWidth() - 3f, getHeight() - SHADOW - 1f,
                    Theme.RADIUS, Theme.RADIUS));
            g.setColor(Theme.SURFACE);
            g.fill(shape());
        } finally {
            g.dispose();
        }
    }

    @Override
    protected void paintChildren(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            g.clip(shape());
            super.paintChildren(g);
        } finally {
            g.dispose();
        }
    }

    @Override
    public void paint(Graphics graphics) {
        super.paint(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            Gfx.smooth(g);
            g.setColor(Theme.BORDER);
            g.setStroke(new java.awt.BasicStroke(1f));
            g.draw(shape());
        } finally {
            g.dispose();
        }
    }
}
