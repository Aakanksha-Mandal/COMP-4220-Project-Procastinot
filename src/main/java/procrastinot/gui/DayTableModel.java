package procrastinot.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.table.AbstractTableModel;

/** The table of the next 14 days: date, weekday, hours due and a status. It decides nothing itself. */
public class DayTableModel extends AbstractTableModel {
    private static final String[] COLUMNS = {"Date", "Day", "Hours due", "Status"};

    private List<DayRow> rows = new ArrayList<>();

    public void setRows(List<DayRow> rows) {
        this.rows = new ArrayList<>(rows);
        fireTableDataChanged();
    }

    public DayRow getRowAt(int row) {
        return rows.get(row);
    }

    public boolean isOverloadedAt(int row) {
        return rows.get(row).overloaded();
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
        return String.class;
    }

    @Override
    public Object getValueAt(int row, int column) {
        DayRow r = rows.get(row);
        switch (column) {
            case 0:
                return DayViewPresenter.dateText(r);
            case 1:
                return DayViewPresenter.weekdayText(r.day());
            case 2:
                return String.format(Locale.ROOT, "%.1f", r.hours());
            default:
                return DayViewPresenter.statusText(r);
        }
    }
}
