package procrastinot.gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JTable;
import javax.swing.KeyStroke;
import procrastinot.logic.PlannerService;
import procrastinot.logic.ValidationException;
import procrastinot.model.Assignment;

public class MainFrame extends JFrame {
    private static final String ASSIGNMENTS_CARD = "assignments";
    private static final String DAY_CARD = "day";
    private static final int MENU_MASK = Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();

    private final PlannerService service;
    private final PlannerPresenter presenter;
    private final AssignmentTablePanel tablePanel = new AssignmentTablePanel();
    private final FilterBar filterBar;
    private final CoursePanel coursePanel;
    private final DayViewPanel dayView;
    private final JLabel statusBar = new JLabel(" ");
    private final JLabel limitLabel = new JLabel(" ");
    private final StatCard overdueCard = new StatCard("Overdue", StatCard.Icon.ALERT);
    private final StatCard weekCard = new StatCard("Due this week", StatCard.Icon.CLOCK);
    private final StatCard overloadCard = new StatCard("Overloaded days", StatCard.Icon.CHART);
    private final StyledButton editButton = StyledButton.secondary("Edit").withIcon(Icons.Kind.PENCIL);
    private final StyledButton deleteButton = StyledButton.danger("Delete").withIcon(Icons.Kind.TRASH);
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private SegmentedControl nav;

    public MainFrame(PlannerService service) {
        super("Procrastinot");
        this.service = service;
        this.presenter = new PlannerPresenter(service);
        this.dayView = new DayViewPanel(service);
        this.coursePanel = new CoursePanel(presenter, this::refresh, this::refreshTable);
        this.filterBar = new FilterBar(presenter, this::refreshTable);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setIconImage(AppIcon.image(256));
        setMinimumSize(new Dimension(1160, 760));
        setSize(1180, 760);
        setLocationRelativeTo(null);

        content.setOpaque(false);
        content.add(buildAssignmentsPage(), ASSIGNMENTS_CARD);
        content.add(dayView, DAY_CARD);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BACKGROUND);
        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(content, BorderLayout.CENTER);
        root.add(buildStatusBar(), BorderLayout.SOUTH);
        setContentPane(root);
        setJMenuBar(buildMenuBar());
        installTableActions();
        refresh();
    }

    // Layout

    private JComponent buildHeader() {
        JLabel logo = new JLabel(AppIcon.icon(34));
        JLabel title = new JLabel("Procrastinot");
        title.setFont(Theme.font(java.awt.Font.BOLD, 1.35f));
        title.setForeground(Theme.TEXT);
        JLabel tagline = new JLabel("See the crunch before it hits");
        tagline.setFont(Theme.font(java.awt.Font.PLAIN, 0.85f));
        tagline.setForeground(Theme.TEXT_MUTED);
        JPanel names = new JPanel(new GridLayout(2, 1));
        names.setOpaque(false);
        names.add(title);
        names.add(tagline);
        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        brand.setOpaque(false);
        brand.add(logo);
        brand.add(names);

        nav = new SegmentedControl(new String[] {"Assignments", "Day view"}, this::showView);
        JPanel navHolder = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        navHolder.setOpaque(false);
        navHolder.add(nav);

        StyledButton add = StyledButton.primary("+  Add assignment");
        add.setToolTipText("Add assignment (" + shortcutName("N") + ")");
        add.addActionListener(e -> openAssignmentDialog(null));
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        right.setOpaque(false);
        right.add(add);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.SURFACE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(12, 20, 12, 20)));
        header.add(brand, BorderLayout.WEST);
        header.add(navHolder, BorderLayout.CENTER);
        header.add(right, BorderLayout.EAST);
        // keep the switch in the middle of the window: the left and right parts get the same width
        Dimension side = new Dimension(Math.max(brand.getPreferredSize().width, right.getPreferredSize().width), 1);
        brand.setPreferredSize(new Dimension(side.width, brand.getPreferredSize().height));
        right.setPreferredSize(new Dimension(side.width, right.getPreferredSize().height));
        return header;
    }

    private JComponent buildAssignmentsPage() {
        JPanel cardsRow = new JPanel(new GridLayout(1, 3, 12, 0));
        cardsRow.setOpaque(false);
        cardsRow.add(overdueCard);
        cardsRow.add(weekCard);
        cardsRow.add(overloadCard);

        editButton.addActionListener(e -> editSelected());
        deleteButton.addActionListener(e -> deleteSelected());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.add(editButton);
        actions.add(deleteButton);

        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);
        toolbar.setBorder(BorderFactory.createEmptyBorder(14, 0, 10, 0));
        toolbar.add(filterBar, BorderLayout.WEST);
        toolbar.add(actions, BorderLayout.EAST);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(cardsRow, BorderLayout.NORTH);
        top.add(toolbar, BorderLayout.SOUTH);

        JPanel right = new JPanel(new BorderLayout());
        right.setOpaque(false);
        right.add(top, BorderLayout.NORTH);
        right.add(tablePanel, BorderLayout.CENTER);

        coursePanel.setPreferredSize(new java.awt.Dimension(290, 0));
        JPanel split = new JPanel(new BorderLayout(20, 0));
        split.setOpaque(false);
        split.add(coursePanel, BorderLayout.WEST);
        split.add(right, BorderLayout.CENTER);

        JPanel page = new JPanel(new BorderLayout());
        page.setOpaque(false);
        page.setBorder(BorderFactory.createEmptyBorder(16, 20, 12, 20));
        page.add(split, BorderLayout.CENTER);
        return page;
    }

    private JComponent buildStatusBar() {
        statusBar.setForeground(Theme.TEXT_MUTED);
        limitLabel.setForeground(Theme.TEXT_MUTED);
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Theme.SURFACE);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(6, 20, 6, 20)));
        bar.add(statusBar, BorderLayout.WEST);
        bar.add(limitLabel, BorderLayout.EAST);
        return bar;
    }

    // Menus, shortcuts and mouse

    private JMenuBar buildMenuBar() {
        JMenu file = new JMenu("File");
        file.add(item("Add assignment...", KeyEvent.VK_N, 0, e -> openAssignmentDialog(null)));
        file.add(item("Add course...", KeyEvent.VK_N, java.awt.event.InputEvent.SHIFT_DOWN_MASK,
                e -> coursePanel.promptAddCourse()));
        file.addSeparator();
        file.add(item("Quit", KeyEvent.VK_Q, 0, e -> dispose()));

        JMenu edit = new JMenu("Edit");
        edit.add(item("Edit assignment...", KeyEvent.VK_E, 0, e -> editSelected()));
        JMenuItem delete = new JMenuItem("Delete assignment");
        delete.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0));
        delete.addActionListener(e -> deleteSelected());
        edit.add(delete);

        JMenu view = new JMenu("View");
        view.add(item("Assignments", KeyEvent.VK_1, 0, e -> nav.setSelectedIndex(0)));
        view.add(item("Day view", KeyEvent.VK_2, 0, e -> nav.setSelectedIndex(1)));

        JMenu help = new JMenu("Help");
        JMenuItem about = new JMenuItem("About Procrastinot");
        about.addActionListener(e -> Dialogs.about(this, "About Procrastinot",
                "A study planner that shows you a crunch week before it hits.<br><br>COMP-4220 project"));
        help.add(about);

        JMenuBar bar = new JMenuBar();
        bar.add(file);
        bar.add(edit);
        bar.add(view);
        bar.add(help);
        return bar;
    }

    private static JMenuItem item(String text, int key, int extraModifiers, java.awt.event.ActionListener action) {
        JMenuItem item = new JMenuItem(text);
        item.setAccelerator(KeyStroke.getKeyStroke(key, MENU_MASK | extraModifiers));
        item.addActionListener(action);
        return item;
    }

    private static String shortcutName(String key) {
        return (MENU_MASK == java.awt.event.InputEvent.META_DOWN_MASK ? "Cmd+" : "Ctrl+") + key;
    }

    /** Double-click or Enter edits, Delete removes, a right click opens a small menu. */
    private void installTableActions() {
        JTable table = tablePanel.getTable();
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int clickedRow = table.rowAtPoint(e.getPoint());
                if (e.getClickCount() == 1 && clickedRow >= 0 && !e.isPopupTrigger()
                        && table.getColumnName(table.columnAtPoint(e.getPoint())).equals("Done")) {
                    table.setRowSelectionInterval(clickedRow, clickedRow);
                    toggleDone(); // a click on the Done circle ticks or unticks the assignment
                } else if (e.getClickCount() == 2 && clickedRow >= 0) {
                    editSelected();
                }
            }

            @Override
            public void mousePressed(MouseEvent e) {
                maybePopup(e);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                maybePopup(e);
            }

            private void maybePopup(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                if (e.isPopupTrigger() && row >= 0) {
                    table.setRowSelectionInterval(row, row);
                    JPopupMenu menu = new JPopupMenu();
                    JMenuItem edit = new JMenuItem("Edit...");
                    edit.addActionListener(a -> editSelected());
                    JMenuItem delete = new JMenuItem("Delete");
                    delete.addActionListener(a -> deleteSelected());
                    Assignment shown = tablePanel.getSelectedAssignment();
                    JMenuItem done = new JMenuItem(shown != null && shown.isCompleted() ? "Mark as not done"
                            : "Mark as done");
                    done.addActionListener(a -> toggleDone());
                    menu.add(edit);
                    menu.add(done);
                    menu.add(delete);
                    menu.show(table, e.getX(), e.getY());
                }
            }
        });
        bindKey(table, "ENTER", "edit-assignment", this::editSelected);
        bindKey(table, "SPACE", "toggle-done", this::toggleDone);
        bindKey(table, "DELETE", "delete-assignment", this::deleteSelected);
        bindKey(table, "BACK_SPACE", "delete-assignment-bs", this::deleteSelected);
        table.getSelectionModel().addListSelectionListener(e -> updateActions());
    }

    private static void bindKey(JTable table, String key, String name, Runnable action) {
        table.getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke(key), name);
        table.getActionMap().put(name, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                action.run();
            }
        });
    }

    private void updateActions() {
        boolean selected = tablePanel.getSelectedAssignment() != null;
        editButton.setEnabled(selected);
        deleteButton.setEnabled(selected);
    }

    private void showView(int index) {
        cards.show(content, index == 0 ? ASSIGNMENTS_CARD : DAY_CARD);
        if (index != 0) {
            dayView.refresh();
        }
    }

    // Refreshing

    /** Reloads everything shown on screen from the service. */
    public void refresh() {
        presenter.reconcileSelection();
        java.util.List<String> codes = new java.util.ArrayList<>();
        for (procrastinot.model.Course c : presenter.getCourses()) {
            codes.add(c.getCode());
        }
        Theme.setCourseOrder(codes); // each course gets its own colour, in list order
        coursePanel.refresh();
        refreshTable();
    }

    /** Reloads the table, the cards, the status line and the day view (used when anything changes). */
    public void refreshTable() {
        List<Assignment> rows = presenter.getRows();
        tablePanel.setData(rows, presenter.emptyMessage(rows), presenter::isOverdue);
        statusBar.setText(presenter.statusText(rows));
        PlannerPresenter.Summary summary = presenter.getSummary();
        overdueCard.set(summary.overdue(), summary.overdue() == 0 ? "Nothing is overdue" : "Needs your attention",
                summary.overdue() == 0 ? Theme.SUCCESS : Theme.DANGER);
        weekCard.set(summary.dueThisWeek(), "Due in the next 7 days", Theme.ACCENT);
        overloadCard.set(summary.overloadedDays(), "In the next 14 days",
                summary.overloadedDays() == 0 ? Theme.SUCCESS : Theme.WARNING);
        dayView.refresh();
        limitLabel.setText("Daily limit: " + DayViewPresenter.hoursText(dayView.getPresenter().getLimit()));
        updateActions();
    }

    // Actions

    private void openAssignmentDialog(Assignment existing) {
        if (service.getCourses().isEmpty()) {
            Dialogs.info(this, "Add a course first", "Add a course first (Add course on the left).");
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
            Dialogs.info(this, "Select an assignment", "Select an assignment first.");
            return;
        }
        openAssignmentDialog(a);
    }

    /** Marks the selected assignment as done, or as not done when it already is. */
    private void toggleDone() {
        Assignment a = tablePanel.getSelectedAssignment();
        if (a == null) {
            return;
        }
        try {
            presenter.setCompleted(a.getId(), !a.isCompleted());
        } catch (ValidationException e) {
            Dialogs.error(this, "Mark as done", escape(e.getMessage()));
        }
        refreshTable();
    }

    private void deleteSelected() {
        Assignment a = tablePanel.getSelectedAssignment();
        if (a == null) {
            Dialogs.info(this, "Select an assignment", "Select an assignment first.");
            return;
        }
        if (Dialogs.confirm(this, "Delete assignment", "Delete \"" + escape(a.getTitle()) + "\"?",
                Dialogs.Tone.DANGER)) {
            try {
                presenter.deleteAssignment(a.getId());
                refreshTable();
            } catch (ValidationException e) {
                Dialogs.error(this, "Delete", escape(e.getMessage()));
            }
        }
    }

    private static String escape(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
