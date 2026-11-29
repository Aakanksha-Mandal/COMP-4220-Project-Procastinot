package procrastinot.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import procrastinot.logic.PlannerService;
import procrastinot.logic.ValidationException;
import procrastinot.model.Assignment;

public class MainFrame extends JFrame {
    private final PlannerService service;
    private final PlannerPresenter presenter;
    private final AssignmentTablePanel tablePanel = new AssignmentTablePanel();
    private final FilterBar filterBar;
    private final CoursePanel coursePanel;
    private final DayViewPanel dayView;
    private final JLabel statusBar = new JLabel(" ");

    public MainFrame(PlannerService service) {
        super("Procrastinot");
        this.service = service;
        this.presenter = new PlannerPresenter(service);
        this.dayView = new DayViewPanel(service);
        this.coursePanel = new CoursePanel(presenter, this::refresh, this::refreshTable);
        this.filterBar = new FilterBar(presenter, this::refreshTable);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, coursePanel, buildAssignmentsSide());
        split.setDividerLocation(340);
        split.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        statusBar.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Assignments", split);
        tabs.addTab("Day view", dayView);
        tabs.addChangeListener(e -> dayView.refresh());

        getContentPane().add(tabs, BorderLayout.CENTER);
        getContentPane().add(statusBar, BorderLayout.SOUTH);
        refresh();
    }

    private JPanel buildAssignmentsSide() {
        JButton add = new JButton("Add assignment");
        JButton edit = new JButton("Edit assignment");
        JButton delete = new JButton("Delete assignment");
        add.addActionListener(e -> openAssignmentDialog(null));
        edit.addActionListener(e -> editSelected());
        delete.addActionListener(e -> deleteSelected());

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toolbar.add(add);
        toolbar.add(edit);
        toolbar.add(delete);

        JPanel top = new JPanel(new BorderLayout());
        top.add(toolbar, BorderLayout.NORTH);
        top.add(filterBar, BorderLayout.SOUTH);

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(top, BorderLayout.NORTH);
        panel.add(tablePanel, BorderLayout.CENTER);
        return panel;
    }

    /** Reloads everything shown on screen from the service. */
    public void refresh() {
        presenter.reconcileSelection();
        coursePanel.refresh();
        refreshTable();
    }

    /** Reloads only the table, the status line and the day view (used when the course selection changes). */
    public void refreshTable() {
        List<Assignment> rows = presenter.getRows();
        tablePanel.setData(rows, presenter.emptyMessage(rows), presenter::isOverdue);
        statusBar.setText(presenter.statusText(rows));
        dayView.refresh();
    }

    private void openAssignmentDialog(Assignment existing) {
        if (service.getCourses().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Add a course first (Add course on the left).", "Procrastinot",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        AssignmentDialog dialog = new AssignmentDialog(this, service, existing, presenter.getSelectedCode());
        dialog.setVisible(true);
        if (dialog.wasSaved()) {
            refreshTable();
        }
    }

    private void editSelected() {
        Assignment a = tablePanel.getSelectedAssignment();
        if (a == null) {
            JOptionPane.showMessageDialog(this, "Select an assignment first.");
            return;
        }
        openAssignmentDialog(a);
    }

    private void deleteSelected() {
        Assignment a = tablePanel.getSelectedAssignment();
        if (a == null) {
            JOptionPane.showMessageDialog(this, "Select an assignment first.");
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this, "Delete \"" + a.getTitle() + "\"?", "Delete",
                JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            try {
                presenter.deleteAssignment(a.getId());
                refreshTable();
            } catch (ValidationException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Delete", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
