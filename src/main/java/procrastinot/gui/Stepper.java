package procrastinot.gui;

import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Locale;
import javax.swing.JComponent;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

/** A number with a minus and a plus button, drawn by this class (used for the daily limit in hours). */
public class Stepper extends JComponent {
    private static final int BUTTON = 36;
    private static final int ARC = 10;

    private final double min;
    private final double max;
    private final double step;
    private double value;

    public Stepper(double min, double max, double step, double start) {
        this.min = min;
        this.max = max;
        this.step = step;
        this.value = clamp(start);
        setFont(Theme.font(java.awt.Font.BOLD, 1.0f));
        setFocusable(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                if (!isEnabled()) {
                    return;
                }
                if (e.getX() < BUTTON) {
                    change(-step);
                } else if (e.getX() >= getWidth() - BUTTON) {
                    change(step);
                }
            }
        });
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_UP || e.getKeyCode() == KeyEvent.VK_RIGHT) {
                    change(step);
                } else if (e.getKeyCode() == KeyEvent.VK_DOWN || e.getKeyCode() == KeyEvent.VK_LEFT) {
                    change(-step);
                }
            }
        });
        addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                repaint();
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                repaint();
            }
        });
    }

    private double clamp(double v) {
        return Math.max(min, Math.min(max, v));
    }

    public double getValue() {
        return value;
    }

    /** Sets the number without telling the listeners. A value outside the range is moved into it. */
    public void setValue(double v) {
        this.value = clamp(v);
        repaint();
    }

    public void addChangeListener(ChangeListener listener) {
        listenerList.add(ChangeListener.class, listener);
    }

    /** Adds the amount (which may be negative) and tells the listeners when the number really changed. */
    void change(double amount) {
        double next = clamp(Math.round((value + amount) / step) * step);
        if (Math.abs(next - value) > 1e-9) {
            value = next;
            repaint();
            for (ChangeListener l : listenerList.getListeners(ChangeListener.class)) {
                l.stateChanged(new ChangeEvent(this));
            }
        }
    }

    String valueText() {
        return String.format(Locale.ROOT, "%.1f h", value);
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        return new Dimension(2 * BUTTON + fm.stringWidth("00.0 h") + 24, fm.getHeight() + 16);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            Gfx.smooth(g);
            int w = getWidth() - 1;
            int h = getHeight() - 1;
            g.setColor(Theme.SURFACE);
            g.fillRoundRect(0, 0, w, h, ARC, ARC);
            if (isFocusOwner()) {
                Gfx.focusRing(g, 0, 0, w, h, ARC);
            }
            g.setColor(isFocusOwner() ? Theme.ACCENT : Theme.FIELD_BORDER);
            g.setStroke(new java.awt.BasicStroke(isFocusOwner() ? 1.6f : 1f));
            g.drawRoundRect(0, 0, w, h, ARC, ARC);
            g.setColor(Theme.BORDER_SOFT);
            g.setStroke(new java.awt.BasicStroke(1f));
            g.drawLine(BUTTON, 6, BUTTON, h - 6);
            g.drawLine(w - BUTTON, 6, w - BUTTON, h - 6);

            int cy = getHeight() / 2;
            boolean canDown = isEnabled() && value > min + 1e-9;
            boolean canUp = isEnabled() && value < max - 1e-9;
            g.setStroke(new java.awt.BasicStroke(2f, java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND));
            g.setColor(canDown ? Theme.TEXT : Theme.TEXT_FAINT);
            g.drawLine(BUTTON / 2 - 5, cy, BUTTON / 2 + 5, cy);
            g.setColor(canUp ? Theme.TEXT : Theme.TEXT_FAINT);
            int px = w - BUTTON / 2;
            g.drawLine(px - 5, cy, px + 5, cy);
            g.drawLine(px, cy - 5, px, cy + 5);

            g.setFont(getFont());
            g.setColor(Theme.TEXT);
            FontMetrics fm = g.getFontMetrics();
            String text = valueText();
            g.drawString(text, BUTTON + (w - 2 * BUTTON - fm.stringWidth(text)) / 2,
                    (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
        } finally {
            g.dispose();
        }
    }
}
