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

    public StatCard(String titleText) {
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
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
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(Theme.SURFACE);
            g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, ARC, ARC);
            g.setColor(Theme.BORDER);
            g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, ARC, ARC);
            g.setColor(accent);
            g.fillRoundRect(0, 10, 4, getHeight() - 21, 4, 4);
        } finally {
            g.dispose();
        }
    }
}
