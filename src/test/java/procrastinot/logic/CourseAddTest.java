package procrastinot.logic;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import org.junit.Before;
import org.junit.Test;
import procrastinot.model.Course;
import procrastinot.storage.InMemoryRepository;

// Tests for S1: adding a course.
public class CourseAddTest {

    private InMemoryRepository repository;
    private PlannerService service;

    @Before
    public void setUp() {
        repository = new InMemoryRepository();
        service = new PlannerService(repository);
    }

    private void assertRejected(String name, String code) {
        try {
            service.addCourse(name, code);
            fail("Expected a ValidationException");
        } catch (ValidationException expected) {
            assertFalse(expected.getMessage().isEmpty());
        }
        assertTrue("Nothing should be stored", repository.loadCourses().isEmpty());
    }

    @Test
    public void validCourseIsStoredAndListed() {
        Course c = service.addCourse("Software Engineering", "COMP4220");
        assertEquals("Software Engineering", c.getName());
        assertEquals("COMP4220", c.getCode());
        assertEquals(1, service.getCourses().size());
        assertEquals(1, repository.loadCourses().size());
    }

    @Test
    public void blankNameIsRejected() {
        assertRejected("   ", "COMP4220");
    }

    @Test
    public void nameOf61CharactersIsRejected() {
        assertRejected("a".repeat(61), "COMP4220");
    }

    @Test
    public void nameOf60CharactersIsAccepted() {
        service.addCourse("a".repeat(60), "COMP4220");
        assertEquals(1, service.getCourses().size());
    }

    @Test
    public void nameIsTrimmed() {
        Course c = service.addCourse("  Capstone  ", "COMP4990");
        assertEquals("Capstone", c.getName());
    }

    @Test
    public void codeOf1CharacterIsRejected() {
        assertRejected("Capstone", "C");
    }

    @Test
    public void codeOf2CharactersIsAccepted() {
        service.addCourse("Capstone", "CS");
        assertEquals(1, service.getCourses().size());
    }

    @Test
    public void codeOf10CharactersIsAccepted() {
        service.addCourse("Capstone", "ABCDE12345");
        assertEquals(1, service.getCourses().size());
    }

    @Test
    public void codeOf11CharactersIsRejected() {
        assertRejected("Capstone", "ABCDE123456");
    }

    @Test
    public void codeWithSpaceIsRejected() {
        assertRejected("Capstone", "COMP 4220");
    }

    @Test
    public void codeWithSymbolIsRejected() {
        assertRejected("Capstone", "COMP-4220");
    }

    @Test
    public void codeIsStoredInUpperCase() {
        Course c = service.addCourse("Capstone", "comp4990");
        assertEquals("COMP4990", c.getCode());
    }

    @Test
    public void duplicateCodeIsRejected() {
        service.addCourse("Software Engineering", "COMP4220");
        try {
            service.addCourse("Another Name", "COMP4220");
            fail("Expected a ValidationException");
        } catch (ValidationException expected) {}
        assertEquals(1, repository.loadCourses().size());
    }

    @Test
    public void duplicateCodeInDifferentCaseIsRejected() {
        service.addCourse("Software Engineering", "COMP4220");
        try {
            service.addCourse("Another Name", "comp4220");
            fail("Expected a ValidationException");
        } catch (ValidationException expected) {}
        assertEquals(1, repository.loadCourses().size());
    }

    @Test
    public void sameNameWithDifferentCodesIsAllowed() {
        service.addCourse("Lab", "CS1");
        service.addCourse("Lab", "CS2");
        assertEquals(2, service.getCourses().size());
    }

}