package procrastinot.gui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import procrastinot.logic.PlannerService;
import procrastinot.model.Assignment;
import procrastinot.model.Course;
import procrastinot.storage.InMemoryRepository;

/** Tests the main window logic with no window. The service is a small fake, so these tests do not wait for S1 to S4. */
public class PlannerPresenterTest {

    private static class FakeService extends PlannerService {
        final List<Course> courses = new ArrayList<>();
        final List<Assignment> assignments = new ArrayList<>();

        FakeService() {
            super(new InMemoryRepository());
        }

        @Override
        public List<Course> getCourses() {
            return new ArrayList<>(courses);
        }

        @Override
        public List<Assignment> getAssignments(String courseCode) {
            List<Assignment> result = new ArrayList<>();
            for (Assignment a : assignments) {
                if (a.getCourseCode().equals(courseCode)) {
                    result.add(a);
                }
            }
            return result;
        }

        @Override
        public void deleteAssignment(String id) {
            assignments.removeIf(a -> a.getId().equals(id));
        }

        @Override
        public void deleteCourse(String code) {
            courses.removeIf(c -> c.getCode().equals(code));
            assignments.removeIf(a -> a.getCourseCode().equals(code));
        }

        @Override
        public Course updateCourse(String oldCode, String name, String newCode) {
            for (Course c : courses) {
                if (c.getCode().equals(oldCode)) {
                    c.setName(name);
                    c.setCode(newCode);
                    return c;
                }
            }
            throw new IllegalStateException("not found");
        }

        void addAssignment(String id, String code, String title) {
            assignments.add(new Assignment(id, code, title, LocalDate.of(2026, 11, 20), 2));
        }
    }

    private FakeService service;
    private PlannerPresenter presenter;

    @Before
    public void setUp() {
        service = new FakeService();
        presenter = new PlannerPresenter(service);
    }

    private void twoCoursesWithAssignments() {
        service.courses.add(new Course("Software Engineering", "COMP4220"));
        service.courses.add(new Course("Databases", "COMP3150"));
        service.addAssignment("a1", "COMP4220", "Sprint log");
        service.addAssignment("a2", "COMP4220", "Test plan");
        service.addAssignment("a3", "COMP4220", "Demo");
        service.addAssignment("a4", "COMP3150", "ER diagram");
    }

    @Test
    public void emptyPlannerGivesZeroRows() {
        assertEquals(0, presenter.getRows().size());
    }

    @Test
    public void courseWithThreeAssignmentsGivesThreeRows() {
        twoCoursesWithAssignments();
        presenter.selectCourse("COMP4220");
        assertEquals(3, presenter.getRows().size());
    }

    @Test
    public void selectingAnotherCourseChangesTheRows() {
        twoCoursesWithAssignments();
        presenter.selectCourse("COMP4220");
        assertEquals(3, presenter.getRows().size());
        presenter.selectCourse("COMP3150");
        List<Assignment> rows = presenter.getRows();
        assertEquals(1, rows.size());
        assertEquals("ER diagram", rows.get(0).getTitle());
    }

    @Test
    public void showAllListsEveryCoursesAssignments() {
        twoCoursesWithAssignments();
        presenter.selectCourse("COMP3150");
        presenter.showAll();
        assertNull(presenter.getSelectedCode());
        assertEquals(4, presenter.getRows().size());
    }

    @Test
    public void deletingAnAssignmentRemovesItsRow() {
        twoCoursesWithAssignments();
        presenter.selectCourse("COMP4220");
        presenter.deleteAssignment("a2");
        assertEquals(2, presenter.getRows().size());
    }

    @Test
    public void deletingTheSelectedCourseClearsTheSelection() {
        twoCoursesWithAssignments();
        presenter.selectCourse("COMP3150");
        presenter.deleteCourse("COMP3150");
        assertNull(presenter.getSelectedCode());
        assertEquals(3, presenter.getRows().size());
    }

    @Test
    public void editingTheSelectedCoursesCodeKeepsItSelected() {
        twoCoursesWithAssignments();
        presenter.selectCourse("COMP3150");
        presenter.updateCourse("COMP3150", "Databases", "COMP3151");
        assertEquals("COMP3151", presenter.getSelectedCode());
    }

    @Test
    public void emptyStateExplainsHowToAddACourse() {
        String message = presenter.emptyMessage(presenter.getRows());
        assertNotNull(message);
        assertTrue(message.contains("Add course"));
    }

    @Test
    public void courseWithNoAssignmentsGetsItsOwnMessage() {
        service.courses.add(new Course("Databases", "COMP3150"));
        presenter.selectCourse("COMP3150");
        String message = presenter.emptyMessage(presenter.getRows());
        assertTrue(message.contains("COMP3150"));
        assertTrue(message.contains("Add assignment"));
    }

    @Test
    public void noMessageWhenThereAreRows() {
        twoCoursesWithAssignments();
        assertNull(presenter.emptyMessage(presenter.getRows()));
    }
}
