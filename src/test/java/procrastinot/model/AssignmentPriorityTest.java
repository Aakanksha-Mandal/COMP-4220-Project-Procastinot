package procrastinot.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.google.gson.Gson;
import java.time.LocalDate;
import org.junit.Test;

/** Tests for the priority field added to Assignment in the Sprint 3 skeleton (P-16). */
public class AssignmentPriorityTest {

    private Assignment newAssignment() {
        return new Assignment("id-1", "COMP4220", "Quiz", LocalDate.of(2026, 11, 20), 2);
    }

    @Test
    public void enumHasHighMediumLowInThatOrder() {
        assertEquals(3, Priority.values().length);
        assertEquals(Priority.HIGH, Priority.values()[0]);
        assertEquals(Priority.MEDIUM, Priority.values()[1]);
        assertEquals(Priority.LOW, Priority.values()[2]);
        assertTrue("High must sort before Low", Priority.HIGH.compareTo(Priority.LOW) < 0);
    }

    @Test
    public void newAssignmentDefaultsToMedium() {
        assertEquals(Priority.MEDIUM, newAssignment().getPriority());
    }

    @Test
    public void priorityCanBeChanged() {
        Assignment a = newAssignment();
        a.setPriority(Priority.HIGH);
        assertEquals(Priority.HIGH, a.getPriority());
        a.setPriority(Priority.LOW);
        assertEquals(Priority.LOW, a.getPriority());
    }

    @Test
    public void settingNullFallsBackToMedium() {
        Assignment a = newAssignment();
        a.setPriority(Priority.HIGH);
        a.setPriority(null);
        assertEquals(Priority.MEDIUM, a.getPriority());
    }

    @Test
    public void assignmentReadFromJsonWithoutPriorityIsMedium() {
        // Gson does not run the constructor, so the field is null for a Sprint 2 style file.
        Assignment loaded = new Gson().fromJson("{\"id\":\"old-1\",\"title\":\"Old\"}", Assignment.class);
        assertEquals(Priority.MEDIUM, loaded.getPriority());
    }

    @Test
    public void priorityIsWrittenToJsonByName() {
        Assignment a = newAssignment();
        a.setPriority(Priority.LOW);
        assertTrue(new Gson().toJson(a).contains("\"priority\":\"LOW\""));
    }
}
