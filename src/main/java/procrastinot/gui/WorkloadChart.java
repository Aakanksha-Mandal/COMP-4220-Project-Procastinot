package procrastinot.gui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import javax.swing.JComponent;

/** One bar per day for the hours due, a dashed line at the daily limit, red bars above it. A click picks the day. */
public class WorkloadChart extends JComponent {
    private List<DayRow> rows = new ArrayList<>();
    private LocalDate selected;
    private Consumer<LocalDate> onPick = d -> { };
    private int hoverIndex = -1;

    public WorkloadChart() {
        setFont(Theme.font(java.awt.Font.PLAIN, 0.8f));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(300, 190));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                int i = indexAt(e.getX());
                if (i >= 0) {
                    onPick.accept(rows.get(i).day());
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hoverIndex = -1;
                repaint();
            }
        });
        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int i = indexAt(e.getX());
                if (i != hoverIndex) {
                    hoverIndex = i;
                    setToolTipText(i < 0 ? null : tooltipFor(rows.get(i)));
                    repaint();
                }
            }
        });
        setToolTipText("");
    }

    public void setRows(List<DayRow> newRows, LocalDate selectedDay) {
        this.rows = new ArrayList<>(newRows);
        this.selected = selectedDay;
        hoverIndex = -1;
        repaint();
    }

    public void setOnPick(Consumer<LocalDate> listener) {
        this.onPick = listener == null ? d -> { } : listener;
    }

    static String tooltipFor(DayRow r) {
        String text = r.day().getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.ENGLISH) + " "
                + r.day().getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH) + " " + r.day().getDayOfMonth()
                + ": " + hours(r.hours()) + " of " + hours(r.limit());
        return r.overloaded() ? text + " (" + hours(r.hoursOver()) + " over)" : text;
    }

    private static String hours(double h) {
        return String.format(Locale.ROOT, "%.1f h", h);
    }

    private static final int PAD_L = 6;
    private static final int PAD_R = 6;
    private static final int PAD_T = 22;
    private static final int PAD_B = 40;

    private double scaleMax() {
        double max = 1;
        for (DayRow r : rows) {
            max = Math.max(max, Math.max(r.hours(), r.limit()));
        }
        return max * 1.15;
    }

    private int slot() {
        return rows.isEmpty() ? 1 : Math.max(1, (getWidth() - PAD_L - PAD_R) / rows.size());
    }

    /** The index of the bar column at the x position, or -1. */
    int indexAt(int x) {
        if (rows.isEmpty() || x < PAD_L) {
            return -1;
        }
        int i = (x - PAD_L) / slot();
        return i < rows.size() ? i : -1;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            Gfx.smooth(g);
            g.setFont(getFont());
            FontMetrics fm = g.getFontMetrics();
            int plotH = getHeight() - PAD_T - PAD_B;
            int base = PAD_T + plotH;
            if (rows.isEmpty() || plotH <= 10) {
                return;
            }
            double max = scaleMax();
            int slot = slot();
            int barW = Math.max(4, Math.min(22, slot - 6));

            g.setColor(Theme.BORDER_SOFT);
            g.setStroke(new java.awt.BasicStroke(1f));
            g.drawLine(PAD_L, base, getWidth() - PAD_R, base);

            for (int i = 0; i < rows.size(); i++) {
                DayRow r = rows.get(i);
                int x = PAD_L + i * slot + (slot - barW) / 2;
                boolean weekend = r.day().getDayOfWeek().getValue() >= 6;
                boolean isSelected = r.day().equals(selected);
                if (isSelected || i == hoverIndex) {
                    g.setColor(isSelected ? Theme.ACCENT_SOFT : Theme.STRIPE);
                    g.fillRoundRect(PAD_L + i * slot + 1, PAD_T - 14, slot - 2, plotH + PAD_B + 8, 8, 8);
                }
                int h = (int) Math.round(plotH * r.hours() / max);
                Color c = r.overloaded() ? Theme.DANGER : r.today() ? Theme.ACCENT_DARK : Theme.ACCENT;
                if (weekend && !r.overloaded()) {
                    c = Gfx.alpha(Theme.ACCENT, 140);
                }
                if (h > 0) {
                    g.setColor(c);
                    g.fill(new RoundRectangle2D.Float(x, base - Math.max(h, 3), barW, Math.max(h, 3), 6, 6));
                } else {
                    g.setColor(Theme.BORDER);
                    g.fillRoundRect(x, base - 3, barW, 3, 3, 3);
                }
                // day number, with the weekday letter under it
                g.setColor(r.today() ? Theme.ACCENT : Theme.TEXT_MUTED);
                String num = String.valueOf(r.day().getDayOfMonth());
                g.drawString(num, PAD_L + i * slot + (slot - fm.stringWidth(num)) / 2, base + fm.getAscent() + 4);
                g.setColor(Theme.TEXT_FAINT);
                String letter = r.day().getDayOfWeek().getDisplayName(TextStyle.NARROW, Locale.ENGLISH);
                g.drawString(letter, PAD_L + i * slot + (slot - fm.stringWidth(letter)) / 2,
                        base + 2 * fm.getHeight() + 2);
            }

            // limit line
            double limit = rows.get(0).limit();
            int ly = base - (int) Math.round(plotH * limit / max);
            g.setColor(Gfx.alpha(Theme.DANGER, 170));
            g.setStroke(new java.awt.BasicStroke(1.2f, java.awt.BasicStroke.CAP_BUTT, java.awt.BasicStroke.JOIN_MITER,
                    10f, new float[] {5f, 4f}, 0f));
            g.drawLine(PAD_L, ly, getWidth() - PAD_R, ly);
            String label = "limit " + hours(limit);
            g.setStroke(new java.awt.BasicStroke(1f));
            g.setColor(Theme.DANGER);
            g.drawString(label, getWidth() - PAD_R - fm.stringWidth(label), ly - 4);
        } finally {
            g.dispose();
        }
    }
}
