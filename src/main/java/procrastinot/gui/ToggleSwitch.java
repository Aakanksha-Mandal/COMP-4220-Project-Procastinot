package procrastinot.gui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JComponent;

/** An on/off switch with a label, drawn by this class (used for "Due this week"). */
public class ToggleSwitch extends JComponent {
    private static final int TRACK_W = 40;
    private static final int TRACK_H = 22;
    private static final int GAP = 10;

    private final String label;
    private boolean selected;

    public ToggleSwitch(String label) {
        this.label = label;
        setFont(Theme.font(java.awt.Font.PLAIN, 1.0f));
        setFocusable(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (isEnabled()) {
                    toggle();
                }
            }
        });
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_SPACE || e.getKeyCode() == KeyEvent.VK_ENTER) {
                    toggle();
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

    public boolean isSelected() {
        return selected;
    }

    /** Sets the switch without telling the listeners. */
    public void setSelected(boolean on) {
        this.selected = on;
        repaint();
    }

    public void setToolTip(String text) {
        setToolTipText(text);
    }

    public void addActionListener(ActionListener listener) {
        listenerList.add(ActionListener.class, listener);
    }

    private void toggle() {
        selected = !selected;
        repaint();
        for (ActionListener l : listenerList.getListeners(ActionListener.class)) {
            l.actionPerformed(new ActionEvent(this, ActionEvent.ACTION_PERFORMED, label));
        }
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        return new Dimension(TRACK_W + GAP + fm.stringWidth(label) + 4, Math.max(TRACK_H + 6, fm.getHeight() + 6));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            Gfx.smooth(g);
            int y = (getHeight() - TRACK_H) / 2;
            Color track = selected ? Theme.ACCENT : new Color(0xC9CED6);
            g.setColor(track);
            g.fillRoundRect(0, y, TRACK_W, TRACK_H, TRACK_H, TRACK_H);
            if (isFocusOwner()) {
                Gfx.focusRing(g, 0, y, TRACK_W, TRACK_H, TRACK_H);
            }
            int knob = TRACK_H - 6;
            int x = selected ? TRACK_W - knob - 3 : 3;
            g.setColor(Gfx.alpha(Color.BLACK, 40));
            g.fillOval(x, y + 4, knob, knob);
            g.setColor(Color.WHITE);
            g.fillOval(x, y + 3, knob, knob);
            g.setFont(getFont());
            g.setColor(selected ? Theme.TEXT : Theme.TEXT_MUTED);
            FontMetrics fm = g.getFontMetrics();
            g.drawString(label, TRACK_W + GAP, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
        } finally {
            g.dispose();
        }
    }
}
