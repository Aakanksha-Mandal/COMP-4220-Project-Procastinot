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
import javax.swing.JButton;

/**
 * A flat, rounded button that is drawn by this class, so it looks the same on every look and feel.
 * PRIMARY is the main action (filled), SECONDARY has a border, GHOST is text only, DANGER is red text.
 */
public class StyledButton extends JButton {
    public enum Kind { PRIMARY, SECONDARY, GHOST, DANGER }

    private static final int ARC = 10;
    private static final int PAD_X = 16;
    private static final int PAD_Y = 8;

    private final Kind kind;
    private boolean hover;
    private Icons.Kind icon;

    /** Draws a small icon before the text. The text itself is not changed. */
    public StyledButton withIcon(Icons.Kind kind) {
        this.icon = kind;
        revalidate();
        repaint();
        return this;
    }

    public StyledButton(String text, Kind kind) {
        super(text);
        this.kind = kind;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setFont(Theme.font(java.awt.Font.BOLD, 0.92f));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hover = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = false;
                repaint();
            }
        });
    }

    public static StyledButton primary(String text) {
        return new StyledButton(text, Kind.PRIMARY);
    }

    public static StyledButton secondary(String text) {
        return new StyledButton(text, Kind.SECONDARY);
    }

    public static StyledButton ghost(String text) {
        return new StyledButton(text, Kind.GHOST);
    }

    public static StyledButton danger(String text) {
        return new StyledButton(text, Kind.DANGER);
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        int iconSpace = icon == null ? 0 : fm.getHeight() - 2 + 8;
        return new Dimension(fm.stringWidth(getText()) + iconSpace + 2 * PAD_X, fm.getHeight() + 2 * PAD_Y);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            boolean pressed = getModel().isPressed();
            boolean enabled = isEnabled();
            int w = getWidth();
            int h = getHeight();

            Color fill = null;
            Color line = null;
            Color text;
            switch (kind) {
                case PRIMARY:
                    fill = !enabled ? Theme.BORDER : pressed ? Theme.ACCENT_DARK.darker()
                            : hover ? Theme.ACCENT_DARK : Theme.ACCENT;
                    text = Color.WHITE;
                    break;
                case SECONDARY:
                    fill = pressed ? Theme.BORDER_SOFT : hover ? Theme.BACKGROUND : Theme.SURFACE;
                    line = Theme.BORDER;
                    text = enabled ? Theme.TEXT : Theme.TEXT_FAINT;
                    break;
                case DANGER:
                    fill = pressed ? Theme.DANGER_SOFT.darker() : hover ? Theme.DANGER_SOFT : null;
                    text = enabled ? Theme.DANGER : Theme.TEXT_FAINT;
                    break;
                case GHOST:
                default:
                    fill = pressed ? Theme.BORDER : hover ? Theme.BORDER_SOFT : null;
                    text = enabled ? Theme.TEXT_MUTED : Theme.TEXT_FAINT;
                    break;
            }
            if (fill != null) {
                g.setColor(fill);
                g.fillRoundRect(0, 0, w - 1, h - 1, ARC, ARC);
            }
            if (line != null) {
                g.setColor(line);
                g.drawRoundRect(0, 0, w - 1, h - 1, ARC, ARC);
            }
            if (isFocusOwner()) {
                g.setColor(new Color(Theme.ACCENT.getRed(), Theme.ACCENT.getGreen(), Theme.ACCENT.getBlue(), 110));
                g.drawRoundRect(1, 1, w - 3, h - 3, ARC, ARC);
            }
            g.setFont(getFont());
            g.setColor(text);
            FontMetrics fm = g.getFontMetrics();
            int iconSize = fm.getHeight() - 2;
            int iconSpace = icon == null ? 0 : iconSize + 8;
            int x = (w - fm.stringWidth(getText()) - iconSpace) / 2;
            int y = (h - fm.getHeight()) / 2 + fm.getAscent();
            if (icon != null) {
                Icons.paint(g, icon, x, (h - iconSize) / 2, iconSize, text);
                x += iconSpace;
            }
            g.drawString(getText(), x, y);
        } finally {
            g.dispose();
        }
    }
}
