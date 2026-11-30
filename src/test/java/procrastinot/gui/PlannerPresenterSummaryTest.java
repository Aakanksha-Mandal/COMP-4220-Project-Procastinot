package procrastinot.gui;

import static org.junit.Assert.assertEquals;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import org.junit.Before;
import org.junit.Test;
import procrastinot.logic.PlannerService;
import procrastinot.model.Assignment;
import procrastinot.storage.InMemoryRepository;

/** The three numbers on the summary cards: overdue, due this week, overloaded days. */
public class PlannerPresenterSummaryTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 11, 30);

    private PlannerService service;
    private PlannerPresenter presenter;

    @Before
    public void setUp() {
        service = new PlannerService(new InMemoryRepository(),
                Clock.fixed(TODAY.atStartOfDay(ZoneId.of("UTC")).toInstant(), ZoneId.of("UTC")));
        service.addCourse("Software Engineering", "COMP4220");
        service.addCourse("Databases", "COMP3150");
        presenter = new PlannerPresenter(service);
    }

    private Assignment add(String course, String title, int daysFromToday, double hours) {
        return service.addAssignment(course, title, TODAY.plusDays(daysFromToday), hours);
    }

    @Test
    public void everythingIsZeroWhenThereAreNoAssignments() {
        PlannerPresenter.Summary summary = presenter.getSummary();
        assertEquals(0, summary.overdue());
        assertEquals(0, summary.dueThisWeek());
        assertEquals(0, summary.overloadedDays());
    }

    @Test
    public void overdueCountsIncompleteAssignmentsDueBeforeToday() {
        add("COMP4220", "Late", -2, 1);
        add("COMP3150", "Later", -10, 1);
        add("COMP4220", "Today", 0, 1);
        assertEquals(2, presenter.getSummary().overdue());
    }

    @Test
    public void aCompletedAssignmentIsNeverOverdue() {
        Assignment done = add("COMP4220", "Finished late", -3, 1);
        service.markCompleted(done.getId(), true);
        assertEquals(0, presenter.getSummary().overdue());
    }

    @Test
    public void dueThisWeekCountsTodayThroughDaySixAndLeavesOutTheOverdueOnes() {
        add("COMP4220", "Overdue", -1, 1);
        add("COMP4220", "Today", 0, 1);
        add("COMP3150", "Day six", 6, 1);
        add("COMP3150", "Day seven", 7, 1);
        add("COMP3150", "Next month", 30, 1);
        assertEquals(2, presenter.getSummary().dueThisWeek());
        assertEquals(1, presenter.getSummary().overdue());
    }

    @Test
    public void aCompletedAssignmentIsNotDueThisWeek() {
        Assignment done = add("COMP4220", "Finished", 2, 1);
        service.markCompleted(done.getId(), true);
        assertEquals(0, presenter.getSummary().dueThisWeek());
    }

    @Test
    public void overloadedDaysCountsDaysAboveTheLimitInTheNextFourteenDays() {
        add("COMP4220", "Big", 3, 5);
        add("COMP3150", "Bigger", 3, 4);      // 9 hours on one day: above the limit of 8
        add("COMP4220", "Exactly", 5, 8);     // exactly at the limit is fine
        add("COMP3150", "Far", 40, 20);       // outside the next 14 days
        assertEquals(1, presenter.getSummary().overloadedDays());
    }

    @Test
    public void theCountsUseEveryCourseWhateverIsSelected() {
        add("COMP4220", "SE late", -1, 1);
        add("COMP3150", "DB late", -1, 1);
        presenter.selectCourse("COMP4220");
        assertEquals(2, presenter.getSummary().overdue());
    }

    @Test
    public void theCountsFollowTheDailyLimit() {
        add("COMP4220", "Six hours", 2, 6);
        assertEquals(0, presenter.getSummary().overloadedDays());
        service.setDailyLimit(5);
        assertEquals(1, presenter.getSummary().overloadedDays());
    }
}
