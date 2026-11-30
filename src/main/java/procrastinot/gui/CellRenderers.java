package procrastinot.gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import procrastinot.model.Priority;

/**
 * How the cells of the tables are drawn: priority pills, course dots, an overdue tag, check marks and the load
 * bar of the Day view. Nothing here decides anything. Every value (and whether a row is overdue) is handed in by
 * the table models, which got it from PlannerService.
 */
final class CellRenderers {
    private static final int PAD = 12;

    private CellRenderers() {
    }

    // Table basics

    /** The shared look of a table: no grid lines, roomy rows, a quiet header. */
    static void style(JTable table, int... rightAlignedColumns) {
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setRowHeight(table.getFontMetrics(table.getFont()).getHeight() + 20);
        table.setFillsViewportHeight(true);
        table.setBackground(Theme.SURFACE);
        table.setForeground(Theme.TEXT);
        table.setSelectionBackground(Theme.SELECTION);
        table.setSelectionForeground(Theme.TEXT);
        java.awt.event.MouseAdapter hover = new java.awt.event.MouseAdapter() {
            @Override
            public void mouseMoved(java.awt.event.MouseEvent e) {
                setHover(table, table.rowAtPoint(e.getPoint()));
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                setHover(table, -1);
            }
        };
        table.addMouseMotionListener(hover);
        table.addMouseListener(hover);
        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new HeaderRenderer(rightAlignedColumns));
        header.setPreferredSize(new Dimension(0, table.getFontMetrics(table.getFont()).getHeight() + 18));
    }

    /** Remembers which row the mouse is over so the renderers can tint it. */
    static void setHover(JTable table, int row) {
        Object old = table.getClientProperty("hoverRow");
        if (old == null ? row >= 0 : !old.equals(row)) {
            table.putClientProperty("hoverRow", row);
            table.repaint();
        }
    }

    static JScrollPane scroll(JTable table) {
        JScrollPane pane = new JScrollPane(table);
        FlatScrollBarUI.install(pane);
        return pane;
    }

    static void setWidths(JTable table, int... widths) {
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    /** Draws the assignment columns: title, course dot, due date with an overdue tag, priority pill, hours, done. */
    static void installAssignmentColumns(JTable table, AssignmentTableModel model) {
        RowState state = new RowState() {
            @Override
            public boolean isOverdue(int row) {
                return model.isOverdueAt(row);
            }

            @Override
            public boolean isCompleted(int row) {
                return model.getAssignmentAt(row).isCompleted();
            }
        };
        style(table, 4);
        table.getColumnModel().getColumn(0).setCellRenderer(new TitleRenderer(state));
        table.getColumnModel().getColumn(1).setCellRenderer(new CourseRenderer(state));
        table.getColumnModel().getColumn(2).setCellRenderer(new DueRenderer(state));
        table.getColumnModel().getColumn(3).setCellRenderer(new PriorityRenderer(state));
        table.getColumnModel().getColumn(4).setCellRenderer(new HoursRenderer(state));
        table.getColumnModel().getColumn(5).setCellRenderer(new DoneRenderer(state));
        setWidths(table, 230, 130, 190, 110, 80, 70);
    }

    /** Draws the day columns: date, weekday, load bar, status pill. */
    static void installDayColumns(JTable table, DayTableModel model) {
        RowState state = new RowState() {
            @Override
            public boolean isOverdue(int row) {
                return model.isOverloadedAt(row); // an overloaded day gets the same red tint as an overdue row
            }

            @Override
            public boolean isCompleted(int row) {
                return false;
            }
        };
        style(table);
        table.setRowHeight(table.getFontMetrics(table.getFont()).getHeight() + 12); // all 14 days fit on screen
        table.getColumnModel().getColumn(0).setCellRenderer(new DayDateRenderer(state, model));
        table.getColumnModel().getColumn(1).setCellRenderer(new TitleRenderer(state));
        table.getColumnModel().getColumn(2).setCellRenderer(new LoadRenderer(state, model));
        table.getColumnModel().getColumn(3).setCellRenderer(new StatusRenderer(state));
        setWidths(table, 180, 60, 160, 240);
    }

    /** What a renderer needs to know about the row it draws. */
    interface RowState {
        boolean isOverdue(int row);

        boolean isCompleted(int row);
    }

    // Drawing helpers

    private static void smooth(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }

    /** Draws a rounded tag and returns its width. */
    private static int pill(Graphics2D g, String text, int x, int centerY, Color background, Color foreground,
                            Font font) {
        g.setFont(font);
        FontMetrics fm = g.getFontMetrics();
        int w = fm.stringWidth(text) + 18;
        int h = fm.getHeight() + 4;
        int y = centerY - h / 2;
        g.setColor(background);
        g.fillRoundRect(x, y, w, h, h, h);
        g.setColor(foreground);
        g.drawString(text, x + 9, y + 2 + fm.getAscent());
        return w;
    }

    // The renderers

    /** Paints the row background and a faint line, then lets the subclass draw the cell content. */
    private abstract static class Base extends DefaultTableCellRenderer {
        final RowState state;
        boolean selected;
        boolean overdue;
        boolean completed;
        int row;
        int column;
        boolean hovered;

        Base(RowState state) {
            this.state = state;
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(0, PAD, 0, PAD));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, false, false, row, column);
            this.selected = isSelected;
            this.row = row;
            this.column = column;
            Object hover = table.getClientProperty("hoverRow");
            this.hovered = hover instanceof Integer && (Integer) hover == row;
            this.overdue = state.isOverdue(row);
            this.completed = state.isCompleted(row);
            setForeground(completed ? Theme.TEXT_FAINT : Theme.TEXT);
            setFont(table.getFont());
            prepare(value);
            return this;
        }

        void prepare(Object value) {
        }

        Color background() {
            if (selected) {
                return Theme.SELECTION;
            }
            if (overdue) {
                return Theme.DANGER_SOFT;
            }
            return hovered ? Theme.STRIPE : Theme.SURFACE;
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            try {
                smooth(g);
                g.setColor(background());
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(Theme.BORDER_SOFT);
                g.drawLine(0, getHeight() - 1, getWidth(), getHeight() - 1);
                if ((overdue || selected) && column == 0) {
                    g.setColor(overdue ? Theme.DANGER : Theme.ACCENT);
                    g.fillRect(0, 0, 4, getHeight() - 1);
                }
                paintContent(g);
            } finally {
                g.dispose();
            }
        }

        void paintContent(Graphics2D g) {
            super.paintComponent(g);
        }

        int centerY() {
            return (getHeight() - 1) / 2;
        }
    }

    private static class TitleRenderer extends Base {
        TitleRenderer(RowState state) {
            super(state);
        }

        @Override
        void prepare(Object value) {
            Font font = getFont().deriveFont(overdue ? Font.BOLD : Font.PLAIN);
            if (completed) {
                java.util.Map<java.awt.font.TextAttribute, Object> attrs = new java.util.HashMap<>(font.getAttributes());
                attrs.put(java.awt.font.TextAttribute.STRIKETHROUGH, java.awt.font.TextAttribute.STRIKETHROUGH_ON);
                font = font.deriveFont(attrs);
            }
            setFont(font);
        }
    }

    /** A coloured dot and the course code. */
    private static class CourseRenderer extends Base {
        private String code = "";

        CourseRenderer(RowState state) {
            super(state);
        }

        @Override
        void prepare(Object value) {
            code = value == null ? "" : value.toString();
            setText("");
        }

        @Override
        void paintContent(Graphics2D g) {
            int d = 10;
            g.setColor(completed ? Theme.TEXT_FAINT : Theme.courseColor(code));
            g.fillOval(PAD, centerY() - d / 2, d, d);
            g.setFont(getFont().deriveFont(Font.BOLD));
            g.setColor(completed ? Theme.TEXT_FAINT : Theme.TEXT);
            FontMetrics fm = g.getFontMetrics();
            g.drawString(code, PAD + d + 8, centerY() - fm.getHeight() / 2 + fm.getAscent());
        }
    }

    /** The due date, with a small red "Overdue" tag when the service says the row is overdue. */
    private static class DueRenderer extends Base {
        private String date = "";

        DueRenderer(RowState state) {
            super(state);
        }

        @Override
        void prepare(Object value) {
            String text = value == null ? "" : value.toString();
            int tag = text.indexOf(AssignmentTableModel.OVERDUE_SUFFIX);
            date = tag >= 0 ? text.substring(0, tag) : text;
            setText("");
        }

        @Override
        void paintContent(Graphics2D g) {
            g.setFont(getFont().deriveFont(overdue ? Font.BOLD : Font.PLAIN));
            g.setColor(overdue ? Theme.DANGER : completed ? Theme.TEXT_FAINT : Theme.TEXT);
            FontMetrics fm = g.getFontMetrics();
            g.drawString(date, PAD, centerY() - fm.getHeight() / 2 + fm.getAscent());
            if (overdue) {
                pill(g, "Overdue", PAD + fm.stringWidth(date) + 10, centerY(), Theme.DANGER, Color.WHITE,
                        getFont().deriveFont(Font.BOLD, getFont().getSize2D() * 0.78f));
            }
        }
    }

    /** High, Medium or Low as a coloured pill. */
    private static class PriorityRenderer extends Base {
        private String label = "";

        PriorityRenderer(RowState state) {
            super(state);
        }

        @Override
        void prepare(Object value) {
            label = value == null ? "" : value.toString();
            setText("");
        }

        @Override
        void paintContent(Graphics2D g) {
            Priority priority = "High".equals(label) ? Priority.HIGH : "Low".equals(label) ? Priority.LOW
                    : Priority.MEDIUM;
            Color background = completed ? Theme.BORDER_SOFT : overdue ? Color.WHITE : Theme.priorityBackground(priority);
            Color foreground = completed ? Theme.TEXT_FAINT : Theme.priorityText(priority);
            pill(g, label, PAD, centerY(), background, foreground,
                    getFont().deriveFont(Font.BOLD, getFont().getSize2D() * 0.85f));
        }
    }

    /** Hours, right aligned, with a unit. */
    private static class HoursRenderer extends Base {
        HoursRenderer(RowState state) {
            super(state);
            setHorizontalAlignment(SwingConstants.RIGHT);
            setBorder(BorderFactory.createEmptyBorder(0, PAD, 0, PAD + 6));
        }

        @Override
        void prepare(Object value) {
            setText(value + " h");
        }
    }

    /** A ring for open work and a green tick for finished work. */
    private static class DoneRenderer extends Base {
        private boolean done;

        DoneRenderer(RowState state) {
            super(state);
        }

        @Override
        void prepare(Object value) {
            done = Boolean.TRUE.equals(value);
            setText("");
        }

        @Override
        void paintContent(Graphics2D g) {
            int d = 18;
            int x = (getWidth() - d) / 2;
            int y = centerY() - d / 2;
            if (done) {
                g.setColor(Theme.SUCCESS);
                g.fillOval(x, y, d, d);
                Path2D tick = new Path2D.Float();
                tick.moveTo(x + d * 0.26, y + d * 0.52);
                tick.lineTo(x + d * 0.43, y + d * 0.69);
                tick.lineTo(x + d * 0.75, y + d * 0.33);
                g.setColor(Color.WHITE);
                g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.draw(tick);
            } else {
                g.setColor(Theme.BORDER);
                g.setStroke(new BasicStroke(1.6f));
                g.drawOval(x, y, d - 1, d - 1);
            }
        }
    }

    // Day view

    /** The date of a day, with a blue "Today" tag on the first row. */
    private static class DayDateRenderer extends Base {
        private final DayTableModel model;
        private String date = "";
        private boolean today;

        DayDateRenderer(RowState state, DayTableModel model) {
            super(state);
            this.model = model;
        }

        @Override
        void prepare(Object value) {
            String text = value == null ? "" : value.toString();
            int tag = text.indexOf(" (");
            date = tag >= 0 ? text.substring(0, tag) : text;
            today = model.getRowAt(row).today();
            setText("");
        }

        @Override
        void paintContent(Graphics2D g) {
            g.setFont(getFont().deriveFont(today || overdue ? Font.BOLD : Font.PLAIN));
            g.setColor(overdue ? Theme.DANGER : Theme.TEXT);
            FontMetrics fm = g.getFontMetrics();
            g.drawString(date, PAD, centerY() - fm.getHeight() / 2 + fm.getAscent());
            if (today) {
                pill(g, "Today", PAD + fm.stringWidth(date) + 10, centerY(), Theme.ACCENT, Color.WHITE,
                        getFont().deriveFont(Font.BOLD, getFont().getSize2D() * 0.78f));
            }
        }
    }

    /** The hours of a day as a number and a bar, with a tick where the daily limit is. */
    private static class LoadRenderer extends Base {
        private final DayTableModel model;
        private double hours;
        private double limit;
        private double scale;

        LoadRenderer(RowState state, DayTableModel model) {
            super(state);
            this.model = model;
        }

        @Override
        void prepare(Object value) {
            DayRow day = model.getRowAt(row);
            hours = day.hours();
            limit = day.limit();
            scale = limit * 1.5;
            for (int i = 0; i < model.getRowCount(); i++) {
                scale = Math.max(scale, model.getRowAt(i).hours());
            }
            setText("");
        }

        @Override
        void paintContent(Graphics2D g) {
            g.setFont(getFont().deriveFont(Font.BOLD));
            FontMetrics fm = g.getFontMetrics();
            String text = String.format(Locale.ROOT, "%.1f h", hours);
            g.setColor(overdue ? Theme.DANGER : Theme.TEXT);
            int textWidth = fm.stringWidth("00.0 h");
            g.drawString(text, PAD, centerY() - fm.getHeight() / 2 + fm.getAscent());

            int barX = PAD + textWidth + 12;
            int barW = Math.max(40, getWidth() - barX - PAD);
            int barH = 10;
            int barY = centerY() - barH / 2;
            g.setColor(Theme.BORDER_SOFT);
            g.fillRoundRect(barX, barY, barW, barH, barH, barH);
            int fill = (int) Math.round(barW * Math.min(1.0, hours / scale));
            if (fill > 0) {
                g.setColor(overdue ? Theme.DANGER : Theme.ACCENT);
                g.fillRoundRect(barX, barY, Math.max(fill, barH), barH, barH, barH);
            }
            int limitX = barX + (int) Math.round(barW * Math.min(1.0, limit / scale));
            g.setColor(Theme.TEXT_MUTED);
            g.setStroke(new BasicStroke(1.4f));
            g.drawLine(limitX, barY - 4, limitX, barY + barH + 4);
        }
    }

    /** OK in green, an overloaded day in red. The words say it too, so colour is not the only sign. */
    private static class StatusRenderer extends Base {
        private String text = "";
        private boolean over;

        StatusRenderer(RowState state) {
            super(state);
        }

        @Override
        void prepare(Object value) {
            String raw = value == null ? "" : value.toString();
            over = raw.startsWith("OVERLOADED");
            text = over ? "Overloaded" + raw.substring("OVERLOADED".length()) : raw;
            setText("");
        }

        @Override
        void paintContent(Graphics2D g) {
            pill(g, text, PAD, centerY(), over ? Theme.DANGER : Theme.SUCCESS_SOFT, over ? Color.WHITE : Theme.SUCCESS,
                    getFont().deriveFont(Font.BOLD, getFont().getSize2D() * 0.85f));
        }
    }

    /** The table header: small grey capitals on a pale band. */
    private static class HeaderRenderer extends DefaultTableCellRenderer {
        private final java.util.Set<Integer> right = new java.util.HashSet<>();

        HeaderRenderer(int... rightAligned) {
            for (int column : rightAligned) {
                right.add(column);
            }
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected, boolean focus,
                                                       int row, int column) {
            super.getTableCellRendererComponent(table, value == null ? "" : value.toString().toUpperCase(Locale.ROOT),
                    false, false, row, column);
            setBackground(new Color(0xF3F4F7));
            setForeground(Theme.TEXT_MUTED);
            setFont(table.getFont().deriveFont(Font.BOLD, table.getFont().getSize2D() * 0.78f));
            boolean alignRight = right.contains(table.convertColumnIndexToModel(column));
            setHorizontalAlignment(alignRight ? SwingConstants.RIGHT : SwingConstants.LEFT);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                    BorderFactory.createEmptyBorder(0, PAD, 0, alignRight ? PAD + 6 : PAD)));
            return this;
        }
    }
}
