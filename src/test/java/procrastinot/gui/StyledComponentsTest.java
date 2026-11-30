package procrastinot.gui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import java.awt.Color;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JComponent;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;
import org.junit.Test;

/** The new look: the pieces are drawn without errors, take the sizes they should, and report their choices. */
public class StyledComponentsTest {

    /** Draws a component into an image the way the screen would, so painting mistakes show up as failures. */
    static BufferedImage paint(JComponent c, int width, int height) {
        c.setSize(width, height);
        layoutAll(c);
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, width, height);
        c.paint(g);
        g.dispose();
        return image;
    }

    static void layoutAll(Container c) {
        c.doLayout();
        for (java.awt.Component child : c.getComponents()) {
            if (child instanceof Container) {
                layoutAll((Container) child);
            }
        }
    }

    static boolean hasMoreThanOneColour(BufferedImage image) {
        int first = image.getRGB(0, 0);
        for (int x = 0; x < image.getWidth(); x++) {
            for (int y = 0; y < image.getHeight(); y++) {
                if (image.getRGB(x, y) != first) {
                    return true;
                }
            }
        }
        return false;
    }

    // Buttons

    @Test
    public void everyKindOfButtonPaintsInEveryState() {
        StyledButton[] buttons = {StyledButton.primary("Save"), StyledButton.secondary("Cancel"),
            StyledButton.ghost("Show all"), StyledButton.danger("Delete")};
        for (StyledButton button : buttons) {
            Dimension size = button.getPreferredSize();
            assertTrue(hasMoreThanOneColour(paint(button, size.width, size.height)));
            button.setEnabled(false);
            paint(button, size.width, size.height);
            button.setEnabled(true);
            button.getModel().setPressed(true);
            paint(button, size.width, size.height);
        }
    }

    @Test
    public void aButtonIsWideEnoughForItsTextAndLongerTextMakesItWider() {
        StyledButton shortText = StyledButton.primary("Add");
        StyledButton longText = StyledButton.primary("Add an assignment");
        assertTrue(shortText.getPreferredSize().width > 0);
        assertTrue(longText.getPreferredSize().width > shortText.getPreferredSize().width);
        assertTrue(longText.getPreferredSize().height >= longText.getFontMetrics(longText.getFont()).getHeight());
    }

    @Test
    public void theMainButtonIsFilledAndTheGhostButtonIsNotWhenTheyAreAtRest() {
        StyledButton primary = StyledButton.primary("Save");
        StyledButton ghost = StyledButton.ghost("Save");
        Dimension size = primary.getPreferredSize();
        BufferedImage filled = paint(primary, size.width, size.height);
        BufferedImage bare = paint(ghost, size.width, size.height);
        assertEquals(Theme.ACCENT.getRGB(), filled.getRGB(4, size.height / 2) | 0xFF000000);
        assertEquals(Color.WHITE.getRGB(), bare.getRGB(2, size.height / 2));
    }

    @Test
    public void aButtonStillClicks() {
        StyledButton button = StyledButton.secondary("Edit");
        int[] clicks = {0};
        button.addActionListener(e -> clicks[0]++);
        button.doClick();
        assertEquals(1, clicks[0]);
    }

    // Segmented control

    @Test
    public void theSwitchStartsOnTheFirstSegmentAndTellsTheListenerWhenAnotherIsChosen() {
        List<Integer> chosen = new ArrayList<>();
        SegmentedControl control = new SegmentedControl(new String[] {"Assignments", "Day view"}, chosen::add);
        assertEquals(0, control.getSelectedIndex());
        control.setSelectedIndex(1);
        assertEquals(1, control.getSelectedIndex());
        assertEquals(List.of(1), chosen);
    }

    @Test
    public void clickingAnotherSegmentSelectsIt() {
        List<Integer> chosen = new ArrayList<>();
        SegmentedControl control = new SegmentedControl(new String[] {"Assignments", "Day view"}, chosen::add);
        Dimension size = control.getPreferredSize();
        control.setSize(size);
        control.dispatchEvent(new java.awt.event.MouseEvent(control, java.awt.event.MouseEvent.MOUSE_CLICKED,
                System.currentTimeMillis(), 0, size.width - 10, size.height / 2, 1, false));
        assertEquals(1, control.getSelectedIndex());
        assertEquals(List.of(1), chosen);
    }

    @Test
    public void clickingOutsideTheSegmentsChangesNothing() {
        List<Integer> chosen = new ArrayList<>();
        SegmentedControl control = new SegmentedControl(new String[] {"One", "Two"}, chosen::add);
        Dimension size = control.getPreferredSize();
        control.setSize(size.width + 100, size.height);
        control.dispatchEvent(new java.awt.event.MouseEvent(control, java.awt.event.MouseEvent.MOUSE_CLICKED,
                System.currentTimeMillis(), 0, size.width + 50, size.height / 2, 1, false));
        assertEquals(0, control.getSelectedIndex());
        assertTrue(chosen.isEmpty());
    }

    @Test
    public void theSwitchPaints() {
        SegmentedControl control = new SegmentedControl(new String[] {"Assignments", "Day view"}, i -> { });
        Dimension size = control.getPreferredSize();
        assertTrue(hasMoreThanOneColour(paint(control, size.width, size.height)));
    }

    // Cards, empty state, icon

    @Test
    public void aSummaryCardShowsItsNumber() {
        StatCard card = new StatCard("Overdue");
        card.set(3, "Needs your attention", Theme.DANGER);
        assertEquals("3", card.getValueText());
        Dimension size = card.getPreferredSize();
        assertTrue(hasMoreThanOneColour(paint(card, size.width, size.height)));
    }

    @Test
    public void theFirstSentenceOfAnEmptyMessageBecomesTheHeadline() {
        EmptyState state = new EmptyState();
        state.setMessage("No courses yet. Click \"Add course\" to create one.");
        String text = state.getMessageText();
        assertTrue(text.contains("No courses yet."));
        assertTrue(text.contains("Add course"));
    }

    @Test
    public void anEmptyMessageWithOneSentenceHasNoHint() {
        EmptyState state = new EmptyState();
        state.setMessage("Nothing here");
        assertTrue(state.getMessageText().contains("Nothing here"));
    }

    @Test
    public void anEmptyMessageCannotInjectMarkup() {
        EmptyState state = new EmptyState();
        state.setMessage("A <b>bold</b> course & more. Second sentence.");
        assertFalse(state.getMessageText().contains("<b>"));
        assertTrue(state.getMessageText().contains("&lt;b&gt;"));
    }

    @Test
    public void theEmptyStatePaints() {
        EmptyState state = new EmptyState();
        state.setMessage("No assignments yet. Click \"Add assignment\" to create one.");
        assertTrue(hasMoreThanOneColour(paint(state, 600, 300)));
    }

    @Test
    public void theAppIconHasTheAskedSizeAndIsFilledInTheMiddle() {
        BufferedImage icon = AppIcon.image(128);
        assertEquals(128, icon.getWidth());
        assertEquals(128, icon.getHeight());
        assertNotEquals(0, icon.getRGB(64, 100) >>> 24); // not transparent
        assertEquals(0, icon.getRGB(0, 0) >>> 24); // the rounded corner is transparent
    }

    // Fonts

    @Test
    public void everyFontIsScaledExactlyOnce() {
        Map<Object, Object> saved = new HashMap<>();
        for (Object key : java.util.Collections.list(UIManager.getDefaults().keys())) {
            Object value = UIManager.get(key);
            if (value instanceof FontUIResource) {
                saved.put(key, value);
            }
        }
        try {
            UIManager.put("Probe.font", new FontUIResource("SansSerif", Font.PLAIN, 10));
            UIManager.put("Probe.other", new FontUIResource("SansSerif", Font.BOLD, 20));
            Ui.scaleFonts(1.5f);
            assertEquals(15f, UIManager.getFont("Probe.font").getSize2D(), 0.01f);
            assertEquals(30f, UIManager.getFont("Probe.other").getSize2D(), 0.01f);
        } finally {
            for (Map.Entry<Object, Object> entry : saved.entrySet()) {
                UIManager.put(entry.getKey(), entry.getValue());
                UIManager.getLookAndFeelDefaults().put(entry.getKey(), entry.getValue());
            }
            UIManager.put("Probe.font", null);
            UIManager.put("Probe.other", null);
        }
    }
}
