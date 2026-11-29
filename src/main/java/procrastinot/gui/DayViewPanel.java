package procrastinot.gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDate;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import procrastinot.logic.PlannerService;
import procrastinot.logic.ValidationException;
import procrastinot.model.Assignment;

/**
 * The "Day view" tab (S15): the next 14 days with the hours due on each, overloaded days in red,
 * and the work due on the day that is clicked. All numbers come from DayViewPresenter.
 */
public class DayViewPanel extends JPanel {
    private static final Color OVERLOADED_BACKGROUND = new Color(255, 220, 220);
    private static final Color OVERLOADED_TEXT = new Color(170, 0, 0);
    private static final String LIST_CARD = "list";
    private static final String EMPTY_CARD = "empty";

    private final DayViewPresenter presenter;
    private final DayTableModel dayModel = new DayTableModel();
    private final JTable dayTable = new JTable(dayModel);
    private final AssignmentTableModel dueModel = new AssignmentTableModel();
    private final JTable dueTable = new JTable(dueModel);
    private final JLabel summary = new JLabel(" ");
    private final JLabel heading = new JLabel(" ");
    private final JLabel emptyLabel = new JLabel("", SwingConstants.CENTER);
    private final CardLayout detailCards = new CardLayout();
    private final JPanel detailCenter = new JPanel(detailCards);
    private final JSpinner limitSpinner = new JSpinner(new SpinnerNumberModel(8.0, 0.5, 24.0, 0.5));
    private boolean updating;

    public DayViewPanel(PlannerService service) {
        super(new BorderLayout(0, 8));
        this.presenter = new DayViewPresenter(service);
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        dayTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        dayTable.setRowHeight(dayTable.getFontMetrics(dayTable.getFont()).getHeight() + 10);
        dayTable.setDefaultRenderer(String.class, new DayRenderer());
        dayTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !updating && dayTable.getSelectedRow() >= 0) {
                presenter.selectDay(dayModel.getRowAt(dayTable.getSelectedRow()).day());
                showDetail(presenter.getRows());
            }
        });

        setColumnWidths(dayTable, 175, 60, 100, 235);
        dueTable.setRowHeight(dueTable.getFontMetrics(dueTable.getFont()).getHeight() + 10);
        setColumnWidths(dueTable, 170, 120, 130, 80, 70, 55);
        dueTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        emptyLabel.setForeground(Color.DARK_GRAY);
        heading.setFont(heading.getFont().deriveFont(Font.BOLD));
        heading.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));

        detailCenter.add(new JScrollPane(dueTable), LIST_CARD);
        detailCenter.add(emptyLabel, EMPTY_CARD);
        JPanel detail = new JPanel(new BorderLayout());
        detail.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 0));
        detail.add(heading, BorderLayout.NORTH);
        detail.add(detailCenter, BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, new JScrollPane(dayTable), detail);
        split.setResizeWeight(0.5);
        split.setDividerLocation(560);

        limitSpinner.setEditor(new JSpinner.NumberEditor(limitSpinner, "0.0"));
        limitSpinner.setToolTipText("A day with more hours than this is shown as overloaded");
        limitSpinner.addChangeListener(e -> {
            if (!updating) {
                changeLimit(((Number) limitSpinner.getValue()).doubleValue());
            }
        });
        JPanel limitBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        limitBox.add(new JLabel("Daily limit (hours):"));
        limitBox.add(limitSpinner);

        JPanel top = new JPanel(new BorderLayout());
        top.add(summary, BorderLayout.CENTER);
        top.add(limitBox, BorderLayout.EAST);

        add(top, BorderLayout.NORTH);
        add(split, BorderLayout.CENTER);
        refresh();
    }

    /** Reloads the 14 days, the limit and the selected day's list from the service. */
    public void refresh() {
        updating = true;
        try {
            List<DayRow> rows = presenter.getRows();
            dayModel.setRows(rows);
            limitSpinner.setValue(presenter.getLimit());
            summary.setText(presenter.summaryText(rows));
            LocalDate selected = presenter.getSelectedDay();
            for (int i = 0; i < rows.size(); i++) {
                if (rows.get(i).day().equals(selected)) {
                    dayTable.setRowSelectionInterval(i, i);
                }
            }
            showDetail(rows);
        } finally {
            updating = false;
        }
    }

    public DayViewPresenter getPresenter() {
        return presenter;
    }

    public JTable getDayTable() {
        return dayTable;
    }

    public JTable getDueTable() {
        return dueTable;
    }

    private static void setColumnWidths(JTable table, int... widths) {
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    private void showDetail(List<DayRow> rows) {
        List<Assignment> due = presenter.getSelectedAssignments();
        heading.setText(presenter.detailHeading(rows));
        dueModel.setData(due);
        String empty = presenter.detailEmptyMessage(due);
        if (empty == null) {
            detailCards.show(detailCenter, LIST_CARD);
        } else {
            emptyLabel.setText(empty);
            detailCards.show(detailCenter, EMPTY_CARD);
        }
    }

    private void changeLimit(double hours) {
        try {
            presenter.setLimit(hours);
        } catch (ValidationException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Daily limit", JOptionPane.ERROR_MESSAGE);
        }
        refresh();
    }

    /** Draws an overloaded day in red with bold text. The words in the Status column say it too. */
    private class DayRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object value, boolean selected, boolean focus,
                                                       int row, int column) {
            Component c = super.getTableCellRendererComponent(t, value, selected, focus, row, column);
            boolean overloaded = dayModel.isOverloadedAt(row);
            if (!selected) {
                c.setBackground(overloaded ? OVERLOADED_BACKGROUND : t.getBackground());
                c.setForeground(overloaded ? OVERLOADED_TEXT : t.getForeground());
            }
            c.setFont(c.getFont().deriveFont(overloaded ? Font.BOLD : Font.PLAIN));
            return c;
        }
    }
}
