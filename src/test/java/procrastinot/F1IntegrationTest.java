package procrastinot;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import procrastinot.logic.PlannerService;
import procrastinot.model.Assignment;
import procrastinot.model.Course;
import procrastinot.storage.JsonFileRepository;

/**
 * P-13: Feature 1 end to end. Runs PlannerService on the real JsonFileRepository
 * and a temporary file, then starts a new service on the same file to prove
 * the data survives a restart.
 */
public class F1IntegrationTest {
    private static final LocalDate DUE_1 = LocalDate.of(2026, 11, 20);
    private static final LocalDate DUE_2 = LocalDate.of(2026, 11, 27);
    private static final LocalDate DUE_3 = LocalDate.of(2026, 12, 2);
    private static final LocalDate NEW_DUE = LocalDate.of(2026, 12, 4);

    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    private Path file;
    private PlannerService service;

    @Before
    public void setUp() {
        file = new File(folder.getRoot(), "data/procrastinot-data.json").toPath();
        service = newService();
    }

    /** A brand new service on the same file, like closing and reopening the app. */
    private PlannerService newService() {
        return new PlannerService(new JsonFileRepository(file));
    }

    private static Assignment byTitle(List<Assignment> list, String title) {
        for (Assignment a : list) {
            if (a.getTitle().equals(title)) {
                return a;
            }
        }
        return null;
    }

    @Test
    public void fullF1FlowSurvivesRestart() {
        service.addCourse("Software Engineering", "COMP4220");
        service.addCourse("Capstone", "COMP4990");
        Assignment a1 = service.addAssignment("COMP4220", "Project proposal", DUE_1, 4);
        Assignment a2 = service.addAssignment("COMP4220", "Sprint log", DUE_2, 3.5);
        Assignment a3 = service.addAssignment("COMP4990", "Report draft", DUE_3, 6);

        service.updateAssignment(a1.getId(), "COMP4220", "Project proposal v2", NEW_DUE, 5);
        service.deleteAssignment(a3.getId());

        PlannerService reopened = newService();
        assertEquals(2, reopened.getCourses().size());

        List<Assignment> all = reopened.getAssignments(null);
        assertEquals(2, all.size());
        assertNull(byTitle(all, "Report draft"));

        Assignment edited = byTitle(all, "Project proposal v2");
        assertEquals(a1.getId(), edited.getId());
        assertEquals(NEW_DUE, edited.getDueDate());
        assertEquals(5, edited.getEstimatedHours(), 0.0001);

        Assignment untouched = byTitle(all, "Sprint log");
        assertEquals(a2.getId(), untouched.getId());
        assertEquals(DUE_2, untouched.getDueDate());
        assertEquals(3.5, untouched.getEstimatedHours(), 0.0001);

        assertEquals(2, reopened.getAssignments("COMP4220").size());
        assertTrue(reopened.getAssignments("COMP4990").isEmpty());
    }

    @Test
    public void completedFlagSurvivesRestart() {
        service.addCourse("Software Engineering", "COMP4220");
        Assignment a = service.addAssignment("COMP4220", "Quiz prep", DUE_1, 2);

        service.markCompleted(a.getId(), true);
        assertTrue(newService().getAssignments(null).get(0).isCompleted());

        service.markCompleted(a.getId(), false);
        assertFalse(newService().getAssignments(null).get(0).isCompleted());
    }

    @Test
    public void renamingCourseCodeMovesItsAssignmentsInTheFile() {
        service.addCourse("Software Engineering", "COMP4220");
        service.addAssignment("COMP4220", "Project proposal", DUE_1, 4);

        service.updateCourse("COMP4220", "Software Engineering", "SE4220");

        PlannerService reopened = newService();
        List<Course> courses = reopened.getCourses();
        assertEquals(1, courses.size());
        assertEquals("SE4220", courses.get(0).getCode());
        assertEquals(1, reopened.getAssignments("SE4220").size());
        assertTrue(reopened.getAssignments("COMP4220").isEmpty());
    }

    @Test
    public void rejectedInputDoesNotChangeTheFile() {
        service.addCourse("Software Engineering", "COMP4220");
        Assignment a = service.addAssignment("COMP4220", "Project proposal", DUE_1, 4);
        try {
            service.updateAssignment(a.getId(), "COMP4220", "", DUE_2, 4);
        } catch (RuntimeException expected) {
            // validation message checked in the unit tests
        }
        Assignment back = newService().getAssignments(null).get(0);
        assertEquals("Project proposal", back.getTitle());
        assertEquals(DUE_1, back.getDueDate());
    }

    @Test
    public void deletingACourseRemovesItsAssignmentsFromTheFile() {
        service.addCourse("Software Engineering", "COMP4220");
        service.addCourse("Capstone", "COMP4990");
        service.addAssignment("COMP4220", "Project proposal", DUE_1, 4);
        service.addAssignment("COMP4220", "Sprint log", DUE_2, 3);
        service.addAssignment("COMP4990", "Report draft", DUE_3, 6);
        service.deleteCourse("COMP4220");
        PlannerService reopened = newService();
        assertEquals(1, reopened.getCourses().size());
        assertEquals("COMP4990", reopened.getCourses().get(0).getCode());
        List<Assignment> all = reopened.getAssignments(null);
        assertEquals(1, all.size());
        assertEquals("Report draft", all.get(0).getTitle());
        assertTrue(reopened.getAssignments("COMP4220").isEmpty());
    }
}
