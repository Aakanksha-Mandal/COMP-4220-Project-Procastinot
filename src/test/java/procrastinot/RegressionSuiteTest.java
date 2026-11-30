package procrastinot;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import procrastinot.logic.AssignmentSorter;
import procrastinot.logic.PlannerService;
import procrastinot.logic.SortOption;
import procrastinot.model.Assignment;
import procrastinot.model.Priority;
import procrastinot.storage.JsonFileRepository;
import procrastinot.storage.StorageException;

// S20: regression suite. F1 and F2 end to end are in F1IntegrationTest and F2IntegrationTest.
// This class adds F3 end to end, one combined F1 to F3 flow, and the two earlier bugs (P-19, P-21).
public class RegressionSuiteTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 11, 29);
    private static final double DELTA = 0.001;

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
        throw new AssertionError("No assignment called " + title);
    }

    @Test
    public void workloadAndOverloadedDaysAfterARestart() {
        service.addCourse("Software Engineering", "COMP4220");
        service.addAssignment("COMP4220", "Essay", TODAY.plusDays(1), 5);
        service.addAssignment("COMP4220", "Lab", TODAY.plusDays(1), 4);
        service.addAssignment("COMP4220", "Quiz", TODAY.plusDays(2), 8);
        Assignment done = service.addAssignment("COMP4220", "Old report", TODAY.plusDays(3), 10);
        service.markCompleted(done.getId(), true);

        PlannerService reopened = newService();
        Map<LocalDate, Double> hours = reopened.workloadByDay(14);
        assertEquals(14, hours.size());
        assertEquals(0.0, hours.get(TODAY), DELTA);
        assertEquals(9.0, hours.get(TODAY.plusDays(1)), DELTA);
        assertEquals(8.0, hours.get(TODAY.plusDays(2)), DELTA);
        assertEquals(0.0, hours.get(TODAY.plusDays(3)), DELTA);
        assertEquals(Arrays.asList(TODAY.plusDays(1)), reopened.findOverloadedDays(14));
    }

    @Test
    public void lowerDailyLimitFlagsMoreDaysAndStartsAtEightAgainAfterARestart() {
        service.addCourse("Software Engineering", "COMP4220");
        service.addAssignment("COMP4220", "Essay", TODAY.plusDays(1), 9);
        service.addAssignment("COMP4220", "Quiz", TODAY.plusDays(2), 8);

        service.setDailyLimit(7.5);
        assertEquals(Arrays.asList(TODAY.plusDays(1), TODAY.plusDays(2)), service.findOverloadedDays(14));

        // The limit is only kept while the app is open.
        PlannerService reopened = newService();
        assertEquals(8.0, reopened.getDailyLimit(), DELTA);
        assertEquals(Arrays.asList(TODAY.plusDays(1)), reopened.findOverloadedDays(14));
    }

    // Combined F1 to F3 flow

    @Test
    public void addSortOverdueWorkloadAndConflictsTogetherAfterARestart() {
        service.addCourse("Software Engineering", "COMP4220");
        service.addCourse("Databases", "COMP3150");
        service.addAssignment("COMP3150", "Late report", TODAY.minusDays(1), 3, Priority.HIGH);
        service.addAssignment("COMP4220", "Essay", TODAY.plusDays(1), 6, Priority.LOW);
        Assignment lab = service.addAssignment("COMP4220", "Lab", TODAY.plusDays(1), 3, Priority.MEDIUM);
        service.addAssignment("COMP3150", "Quiz", TODAY.plusDays(2), 2, Priority.HIGH);

        PlannerService reopened = newService();

        // Sort
        assertEquals(Arrays.asList("Late report", "Lab", "Essay", "Quiz"),
                titles(reopened.getAssignments(null, SortOption.DUE_DATE)));
        assertEquals(Arrays.asList("Late report", "Quiz", "Lab", "Essay"),
                titles(reopened.getAssignments(null, SortOption.PRIORITY)));
        assertEquals(Arrays.asList("Late report", "Quiz", "Essay", "Lab"),
                titles(reopened.getAssignments(null, SortOption.COURSE)));

        // Overdue and due this week
        List<Assignment> all = reopened.getAssignments(null);
        assertTrue(reopened.isOverdue(byTitle(all, "Late report")));
        assertFalse(reopened.isOverdue(byTitle(all, "Essay")));
        assertEquals(4, reopened.getDueThisWeek(null).size());

        // Workload and conflicts
        Map<LocalDate, Double> hours = reopened.workloadByDay(14);
        assertEquals(0.0, hours.get(TODAY), DELTA);
        assertEquals(9.0, hours.get(TODAY.plusDays(1)), DELTA);
        assertEquals(2.0, hours.get(TODAY.plusDays(2)), DELTA);
        assertEquals(Arrays.asList(TODAY.plusDays(1)), reopened.findOverloadedDays(14));

        // Completing the lab clears the overload, and that is still true after another restart.
        reopened.markCompleted(lab.getId(), true);
        PlannerService again = newService();
        assertEquals(6.0, again.workloadByDay(14).get(TODAY.plusDays(1)), DELTA);
        assertTrue(again.findOverloadedDays(14).isEmpty());
    }

    // Earlier bugs: each of these failed before its fix

    @Test
    public void bugP19FileWithOnlyNullGivesAClearErrorAndIsLeftAsItWas() throws IOException {
        Files.createDirectories(file.getParent());
        Files.write(file, "null".getBytes(StandardCharsets.UTF_8));
        try {
            newService().getCourses();
            fail("Expected a StorageException");
        } catch (StorageException e) {
            assertTrue(e.getMessage().contains("procrastinot-data.json"));
        }
        assertEquals("null", new String(Files.readAllBytes(file), StandardCharsets.UTF_8));
    }

    @Test
    public void bugP21SortByCourseWithNoNameMapFallsBackToCodes() {
        List<Assignment> list = new ArrayList<>(Arrays.asList(
                new Assignment("a1", "MATH1250", "Proof", TODAY, 1),
                new Assignment("a2", "COMP4220", "Essay", TODAY, 1)));
        List<Assignment> sorted = new AssignmentSorter().sort(list, SortOption.COURSE, null);
        assertEquals(Arrays.asList("Essay", "Proof"), titles(sorted));
    }
}