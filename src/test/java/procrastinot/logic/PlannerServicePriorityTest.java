package procrastinot.logic;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.time.LocalDate;
import org.junit.Before;
import org.junit.Test;
import procrastinot.model.Assignment;
import procrastinot.model.Priority;
import procrastinot.storage.InMemoryRepository;

// Tests for S8: choosing, keeping and editing the priority through PlannerService.
public class PlannerServicePriorityTest {
    private static final LocalDate DUE = LocalDate.of(2026, 11, 27);
    private PlannerService service;

    @Before
    public void setUp() {
        service = new PlannerService(new InMemoryRepository());
        service.addCourse("Software Engineering", "COMP4220");
    }

    private Assignment stored(String id) {
        for (Assignment a : service.getAssignments(null)) {
            if (a.getId().equals(id)) {
                return a;
            }
        }
        fail("Assignment not found");
        return null;
    }

    @Test
    public void newAssignmentWithoutAChoiceIsMedium() {
        Assignment a = service.addAssignment("COMP4220", "Essay", DUE, 3);
        assertEquals(Priority.MEDIUM, stored(a.getId()).getPriority());
    }

    @Test
    public void eachPriorityCanBeChosenWhenAdding() {
        for (Priority p : Priority.values()) {
            Assignment a = service.addAssignment("COMP4220", "Essay " + p, DUE, 3, p);
            assertEquals(p, stored(a.getId()).getPriority());
        }
    }

    @Test
    public void editChangesThePriority() {
        Assignment a = service.addAssignment("COMP4220", "Essay", DUE, 3, Priority.HIGH);
        service.updateAssignment(a.getId(), "COMP4220", "Essay", DUE, 3, Priority.LOW);
        assertEquals(Priority.LOW, stored(a.getId()).getPriority());
    }

    @Test
    public void editWithoutAPriorityKeepsTheOldOne() {
        Assignment a = service.addAssignment("COMP4220", "Essay", DUE, 3, Priority.HIGH);
        service.updateAssignment(a.getId(), "COMP4220", "Essay v2", DUE, 3);
        assertEquals(Priority.HIGH, stored(a.getId()).getPriority());
    }

    @Test
    public void failedEditWithBlankTitleKeepsTheOldPriority() {
        Assignment a = service.addAssignment("COMP4220", "Essay", DUE, 3, Priority.HIGH);
        try {
            service.updateAssignment(a.getId(), "COMP4220", "", DUE, 3, Priority.LOW);
            fail("Expected a ValidationException");
        } catch (ValidationException expected) {
        }
        assertEquals(Priority.HIGH, stored(a.getId()).getPriority());
    }

    @Test
    public void failedEditWithUnknownCourseKeepsTheOldPriority() {
        Assignment a = service.addAssignment("COMP4220", "Essay", DUE, 3, Priority.HIGH);
        try {
            service.updateAssignment(a.getId(), "NOPE99", "Essay", DUE, 3, Priority.LOW);
            fail("Expected a ValidationException");
        } catch (ValidationException expected) {
        }
        assertEquals(Priority.HIGH, stored(a.getId()).getPriority());
    }

    @Test
    public void editKeepsTheCompletedFlag() {
        Assignment a = service.addAssignment("COMP4220", "Essay", DUE, 3, Priority.HIGH);
        service.markCompleted(a.getId(), true);
        service.updateAssignment(a.getId(), "COMP4220", "Essay", DUE, 3, Priority.LOW);
        assertTrue(stored(a.getId()).isCompleted());
        assertEquals(Priority.LOW, stored(a.getId()).getPriority());
    }
}