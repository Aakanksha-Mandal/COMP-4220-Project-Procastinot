package procrastinot.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;

/**
 * The small question and message windows of the app, in the look of the rest of the window.
 * They replace JOptionPane. Yes and No keep those words, and No is the answer of the Escape key.
 */
final class Dialogs {
    enum Tone { INFO, WARNING, DANGER }

    private Dialogs() {
    }

    /** A Yes or No question. The No button is the default one. Returns true only for Yes. */
    static boolean confirm(Component parent, String title, String message, Tone tone) {
        return ask(parent, title, message, tone, "Yes", "No");
    }

    static void info(Component parent, String title, String message) {
        show(parent, title, message, Tone.INFO, "OK", null, null);
    }

    static void error(Component parent, String title, String message) {
        show(parent, title, message, Tone.DANGER, "OK", null, null);
    }

    static void about(Component parent, String title, String message) {
        show(parent, title, message, Tone.INFO, "OK", null, AppIcon.icon(56));
    }

    private static boolean ask(Component parent, String title, String message, Tone tone, String yes, String no) {
        return show(parent, title, message, tone, yes, no, null);
    }

    /** Builds the window, shows it (it blocks) and returns whether the first button was pressed. */
    private static boolean show(Component parent, String title, String message, Tone tone, String first,
                                String second, javax.swing.Icon icon) {
        Window owner = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        JDialog dialog = new JDialog(owner, title, JDialog.DEFAULT_MODALITY_TYPE);
        boolean[] answer = {false};

        Color accent = tone == Tone.DANGER ? Theme.DANGER : tone == Tone.WARNING ? Theme.WARNING : Theme.ACCENT;
        Color soft = tone == Tone.DANGER ? Theme.DANGER_SOFT : tone == Tone.WARNING ? Theme.WARNING_SOFT
                : Theme.ACCENT_SOFT;
        JComponent badge = icon != null ? new JLabel(icon) : new Badge(accent, soft, tone);
        badge.setPreferredSize(new Dimension(icon != null ? 60 : 44, icon != null ? 60 : 44));

        JLabel heading = new JLabel(title);
        heading.setFont(Theme.font(java.awt.Font.BOLD, 1.15f));
        heading.setForeground(Theme.TEXT);
        JLabel text = new JLabel("<html><body style='width: 340px'>" + message + "</body></html>");
        text.setFont(Theme.font(java.awt.Font.PLAIN, 1.0f));
        text.setForeground(Theme.TEXT_MUTED);
        JPanel words = new JPanel(new BorderLayout(0, 8));
        words.setOpaque(false);
        words.add(heading, BorderLayout.NORTH);
        words.add(text, BorderLayout.CENTER);

        JPanel top = new JPanel(new BorderLayout(16, 0));
        top.setOpaque(false);
        JPanel badgeHolder = new JPanel(new BorderLayout());
        badgeHolder.setOpaque(false);
        badgeHolder.add(badge, BorderLayout.NORTH);
        top.add(badgeHolder, BorderLayout.WEST);
        top.add(words, BorderLayout.CENTER);

        StyledButton firstButton = tone == Tone.DANGER && second != null ? StyledButton.danger(first)
                : StyledButton.primary(first);
        firstButton.addActionListener(e -> {
            answer[0] = true;
            dialog.dispose();
        });
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        StyledButton defaultButton = firstButton;
        if (second != null) {
            StyledButton secondButton = StyledButton.secondary(second);
            secondButton.addActionListener(e -> dialog.dispose());
            buttons.add(secondButton);
            defaultButton = secondButton; // the safe answer is the one Enter gives
        }
        buttons.add(firstButton);

        JPanel body = new JPanel(new BorderLayout(0, 20));
        body.setBackground(Theme.SURFACE);
        body.setBorder(BorderFactory.createEmptyBorder(24, 24, 18, 24));
        body.add(top, BorderLayout.CENTER);
        body.add(buttons, BorderLayout.SOUTH);
        dialog.getContentPane().add(body);
        dialog.getRootPane().setDefaultButton(defaultButton);
        dialog.getRootPane().registerKeyboardAction(e -> dialog.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialog.setResizable(false);
        dialog.pack();
        dialog.setLocationRelativeTo(owner);
        final StyledButton focusTarget = defaultButton;
        dialog.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowOpened(java.awt.event.WindowEvent e) {
                focusTarget.requestFocusInWindow();
            }
        });
        dialog.setVisible(true);
        return answer[0];
    }

    /** The round coloured sign at the left of a message window. */
    private static final class Badge extends JComponent {
        private final Color accent;
        private final Color soft;
        private final Tone tone;

        Badge(Color accent, Color soft, Tone tone) {
            this.accent = accent;
            this.soft = soft;
            this.tone = tone;
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            try {
                Gfx.smooth(g);
                int d = Math.min(getWidth(), getHeight()) - 1;
                g.setColor(soft);
                g.fillOval(0, 0, d, d);
                g.setColor(accent);
                g.setStroke(new java.awt.BasicStroke(d * 0.07f, java.awt.BasicStroke.CAP_ROUND,
                        java.awt.BasicStroke.JOIN_ROUND));
                int cx = d / 2;
                if (tone == Tone.INFO) {
                    g.drawLine(cx, (int) (d * 0.45), cx, (int) (d * 0.72));
                    g.fillOval(cx - 2, (int) (d * 0.27), 5, 5);
                } else {
                    g.drawLine(cx, (int) (d * 0.28), cx, (int) (d * 0.57));
                    g.fillOval(cx - 2, (int) (d * 0.67), 5, 5);
                }
            } finally {
                g.dispose();
            }
        }
    }
}
