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
import procrastinot.model.Priority;

/** Three side by side choices (High, Medium, Low), each in the colour of its priority tag. */
public class PrioritySelector extends JComponent {
    private static final Priority[] ORDER = {Priority.HIGH, Priority.MEDIUM, Priority.LOW};
    private static final int GAP = 8;
    private static final int ARC = 10;

    private Priority selected = Priority.MEDIUM;

    public PrioritySelector() {
        setFont(Theme.font(java.awt.Font.BOLD, 0.95f));
        setFocusable(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                int index = segmentAt(e.getX());
                if (index >= 0) {
                    choose(ORDER[index]);
                }
            }
        });
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                int index = indexOf(selected);
                if (e.getKeyCode() == KeyEvent.VK_LEFT && index > 0) {
                    choose(ORDER[index - 1]);
                } else if (e.getKeyCode() == KeyEvent.VK_RIGHT && index < ORDER.length - 1) {
                    choose(ORDER[index + 1]);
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

    private static int indexOf(Priority p) {
        for (int i = 0; i < ORDER.length; i++) {
            if (ORDER[i] == p) {
                return i;
            }
        }
        return 1;
    }

    public Priority getSelected() {
        return selected;
    }

    /** Chooses a priority without telling the listeners. Null means Medium. */
    public void setSelected(Priority priority) {
        this.selected = priority == null ? Priority.MEDIUM : priority;
        repaint();
    }

    public void addActionListener(ActionListener listener) {
        listenerList.add(ActionListener.class, listener);
    }

    private void choose(Priority priority) {
        if (priority != selected) {
            selected = priority;
            repaint();
            for (ActionListener l : listenerList.getListeners(ActionListener.class)) {
                l.actionPerformed(new ActionEvent(this, ActionEvent.ACTION_PERFORMED, PriorityLabels.label(priority)));
            }
        }
    }

    private int segmentWidth() {
        return Math.max(1, (getWidth() - GAP * (ORDER.length - 1)) / ORDER.length);
    }

    /** The index of the segment at the x position, or -1 when the position is in a gap or outside. */
    int segmentAt(int x) {
        int w = segmentWidth();
        for (int i = 0; i < ORDER.length; i++) {
            int start = i * (w + GAP);
            if (x >= start && x < start + w) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        int widest = 0;
        for (Priority p : ORDER) {
            widest = Math.max(widest, fm.stringWidth(PriorityLabels.label(p)));
        }
        return new Dimension(ORDER.length * (widest + 40) + GAP * (ORDER.length - 1), fm.getHeight() + 18);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            Gfx.smooth(g);
            g.setFont(getFont());
            FontMetrics fm = g.getFontMetrics();
            int w = segmentWidth();
            int h = getHeight() - 1;
            for (int i = 0; i < ORDER.length; i++) {
                Priority p = ORDER[i];
                int x = i * (w + GAP);
                boolean on = p == selected;
                Color fill = on ? Theme.priorityBackground(p) : Theme.SURFACE;
                Color line = on ? Theme.priorityText(p) : Theme.FIELD_BORDER;
                Color text = on ? Theme.priorityText(p) : Theme.TEXT_MUTED;
                g.setColor(fill);
                g.fillRoundRect(x, 0, w - 1, h, ARC, ARC);
                if (on && isFocusOwner()) {
                    Gfx.focusRing(g, x, 0, w - 1, h, ARC);
                }
                g.setColor(line);
                g.setStroke(new java.awt.BasicStroke(on ? 1.6f : 1f));
                g.drawRoundRect(x, 0, w - 1, h, ARC, ARC);
                // a small dot in the priority colour, so the choice is not only a colour of the text
                int dotX = x + w / 2 - (fm.stringWidth(PriorityLabels.label(p)) + 16) / 2;
                g.setColor(Theme.priorityText(p));
                g.fillOval(dotX, getHeight() / 2 - 4, 8, 8);
                g.setColor(text);
                g.drawString(PriorityLabels.label(p), dotX + 16, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            }
        } finally {
            g.dispose();
        }
    }
}
