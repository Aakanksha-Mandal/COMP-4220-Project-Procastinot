package procrastinot.gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDate;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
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
    private final Stepper limitStepper = new Stepper(0.5, 24.0, 0.5, 8.0);
    private final WorkloadChart chart = new WorkloadChart();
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
        heading.setFont(Theme.font(Font.BOLD, 0.92f));
        heading.setForeground(Theme.TEXT);
        summary.setFont(Theme.font(Font.BOLD, 1.2f));
        summary.setForeground(Theme.TEXT);

        detailCenter.setOpaque(false);
        detailCenter.add(CellRenderers.scroll(dueTable), LIST_CARD);
        detailCenter.add(emptyState, EMPTY_CARD);
        heading.setBorder(BorderFactory.createEmptyBorder(14, 18, 10, 18));
        Card detail = new Card();
        detail.add(heading, BorderLayout.NORTH);
        detail.add(detailCenter, BorderLayout.CENTER);

        chart.setOnPick(day -> {
            List<DayRow> rows = presenter.getRows();
            for (int i = 0; i < rows.size(); i++) {
                if (rows.get(i).day().equals(day)) {
                    dayTable.setRowSelectionInterval(i, i);
                }
            }
        });
        JLabel chartTitle = new JLabel("Next 14 days");
        chartTitle.setFont(Theme.font(Font.BOLD, 0.9f));
        chartTitle.setForeground(Theme.TEXT_MUTED);
        chartTitle.setBorder(BorderFactory.createEmptyBorder(14, 18, 0, 18));
        Card chartCard = new Card();
        chartCard.add(chartTitle, BorderLayout.NORTH);
        JPanel chartHolder = new JPanel(new BorderLayout());
        chartHolder.setOpaque(false);
        chartHolder.setBorder(BorderFactory.createEmptyBorder(0, 12, 8, 12));
        chartHolder.add(chart, BorderLayout.CENTER);
        chartCard.add(chartHolder, BorderLayout.CENTER);

        JPanel right = new JPanel(new BorderLayout(0, 16));
        right.setOpaque(false);
        right.add(chartCard, BorderLayout.NORTH);
        right.add(detail, BorderLayout.CENTER);

        Card daysCard = new Card();
        daysCard.add(CellRenderers.scroll(dayTable), BorderLayout.CENTER);
        daysCard.setPreferredSize(new java.awt.Dimension(650, 0));
        JPanel split = new JPanel(new BorderLayout(20, 0));
        split.setOpaque(false);
        split.add(daysCard, BorderLayout.WEST);
        split.add(right, BorderLayout.CENTER);

        limitStepper.setToolTipText("A day with more hours than this is shown as overloaded");
        limitStepper.addChangeListener(e -> {
            if (!updating) {
                changeLimit(limitStepper.getValue());
            }
        });
        JLabel limitLabel = new JLabel("Daily limit");
        limitLabel.setForeground(Theme.TEXT_MUTED);
        JPanel limitBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        limitBox.setOpaque(false);
        limitBox.add(limitLabel);
        limitBox.add(limitStepper);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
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
            limitStepper.setValue(presenter.getLimit());
            summary.setText(presenter.summaryText(rows));
            chart.setRows(rows, presenter.getSelectedDay());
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
        chart.setRows(rows, presenter.getSelectedDay());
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
            Dialogs.error(this, "Daily limit", e.getMessage());
        }
        refresh();
    }
}
