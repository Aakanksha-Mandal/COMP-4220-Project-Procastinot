package procrastinot.gui;

import java.awt.Color;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/** What the table area shows when there is nothing to list: a soft icon, a headline and a hint. */
public class EmptyState extends JPanel {
    private final JLabel headline = new JLabel(" ", SwingConstants.CENTER);
    private final JLabel hint = new JLabel(" ", SwingConstants.CENTER);

    public EmptyState() {
        super(new GridBagLayout());
        setOpaque(true);
        setBackground(Theme.SURFACE);
        headline.setFont(Theme.font(java.awt.Font.BOLD, 1.15f));
        headline.setForeground(Theme.TEXT);
        hint.setFont(Theme.font(java.awt.Font.PLAIN, 0.95f));
        hint.setForeground(Theme.TEXT_MUTED);

        JPanel icon = new JPanel() {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                try {
                    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    int d = Math.min(getWidth(), getHeight()) - 4;
                    g.setColor(Theme.ACCENT_SOFT);
                    g.fillOval(2, 2, d, d);
                    Path2D tick = new Path2D.Float();
                    tick.moveTo(d * 0.30, d * 0.52);
                    tick.lineTo(d * 0.45, d * 0.67);
                    tick.lineTo(d * 0.72, d * 0.35);
                    g.setColor(Theme.ACCENT);
                    g.setStroke(new java.awt.BasicStroke(d * 0.07f, java.awt.BasicStroke.CAP_ROUND,
                            java.awt.BasicStroke.JOIN_ROUND));
                    g.translate(2, 2);
                    g.draw(tick);
                } finally {
                    g.dispose();
                }
            }
        };
        icon.setOpaque(false);
        icon.setPreferredSize(new java.awt.Dimension(84, 84));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.insets = new java.awt.Insets(0, 0, 14, 0);
        add(icon, c);
        c.insets = new java.awt.Insets(0, 24, 6, 24);
        add(headline, c);
        c.insets = new java.awt.Insets(0, 24, 0, 24);
        add(hint, c);
        setBorder(BorderFactory.createLineBorder(Theme.BORDER));
    }

    /** The first sentence becomes the headline and the rest the hint. */
    public void setMessage(String message) {
        String text = message == null ? "" : message.trim();
        int cut = text.indexOf(". ");
        String first = cut >= 0 ? text.substring(0, cut + 1) : text;
        String rest = cut >= 0 ? text.substring(cut + 2) : "";
        headline.setText("<html><div style='text-align:center;width:420px'>" + escape(first) + "</div></html>");
        hint.setText(rest.isEmpty() ? " "
                : "<html><div style='text-align:center;width:420px'>" + escape(rest) + "</div></html>");
    }

    public String getMessageText() {
        return headline.getText() + hint.getText();
    }

    private static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
