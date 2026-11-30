package procrastinot.gui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.awt.image.BufferedImage;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import procrastinot.model.Priority;

/** The controls added in the second look-and-feel pass: they draw, hold their choice and report changes. */
public class PolishedComponentsTest {

    private static boolean differentPixels(BufferedImage a, BufferedImage b) {
        for (int x = 0; x < a.getWidth(); x++) {
            for (int y = 0; y < a.getHeight(); y++) {
                if (a.getRGB(x, y) != b.getRGB(x, y)) {
                    return true;
                }
            }
        }
        return false;
    }

    // DropdownField

    @Test
    public void dropdownStartsOnTheFirstItem() {
        DropdownField<String> d = new DropdownField<>(s -> s, null);
        d.setItems(Arrays.asList("a", "b"));
        assertEquals("a", d.getSelectedItem());
        assertEquals(2, d.getItemCount());
    }

    @Test
    public void dropdownSetSelectedItemIsSilentAndIgnoresUnknownItems() {
        DropdownField<String> d = new DropdownField<>(s -> s, null);
        d.setItems(Arrays.asList("a", "b"));
        AtomicInteger calls = new AtomicInteger();
        d.addActionListener(e -> calls.incrementAndGet());
        d.setSelectedItem("b");
        d.setSelectedItem("zzz");
        assertEquals("b", d.getSelectedItem());
        assertEquals(0, calls.get());
    }

    @Test
    public void dropdownChooseTellsListenersOnlyOnAChange() {
        DropdownField<String> d = new DropdownField<>(s -> s, null);
        d.setItems(Arrays.asList("a", "b"));
        AtomicInteger calls = new AtomicInteger();
        d.addActionListener(e -> calls.incrementAndGet());
        d.choose("b");
        d.choose("b");
        assertEquals(1, calls.get());
        assertEquals("b", d.getSelectedItem());
    }

    @Test
    public void emptyDropdownHasNoSelectionAndStillPaints() {
        DropdownField<String> d = new DropdownField<>(s -> s, null);
        d.setItems(List.of());
        assertNull(d.getSelectedItem());
        StyledComponentsTest.paint(d, 200, 40);
    }

    @Test
    public void dropdownWithPrefixAndDotsPaints() {
        DropdownField<String> d = new DropdownField<>(s -> s, s -> java.awt.Color.RED);
        d.setPrefix("Sort by");
        d.setItems(Arrays.asList("Due date", "Priority"));
        BufferedImage image = StyledComponentsTest.paint(d, 260, 40);
        assertTrue(d.getPreferredSize().width > 100);
        assertTrue(image.getWidth() == 260);
    }

    // PrioritySelector

    @Test
    public void prioritySelectorStartsOnMedium() {
        assertEquals(Priority.MEDIUM, new PrioritySelector().getSelected());
    }

    @Test
    public void prioritySelectorNullMeansMedium() {
        PrioritySelector p = new PrioritySelector();
        p.setSelected(Priority.HIGH);
        p.setSelected(null);
        assertEquals(Priority.MEDIUM, p.getSelected());
    }

    @Test
    public void prioritySelectorFindsTheSegmentUnderTheMouse() {
        PrioritySelector p = new PrioritySelector();
        p.setSize(308, 40);
        assertEquals(0, p.segmentAt(5));
        assertEquals(1, p.segmentAt(150));
        assertEquals(2, p.segmentAt(300));
        assertEquals(-1, p.segmentAt(500));
    }

    @Test
    public void prioritySelectorLooksDifferentForEachChoice() {
        PrioritySelector p = new PrioritySelector();
        p.setSelected(Priority.HIGH);
        BufferedImage high = StyledComponentsTest.paint(p, 320, 40);
        p.setSelected(Priority.LOW);
        BufferedImage low = StyledComponentsTest.paint(p, 320, 40);
        assertTrue(differentPixels(high, low));
    }

    // Stepper

    @Test
    public void stepperKeepsTheValueInsideTheRange() {
        Stepper s = new Stepper(0.5, 24, 0.5, 8);
        s.setValue(100);
        assertEquals(24, s.getValue(), 1e-9);
        s.setValue(-3);
        assertEquals(0.5, s.getValue(), 1e-9);
    }

    @Test
    public void stepperChangeMovesByTheStepAndTellsListeners() {
        Stepper s = new Stepper(0.5, 24, 0.5, 8);
        AtomicInteger calls = new AtomicInteger();
        s.addChangeListener(e -> calls.incrementAndGet());
        s.change(0.5);
        assertEquals(8.5, s.getValue(), 1e-9);
        s.change(-0.5);
        s.change(-0.5);
        assertEquals(7.5, s.getValue(), 1e-9);
        assertEquals(3, calls.get());
    }

    @Test
    public void stepperDoesNotTellListenersAtTheEnds() {
        Stepper s = new Stepper(0.5, 24, 0.5, 24);
        AtomicInteger calls = new AtomicInteger();
        s.addChangeListener(e -> calls.incrementAndGet());
        s.change(0.5);
        assertEquals(0, calls.get());
        assertEquals(24, s.getValue(), 1e-9);
    }

    @Test
    public void stepperSetValueIsSilentAndShowsOneDecimal() {
        Stepper s = new Stepper(0.5, 24, 0.5, 8);
        AtomicInteger calls = new AtomicInteger();
        s.addChangeListener(e -> calls.incrementAndGet());
        s.setValue(6);
        assertEquals(0, calls.get());
        assertEquals("6.0 h", s.valueText());
        StyledComponentsTest.paint(s, 150, 40);
    }

    // WorkloadChart

    private static List<DayRow> rows(double limit, double... hours) {
        LocalDate start = LocalDate.of(2026, 11, 30);
        DayRow[] out = new DayRow[hours.length];
        for (int i = 0; i < hours.length; i++) {
            out[i] = new DayRow(start.plusDays(i), hours[i], limit, hours[i] > limit, i == 0);
        }
        return Arrays.asList(out);
    }

    @Test
    public void chartFindsTheColumnUnderTheMouse() {
        WorkloadChart c = new WorkloadChart();
        c.setSize(300, 190);
        c.setRows(rows(8, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14), null);
        assertEquals(0, c.indexAt(8));
        assertEquals(13, c.indexAt(280));
        assertEquals(-1, c.indexAt(0));
    }

    @Test
    public void chartWithNoRowsFindsNothingAndPaints() {
        WorkloadChart c = new WorkloadChart();
        assertEquals(-1, c.indexAt(50));
        StyledComponentsTest.paint(c, 300, 190);
    }

    @Test
    public void chartTooltipNamesTheDayAndTheOverload() {
        List<DayRow> r = rows(8, 3, 20);
        assertEquals("Mon Nov 30: 3.0 h of 8.0 h", WorkloadChart.tooltipFor(r.get(0)));
        assertEquals("Tue Dec 1: 20.0 h of 8.0 h (12.0 h over)", WorkloadChart.tooltipFor(r.get(1)));
    }

    @Test
    public void chartDrawsOverloadedDaysDifferentlyFromFineDays() {
        WorkloadChart c = new WorkloadChart();
        c.setRows(rows(8, 3, 3, 3), null);
        BufferedImage fine = StyledComponentsTest.paint(c, 300, 190);
        c.setRows(rows(8, 3, 20, 3), null);
        BufferedImage over = StyledComponentsTest.paint(c, 300, 190);
        assertTrue(differentPixels(fine, over));
    }

    @Test
    public void chartClickGivesTheDay() {
        WorkloadChart c = new WorkloadChart();
        c.setSize(300, 190);
        c.setRows(rows(8, 1, 2, 3), null);
        LocalDate[] picked = new LocalDate[1];
        c.setOnPick(d -> picked[0] = d);
        java.awt.event.MouseEvent e = new java.awt.event.MouseEvent(c, java.awt.event.MouseEvent.MOUSE_PRESSED, 0, 0,
                8 + 2 * (300 - 12) / 3 + 5, 50, 1, false);
        for (java.awt.event.MouseListener l : c.getMouseListeners()) {
            l.mousePressed(e);
        }
        assertEquals(LocalDate.of(2026, 12, 2), picked[0]);
        assertNotEquals(null, picked[0]);
    }

    // Card, Dialogs helpers

    @Test
    public void cardPaintsItsChildrenWithoutErrors() {
        Card card = new Card();
        card.add(new javax.swing.JLabel("hello"), java.awt.BorderLayout.CENTER);
        StyledComponentsTest.paint(card, 200, 100);
        assertFalse(card.isOpaque());
    }

    @Test
    public void formFieldShowsAndClearsAnErrorMark() {
        StyledTextField f = new StyledTextField(10);
        javax.swing.JLabel label = FormSupport.errorLabel();
        FormSupport.show(label, f, "Title is required");
        assertTrue(f.hasError());
        assertEquals("Title is required", label.getText());
        FormSupport.show(label, f, null);
        assertFalse(f.hasError());
        assertEquals(" ", label.getText());
    }

    @Test
    public void fontFamilyPickerPrefersTheFirstInstalledOne() {
        assertEquals("Inter", Theme.pickFontFamily(Arrays.asList("Arial", "Segoe UI", "Inter")));
        assertEquals("Segoe UI", Theme.pickFontFamily(Arrays.asList("Arial", "Segoe UI")));
                assertNull(Theme.pickFontFamily(Arrays.asList("Arial")));
    }

    @Test
    public void theBundledFontFilesCanBeLoaded() throws Exception {
        for (String path : new String[] {"/fonts/Inter-Regular.otf", "/fonts/Inter-Bold.otf"}) {
            try (java.io.InputStream in = Theme.class.getResourceAsStream(path)) {
                assertTrue(path + " is missing", in != null);
                java.awt.Font font = java.awt.Font.createFont(java.awt.Font.TRUETYPE_FONT, in);
                assertEquals("Inter", font.getFamily());
            }
        }
    }

    @Test
    public void registeringTheBundledFontsTwiceDoesNotFail() {
        Theme.registerBundledFonts();
        Theme.registerBundledFonts();
        assertTrue(java.util.Arrays.asList(java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getAvailableFontFamilyNames()).contains("Inter"));
    }

    @Test
    public void courseCodeMayBeTypedWithDashesOrSpaces() {
        assertEquals("COMP4220", CourseDialog.cleanCode("COMP-4220"));
        assertEquals("COMP4220", CourseDialog.cleanCode(" comp 4220 ".toUpperCase()));
        assertEquals("COMP4220", CourseDialog.cleanCode("COMP4220"));
        assertEquals("COMP4220", CourseDialog.cleanCode("COMP\u20134220"));
        assertEquals("", CourseDialog.cleanCode("--"));
        assertNull(CourseDialog.cleanCode(null));
    }

    @Test
    public void anAssignmentCanBeMarkedDoneAndNotDoneFromTheWindowLogic() {
        procrastinot.logic.PlannerService service =
                new procrastinot.logic.PlannerService(new procrastinot.storage.InMemoryRepository());
        service.addCourse("Software Engineering", "COMP4220");
        procrastinot.model.Assignment a = service.addAssignment("COMP4220", "Report", LocalDate.now().plusDays(3), 2);
        PlannerPresenter presenter = new PlannerPresenter(service);
        presenter.setCompleted(a.getId(), true);
        assertTrue(service.getAssignments("COMP4220").get(0).isCompleted());
        presenter.setCompleted(a.getId(), false);
        assertFalse(service.getAssignments("COMP4220").get(0).isCompleted());
    }
}
