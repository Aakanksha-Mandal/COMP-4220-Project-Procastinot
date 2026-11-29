package procrastinot.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Map;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import procrastinot.logic.OverloadWarning;
import procrastinot.logic.PlannerService;
import procrastinot.model.Assignment;
import procrastinot.model.Course;
import procrastinot.model.Priority;

public class AssignmentDialog extends JDialog {
    private final AssignmentFormModel form;
    private boolean saved;

    private final JComboBox<Course> courseBox = new JComboBox<>();
    private final JTextField titleField = new JTextField(24);
    private final JTextField dueField = new JTextField(10);
    private final JComboBox<Priority> priorityBox = new JComboBox<>(Priority.values());
    private final JTextField hoursField = new JTextField(6);

    private final JLabel titleError = errorLabel();
    private final JLabel courseError = errorLabel();
    private final JLabel dueError = errorLabel();
    private final JLabel hoursError = errorLabel();
    private final JLabel generalError = errorLabel();

    /** existing is null to add a new assignment, or the assignment to edit. defaultCourseCode may be null. */
    public AssignmentDialog(Frame owner, PlannerService service, Assignment existing, String defaultCourseCode) {
        super(owner, existing == null ? "Add assignment" : "Edit assignment", true);
        this.form = new AssignmentFormModel(service, existing);

        courseBox.setRenderer(new CourseRenderer());
        String startCode = form.initialCourseCode(defaultCourseCode);
        for (Course c : service.getCourses()) {
            courseBox.addItem(c);
            if (c.getCode().equals(startCode)) {
                courseBox.setSelectedItem(c);
            }
        }
        priorityBox.setRenderer(new PriorityRenderer());
        priorityBox.setSelectedItem(form.initialPriority()); // Medium when adding, the current one when editing
        titleField.setText(form.initialTitle());
        dueField.setText(form.initialDueDateText());
        hoursField.setText(form.initialHoursText());

        JPanel fields = new JPanel(new GridBagLayout());
        addRow(fields, 0, "Course", courseBox, courseError);
        addRow(fields, 1, "Title", titleField, titleError);
        addRow(fields, 2, "Due date (yyyy-MM-dd)", dueField, dueError);
        addRow(fields, 3, "Priority", priorityBox, new JLabel(" "));
        addRow(fields, 4, "Estimated hours", hoursField, hoursError);

        JButton save = new JButton("Save");
        JButton cancel = new JButton("Cancel");
        save.addActionListener(e -> onSave());
        cancel.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(save);
        buttons.add(cancel);

        JPanel south = new JPanel(new BorderLayout());
        south.add(generalError, BorderLayout.NORTH);
        south.add(buttons, BorderLayout.SOUTH);

        getContentPane().add(fields, BorderLayout.CENTER);
        getContentPane().add(south, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(save);
        pack();
        setLocationRelativeTo(owner);
    }

    public boolean wasSaved() {
        return saved;
    }

    private void onSave() {
        clearMessages();
        Course course = (Course) courseBox.getSelectedItem();
        Map<AssignmentFormModel.Field, String> messages = form.save(
                titleField.getText(),
                course == null ? null : course.getCode(),
                dueField.getText(),
                hoursField.getText(),
                (Priority) priorityBox.getSelectedItem(),
                this::confirmOverload);
        if (messages.isEmpty()) {
            if (form.wasStored()) {
                saved = true;
                dispose();
            }
            // Otherwise the student answered No to the overload warning: the dialog stays open as it was.
            return;
        }
        show(titleError, messages.get(AssignmentFormModel.Field.TITLE));
        show(courseError, messages.get(AssignmentFormModel.Field.COURSE));
        show(dueError, messages.get(AssignmentFormModel.Field.DUE_DATE));
        show(hoursError, messages.get(AssignmentFormModel.Field.HOURS));
        show(generalError, messages.get(AssignmentFormModel.Field.GENERAL));
        pack();
    }

    /** The Yes or No question shown when saving would put a day above the daily limit (S16). */
    private boolean confirmOverload(OverloadWarning warning) {
        Object[] options = {"Yes", "No"};
        String text = "<html><body style='width: 380px'>" + warning.message() + "<br><br>Save anyway?</body></html>";
        int choice = JOptionPane.showOptionDialog(this, text, "Overloaded day", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE, null, options, options[1]);
        return choice == 0;
    }

    private void clearMessages() {
        for (JLabel l : new JLabel[] {titleError, courseError, dueError, hoursError, generalError}) {
            l.setText(" ");
        }
    }

    private static void show(JLabel label, String message) {
        label.setText(message == null ? " " : message);
    }

    private static JLabel errorLabel() {
        JLabel label = new JLabel(" ");
        label.setForeground(new Color(190, 0, 0));
        return label;
    }

    private void addRow(JPanel panel, int row, String label, Component field, JLabel error) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row;
        c.insets = new Insets(4, 6, 4, 6);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0;
        panel.add(new JLabel(label), c);
        c.gridx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        panel.add(field, c);
        c.gridx = 2;
        c.fill = GridBagConstraints.NONE;
        c.weightx = 0;
        panel.add(error, c);
    }

    private static class PriorityRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> l, Object value, int index, boolean selected,
                                                      boolean focus) {
            Object text = value instanceof Priority ? PriorityLabels.label((Priority) value) : value;
            return super.getListCellRendererComponent(l, text, index, selected, focus);
        }
    }

    private static class CourseRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> l, Object value, int index, boolean selected,
                                                      boolean focus) {
            Object text = value instanceof Course ? ((Course) value).getCode() + " - " + ((Course) value).getName()
                    : value;
            return super.getListCellRendererComponent(l, text, index, selected, focus);
        }
    }
}
