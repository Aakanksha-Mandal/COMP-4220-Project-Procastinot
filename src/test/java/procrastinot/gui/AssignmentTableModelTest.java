package procrastinot.gui;

import static org.junit.Assert.assertEquals;

import java.time.LocalDate;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import procrastinot.model.Assignment;

/** Tests the table model on its own, with no window. */
public class AssignmentTableModelTest {
    private AssignmentTableModel model;

    @Before
    public void setUp() {
        model = new AssignmentTableModel();
    }

    private Assignment make(String id, String title, double hours) {
        return new Assignment(id, "COMP4220", title, LocalDate.of(2026, 11, 20), hours);
    }

    @Test
    public void emptyModelHasZeroRowsAndFiveColumns() {
        assertEquals(0, model.getRowCount());
        assertEquals(5, model.getColumnCount());
    }

    @Test
    public void columnNamesMatchTheStory() {
        assertEquals("Title", model.getColumnName(0));
        assertEquals("Course Code", model.getColumnName(1));
        assertEquals("Due Date", model.getColumnName(2));
        assertEquals("Hours", model.getColumnName(3));
        assertEquals("Done", model.getColumnName(4));
    }

    @Test
    public void threeAssignmentsGiveThreeRowsWithTheRightText() {
        model.setData(List.of(make("1", "Sprint log", 2.5), make("2", "Test plan", 4), make("3", "Demo", 1)));
        assertEquals(3, model.getRowCount());
        assertEquals("Sprint log", model.getValueAt(0, 0));
        assertEquals("COMP4220", model.getValueAt(0, 1));
        assertEquals("2026-11-20", model.getValueAt(0, 2));
        assertEquals("2.5", model.getValueAt(0, 3));
        assertEquals(Boolean.FALSE, model.getValueAt(0, 4));
    }

    @Test
    public void hoursAreAlwaysShownWithOneDecimal() {
        model.setData(List.of(make("1", "A", 4), make("2", "B", 0.5), make("3", "C", 100)));
        assertEquals("4.0", model.getValueAt(0, 3));
        assertEquals("0.5", model.getValueAt(1, 3));
        assertEquals("100.0", model.getValueAt(2, 3));
    }

    @Test
    public void completedAssignmentShowsTrueInTheDoneColumn() {
        Assignment a = make("1", "A", 1);
        a.setCompleted(true);
        model.setData(List.of(a));
        assertEquals(Boolean.TRUE, model.getValueAt(0, 4));
    }

    @Test
    public void getAssignmentAtReturnsTheRowsAssignment() {
        Assignment a = make("1", "A", 1);
        model.setData(List.of(a));
        assertEquals(a, model.getAssignmentAt(0));
    }

    @Test
    public void settingNewDataReplacesTheOldRows() {
        model.setData(List.of(make("1", "A", 1), make("2", "B", 1)));
        model.setData(List.of(make("3", "C", 1)));
        assertEquals(1, model.getRowCount());
        assertEquals("C", model.getValueAt(0, 0));
    }
}
