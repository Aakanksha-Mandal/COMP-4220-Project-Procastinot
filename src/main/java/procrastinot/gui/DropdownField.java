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
import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;

/**
 * A drop-down drawn by this class: a rounded box showing the chosen item and a chevron, and a clean pop-up list
 * of the items. It replaces the grey JComboBox of the look and feel. An optional dot colour per item is drawn
 * before the text (used for courses).
 */
public class DropdownField<T> extends JComponent {
    private static final int ARC = 10;

    private final List<T> items = new ArrayList<>();
    private final Function<T, String> label;
    private final Function<T, Color> dot;
    private String prefix = "";
    private T selected;
    private boolean open;
    private boolean hover;

    public DropdownField(Function<T, String> label, Function<T, Color> dot) {
        this.label = label;
        this.dot = dot;
        setFont(Theme.font(java.awt.Font.PLAIN, 1.0f));
        setFocusable(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (isEnabled()) {
                    requestFocusInWindow();
                    showPopup();
                }
            }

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
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                int key = e.getKeyCode();
                if (key == KeyEvent.VK_SPACE || key == KeyEvent.VK_ENTER) {
                    showPopup();
                } else if (key == KeyEvent.VK_DOWN) {
                    step(1);
                } else if (key == KeyEvent.VK_UP) {
                    step(-1);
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

    /** Text drawn in grey before the chosen item, such as "Sort by". */
    public void setPrefix(String text) {
        this.prefix = text == null ? "" : text;
        revalidate();
        repaint();
    }

    public void setItems(List<T> newItems) {
        items.clear();
        items.addAll(newItems);
        if (selected == null || !items.contains(selected)) {
            selected = items.isEmpty() ? null : items.get(0);
        }
        revalidate();
        repaint();
    }

    public int getItemCount() {
        return items.size();
    }

    public T getSelectedItem() {
        return selected;
    }

    /** Chooses an item without telling the listeners. An item that is not in the list is ignored. */
    public void setSelectedItem(T item) {
        if (items.contains(item)) {
            selected = item;
            repaint();
        }
    }

    public void addActionListener(ActionListener listener) {
        listenerList.add(ActionListener.class, listener);
    }

    /** Chooses the item and tells the listeners (what a click on the pop-up list does). */
    void choose(T item) {
        boolean changed = !item.equals(selected);
        selected = item;
        repaint();
        if (changed) {
            for (ActionListener l : listenerList.getListeners(ActionListener.class)) {
                l.actionPerformed(new ActionEvent(this, ActionEvent.ACTION_PERFORMED, label.apply(item)));
            }
        }
    }

    private void step(int delta) {
        int index = items.indexOf(selected) + delta;
        if (index >= 0 && index < items.size()) {
            choose(items.get(index));
        }
    }

    private void showPopup() {
        if (items.isEmpty()) {
            return;
        }
        JPopupMenu menu = new JPopupMenu();
        menu.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        menu.setBackground(Theme.SURFACE);
        int width = getWidth();
        for (T item : items) {
            Row row = new Row(item);
            row.addActionListener(e -> choose(item));
            menu.add(row);
            width = Math.max(width, row.getPreferredSize().width);
        }
        menu.addPopupMenuListener(new javax.swing.event.PopupMenuListener() {
            @Override
            public void popupMenuWillBecomeVisible(javax.swing.event.PopupMenuEvent e) {
                open = true;
                repaint();
            }

            @Override
            public void popupMenuWillBecomeInvisible(javax.swing.event.PopupMenuEvent e) {
                open = false;
                repaint();
            }

            @Override
            public void popupMenuCanceled(javax.swing.event.PopupMenuEvent e) {
                open = false;
                repaint();
            }
        });
        menu.setPreferredSize(new Dimension(width, menu.getPreferredSize().height));
        menu.show(this, 0, getHeight() + 4);
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        int widest = 0;
        for (T item : items) {
            widest = Math.max(widest, fm.stringWidth(label.apply(item)));
        }
        int dotSpace = dot == null ? 0 : 20;
        int prefixSpace = prefix.isEmpty() ? 0 : fm.stringWidth(prefix) + 8;
        return new Dimension(14 + dotSpace + prefixSpace + widest + 14 + 22, fm.getHeight() + 20);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            Gfx.smooth(g);
            int w = getWidth() - 1;
            int h = getHeight() - 1;
            g.setColor(hover && isEnabled() ? Theme.STRIPE : Theme.SURFACE);
            g.fillRoundRect(0, 0, w, h, ARC, ARC);
            boolean focused = isFocusOwner() || open;
            if (focused) {
                Gfx.focusRing(g, 0, 0, w, h, ARC);
            }
            g.setColor(focused ? Theme.ACCENT : Theme.FIELD_BORDER);
            g.setStroke(new java.awt.BasicStroke(focused ? 1.6f : 1f));
            g.drawRoundRect(0, 0, w, h, ARC, ARC);

            g.setFont(getFont());
            FontMetrics fm = g.getFontMetrics();
            int baseline = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            int x = 14;
            if (!prefix.isEmpty()) {
                g.setColor(Theme.TEXT_MUTED);
                g.drawString(prefix, x, baseline);
                x += fm.stringWidth(prefix) + 8;
            }
            if (selected != null) {
                if (dot != null) {
                    g.setColor(dot.apply(selected));
                    g.fillOval(x, getHeight() / 2 - 5, 10, 10);
                    x += 18;
                }
                g.setColor(Theme.TEXT);
                g.setFont(getFont().deriveFont(prefix.isEmpty() ? java.awt.Font.PLAIN : java.awt.Font.BOLD));
                g.drawString(label.apply(selected), x, baseline);
            }
            // chevron
            int cx = getWidth() - 20;
            int cy = getHeight() / 2;
            Path2D chevron = new Path2D.Float();
            chevron.moveTo(cx - 4, cy - 2);
            chevron.lineTo(cx, cy + 2);
            chevron.lineTo(cx + 4, cy - 2);
            g.setColor(Theme.TEXT_MUTED);
            g.setStroke(new java.awt.BasicStroke(1.8f, java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND));
            g.draw(chevron);
        } finally {
            g.dispose();
        }
    }

    /** One line of the pop-up list. */
    private final class Row extends JMenuItem {
        private final T item;

        Row(T item) {
            super(label.apply(item));
            this.item = item;
            setOpaque(false);
            setFont(DropdownField.this.getFont());
            setBorder(BorderFactory.createEmptyBorder(9, 14, 9, 14));
        }

        @Override
        public Dimension getPreferredSize() {
            FontMetrics fm = getFontMetrics(getFont());
            int extra = dot == null ? 0 : 18;
            return new Dimension(28 + extra + fm.stringWidth(label.apply(item)) + 26, fm.getHeight() + 18);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            try {
                Gfx.smooth(g);
                boolean current = item.equals(selected);
                if (isArmed()) {
                    g.setColor(Theme.SELECTION);
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
                g.setFont(getFont().deriveFont(current ? java.awt.Font.BOLD : java.awt.Font.PLAIN));
                FontMetrics fm = g.getFontMetrics();
                int baseline = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                int x = 14;
                if (dot != null) {
                    g.setColor(dot.apply(item));
                    g.fillOval(x, getHeight() / 2 - 5, 10, 10);
                    x += 18;
                }
                g.setColor(Theme.TEXT);
                g.drawString(label.apply(item), x, baseline);
                if (current) {
                    int cx = getWidth() - 22;
                    int cy = getHeight() / 2;
                    Path2D tick = new Path2D.Float();
                    tick.moveTo(cx - 5, cy);
                    tick.lineTo(cx - 1, cy + 4);
                    tick.lineTo(cx + 6, cy - 4);
                    g.setColor(Theme.ACCENT);
                    g.setStroke(new java.awt.BasicStroke(2f, java.awt.BasicStroke.CAP_ROUND,
                            java.awt.BasicStroke.JOIN_ROUND));
                    g.draw(tick);
                }
            } finally {
                g.dispose();
            }
        }
    }
}
