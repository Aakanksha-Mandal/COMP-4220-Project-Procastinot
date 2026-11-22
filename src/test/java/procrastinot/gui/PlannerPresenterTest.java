package procrastinot.gui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.Before;
import org.junit.Test;
import procrastinot.logic.PlannerService;
import procrastinot.logic.SortOption;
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

        // What the fake says about the Sprint 3 questions. The real answers come from S9, S10 and S11.
        SortOption lastSort;
        String lastWeekCode = "not called";
        final Set<String> dueThisWeekIds = new HashSet<>();
        final Set<String> overdueIds = new HashSet<>();

        @Override
        public List<Assignment> getAssignments(String courseCode) {
            List<Assignment> result = new ArrayList<>();
            for (Assignment a : assignments) {
                if (courseCode == null || a.getCourseCode().equals(courseCode)) {
                    result.add(a);
                }
            }
            return result;
        }

        /** Stands in for S9: due date keeps the order added, priority reverses it, course sorts by title. */
        @Override
        public List<Assignment> getAssignments(String courseCode, SortOption sort) {
            lastSort = sort;
            List<Assignment> result = getAssignments(courseCode);
            if (sort == SortOption.PRIORITY) {
                java.util.Collections.reverse(result);
            } else if (sort == SortOption.COURSE) {
                result.sort(java.util.Comparator.comparing(Assignment::getTitle));
            }
            return result;
        }

        /** Stands in for S11: the ids the test put in dueThisWeekIds, for the asked course. */
        @Override
        public List<Assignment> getDueThisWeek(String courseCode) {
            lastWeekCode = courseCode;
            List<Assignment> result = new ArrayList<>();
            for (Assignment a : getAssignments(courseCode)) {
                if (dueThisWeekIds.contains(a.getId())) {
                    result.add(a);
                }
            }
            return result;
        }

        /** Stands in for S10. */
        @Override
        public boolean isOverdue(Assignment assignment) {
            return overdueIds.contains(assignment.getId());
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

    // Sprint 3: sort, due this week, overdue (S12)

    @Test
    public void startsSortedByDueDateWithTheWeekFilterOff() {
        assertEquals(SortOption.DUE_DATE, presenter.getSortOption());
        assertFalse(presenter.isDueThisWeekOnly());
    }

    @Test
    public void theChosenSortOptionIsPassedToTheService() {
        twoCoursesWithAssignments();
        presenter.setSortOption(SortOption.PRIORITY);
        presenter.getRows();
        assertEquals(SortOption.PRIORITY, service.lastSort);
        presenter.setSortOption(SortOption.COURSE);
        presenter.getRows();
        assertEquals(SortOption.COURSE, service.lastSort);
    }

    @Test
    public void rowsComeInTheOrderTheServiceGivesThem() {
        twoCoursesWithAssignments();
        presenter.setSortOption(SortOption.DUE_DATE);
        assertEquals("Sprint log", presenter.getRows().get(0).getTitle());
        presenter.setSortOption(SortOption.PRIORITY);
        assertEquals("ER diagram", presenter.getRows().get(0).getTitle());
        presenter.setSortOption(SortOption.COURSE);
        assertEquals("Demo", presenter.getRows().get(0).getTitle());
    }

    @Test
    public void settingTheSortToNullGoesBackToDueDate() {
        presenter.setSortOption(SortOption.COURSE);
        presenter.setSortOption(null);
        assertEquals(SortOption.DUE_DATE, presenter.getSortOption());
    }

    @Test
    public void sortChoiceKeepsTheSelectedCourse() {
        twoCoursesWithAssignments();
        presenter.selectCourse("COMP4220");
        presenter.setSortOption(SortOption.PRIORITY);
        assertEquals(3, presenter.getRows().size());
        assertEquals("COMP4220", presenter.getSelectedCode());
    }

    @Test
    public void sortLabelsAreReadableWords() {
        assertEquals("Due date", PlannerPresenter.sortLabel(SortOption.DUE_DATE));
        assertEquals("Priority", PlannerPresenter.sortLabel(SortOption.PRIORITY));
        assertEquals("Course", PlannerPresenter.sortLabel(SortOption.COURSE));
    }

    @Test
    public void dueThisWeekKeepsOnlyTheRowsTheServiceListsAndTheSortOrder() {
        twoCoursesWithAssignments();
        service.dueThisWeekIds.add("a1");
        service.dueThisWeekIds.add("a4");
        presenter.setDueThisWeekOnly(true);

        List<Assignment> rows = presenter.getRows();
        assertEquals(2, rows.size());
        assertEquals("Sprint log", rows.get(0).getTitle());
        assertEquals("ER diagram", rows.get(1).getTitle());

        presenter.setSortOption(SortOption.PRIORITY); // the fake reverses the order for priority
        rows = presenter.getRows();
        assertEquals("ER diagram", rows.get(0).getTitle());
        assertEquals("Sprint log", rows.get(1).getTitle());
    }

    @Test
    public void turningDueThisWeekOffShowsEveryRowAgain() {
        twoCoursesWithAssignments();
        service.dueThisWeekIds.add("a1");
        presenter.setDueThisWeekOnly(true);
        assertEquals(1, presenter.getRows().size());
        presenter.setDueThisWeekOnly(false);
        assertEquals(4, presenter.getRows().size());
    }

    @Test
    public void dueThisWeekAsksTheServiceForTheSelectedCourseOrForAll() {
        twoCoursesWithAssignments();
        presenter.setDueThisWeekOnly(true);
        presenter.selectCourse("COMP3150");
        presenter.getRows();
        assertEquals("COMP3150", service.lastWeekCode);
        presenter.showAll();
        presenter.getRows();
        assertNull(service.lastWeekCode);
    }

    @Test
    public void weekFilterIsNotAskedWhileItIsOff() {
        twoCoursesWithAssignments();
        presenter.getRows();
        assertEquals("not called", service.lastWeekCode);
    }

    @Test
    public void noMatchesInTheWeekFilterGivesItsOwnEmptyMessage() {
        twoCoursesWithAssignments();
        presenter.setDueThisWeekOnly(true);
        List<Assignment> rows = presenter.getRows();
        assertTrue(rows.isEmpty());
        String message = presenter.emptyMessage(rows);
        assertNotNull(message);
        assertTrue(message.contains("Nothing is due this week"));
        assertTrue(message.contains("Due this week"));
    }

    @Test
    public void weekFilterEmptyMessageNamesTheSelectedCourse() {
        twoCoursesWithAssignments();
        presenter.selectCourse("COMP4220");
        presenter.setDueThisWeekOnly(true);
        assertTrue(presenter.emptyMessage(presenter.getRows()).contains("COMP4220"));
    }

    @Test
    public void noCoursesStillGetsTheAddCourseMessageWithTheWeekFilterOn() {
        presenter.setDueThisWeekOnly(true);
        assertTrue(presenter.emptyMessage(presenter.getRows()).contains("Add course"));
    }

    @Test
    public void noEmptyMessageWhenTheWeekFilterHasRows() {
        twoCoursesWithAssignments();
        service.dueThisWeekIds.add("a2");
        presenter.setDueThisWeekOnly(true);
        assertNull(presenter.emptyMessage(presenter.getRows()));
    }

    @Test
    public void overdueComesFromTheServiceAndNotFromThePresenter() {
        twoCoursesWithAssignments();
        service.overdueIds.add("a3");
        Assignment demo = service.assignments.get(2);
        Assignment quiz = service.assignments.get(0);
        assertTrue(presenter.isOverdue(demo));
        assertFalse(presenter.isOverdue(quiz));
    }

    @Test
    public void statusLineCountsOverdueRowsAndNamesTheWeekFilter() {
        twoCoursesWithAssignments();
        service.overdueIds.add("a1");
        service.overdueIds.add("a2");
        assertEquals("4 assignment(s) shown for all courses, 2 overdue", presenter.statusText(presenter.getRows()));

        service.dueThisWeekIds.add("a1");
        presenter.setDueThisWeekOnly(true);
        assertEquals("1 assignment(s) shown for all courses (due this week), 1 overdue",
                presenter.statusText(presenter.getRows()));
    }

    @Test
    public void statusLineHasNoOverdueWordWhenNothingIsOverdue() {
        twoCoursesWithAssignments();
        presenter.selectCourse("COMP4220");
        assertEquals("3 assignment(s) shown for COMP4220", presenter.statusText(presenter.getRows()));
    }
}
