package procrastinot.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListCellRenderer;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import procrastinot.logic.ValidationException;
import procrastinot.model.Course;

public class CoursePanel extends JPanel {
    /** What to do with the typed name and code. May throw ValidationException. */
    private interface CourseAction {
        void run(String name, String code);
    }

    private final PlannerPresenter presenter;
    private final Runnable onCoursesChanged;
    private final Runnable onSelectionChanged;
    private final DefaultListModel<Course> listModel = new DefaultListModel<>();
    private final JList<Course> list = new JList<>(listModel);
    private final JLabel errorLabel = new JLabel(" ");
    private boolean refreshing;

    public CoursePanel(PlannerPresenter presenter, Runnable onCoursesChanged, Runnable onSelectionChanged) {
        super(new BorderLayout(8, 10));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 4));
        this.presenter = presenter;
        this.onCoursesChanged = onCoursesChanged;
        this.onSelectionChanged = onSelectionChanged;
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setCellRenderer(new CourseRenderer());
        list.setFixedCellHeight(-1);
        list.setBackground(Theme.SURFACE);
        list.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !refreshing) {
                Course selected = list.getSelectedValue();
                presenter.selectCourse(selected == null ? null : selected.getCode());
                onSelectionChanged.run();
            }
        });
        errorLabel.setForeground(Theme.DANGER);

        StyledButton add = StyledButton.primary("+  Add course");
        StyledButton edit = StyledButton.secondary("Edit");
        StyledButton delete = StyledButton.danger("Delete");
        StyledButton showAll = StyledButton.secondary("Show all courses");
        add.addActionListener(e -> addCourse());
        edit.addActionListener(e -> editSelected());
        delete.addActionListener(e -> deleteSelected());
        showAll.addActionListener(e -> showAll());

        JPanel editRow = new JPanel(new GridLayout(1, 2, 8, 0));
        editRow.setOpaque(false);
        editRow.add(edit);
        editRow.add(delete);
        JPanel buttons = new JPanel(new GridLayout(0, 1, 0, 8));
        buttons.setOpaque(false);
        buttons.add(add);
        buttons.add(editRow);
        buttons.add(showAll);

        JPanel south = new JPanel(new BorderLayout(0, 6));
        south.setOpaque(false);
        south.add(errorLabel, BorderLayout.NORTH);
        south.add(buttons, BorderLayout.SOUTH);

        JLabel heading = new JLabel("COURSES");
        heading.setFont(Theme.font(java.awt.Font.BOLD, 0.8f));
        heading.setForeground(Theme.TEXT_MUTED);
        heading.setBorder(BorderFactory.createEmptyBorder(2, 4, 0, 0));

        JScrollPane scroll = new JScrollPane(list);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        scroll.getViewport().setBackground(Theme.SURFACE);

        add(heading, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);
        refresh();
    }

    /** Reloads the list and keeps the presenter's selection highlighted. */
    public void refresh() {
        refreshing = true;
        try {
            listModel.clear();
            for (Course c : presenter.getCourses()) {
                listModel.addElement(c);
            }
            list.clearSelection();
            String selectedCode = presenter.getSelectedCode();
            for (int i = 0; i < listModel.size(); i++) {
                if (listModel.get(i).getCode().equals(selectedCode)) {
                    list.setSelectedIndex(i);
                }
            }
        } finally {
            refreshing = false;
        }
    }

    private void showAll() {
        presenter.showAll();
        errorLabel.setText(" ");
        list.clearSelection();
        onSelectionChanged.run();
    }

    /** Opens the Add course form (also used by the File menu). */
    public void promptAddCourse() {
        addCourse();
    }

    private void addCourse() {
        if (showCourseForm("Add course", "", "", presenter::addCourse)) {
            errorLabel.setText(" ");
            onCoursesChanged.run();
        }
    }

    private void editSelected() {
        Course selected = list.getSelectedValue();
        if (selected == null) {
            errorLabel.setText("Select a course first");
            return;
        }
        String oldCode = selected.getCode();
        if (showCourseForm("Edit course", selected.getName(), selected.getCode(),
                (name, code) -> presenter.updateCourse(oldCode, name, code))) {
            errorLabel.setText(" ");
            onCoursesChanged.run();
        }
    }

    private void deleteSelected() {
        Course selected = list.getSelectedValue();
        if (selected == null) {
            errorLabel.setText("Select a course first");
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete " + describe(selected) + "? All its assignments will be deleted too.",
                "Delete course", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            try {
                presenter.deleteCourse(selected.getCode());
                errorLabel.setText(" ");
                onCoursesChanged.run();
            } catch (ValidationException e) {
                errorLabel.setText(e.getMessage());
            }
        }
    }

    /** Asks for name and code. A validation message is shown in the form and the form stays open. */
    private boolean showCourseForm(String title, String name, String code, CourseAction action) {
        JTextField nameField = new JTextField(name, 20);
        JTextField codeField = new JTextField(code, 10);
        JLabel formError = new JLabel(" ");
        formError.setForeground(Theme.DANGER);
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Name"));
        form.add(nameField);
        form.add(new JLabel("Code"));
        form.add(codeField);
        JPanel holder = new JPanel(new BorderLayout(0, 6));
        holder.add(form, BorderLayout.CENTER);
        holder.add(formError, BorderLayout.SOUTH);

        while (true) {
            int choice = JOptionPane.showConfirmDialog(this, holder, title,
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (choice != JOptionPane.OK_OPTION) {
                return false;
            }
            try {
                action.run(nameField.getText(), codeField.getText());
                return true;
            } catch (ValidationException e) {
                formError.setText(e.getMessage());
            }
        }
    }

    private static String describe(Course c) {
        return c.getCode() + " - " + c.getName();
    }

    /** A row of the list: the course's colour as a dot, the code in bold and the name under it. */
    private static class CourseRenderer extends JPanel implements ListCellRenderer<Object> {
        private final JLabel code = new JLabel();
        private final JLabel name = new JLabel();
        private Color dot = Theme.TEXT_FAINT;
        private boolean selected;

        CourseRenderer() {
            super(new BorderLayout(0, 1));
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(9, 34, 9, 10));
            code.setFont(Theme.font(java.awt.Font.BOLD, 1.0f));
            name.setFont(Theme.font(java.awt.Font.PLAIN, 0.88f));
            name.setForeground(Theme.TEXT_MUTED);
            add(code, BorderLayout.NORTH);
            add(name, BorderLayout.SOUTH);
        }

        @Override
        public Component getListCellRendererComponent(JList<?> l, Object value, int index, boolean isSelected,
                                                      boolean focus) {
            Course c = value instanceof Course ? (Course) value : null;
            code.setText(c == null ? String.valueOf(value) : c.getCode());
            name.setText(c == null ? " " : c.getName());
            code.setForeground(Theme.TEXT);
            dot = c == null ? Theme.TEXT_FAINT : Theme.courseColor(c.getCode());
            selected = isSelected;
            return this;
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            return new Dimension(d.width, d.height + 2);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            try {
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(selected ? Theme.SELECTION : Theme.SURFACE);
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(Theme.BORDER_SOFT);
                g.drawLine(0, getHeight() - 1, getWidth(), getHeight() - 1);
                if (selected) {
                    g.setColor(Theme.ACCENT);
                    g.fillRect(0, 0, 4, getHeight() - 1);
                }
                g.setColor(dot);
                g.fillOval(14, getHeight() / 2 - 7, 14, 14);
            } finally {
                g.dispose();
            }
        }
    }
}
