package procrastinot.gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.util.List;
import java.util.function.Predicate;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import procrastinot.model.Assignment;

public class AssignmentTablePanel extends JPanel {
    private static final String TABLE_CARD = "table";
    private static final String EMPTY_CARD = "empty";

    private final AssignmentTableModel model = new AssignmentTableModel();
    private final JTable table = new JTable(model);
    private final EmptyState emptyState = new EmptyState();
    private final CardLayout cards = new CardLayout();
    private final JPanel center = new JPanel(cards);
    private final Card card = new Card();

    public AssignmentTablePanel() {
        super(new BorderLayout());
        setOpaque(false);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(false);
        CellRenderers.installAssignmentColumns(table, model);

        center.setOpaque(false);
        center.add(CellRenderers.scroll(table), TABLE_CARD);
        center.add(emptyState, EMPTY_CARD);
        card.add(center, BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);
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
            emptyState.setMessage(emptyMessage);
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
}
