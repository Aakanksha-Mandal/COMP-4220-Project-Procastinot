package procrastinot.logic;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import org.junit.Test;
import procrastinot.model.Assignment;
import procrastinot.storage.InMemoryRepository;

// Tests for S10: deciding whether an assignment is overdue, with a fixed "today".
public class OverdueCheckerTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 11, 20);

    private static Clock clockOn(LocalDate day) {
        ZoneId zone = ZoneId.of("UTC");
        return Clock.fixed(day.atStartOfDay(zone).toInstant(), zone);
    }

    private static Assignment dueOn(LocalDate day) {
        return new Assignment("a1", "COMP4220", "Essay", day, 2);
    }

    private static Assignment completedDueOn(LocalDate day) {
        Assignment a = dueOn(day);
        a.setCompleted(true);
        return a;
    }

    private final OverdueChecker checker = new OverdueChecker(clockOn(TODAY));

    @Test
    public void dueYesterdayAndNotCompletedIsOverdue() {
        assertTrue(checker.isOverdue(dueOn(TODAY.minusDays(1))));
    }

    @Test
    public void dueTodayIsNotOverdue() {
        assertFalse(checker.isOverdue(dueOn(TODAY)));
    }

    @Test
    public void dueTomorrowIsNotOverdue() {
        assertFalse(checker.isOverdue(dueOn(TODAY.plusDays(1))));
    }

    @Test
    public void completedAndDueYesterdayIsNotOverdue() {
        assertFalse(checker.isOverdue(completedDueOn(TODAY.minusDays(1))));
    }

    @Test
    public void completedAndDueTodayIsNotOverdue() {
        assertFalse(checker.isOverdue(completedDueOn(TODAY)));
    }

    @Test
    public void completedAndDueTomorrowIsNotOverdue() {
        assertFalse(checker.isOverdue(completedDueOn(TODAY.plusDays(1))));
    }

    @Test
    public void dueTodayBecomesOverdueWhenTheClockMovesToTheNextDay() {
        OverdueChecker nextDay = new OverdueChecker(clockOn(TODAY.plusDays(1)));
        assertTrue(nextDay.isOverdue(dueOn(TODAY)));
    }

    @Test
    public void serviceSaysOverdueForAnAssignmentDueYesterday() {
        PlannerService service = new PlannerService(new InMemoryRepository(), clockOn(TODAY));
        service.addCourse("Software Engineering", "COMP4220");
        Assignment a = service.addAssignment("COMP4220", "Essay", TODAY.minusDays(1), 2);
        assertTrue(service.isOverdue(a));
    }

    @Test
    public void serviceSaysNotOverdueForAnAssignmentDueToday() {
        PlannerService service = new PlannerService(new InMemoryRepository(), clockOn(TODAY));
        service.addCourse("Software Engineering", "COMP4220");
        Assignment a = service.addAssignment("COMP4220", "Essay", TODAY, 2);
        assertFalse(service.isOverdue(a));
    }
}