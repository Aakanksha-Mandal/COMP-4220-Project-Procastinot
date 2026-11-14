package procrastinot.logic;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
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

/** Tests for S3: adding an assignment to a course. */
public class AssignmentAddTest {
    private static final LocalDate DUE = LocalDate.of(2026, 11, 20);

    private InMemoryRepository repository;
    private PlannerService service;

    @Before
    public void setUp() {
        repository = new InMemoryRepository();
        List<Course> courses = new ArrayList<>();
        courses.add(new Course("Software Engineering", "COMP4220"));
        courses.add(new Course("Capstone", "COMP4990"));
        repository.save(courses, new ArrayList<>());
        service = new PlannerService(repository);
    }

    private void assertRejected(String courseCode, String title, LocalDate due, double hours) {
        try {
            service.addAssignment(courseCode, title, due, hours);
            fail("Expected a ValidationException");
        } catch (ValidationException expected) {
            assertFalse(expected.getMessage().isEmpty());
        }
        assertTrue("Nothing should be stored", repository.loadAssignments().isEmpty());
    }

    @Test
    public void validAssignmentIsStoredAndListed() {
        Assignment a = service.addAssignment("COMP4220", "Assignment 1", DUE, 4);
        assertEquals("Assignment 1", a.getTitle());
        assertEquals(DUE, a.getDueDate());
        assertEquals(4, a.getEstimatedHours(), 0.0001);
        assertEquals(1, service.getAssignments("COMP4220").size());
        assertEquals(1, repository.loadAssignments().size());
    }

    @Test
    public void newAssignmentIsNotCompletedAndHasUniqueId() {
        Assignment first = service.addAssignment("COMP4220", "Quiz", DUE, 1);
        Assignment second = service.addAssignment("COMP4220", "Quiz", DUE, 1);
        assertFalse(first.isCompleted());
        assertNotEquals(first.getId(), second.getId());
    }

    @Test
    public void titleIsTrimmed() {
        Assignment a = service.addAssignment("COMP4220", "  Report  ", DUE, 2);
        assertEquals("Report", a.getTitle());
    }

    @Test
    public void blankTitleIsRejected() {
        assertRejected("COMP4220", "", DUE, 2);
        assertRejected("COMP4220", "   ", DUE, 2);
        assertRejected("COMP4220", null, DUE, 2);
    }

    @Test
    public void titleLengthLimitIs100() {
        String ok = "a".repeat(100);
        assertEquals(100, service.addAssignment("COMP4220", ok, DUE, 2).getTitle().length());
        repository.save(repository.loadCourses(), new ArrayList<>());
        assertRejected("COMP4220", "a".repeat(101), DUE, 2);
    }

    @Test
    public void missingDueDateIsRejected() {
        assertRejected("COMP4220", "Report", null, 2);
    }

    @Test
    public void pastDueDateIsAccepted() {
        Assignment a = service.addAssignment("COMP4220", "Old task", LocalDate.of(2020, 1, 1), 2);
        assertEquals(LocalDate.of(2020, 1, 1), a.getDueDate());
    }

    @Test
    public void hoursMustBeAboveZeroAndAtMost100() {
        assertRejected("COMP4220", "Report", DUE, 0);
        assertRejected("COMP4220", "Report", DUE, -1);
        assertRejected("COMP4220", "Report", DUE, 100.5);
        assertEquals(0.5, service.addAssignment("COMP4220", "Small", DUE, 0.5).getEstimatedHours(), 0.0001);
        assertEquals(100, service.addAssignment("COMP4220", "Big", DUE, 100).getEstimatedHours(), 0.0001);
    }

    @Test
    public void notANumberHoursIsRejected() {
        assertRejected("COMP4220", "Report", DUE, Double.NaN);
    }

    @Test
    public void unknownCourseIsRejected() {
        assertRejected("NOPE1234", "Report", DUE, 2);
        assertRejected(null, "Report", DUE, 2);
    }

    @Test
    public void courseCodeMatchIgnoresCaseAndSpaces() {
        Assignment a = service.addAssignment(" comp4220 ", "Report", DUE, 2);
        assertEquals("COMP4220", a.getCourseCode());
    }

    @Test
    public void sameTitleInSameCourseIsAllowed() {
        service.addAssignment("COMP4220", "Lab", DUE, 2);
        service.addAssignment("COMP4220", "Lab", DUE, 2);
        assertEquals(2, service.getAssignments("COMP4220").size());
    }

    @Test
    public void getAssignmentsFiltersByCourseAndNullReturnsAll() {
        service.addAssignment("COMP4220", "A", DUE, 1);
        service.addAssignment("COMP4990", "B", DUE, 1);
        assertEquals(1, service.getAssignments("COMP4220").size());
        assertEquals(1, service.getAssignments("COMP4990").size());
        assertEquals(2, service.getAssignments(null).size());
    }
}
