package procrastinot.gui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.BorderFactory;
import javax.swing.JTextField;

/** A text field with rounded corners, a focus ring, an optional hint and an optional unit ("hours"). */
public class StyledTextField extends JTextField {
    private static final int ARC = 10;

    private String placeholder = "";
    private String suffix = "";
    private boolean error;

    public StyledTextField(int columns) {
        super(columns);
        setOpaque(false);
        setFont(Theme.font(java.awt.Font.PLAIN, 1.0f));
        setForeground(Theme.TEXT);
        setCaretColor(Theme.ACCENT);
        setSelectionColor(Theme.SELECTION);
        setSelectedTextColor(Theme.TEXT);
        applyBorder();
    }

    private void applyBorder() {
        int right = 12;
        if (!suffix.isEmpty()) {
            right += getFontMetrics(getFont()).stringWidth(suffix) + 8;
        }
        setBorder(BorderFactory.createEmptyBorder(9, 12, 9, right));
    }

    /** Grey text shown while the field is empty. */
    public void setPlaceholder(String text) {
        this.placeholder = text == null ? "" : text;
        repaint();
    }

    /** A small unit shown inside the right edge of the field, such as "hours". */
    public void setSuffix(String text) {
        this.suffix = text == null ? "" : text;
        applyBorder();
        repaint();
    }

    public String getSuffix() {
        return suffix;
    }

    /** Draws the border red while the field has a message under it. */
    public void setError(boolean error) {
        this.error = error;
        repaint();
    }

    public boolean hasError() {
        return error;
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(d.width, Math.max(d.height, getFontMetrics(getFont()).getHeight() + 20));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            Gfx.smooth(g);
            g.setColor(isEnabled() ? Theme.SURFACE : Theme.BACKGROUND);
            g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, ARC, ARC);
        } finally {
            g.dispose();
        }
        super.paintComponent(graphics);
        Graphics2D g2 = (Graphics2D) graphics.create();
        try {
            Gfx.smooth(g2);
            FontMetrics fm = g2.getFontMetrics(getFont());
            int baseline = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            if (getText().isEmpty() && !placeholder.isEmpty()) {
                g2.setFont(getFont());
                g2.setColor(Theme.TEXT_FAINT);
                g2.drawString(placeholder, getInsets().left, baseline);
            }
            if (!suffix.isEmpty()) {
                g2.setFont(getFont());
                g2.setColor(Theme.TEXT_MUTED);
                g2.drawString(suffix, getWidth() - 12 - fm.stringWidth(suffix), baseline);
            }
            Color line = error ? Theme.DANGER : isFocusOwner() ? Theme.ACCENT : Theme.FIELD_BORDER;
            if (isFocusOwner()) {
                Gfx.focusRing(g2, 0, 0, getWidth() - 1, getHeight() - 1, ARC);
            }
            g2.setColor(line);
            g2.setStroke(new java.awt.BasicStroke(isFocusOwner() || error ? 1.6f : 1f));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, ARC, ARC);
        } finally {
            g2.dispose();
        }
    }
}
