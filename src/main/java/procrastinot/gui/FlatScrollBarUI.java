package procrastinot.gui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.plaf.basic.BasicScrollBarUI;

/** A thin, rounded scroll bar with no arrow buttons, like the ones in modern apps. */
final class FlatScrollBarUI extends BasicScrollBarUI {
    private static final int THICKNESS = 12;

    /** Gives both scroll bars of the pane the flat look and removes the pane's own border. */
    static void install(JScrollPane pane) {
        pane.setBorder(null);
        pane.setViewportBorder(null);
        pane.setBackground(Theme.SURFACE);
        pane.getViewport().setBackground(Theme.SURFACE);
        for (JScrollBar bar : new JScrollBar[] {pane.getVerticalScrollBar(), pane.getHorizontalScrollBar()}) {
            bar.setUI(new FlatScrollBarUI());
            bar.setOpaque(false);
            bar.setPreferredSize(bar.getOrientation() == JScrollBar.VERTICAL
                    ? new Dimension(THICKNESS, 0) : new Dimension(0, THICKNESS));
            bar.setUnitIncrement(16);
        }
    }

    @Override
    protected void configureScrollBarColors() {
        thumbColor = Theme.BORDER;
        trackColor = Theme.SURFACE;
    }

    @Override
    protected JButton createDecreaseButton(int orientation) {
        return emptyButton();
    }

    @Override
    protected JButton createIncreaseButton(int orientation) {
        return emptyButton();
    }

    private static JButton emptyButton() {
        JButton button = new JButton();
        button.setPreferredSize(new Dimension(0, 0));
        button.setMinimumSize(new Dimension(0, 0));
        button.setMaximumSize(new Dimension(0, 0));
        return button;
    }

    @Override
    protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
        // no track: the bar floats over the white surface
    }

    @Override
    protected void paintThumb(Graphics graphics, JComponent c, Rectangle bounds) {
        if (bounds.isEmpty() || !scrollbar.isEnabled()) {
            return;
        }
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            Gfx.smooth(g);
            Color color = isDragging || isThumbRollover() ? Theme.TEXT_FAINT : Theme.BORDER;
            g.setColor(color);
            boolean vertical = scrollbar.getOrientation() == JScrollBar.VERTICAL;
            int inset = 3;
            if (vertical) {
                g.fillRoundRect(bounds.x + inset, bounds.y + 2, bounds.width - 2 * inset, bounds.height - 4,
                        bounds.width, bounds.width);
            } else {
                g.fillRoundRect(bounds.x + 2, bounds.y + inset, bounds.width - 4, bounds.height - 2 * inset,
                        bounds.height, bounds.height);
            }
        } finally {
            g.dispose();
        }
    }
}
