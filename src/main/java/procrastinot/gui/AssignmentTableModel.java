package procrastinot.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;
import javax.swing.table.AbstractTableModel;
import procrastinot.model.Assignment;

public class AssignmentTableModel extends AbstractTableModel {
    private static final String[] COLUMNS = {"Title", "Course Code", "Due Date", "Priority", "Hours", "Done"};
    private static final int DONE_COLUMN = 5;

    /** Shown after the due date of an overdue row, so the state is not only a colour. */
    static final String OVERDUE_SUFFIX = " (overdue)";

    private List<Assignment> rows = new ArrayList<>();
    private List<Boolean> overdueFlags = new ArrayList<>();

    /** Shows the rows with no overdue marks. */
    public void setData(List<Assignment> rows) {
        setData(rows, a -> false);
    }

    /**
     * Shows the rows. The overdue test comes from PlannerService (through the presenter),
     * because the table never decides what "overdue" means.
     */
    public void setData(List<Assignment> rows, Predicate<Assignment> overdue) {
        this.rows = new ArrayList<>(rows);
        this.overdueFlags = new ArrayList<>();
        for (Assignment a : this.rows) {
            overdueFlags.add(overdue.test(a));
        }
        fireTableDataChanged();
    }

    public Assignment getAssignmentAt(int row) {
        return rows.get(row);
    }

    public boolean isOverdueAt(int row) {
        return overdueFlags.get(row);
    }

    @Override
    public int getRowCount() {
        return rows.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNS.length;
    }

    @Override
    public String getColumnName(int column) {
        return COLUMNS[column];
    }

    @Override
    public Class<?> getColumnClass(int column) {
        return column == DONE_COLUMN ? Boolean.class : String.class;
    }

    @Override
    public Object getValueAt(int row, int column) {
        Assignment a = rows.get(row);
        switch (column) {
            case 0:
                return a.getTitle();
            case 1:
                return a.getCourseCode();
            case 2:
                String due = a.getDueDate() == null ? "" : a.getDueDate().toString();
                return overdueFlags.get(row) ? due + OVERDUE_SUFFIX : due;
            case 3:
                return PriorityLabels.label(a.getPriority());
            case 4:
                return String.format(Locale.ROOT, "%.1f", a.getEstimatedHours());
            default:
                return a.isCompleted();
        }
    }
}
