package procrastinot.logic;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import procrastinot.model.Assignment;
import procrastinot.model.Priority;
import procrastinot.storage.InMemoryRepository;

// Tests for S15 support in PlannerService: today's date and the work due on one day.
public class PlannerServiceDayViewTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 11, 30);

    private PlannerService service;

    private static Clock clockOn(LocalDate day) {
        ZoneId zone = ZoneId.of("UTC");
        return Clock.fixed(day.atStartOfDay(zone).toInstant(), zone);
    }

    private static List<String> titles(List<Assignment> list) {
        List<String> result = new ArrayList<>();
        for (Assignment a : list) {
            result.add(a.getTitle());
        }
        return result;
    }

    @Before
    public void setUp() {
        service = new PlannerService(new InMemoryRepository(), clockOn(TODAY));
        service.addCourse("Software Engineering", "COMP4220");
        service.addCourse("Databases", "COMP3150");
    }

    @Test
    public void todayComesFromTheServiceClock() {
        assertEquals(TODAY, service.today());
        PlannerService other = new PlannerService(new InMemoryRepository(), clockOn(TODAY.plusDays(40)));
        assertEquals(TODAY.plusDays(40), other.today());
    }

    @Test
    public void nothingDueGivesAnEmptyList() {
        assertTrue(service.getDueOn(TODAY).isEmpty());
    }

    @Test
    public void onlyWorkDueOnThatDayIsReturned() {
        service.addAssignment("COMP4220", "Today", TODAY, 2);
        service.addAssignment("COMP4220", "Tomorrow", TODAY.plusDays(1), 2);
        service.addAssignment("COMP4220", "Yesterday", TODAY.minusDays(1), 2);
        assertEquals(Arrays.asList("Tomorrow"), titles(service.getDueOn(TODAY.plusDays(1))));
        assertEquals(Arrays.asList("Today"), titles(service.getDueOn(TODAY)));
    }

    @Test
    public void everyCourseIsIncluded() {
        service.addAssignment("COMP4220", "Essay", TODAY, 2);
        service.addAssignment("COMP3150", "Quiz", TODAY, 1);
        assertEquals(2, service.getDueOn(TODAY).size());
    }

    @Test
    public void completedWorkIsLeftOut() {
        service.addAssignment("COMP4220", "Open", TODAY, 2);
        Assignment done = service.addAssignment("COMP4220", "Done", TODAY, 2);
        service.markCompleted(done.getId(), true);
        assertEquals(Arrays.asList("Open"), titles(service.getDueOn(TODAY)));
    }

    @Test
    public void highPriorityComesFirstThenTitleIgnoringCase() {
        service.addAssignment("COMP4220", "banana", TODAY, 1, Priority.MEDIUM);
        service.addAssignment("COMP4220", "Cherry", TODAY, 1, Priority.HIGH);
        service.addAssignment("COMP4220", "apple", TODAY, 1, Priority.MEDIUM);
        service.addAssignment("COMP4220", "Zebra", TODAY, 1, Priority.LOW);
        service.addAssignment("COMP4220", "Aardvark", TODAY, 1, Priority.HIGH);
        assertEquals(Arrays.asList("Aardvark", "Cherry", "apple", "banana", "Zebra"),
                titles(service.getDueOn(TODAY)));
    }

    @Test
    public void aNullDayGivesAnEmptyList() {
        service.addAssignment("COMP4220", "Essay", TODAY, 2);
        assertTrue(service.getDueOn(null).isEmpty());
    }

    @Test
    public void askingDoesNotChangeTheStoredData() {
        service.addAssignment("COMP4220", "B", TODAY, 1, Priority.LOW);
        service.addAssignment("COMP4220", "A", TODAY, 1, Priority.HIGH);
        List<String> storedBefore = titles(service.getAssignments(null));
        service.getDueOn(TODAY);
        assertEquals(storedBefore, titles(service.getAssignments(null)));
    }
}
