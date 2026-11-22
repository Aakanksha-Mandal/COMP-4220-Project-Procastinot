package procrastinot.gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.util.List;
import java.util.function.Predicate;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import procrastinot.model.Assignment;

public class AssignmentTablePanel extends JPanel {
    private static final Color DONE_TEXT = Color.GRAY;
    private static final Color OVERDUE_BACKGROUND = new Color(255, 220, 220);
    private static final Color OVERDUE_TEXT = new Color(170, 0, 0);
    private static final String TABLE_CARD = "table";
    private static final String EMPTY_CARD = "empty";

    private final AssignmentTableModel model = new AssignmentTableModel();
    private final JTable table = new JTable(model);
    private final JLabel emptyLabel = new JLabel("", SwingConstants.CENTER);
    private final CardLayout cards = new CardLayout();
    private final JPanel center = new JPanel(cards);

    public AssignmentTablePanel() {
        super(new BorderLayout());
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(table.getFontMetrics(table.getFont()).getHeight() + 12);
        table.setAutoCreateRowSorter(false);
        table.setDefaultRenderer(String.class, new RowRenderer());
        table.setDefaultRenderer(Boolean.class, new RowRenderer());
        emptyLabel.setForeground(Color.DARK_GRAY);

        center.add(new JScrollPane(table), TABLE_CARD);
        center.add(emptyLabel, EMPTY_CARD);
        add(center, BorderLayout.CENTER);
    }

    /** Shows the rows, or the empty-state message when there is one. No row is marked overdue. */
    public void setData(List<Assignment> rows, String emptyMessage) {
        setData(rows, emptyMessage, a -> false);
    }

    /**
     * Shows the rows, or the empty-state message when there is one. A row for which isOverdue is true
     * is drawn in red; the test is the service's answer, not something the table works out.
     */
    public void setData(List<Assignment> rows, String emptyMessage, Predicate<Assignment> isOverdue) {
        model.setData(rows, isOverdue);
        if (emptyMessage == null) {
            cards.show(center, TABLE_CARD);
        } else {
            emptyLabel.setText("<html><div style='text-align:center;width:420px'>" + escape(emptyMessage)
                    + "</div></html>");
            cards.show(center, EMPTY_CARD);
        }
    }

    public Assignment getSelectedAssignment() {
        int row = table.getSelectedRow();
        return row < 0 ? null : model.getAssignmentAt(row);
    }

    public JTable getTable() {
        return table;
    }

    public AssignmentTableModel getModel() {
        return model;
    }

    private static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private class RowRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object value, boolean selected, boolean focus,
                                                       int row, int column) {
            Component c = super.getTableCellRendererComponent(t, value instanceof Boolean
                    ? ((Boolean) value ? "Yes" : "") : value, selected, focus, row, column);
            Assignment a = model.getAssignmentAt(row);
            boolean overdue = model.isOverdueAt(row);
            if (!selected) {
                c.setBackground(overdue ? OVERDUE_BACKGROUND : t.getBackground());
                c.setForeground(overdue ? OVERDUE_TEXT : a.isCompleted() ? DONE_TEXT : t.getForeground());
            }
            int style = (a.isCompleted() ? Font.ITALIC : Font.PLAIN) | (overdue ? Font.BOLD : Font.PLAIN);
            c.setFont(c.getFont().deriveFont(style));
            return c;
        }
    }
}
