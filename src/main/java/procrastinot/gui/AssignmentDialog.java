package procrastinot.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridLayout;
import java.awt.event.KeyEvent;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import procrastinot.logic.OverloadWarning;
import procrastinot.logic.PlannerService;
import procrastinot.model.Assignment;
import procrastinot.model.Course;

/** The Add assignment and Edit assignment form. All checks and the saving are done by AssignmentFormModel. */
public class AssignmentDialog extends JDialog {
    private final AssignmentFormModel form;
    private final PlannerService service;
    private boolean saved;

    private final DropdownField<Course> courseBox = new DropdownField<>(
            c -> c.getCode() + " - " + c.getName(), c -> Theme.courseColor(c.getCode()));
    private final StyledTextField titleField = new StyledTextField(24);
    private final StyledTextField dueField = new StyledTextField(10);
    private final PrioritySelector prioritySelector = new PrioritySelector();
    private final StyledTextField hoursField = new StyledTextField(6);

    private final JLabel titleError = FormSupport.errorLabel();
    private final JLabel courseError = FormSupport.errorLabel();
    private final JLabel dueError = FormSupport.errorLabel();
    private final JLabel hoursError = FormSupport.errorLabel();
    private final JLabel generalError = FormSupport.errorLabel();

    /** existing is null to add a new assignment, or the assignment to edit. defaultCourseCode may be null. */
    public AssignmentDialog(Frame owner, PlannerService service, Assignment existing, String defaultCourseCode) {
        super(owner, existing == null ? "Add assignment" : "Edit assignment", true);
        this.service = service;
        this.form = new AssignmentFormModel(service, existing);

        List<Course> courses = new ArrayList<>(service.getCourses());
        courseBox.setItems(courses);
        String startCode = form.initialCourseCode(defaultCourseCode);
        for (Course c : courses) {
            if (c.getCode().equals(startCode)) {
                courseBox.setSelectedItem(c);
            }
        }
        prioritySelector.setSelected(form.initialPriority()); // Medium when adding, the current one when editing
        titleField.setText(form.initialTitle());
        titleField.setPlaceholder("For example: Assignment 3");
        dueField.setText(form.initialDueDateText());
        dueField.setPlaceholder("yyyy-MM-dd");
        hoursField.setText(form.initialHoursText());
        hoursField.setSuffix("hours");

        JLabel heading = new JLabel(existing == null ? "Add assignment" : "Edit assignment");
        heading.setFont(Theme.font(java.awt.Font.BOLD, 1.3f));
        heading.setForeground(Theme.TEXT);
        JLabel sub = new JLabel(existing == null ? "What is due, when, and how long will it take?"
                : "Change anything and press Save.");
        sub.setForeground(Theme.TEXT_MUTED);
        JPanel head = new JPanel(new BorderLayout(0, 4));
        head.setOpaque(false);
        head.add(heading, BorderLayout.NORTH);
        head.add(sub, BorderLayout.CENTER);

        JPanel dueBox = new JPanel(new BorderLayout(0, 6));
        dueBox.setOpaque(false);
        dueBox.add(dueField, BorderLayout.NORTH);
        dueBox.add(quickDates(), BorderLayout.CENTER);

        JPanel row = new JPanel(new GridLayout(1, 2, 14, 0));
        row.setOpaque(false);
        row.add(FormSupport.field("Due date", dueBox, dueError));
        JPanel hoursTop = new JPanel(new BorderLayout());
        hoursTop.setOpaque(false);
        hoursTop.add(hoursField, BorderLayout.NORTH);
        row.add(FormSupport.field("Estimated hours", hoursTop, hoursError));
        row.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);

        JPanel priorityHolder = FormSupport.field("Priority", prioritySelector, new JLabel(" "));

        JPanel fields = FormSupport.column();
        fields.add(FormSupport.field("Course", courseBox, courseError));
        fields.add(Box.createVerticalStrut(6));
        fields.add(FormSupport.field("Title", titleField, titleError));
        fields.add(Box.createVerticalStrut(6));
        fields.add(row);
        fields.add(Box.createVerticalStrut(6));
        fields.add(priorityHolder);

        StyledButton save = StyledButton.primary("Save");
        StyledButton cancel = StyledButton.secondary("Cancel");
        save.addActionListener(e -> onSave());
        cancel.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(cancel);
        buttons.add(save);

        JPanel south = new JPanel(new BorderLayout(0, 8));
        south.setOpaque(false);
        south.add(generalError, BorderLayout.NORTH);
        south.add(buttons, BorderLayout.SOUTH);

        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setBackground(Theme.SURFACE);
        body.setBorder(BorderFactory.createEmptyBorder(24, 26, 20, 26));
        body.add(head, BorderLayout.NORTH);
        body.add(fields, BorderLayout.CENTER);
        body.add(south, BorderLayout.SOUTH);
        getContentPane().add(body, BorderLayout.CENTER);
        setResizable(false);
        getRootPane().setDefaultButton(save);
        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowOpened(java.awt.event.WindowEvent e) {
                titleField.requestFocusInWindow(); // start typing straight away
            }
        });
        pack();
        setMinimumSize(new java.awt.Dimension(480, getHeight()));
        setLocationRelativeTo(owner);
    }

    public boolean wasSaved() {
        return saved;
    }

    /** Three small buttons that fill the date field (a shortcut only: the text is checked like any other). */
    private JPanel quickDates() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        p.add(chip("Today", 0));
        p.add(chip("Tomorrow", 1));
        p.add(chip("+1 week", 7));
        return p;
    }

    private StyledButton chip(String text, int days) {
        StyledButton b = StyledButton.ghost(text);
        b.setFocusable(false);
        b.addActionListener(e -> {
            LocalDate d = service.today().plusDays(days);
            dueField.setText(d.toString());
            FormSupport.show(dueError, dueField, null);
        });
        return b;
    }

    private void onSave() {
        clearMessages();
        Course course = courseBox.getSelectedItem();
        Map<AssignmentFormModel.Field, String> messages = form.save(
                titleField.getText(),
                course == null ? null : course.getCode(),
                dueField.getText(),
                hoursField.getText(),
                prioritySelector.getSelected(),
                this::confirmOverload);
        if (messages.isEmpty()) {
            if (form.wasStored()) {
                saved = true;
                dispose();
            }
            // Otherwise the student answered No to the overload warning: the dialog stays open as it was.
            return;
        }
        FormSupport.show(titleError, titleField, messages.get(AssignmentFormModel.Field.TITLE));
        FormSupport.show(courseError, null, messages.get(AssignmentFormModel.Field.COURSE));
        FormSupport.show(dueError, dueField, messages.get(AssignmentFormModel.Field.DUE_DATE));
        FormSupport.show(hoursError, hoursField, messages.get(AssignmentFormModel.Field.HOURS));
        FormSupport.show(generalError, null, messages.get(AssignmentFormModel.Field.GENERAL));
        pack();
    }

    /** The Yes or No question shown when saving would put a day above the daily limit (S16). */
    private boolean confirmOverload(OverloadWarning warning) {
        return Dialogs.confirm(this, "Overloaded day", warning.message() + "<br><br>Save anyway?",
                Dialogs.Tone.WARNING);
    }

    private void clearMessages() {
        FormSupport.show(titleError, titleField, null);
        FormSupport.show(courseError, null, null);
        FormSupport.show(dueError, dueField, null);
        FormSupport.show(hoursError, hoursField, null);
        FormSupport.show(generalError, null, null);
    }
}
