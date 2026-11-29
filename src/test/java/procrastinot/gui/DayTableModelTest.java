package procrastinot.gui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.Before;
import org.junit.Test;

// Tests for S15: the rows of the Day view table, with no window.
public class DayTableModelTest {
    private static final LocalDate MONDAY = LocalDate.of(2026, 11, 30);

    private DayTableModel model;

    @Before
    public void setUp() {
        model = new DayTableModel();
        model.setRows(Arrays.asList(
                new DayRow(MONDAY, 2.0, 8, false, true),
                new DayRow(MONDAY.plusDays(1), 9.5, 8, true, false),
                new DayRow(MONDAY.plusDays(2), 0, 8, false, false)));
    }

    @Test
    public void startsEmpty() {
        assertEquals(0, new DayTableModel().getRowCount());
    }

    @Test
    public void hasFourColumnsWithTheirNames() {
        assertEquals(4, model.getColumnCount());
        assertEquals("Date", model.getColumnName(0));
        assertEquals("Day", model.getColumnName(1));
        assertEquals("Hours due", model.getColumnName(2));
        assertEquals("Status", model.getColumnName(3));
    }

    @Test
    public void hasOneRowPerDay() {
        assertEquals(3, model.getRowCount());
    }

    @Test
    public void todaysRowIsMarked() {
        assertEquals("2026-11-30 (today)", model.getValueAt(0, 0));
        assertEquals("2026-12-01", model.getValueAt(1, 0));
    }

    @Test
    public void weekdayAndHoursAreShown() {
        assertEquals("Mon", model.getValueAt(0, 1));
        assertEquals("Tue", model.getValueAt(1, 1));
        assertEquals("2.0", model.getValueAt(0, 2));
        assertEquals("9.5", model.getValueAt(1, 2));
        assertEquals("0.0", model.getValueAt(2, 2));
    }

    @Test
    public void anOverloadedDaySaysSoInWords() {
        assertEquals("OK", model.getValueAt(0, 3));
        assertEquals("OVERLOADED (1.5 h over)", model.getValueAt(1, 3));
    }

    @Test
    public void overloadedFlagFollowsTheRow() {
        assertFalse(model.isOverloadedAt(0));
        assertTrue(model.isOverloadedAt(1));
        assertFalse(model.isOverloadedAt(2));
    }

    @Test
    public void rowCanBeReadBack() {
        assertEquals(MONDAY.plusDays(1), model.getRowAt(1).day());
        assertEquals(9.5, model.getRowAt(1).hours(), 0.0001);
    }

    @Test
    public void settingRowsAgainReplacesThem() {
        model.setRows(new ArrayList<>());
        assertEquals(0, model.getRowCount());
    }

    @Test
    public void laterChangesToTheGivenListDoNotChangeTheTable() {
        List<DayRow> list = new ArrayList<>(Arrays.asList(new DayRow(MONDAY, 1, 8, false, true)));
        model.setRows(list);
        list.add(new DayRow(MONDAY.plusDays(1), 1, 8, false, false));
        assertEquals(1, model.getRowCount());
    }

    @Test
    public void everyColumnIsText() {
        for (int c = 0; c < model.getColumnCount(); c++) {
            assertEquals(String.class, model.getColumnClass(c));
        }
    }
}
