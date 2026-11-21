package procrastinot.logic;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import procrastinot.model.Assignment;
import procrastinot.model.Course;
import procrastinot.model.Priority;
import procrastinot.storage.InMemoryRepository;

/** Tests for S9 through PlannerService, the only door the GUI uses. */
public class AssignmentSortServiceTest {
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

    private List<String> titles(List<Assignment> list) {
        List<String> result = new ArrayList<>();
        for (Assignment a : list) {
            result.add(a.getTitle());
        }
        return result;
    }

    @Test
    public void oneCourseIsSortedByDueDate() {
        service.addAssignment("COMP4220", "later", LocalDate.of(2026, 11, 25), 1);
        service.addAssignment("COMP4220", "sooner", LocalDate.of(2026, 11, 21), 1);
        assertEquals(Arrays.asList("sooner", "later"),
                titles(service.getAssignments("COMP4220", SortOption.DUE_DATE)));
    }

    @Test
    public void oneCourseIsSortedByPriority() {
        Assignment low = new Assignment("1", "COMP4220", "low", LocalDate.of(2026, 11, 21), 1);
        low.setPriority(Priority.LOW);
        Assignment high = new Assignment("2", "COMP4220", "high", LocalDate.of(2026, 11, 25), 1);
        high.setPriority(Priority.HIGH);
        repository.save(repository.loadCourses(), new ArrayList<>(Arrays.asList(low, high)));
        assertEquals(Arrays.asList("high", "low"),
                titles(service.getAssignments("COMP4220", SortOption.PRIORITY)));
    }

    @Test
    public void nullCourseCodeSortsEveryCourseByCourseName() {
        service.addAssignment("COMP4220", "se", LocalDate.of(2026, 11, 21), 1);
        service.addAssignment("COMP4990", "cap", LocalDate.of(2026, 11, 25), 1);
        assertEquals(Arrays.asList("cap", "se"), titles(service.getAssignments(null, SortOption.COURSE)));
    }

    @Test
    public void unknownCourseGivesAnEmptyList() {
        assertTrue(service.getAssignments("NOPE1", SortOption.DUE_DATE).isEmpty());
    }

    @Test
    public void sortingDoesNotChangeWhatIsStored() {
        service.addAssignment("COMP4220", "later", LocalDate.of(2026, 11, 25), 1);
        service.addAssignment("COMP4220", "sooner", LocalDate.of(2026, 11, 21), 1);
        service.getAssignments("COMP4220", SortOption.DUE_DATE);
        assertEquals(Arrays.asList("later", "sooner"), titles(repository.loadAssignments()));
    }
}
