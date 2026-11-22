package procrastinot;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import procrastinot.logic.PlannerService;
import procrastinot.logic.SortOption;
import procrastinot.model.Assignment;
import procrastinot.model.Priority;
import procrastinot.storage.JsonFileRepository;


// P-17: Feature 2 end to end.
public class F2IntegrationTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 11, 20);

    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    private Path file;
    private Clock clock;
    private PlannerService service;

    @Before
    public void setUp() {
        file = new File(folder.getRoot(), "data/procrastinot-data.json").toPath();
        ZoneId zone = ZoneId.of("UTC");
        clock = Clock.fixed(TODAY.atStartOfDay(zone).toInstant(), zone);
        service = newService();
    }

    /** A brand new service on the same file and the same "today", like reopening the app. */
    private PlannerService newService() {
        return new PlannerService(new JsonFileRepository(file), clock);
    }

    private static List<String> titles(List<Assignment> list) {
        List<String> result = new ArrayList<>();
        for (Assignment a : list) {
            result.add(a.getTitle());
        }
        return result;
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
    public void prioritiesSurviveARestart() {
        service.addCourse("Software Engineering", "COMP4220");
        service.addAssignment("COMP4220", "Urgent", TODAY.plusDays(1), 2, Priority.HIGH);
        service.addAssignment("COMP4220", "Normal", TODAY.plusDays(2), 2);
        Assignment later = service.addAssignment("COMP4220", "Later", TODAY.plusDays(3), 2, Priority.LOW);
        service.updateAssignment(later.getId(), "COMP4220", "Later", TODAY.plusDays(4), 2);

        List<Assignment> all = newService().getAssignments(null);

        assertEquals(Priority.HIGH, byTitle(all, "Urgent").getPriority());
        assertEquals(Priority.MEDIUM, byTitle(all, "Normal").getPriority());
        assertEquals(Priority.LOW, byTitle(all, "Later").getPriority());
    }

    @Test
    public void sprint2StyleFileWithoutPriorityLoadsAsMedium() throws IOException {
        Files.createDirectories(file.getParent());
        Files.writeString(file, "{\"courses\":[{\"name\":\"Software Engineering\",\"code\":\"COMP4220\"}],"
                + "\"assignments\":["
                + "{\"id\":\"old-1\",\"courseCode\":\"COMP4220\",\"title\":\"Old quiz\","
                + "\"dueDate\":\"2026-11-25\",\"estimatedHours\":2.0,\"completed\":false},"
                + "{\"id\":\"old-2\",\"courseCode\":\"COMP4220\",\"title\":\"Old essay\","
                + "\"dueDate\":\"2026-11-28\",\"estimatedHours\":3.0,\"completed\":true}]}",
                StandardCharsets.UTF_8);

        List<Assignment> all = newService().getAssignments(null);

        assertEquals(2, all.size());
        for (Assignment a : all) {
            assertEquals(Priority.MEDIUM, a.getPriority());
        }
    }

    @Test
    public void overdueAndDueThisWeekGiveTheExpectedRowsAfterARestart() {
        service.addCourse("Software Engineering", "COMP4220");
        service.addAssignment("COMP4220", "Late", TODAY.minusDays(2), 2);
        service.addAssignment("COMP4220", "Today", TODAY, 2);
        service.addAssignment("COMP4220", "Day six", TODAY.plusDays(6), 2);
        service.addAssignment("COMP4220", "Day seven", TODAY.plusDays(7), 2);
        Assignment done = service.addAssignment("COMP4220", "Done", TODAY.minusDays(1), 2);
        service.markCompleted(done.getId(), true);

        PlannerService reopened = newService();
        List<Assignment> week = reopened.getDueThisWeek(null);

        assertEquals(List.of("Late", "Today", "Day six"), titles(week));
        assertTrue(reopened.isOverdue(byTitle(week, "Late")));
        assertFalse(reopened.isOverdue(byTitle(week, "Today")));
        assertFalse(reopened.isOverdue(byTitle(reopened.getAssignments(null), "Done")));
    }

    @Test
    public void sortOptionsGiveTheExpectedOrderOnDataReadBack() {
        service.addCourse("Software Engineering", "COMP4220");
        service.addCourse("Capstone", "COMP4990");
        service.addAssignment("COMP4220", "A", TODAY.plusDays(1), 2, Priority.LOW);
        service.addAssignment("COMP4990", "B", TODAY.plusDays(2), 2, Priority.HIGH);
        service.addAssignment("COMP4220", "C", TODAY.plusDays(3), 2, Priority.MEDIUM);

        PlannerService reopened = newService();

        assertEquals(List.of("A", "B", "C"), titles(reopened.getAssignments(null, SortOption.DUE_DATE)));
        assertEquals(List.of("B", "C", "A"), titles(reopened.getAssignments(null, SortOption.PRIORITY)));
        // Capstone comes before Software Engineering; inside a course the stored order is kept.
        assertEquals(List.of("B", "A", "C"), titles(reopened.getAssignments(null, SortOption.COURSE)));
    }
}