package procrastinot.gui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.time.LocalDate;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import procrastinot.model.Assignment;
import procrastinot.model.Priority;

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
    public void emptyModelHasZeroRowsAndSixColumns() {
        assertEquals(0, model.getRowCount());
        assertEquals(6, model.getColumnCount());
    }

    @Test
    public void columnNamesMatchTheStory() {
        assertEquals("Title", model.getColumnName(0));
        assertEquals("Course Code", model.getColumnName(1));
        assertEquals("Due Date", model.getColumnName(2));
        assertEquals("Priority", model.getColumnName(3));
        assertEquals("Hours", model.getColumnName(4));
        assertEquals("Done", model.getColumnName(5));
    }

    @Test
    public void threeAssignmentsGiveThreeRowsWithTheRightText() {
        model.setData(List.of(make("1", "Sprint log", 2.5), make("2", "Test plan", 4), make("3", "Demo", 1)));
        assertEquals(3, model.getRowCount());
        assertEquals("Sprint log", model.getValueAt(0, 0));
        assertEquals("COMP4220", model.getValueAt(0, 1));
        assertEquals("2026-11-20", model.getValueAt(0, 2));
        assertEquals("Medium", model.getValueAt(0, 3));
        assertEquals("2.5", model.getValueAt(0, 4));
        assertEquals(Boolean.FALSE, model.getValueAt(0, 5));
    }

    @Test
    public void hoursAreAlwaysShownWithOneDecimal() {
        model.setData(List.of(make("1", "A", 4), make("2", "B", 0.5), make("3", "C", 100)));
        assertEquals("4.0", model.getValueAt(0, 4));
        assertEquals("0.5", model.getValueAt(1, 4));
        assertEquals("100.0", model.getValueAt(2, 4));
    }

    @Test
    public void completedAssignmentShowsTrueInTheDoneColumn() {
        Assignment a = make("1", "A", 1);
        a.setCompleted(true);
        model.setData(List.of(a));
        assertEquals(Boolean.TRUE, model.getValueAt(0, 5));
    }

    @Test
    public void onlyTheDoneColumnIsABoolean() {
        assertEquals(String.class, model.getColumnClass(3));
        assertEquals(String.class, model.getColumnClass(4));
        assertEquals(Boolean.class, model.getColumnClass(5));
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

    // Sprint 3 (S12): priority column and overdue marks

    @Test
    public void priorityColumnShowsHighMediumAndLowAsWords() {
        Assignment high = make("1", "A", 1);
        high.setPriority(Priority.HIGH);
        Assignment low = make("3", "C", 1);
        low.setPriority(Priority.LOW);
        model.setData(List.of(high, make("2", "B", 1), low));
        assertEquals("High", model.getValueAt(0, 3));
        assertEquals("Medium", model.getValueAt(1, 3));
        assertEquals("Low", model.getValueAt(2, 3));
    }

    @Test
    public void rowsAreNotOverdueWhenNoOverdueTestIsGiven() {
        model.setData(List.of(make("1", "A", 1)));
        assertFalse(model.isOverdueAt(0));
        assertEquals("2026-11-20", model.getValueAt(0, 2));
    }

    @Test
    public void overdueRowsAreFlaggedAndMarkedInTheDueDate() {
        model.setData(List.of(make("1", "Late", 1), make("2", "On time", 1)), a -> a.getId().equals("1"));
        assertTrue(model.isOverdueAt(0));
        assertFalse(model.isOverdueAt(1));
        assertEquals("2026-11-20 (overdue)", model.getValueAt(0, 2));
        assertEquals("2026-11-20", model.getValueAt(1, 2));
    }

    @Test
    public void theTableTakesTheOverdueAnswerFromTheTestItIsGiven() {
        // Same assignment, same date: only the given test decides, the model has no date logic of its own.
        Assignment a = make("1", "A", 1);
        model.setData(List.of(a), x -> true);
        assertTrue(model.isOverdueAt(0));
        model.setData(List.of(a), x -> false);
        assertFalse(model.isOverdueAt(0));
    }
}
