package procrastinot.logic;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import procrastinot.model.Assignment;
import procrastinot.model.Course;
import procrastinot.storage.InMemoryRepository;

/** Tests for S4: editing and deleting an assignment, and marking it completed. */
public class AssignmentEditDeleteTest {
    private static final LocalDate DUE = LocalDate.of(2026, 11, 20);
    private static final LocalDate NEW_DUE = LocalDate.of(2026, 11, 25);

    private InMemoryRepository repository;
    private PlannerService service;
    private Assignment original;

    @Before
    public void setUp() {
        repository = new InMemoryRepository();
        List<Course> courses = new ArrayList<>();
        courses.add(new Course("Software Engineering", "COMP4220"));
        courses.add(new Course("Capstone", "COMP4990"));
        repository.save(courses, new ArrayList<>());
        service = new PlannerService(repository);
        original = service.addAssignment("COMP4220", "Assignment 1", DUE, 4);
    }

    private Assignment stored() {
        return repository.loadAssignments().get(0);
    }

    private void assertEditRejected(String courseCode, String title, LocalDate due, double hours) {
        try {
            service.updateAssignment(original.getId(), courseCode, title, due, hours);
            fail("Expected a ValidationException");
        } catch (ValidationException expected) {
            assertFalse(expected.getMessage().isEmpty());
        }
        Assignment unchanged = stored();
        assertEquals("COMP4220", unchanged.getCourseCode());
        assertEquals("Assignment 1", unchanged.getTitle());
        assertEquals(DUE, unchanged.getDueDate());
        assertEquals(4, unchanged.getEstimatedHours(), 0.0001);
    }

    @Test
    public void editTitleDueDateAndHours() {
        Assignment updated = service.updateAssignment(original.getId(), "COMP4220", "Assignment 1 (final)", NEW_DUE, 6);
        assertEquals("Assignment 1 (final)", updated.getTitle());
        assertEquals(NEW_DUE, stored().getDueDate());
        assertEquals(6, stored().getEstimatedHours(), 0.0001);
        assertEquals(original.getId(), stored().getId());
        assertEquals(1, repository.loadAssignments().size());
    }

    @Test
    public void editKeepsTheCompletedFlag() {
        service.markCompleted(original.getId(), true);
        service.updateAssignment(original.getId(), "COMP4220", "Renamed", DUE, 4);
        assertTrue(stored().isCompleted());
    }

    @Test
    public void editMovesAssignmentToAnotherCourse() {
        service.updateAssignment(original.getId(), "comp4990", "Assignment 1", DUE, 4);
        assertEquals("COMP4990", stored().getCourseCode());
        assertTrue(service.getAssignments("COMP4220").isEmpty());
        assertEquals(1, service.getAssignments("COMP4990").size());
    }

    @Test
    public void editToInvalidHoursIsRejectedAndNothingChanges() {
        assertEditRejected("COMP4220", "Assignment 1", DUE, 0);
        assertEditRejected("COMP4220", "Assignment 1", DUE, 101);
    }

    @Test
    public void editToBlankTitleOrMissingDateIsRejectedAndNothingChanges() {
        assertEditRejected("COMP4220", " ", DUE, 4);
        assertEditRejected("COMP4220", "Assignment 1", null, 4);
    }

    @Test
    public void editToUnknownCourseIsRejectedAndNothingChanges() {
        assertEditRejected("NOPE1234", "Assignment 1", DUE, 4);
    }

    @Test
    public void editOfUnknownIdIsRejected() {
        try {
            service.updateAssignment("no-such-id", "COMP4220", "X", DUE, 1);
            fail("Expected a ValidationException");
        } catch (ValidationException expected) {
            assertTrue(expected.getMessage().contains("not found"));
        }
    }

    @Test
    public void deleteRemovesTheAssignment() {
        Assignment other = service.addAssignment("COMP4220", "Assignment 2", DUE, 2);
        service.deleteAssignment(original.getId());
        List<Assignment> left = repository.loadAssignments();
        assertEquals(1, left.size());
        assertEquals(other.getId(), left.get(0).getId());
    }

    @Test
    public void deleteOfUnknownIdIsRejectedAndNothingIsRemoved() {
        try {
            service.deleteAssignment("no-such-id");
            fail("Expected a ValidationException");
        } catch (ValidationException expected) {
            assertTrue(expected.getMessage().contains("not found"));
        }
        assertEquals(1, repository.loadAssignments().size());
    }

    @Test
    public void markCompletedOnAndOff() {
        service.markCompleted(original.getId(), true);
        assertTrue(stored().isCompleted());
        service.markCompleted(original.getId(), false);
        assertFalse(stored().isCompleted());
    }

    @Test
    public void markCompletedOfUnknownIdIsRejected() {
        try {
            service.markCompleted("no-such-id", true);
            fail("Expected a ValidationException");
        } catch (ValidationException expected) {
            assertTrue(expected.getMessage().contains("not found"));
        }
    }
}
