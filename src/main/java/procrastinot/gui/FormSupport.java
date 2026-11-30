package procrastinot.gui;

import java.awt.BorderLayout;
import java.awt.Component;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.BoxLayout;

/** Small pieces shared by the two forms: a caption above a field with its error message under it. */
final class FormSupport {
    private FormSupport() {
    }

    static JLabel errorLabel() {
        JLabel label = new JLabel(" ");
        label.setForeground(Theme.DANGER);
        label.setFont(Theme.font(java.awt.Font.PLAIN, 0.88f));
        return label;
    }

    static void show(JLabel label, StyledTextField field, String message) {
        label.setText(message == null ? " " : message);
        if (field != null) {
            field.setError(message != null);
        }
    }

    /** Caption on top, the field in the middle, the (maybe empty) error under it. */
    static JPanel field(String caption, Component field, JLabel error) {
        JLabel label = new JLabel(caption);
        label.setFont(Theme.font(java.awt.Font.BOLD, 0.9f));
        label.setForeground(Theme.TEXT);
        label.setBorder(BorderFactory.createEmptyBorder(0, 2, 6, 0));
        error.setBorder(BorderFactory.createEmptyBorder(4, 2, 0, 0));
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(label, BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        p.add(error, BorderLayout.SOUTH);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        return p;
    }

    static JPanel column() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        return p;
    }
}
