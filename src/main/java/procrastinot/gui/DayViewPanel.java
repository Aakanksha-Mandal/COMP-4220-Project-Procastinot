package procrastinot.gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDate;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import procrastinot.logic.PlannerService;
import procrastinot.logic.ValidationException;
import procrastinot.model.Assignment;

/**
 * The "Day view" tab (S15): the next 14 days with the hours due on each, overloaded days in red,
 * and the work due on the day that is clicked. All numbers come from DayViewPresenter.
 */
public class DayViewPanel extends JPanel {
    private static final String LIST_CARD = "list";
    private static final String EMPTY_CARD = "empty";

    private final DayViewPresenter presenter;
    private final DayTableModel dayModel = new DayTableModel();
    private final JTable dayTable = new JTable(dayModel);
    private final AssignmentTableModel dueModel = new AssignmentTableModel();
    private final JTable dueTable = new JTable(dueModel);
    private final JLabel summary = new JLabel(" ");
    private final JLabel heading = new JLabel(" ");
    private final EmptyState emptyState = new EmptyState();
    private final CardLayout detailCards = new CardLayout();
    private final JPanel detailCenter = new JPanel(detailCards);
    private final JSpinner limitSpinner = new JSpinner(new SpinnerNumberModel(8.0, 0.5, 24.0, 0.5));
    private boolean updating;

    public DayViewPanel(PlannerService service) {
        super(new BorderLayout(0, 8));
        this.presenter = new DayViewPresenter(service);
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        dayTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        CellRenderers.installDayColumns(dayTable, dayModel);
        dayTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !updating && dayTable.getSelectedRow() >= 0) {
                presenter.selectDay(dayModel.getRowAt(dayTable.getSelectedRow()).day());
                showDetail(presenter.getRows());
            }
        });

        CellRenderers.installAssignmentColumns(dueTable, dueModel);
        // The list is for one day and only holds unfinished work, so the due date and "done" columns are hidden.
        dueTable.removeColumn(dueTable.getColumnModel().getColumn(5));
        dueTable.removeColumn(dueTable.getColumnModel().getColumn(2));
        CellRenderers.setWidths(dueTable, 160, 140, 95, 85);
        dueTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        heading.setFont(Theme.font(Font.BOLD, 1.1f));
        heading.setForeground(Theme.TEXT);
        heading.setBorder(BorderFactory.createEmptyBorder(2, 0, 10, 0));
        summary.setFont(Theme.font(Font.BOLD, 1.1f));
        summary.setForeground(Theme.TEXT);

        detailCenter.setOpaque(false);
        detailCenter.add(CellRenderers.scroll(dueTable), LIST_CARD);
        detailCenter.add(emptyState, EMPTY_CARD);
        JPanel detail = new JPanel(new BorderLayout());
        detail.setOpaque(false);
        detail.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 0));
        detail.add(heading, BorderLayout.NORTH);
        detail.add(detailCenter, BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, CellRenderers.scroll(dayTable), detail);
        split.setResizeWeight(0.5);
        split.setDividerLocation(640);
        split.setDividerSize(6);
        split.setBorder(null);
        split.setOpaque(false);

        limitSpinner.setEditor(new JSpinner.NumberEditor(limitSpinner, "0.0"));
        limitSpinner.setToolTipText("A day with more hours than this is shown as overloaded");
        limitSpinner.addChangeListener(e -> {
            if (!updating) {
                changeLimit(((Number) limitSpinner.getValue()).doubleValue());
            }
        });
        JLabel limitLabel = new JLabel("Daily limit (hours):");
        limitLabel.setForeground(Theme.TEXT_MUTED);
        JPanel limitBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        limitBox.setOpaque(false);
        limitBox.add(limitLabel);
        limitBox.add(limitSpinner);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0));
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

    private void showDetail(List<DayRow> rows) {
        List<Assignment> due = presenter.getSelectedAssignments();
        heading.setText(presenter.detailHeading(rows));
        dueModel.setData(due);
        String empty = presenter.detailEmptyMessage(due);
        if (empty == null) {
            detailCards.show(detailCenter, LIST_CARD);
        } else {
            emptyState.setMessage(empty);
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
}
