package procrastinot.gui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** A small white card with a label, a big number and a line of explanation (the summary above the table). */
public class StatCard extends JPanel {
    private static final int ARC = 14;

    private final JLabel title = new JLabel(" ");
    private final JLabel value = new JLabel("0");
    private final JLabel caption = new JLabel(" ");
    private Color accent = Theme.ACCENT;
    private Icon icon = Icon.NONE;

    /** The small picture in the circle at the right of the card. */
    public enum Icon { NONE, ALERT, CLOCK, CHART }

    public StatCard(String titleText, Icon icon) {
        this(titleText);
        this.icon = icon;
    }

    public StatCard(String titleText) {
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(14, 18, 16, 64));
        title.setText(titleText.toUpperCase(java.util.Locale.ROOT));
        title.setFont(Theme.font(java.awt.Font.BOLD, 0.75f));
        title.setForeground(Theme.TEXT_MUTED);
        value.setFont(Theme.font(java.awt.Font.BOLD, 2.0f));
        caption.setFont(Theme.font(java.awt.Font.PLAIN, 0.85f));
        caption.setForeground(Theme.TEXT_MUTED);
        add(title);
        add(value);
        add(caption);
    }

    /** Shows a number and a caption; the number takes the accent colour (for example red for overdue work). */
    public void set(int number, String captionText, Color accentColor) {
        value.setText(String.valueOf(number));
        caption.setText(captionText);
        this.accent = accentColor;
        value.setForeground(accentColor);
        repaint();
    }

    public String getValueText() {
        return value.getText();
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            Gfx.smooth(g);
            int h = getHeight() - 3;
            g.setColor(Theme.SHADOW);
            g.fillRoundRect(0, 2, getWidth() - 1, h, ARC, ARC);
            g.setColor(Theme.SURFACE);
            g.fillRoundRect(0, 0, getWidth() - 1, h, ARC, ARC);
            g.setColor(Theme.BORDER_SOFT);
            g.drawRoundRect(0, 0, getWidth() - 1, h, ARC, ARC);
            if (icon != Icon.NONE) {
                int d = 38;
                int x = getWidth() - d - 16;
                int y = (h - d) / 2;
                g.setColor(Gfx.alpha(accent, 28));
                g.fillOval(x, y, d, d);
                g.setColor(accent);
                g.setStroke(new java.awt.BasicStroke(2f, java.awt.BasicStroke.CAP_ROUND,
                        java.awt.BasicStroke.JOIN_ROUND));
                int cx = x + d / 2;
                int cy = y + d / 2;
                switch (icon) {
                    case ALERT:
                        g.drawLine(cx, cy - 8, cx, cy + 2);
                        g.fillOval(cx - 2, cy + 6, 4, 4);
                        break;
                    case CLOCK:
                        g.drawOval(cx - 9, cy - 9, 18, 18);
                        g.drawLine(cx, cy, cx, cy - 5);
                        g.drawLine(cx, cy, cx + 4, cy + 2);
                        break;
                    default:
                        g.drawLine(cx - 8, cy + 8, cx - 8, cy + 1);
                        g.drawLine(cx, cy + 8, cx, cy - 7);
                        g.drawLine(cx + 8, cy + 8, cx + 8, cy - 2);
                        break;
                }
            }
        } finally {
            g.dispose();
        }
    }
}
