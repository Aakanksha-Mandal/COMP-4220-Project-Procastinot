package procrastinot.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.event.KeyEvent;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import procrastinot.logic.ValidationException;

/** The Add course and Edit course form. A validation message is shown in the form and the form stays open. */
final class CourseDialog extends JDialog {
    /** What to do with the typed name and code. May throw ValidationException. */
    interface Action {
        void run(String name, String code);
    }

    private final StyledTextField nameField = new StyledTextField(22);
    private final StyledTextField codeField = new StyledTextField(22);
    private final JLabel nameError = FormSupport.errorLabel();
    private final JLabel codeError = FormSupport.errorLabel();
    private final JLabel generalError = FormSupport.errorLabel();
    private boolean saved;

    CourseDialog(java.awt.Component parent, String title, String name, String code, Action action) {
        super(parent == null ? null : SwingUtilities.getWindowAncestor(parent), title, DEFAULT_MODALITY_TYPE);
        nameField.setText(name);
        codeField.setText(code);
        nameField.setPlaceholder("Software Engineering");
        codeField.setPlaceholder("COMP4220 or COMP-4220");

        JLabel heading = new JLabel(title);
        heading.setFont(Theme.font(java.awt.Font.BOLD, 1.25f));
        heading.setForeground(Theme.TEXT);
        JLabel sub = new JLabel("A course groups assignments and gets its own colour.");
        sub.setForeground(Theme.TEXT_MUTED);
        JPanel head = new JPanel(new BorderLayout(0, 4));
        head.setOpaque(false);
        head.add(heading, BorderLayout.NORTH);
        head.add(sub, BorderLayout.CENTER);

        JPanel fields = FormSupport.column();
        fields.add(FormSupport.field("Name", nameField, nameError));
        fields.add(javax.swing.Box.createVerticalStrut(8));
        fields.add(FormSupport.field("Code", codeField, codeError));

        StyledButton save = StyledButton.primary("Save");
        StyledButton cancel = StyledButton.secondary("Cancel");
        cancel.addActionListener(e -> dispose());
        save.addActionListener(e -> {
            FormSupport.show(nameError, nameField, null);
            FormSupport.show(codeError, codeField, null);
            generalError.setText(" ");
            try {
                action.run(nameField.getText(), cleanCode(codeField.getText()));
                saved = true;
                dispose();
            } catch (ValidationException ex) {
                showMessage(ex.getMessage());
            }
        });
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(cancel);
        buttons.add(save);
        JPanel south = new JPanel(new BorderLayout(0, 8));
        south.setOpaque(false);
        south.add(generalError, BorderLayout.NORTH);
        south.add(buttons, BorderLayout.SOUTH);

        JPanel body = new JPanel(new BorderLayout(0, 18));
        body.setBackground(Theme.SURFACE);
        body.setBorder(BorderFactory.createEmptyBorder(24, 26, 20, 26));
        body.add(head, BorderLayout.NORTH);
        body.add(fields, BorderLayout.CENTER);
        body.add(south, BorderLayout.SOUTH);
        getContentPane().add(body);
        getRootPane().setDefaultButton(save);
        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        setResizable(false);
        pack();
        setMinimumSize(new java.awt.Dimension(420, getHeight()));
        setLocationRelativeTo(parent == null ? null : SwingUtilities.getWindowAncestor(parent));
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowOpened(java.awt.event.WindowEvent e) {
                nameField.requestFocusInWindow();
            }
        });
    }

    /** The message goes under the field it is about when its words name one, otherwise under both. */
    private void showMessage(String message) {
        String lower = message == null ? "" : message.toLowerCase();
        if (lower.contains("code")) {
            FormSupport.show(codeError, codeField, message);
        } else if (lower.contains("name")) {
            FormSupport.show(nameError, nameField, message);
        } else {
            generalError.setText(message == null ? " " : message);
        }
    }

    /**
     * Lets the student type a code with dashes or spaces (COMP-4220, COMP 4220). They are taken out before the
     * code goes to the service, so the saved code and its rules (2 to 10 letters or digits) stay the same.
     */
    static String cleanCode(String typed) {
        return typed == null ? null : typed.replaceAll("[\\s\\-\\u2010-\\u2015]", "");
    }

    boolean wasSaved() {
        return saved;
    }

    static boolean show(java.awt.Component parent, String title, String name, String code, Action action) {
        CourseDialog dialog = new CourseDialog(parent, title, name, code, action);
        dialog.setVisible(true);
        return dialog.wasSaved();
    }
}
