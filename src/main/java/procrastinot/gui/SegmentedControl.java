package procrastinot.gui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.IntConsumer;
import javax.swing.JComponent;

/** A pill-shaped switch with one segment per label, for choosing a view ("Assignments" or "Day view"). */
public class SegmentedControl extends JComponent {
    private static final int PAD_X = 20;
    private static final int PAD_Y = 7;

    private final String[] labels;
    private final IntConsumer onSelect;
    private int selected;
    private int hovered = -1;

    public SegmentedControl(String[] labels, IntConsumer onSelect) {
        this.labels = labels.clone();
        this.onSelect = onSelect;
        setFont(Theme.font(java.awt.Font.BOLD, 0.95f));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int index = segmentAt(e.getX());
                if (index >= 0) {
                    setSelectedIndex(index);
                }
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                hovered = segmentAt(e.getX());
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = -1;
                repaint();
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }

    public int getSelectedIndex() {
        return selected;
    }

    /** Selects a segment and tells the listener (also when the segment was already selected). */
    public void setSelectedIndex(int index) {
        selected = index;
        repaint();
        onSelect.accept(index);
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        int width = 6;
        for (String label : labels) {
            width += fm.stringWidth(label) + 2 * PAD_X;
        }
        return new Dimension(width, fm.getHeight() + 2 * PAD_Y + 6);
    }

    private int segmentAt(int x) {
        FontMetrics fm = getFontMetrics(getFont());
        int left = 3;
        for (int i = 0; i < labels.length; i++) {
            int width = fm.stringWidth(labels[i]) + 2 * PAD_X;
            if (x >= left && x < left + width) {
                return i;
            }
            left += width;
        }
        return -1;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int h = getHeight();
            int w = getWidth();
            g.setColor(Theme.BORDER_SOFT);
            g.fillRoundRect(0, 0, w - 1, h - 1, h, h);
            g.setFont(getFont());
            FontMetrics fm = g.getFontMetrics();
            int left = 3;
            for (int i = 0; i < labels.length; i++) {
                int width = fm.stringWidth(labels[i]) + 2 * PAD_X;
                if (i == selected) {
                    g.setColor(new Color(0, 0, 0, 22));
                    g.fillRoundRect(left, 4, width, h - 6, h - 6, h - 6);
                    g.setColor(Theme.SURFACE);
                    g.fillRoundRect(left, 3, width, h - 6, h - 6, h - 6);
                }
                g.setColor(i == selected ? Theme.ACCENT_DARK : i == hovered ? Theme.TEXT : Theme.TEXT_MUTED);
                g.drawString(labels[i], left + PAD_X, (h - fm.getHeight()) / 2 + fm.getAscent());
                left += width;
            }
        } finally {
            g.dispose();
        }
    }
}
