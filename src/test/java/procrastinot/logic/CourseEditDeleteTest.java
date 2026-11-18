package procrastinot.logic;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;
import java.time.LocalDate;
import org.junit.Before;
import org.junit.Test;
import procrastinot.model.Course;
import procrastinot.storage.InMemoryRepository;

// Tests for S2: editing and deleting a course.
public class CourseEditDeleteTest {
    private static final LocalDate DUE = LocalDate.of(2026, 11, 20);

    private InMemoryRepository repository;
    private PlannerService service;

    @Before
    public void setUp() {
        repository = new InMemoryRepository();
        service = new PlannerService(repository);
        service.addCourse("Software Engineering", "COMP4220");
        service.addCourse("Capstone", "COMP4990");
        service.addAssignment("COMP4220", "Assignment 1", DUE, 4);
    }

    @Test
    public void editNameWorks() {
        Course c = service.updateCourse("COMP4220", "Agile Development", "COMP4220");
        assertEquals("Agile Development", c.getName());
        assertEquals("Agile Development", repository.loadCourses().get(0).getName());
    }

    @Test
    public void editCodeToOneUsedByAnotherCourseIsRejectedAndOriginalUnchanged() {
        try {
            service.updateCourse("COMP4220", "Software Engineering", "COMP4990");
            fail("Expected a ValidationException");
        } catch (ValidationException expected) {
        }
        assertEquals("COMP4220", repository.loadCourses().get(0).getCode());
    }

    @Test
    public void editCodeWorks() {
        Course c = service.updateCourse("COMP4220", "Software Engineering", "comp4221");
        assertEquals("COMP4221", c.getCode());
    }

    @Test
    public void editingCodeMovesAssignmentsToNewCode() {
        service.updateCourse("COMP4220", "Software Engineering", "COMP4221");
        assertEquals(1, service.getAssignments("COMP4221").size());
        assertEquals(0, service.getAssignments("COMP4220").size());
    }

    @Test
    public void editKeepingSameCodeIsAllowed() {
        Course c = service.updateCourse("COMP4220", "New Name", "COMP4220");
        assertEquals("New Name", c.getName());
    }

    @Test
    public void editWithBlankNameIsRejectedAndOriginalUnchanged() {
        try {
            service.updateCourse("COMP4220", "   ", "COMP4220");
            fail("Expected a ValidationException");
        } catch (ValidationException expected) {
        }
        assertEquals("Software Engineering", repository.loadCourses().get(0).getName());
    }

    @Test
    public void editUnknownCourseGivesClearError() {
        try {
            service.updateCourse("NOPE1", "Name", "NOPE1");
            fail("Expected a ValidationException");
        } catch (ValidationException expected) {
        }
    }

    @Test
    public void deleteRemovesCourseAndItsAssignments() {
        service.deleteCourse("COMP4220");
        assertEquals(1, service.getCourses().size());
        assertEquals(0, repository.loadAssignments().size());
    }

    @Test
    public void deleteUnknownCodeGivesClearError() {
        try {
            service.deleteCourse("NOPE1");
            fail("Expected a ValidationException");
        } catch (ValidationException expected) {
        }
    }

}