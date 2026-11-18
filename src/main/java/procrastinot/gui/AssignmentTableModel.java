package procrastinot.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.table.AbstractTableModel;
import procrastinot.model.Assignment;

public class AssignmentTableModel extends AbstractTableModel {
    private static final String[] COLUMNS = {"Title", "Course Code", "Due Date", "Hours", "Done"};

    private List<Assignment> rows = new ArrayList<>();

    public void setData(List<Assignment> rows) {
        this.rows = new ArrayList<>(rows);
        fireTableDataChanged();
    }

    public Assignment getAssignmentAt(int row) {
        return rows.get(row);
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
        return column == 4 ? Boolean.class : String.class;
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
                return a.getDueDate() == null ? "" : a.getDueDate().toString();
            case 3:
                return String.format(Locale.ROOT, "%.1f", a.getEstimatedHours());
            default:
                return a.isCompleted();
        }
    }
}
