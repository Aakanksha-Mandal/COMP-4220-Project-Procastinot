package procrastinot.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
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
        super(new BorderLayout(8, 8));
        this.presenter = presenter;
        this.onCoursesChanged = onCoursesChanged;
        this.onSelectionChanged = onSelectionChanged;
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setCellRenderer(new CourseRenderer());
        list.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !refreshing) {
                Course selected = list.getSelectedValue();
                presenter.selectCourse(selected == null ? null : selected.getCode());
                onSelectionChanged.run();
            }
        });
        errorLabel.setForeground(new Color(190, 0, 0));

        JButton add = new JButton("Add course");
        JButton edit = new JButton("Edit course");
        JButton delete = new JButton("Delete course");
        JButton showAll = new JButton("Show all");
        add.addActionListener(e -> addCourse());
        edit.addActionListener(e -> editSelected());
        delete.addActionListener(e -> deleteSelected());
        showAll.addActionListener(e -> showAll());

        JPanel buttons = new JPanel(new GridLayout(0, 2, 6, 6));
        buttons.add(add);
        buttons.add(edit);
        buttons.add(delete);
        buttons.add(showAll);

        JPanel south = new JPanel(new BorderLayout());
        south.add(errorLabel, BorderLayout.NORTH);
        south.add(buttons, BorderLayout.SOUTH);

        add(new JLabel("Courses"), BorderLayout.NORTH);
        add(new JScrollPane(list), BorderLayout.CENTER);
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
        formError.setForeground(new Color(190, 0, 0));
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

    private static class CourseRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> l, Object value, int index, boolean selected,
                                                      boolean focus) {
            Object text = value instanceof Course ? describe((Course) value) : value;
            return super.getListCellRendererComponent(l, text, index, selected, focus);
        }
    }
}
