package procrastinot.logic;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import org.junit.Test;
import procrastinot.model.Assignment;
import procrastinot.storage.InMemoryRepository;

// Tests for S11: the "due this week" filter, always with a fixed "today".
public class WeekFilterTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 11, 20);

    private static Clock clockOn(LocalDate day) {
        ZoneId zone = ZoneId.of("UTC");
        return Clock.fixed(day.atStartOfDay(zone).toInstant(), zone);
    }

    private static Assignment due(String title, LocalDate day) {
        return new Assignment("id-" + title, "COMP4220", title, day, 2);
    }

    private static Assignment completedDue(String title, LocalDate day) {
        Assignment a = due(title, day);
        a.setCompleted(true);
        return a;
    }

    private static List<String> titles(List<Assignment> list) {
        List<String> out = new ArrayList<>();
        for (Assignment a : list) {
            out.add(a.getTitle());
        }
        return out;
    }

    private final WeekFilter filter = new WeekFilter(clockOn(TODAY));

    @Test
    public void emptyListGivesAnEmptyListNotNull() {
        List<Assignment> result = filter.dueThisWeek(new ArrayList<>());
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void dueTodayIsShown() {
        assertEquals(List.of("Today"), titles(filter.dueThisWeek(List.of(due("Today", TODAY)))));
    }

    @Test
    public void dueOnDaySixIsShown() {
        assertEquals(List.of("Day6"), titles(filter.dueThisWeek(List.of(due("Day6", TODAY.plusDays(6))))));
    }

    @Test
    public void dueOnDaySevenIsNotShown() {
        assertTrue(filter.dueThisWeek(List.of(due("Day7", TODAY.plusDays(7)))).isEmpty());
    }

    @Test
    public void everyDayFromZeroToSixIsShownAndDaySevenOnwardsIsNot() {
        List<Assignment> all = new ArrayList<>();
        for (int day = 0; day <= 9; day++) {
            all.add(due("Day" + day, TODAY.plusDays(day)));
        }
        assertEquals(List.of("Day0", "Day1", "Day2", "Day3", "Day4", "Day5", "Day6"),
                titles(filter.dueThisWeek(all)));
    }

    @Test
    public void completedItemsAreNotShownEvenWhenDueThisWeek() {
        List<Assignment> all = List.of(completedDue("Done today", TODAY), completedDue("Done day 3", TODAY.plusDays(3)),
                completedDue("Done yesterday", TODAY.minusDays(1)));
        assertTrue(filter.dueThisWeek(all).isEmpty());
    }

    @Test
    public void overdueIncompleteItemsAreShown() {
        List<Assignment> all = List.of(due("Yesterday", TODAY.minusDays(1)), due("Long ago", TODAY.minusDays(30)));
        assertEquals(List.of("Yesterday", "Long ago"), titles(filter.dueThisWeek(all)));
    }

    @Test
    public void noMatchesGivesAnEmptyList() {
        List<Assignment> all = List.of(due("Far away", TODAY.plusDays(20)), completedDue("Finished", TODAY));
        assertTrue(filter.dueThisWeek(all).isEmpty());
    }

    @Test
    public void theClockChangesTheResult() {
        List<Assignment> all = List.of(due("Day7", TODAY.plusDays(7)), due("Today", TODAY));
        assertEquals(List.of("Today"), titles(filter.dueThisWeek(all)));

        // One day later: day 7 has moved to day 6 and is now shown, and "Today" is overdue but still shown.
        WeekFilter nextDay = new WeekFilter(clockOn(TODAY.plusDays(1)));
        assertEquals(List.of("Day7", "Today"), titles(nextDay.dueThisWeek(all)));

        // A week later: "Today" is still shown because it is overdue and not completed.
        WeekFilter nextWeek = new WeekFilter(clockOn(TODAY.plusDays(7)));
        assertEquals(List.of("Day7", "Today"), titles(nextWeek.dueThisWeek(all)));
    }

    @Test
    public void theGivenListIsNotChangedAndTheOrderIsKept() {
        List<Assignment> all = new ArrayList<>(List.of(due("C", TODAY.plusDays(5)), due("Far", TODAY.plusDays(40)),
                due("A", TODAY), due("B", TODAY.plusDays(2))));
        List<Assignment> result = filter.dueThisWeek(all);
        assertEquals(List.of("C", "A", "B"), titles(result));
        assertEquals(List.of("C", "Far", "A", "B"), titles(all));
    }

    // Through PlannerService, which is the only door the window uses.

    private PlannerService serviceOn(LocalDate day) {
        PlannerService service = new PlannerService(new InMemoryRepository(), clockOn(day));
        service.addCourse("Software Engineering", "COMP4220");
        service.addCourse("Databases", "COMP3150");
        return service;
    }

    @Test
    public void serviceMarksAnOverdueRowAsOverdueAndKeepsItInTheWeekList() {
        PlannerService service = serviceOn(TODAY);
        Assignment late = service.addAssignment("COMP4220", "Late essay", TODAY.minusDays(2), 3);
        Assignment soon = service.addAssignment("COMP4220", "Quiz", TODAY.plusDays(1), 1);

        List<Assignment> week = service.getDueThisWeek(null);

        assertEquals(List.of("Late essay", "Quiz"), titles(week));
        assertTrue(service.isOverdue(late));
        assertFalse(service.isOverdue(soon));
    }

    @Test
    public void serviceFiltersOneCourseOrAllCourses() {
        PlannerService service = serviceOn(TODAY);
        service.addAssignment("COMP4220", "SE quiz", TODAY.plusDays(2), 1);
        service.addAssignment("COMP3150", "ER diagram", TODAY.plusDays(3), 2);
        service.addAssignment("COMP3150", "Next month", TODAY.plusDays(30), 2);

        assertEquals(List.of("SE quiz"), titles(service.getDueThisWeek("COMP4220")));
        assertEquals(List.of("ER diagram"), titles(service.getDueThisWeek("comp3150")));
        assertEquals(2, service.getDueThisWeek(null).size());
    }

    @Test
    public void serviceUsesItsClockForToday() {
        InMemoryRepository repository = new InMemoryRepository();
        PlannerService today = new PlannerService(repository, clockOn(TODAY));
        today.addCourse("Software Engineering", "COMP4220");
        today.addAssignment("COMP4220", "Report", TODAY.plusDays(7), 4);
        assertTrue(today.getDueThisWeek(null).isEmpty());

        // The same data, read by a service whose clock is one day later.
        PlannerService tomorrow = new PlannerService(repository, clockOn(TODAY.plusDays(1)));
        assertEquals(List.of("Report"), titles(tomorrow.getDueThisWeek(null)));
    }

    @Test
    public void serviceGivesAnEmptyListWhenNothingMatches() {
        PlannerService service = serviceOn(TODAY);
        service.addAssignment("COMP4220", "Far away", TODAY.plusDays(25), 2);
        assertTrue(service.getDueThisWeek("COMP4220").isEmpty());
    }
}
