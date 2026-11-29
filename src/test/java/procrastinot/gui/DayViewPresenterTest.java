package procrastinot.gui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import procrastinot.logic.PlannerService;
import procrastinot.logic.ValidationException;
import procrastinot.model.Assignment;
import procrastinot.model.Priority;
import procrastinot.storage.InMemoryRepository;

// Tests for S15: what the Day view shows, with no window. Today is fixed to Monday Nov 30, 2026.
public class DayViewPresenterTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 11, 30);
    private static final double DELTA = 0.0001;

    private PlannerService service;
    private DayViewPresenter presenter;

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
        presenter = new DayViewPresenter(service);
    }

    // The 14 rows

    @Test
    public void showsFourteenDaysStartingToday() {
        List<DayRow> rows = presenter.getRows();
        assertEquals(14, rows.size());
        assertEquals(TODAY, rows.get(0).day());
        assertEquals(TODAY.plusDays(13), rows.get(13).day());
    }

    @Test
    public void daysAreInDateOrder() {
        List<DayRow> rows = presenter.getRows();
        for (int i = 1; i < rows.size(); i++) {
            assertEquals(rows.get(i - 1).day().plusDays(1), rows.get(i).day());
        }
    }

    @Test
    public void onlyTheFirstRowIsToday() {
        List<DayRow> rows = presenter.getRows();
        assertTrue(rows.get(0).today());
        for (int i = 1; i < rows.size(); i++) {
            assertFalse(rows.get(i).today());
        }
    }

    @Test
    public void emptyPlannerShowsZeroHoursAndNothingOverloaded() {
        for (DayRow row : presenter.getRows()) {
            assertEquals(0.0, row.hours(), DELTA);
            assertFalse(row.overloaded());
        }
    }

    @Test
    public void hoursAreAddedUpOnEachDay() {
        service.addAssignment("COMP4220", "A", TODAY.plusDays(2), 3);
        service.addAssignment("COMP4220", "B", TODAY.plusDays(2), 2.5);
        service.addAssignment("COMP4220", "C", TODAY.plusDays(5), 1);
        List<DayRow> rows = presenter.getRows();
        assertEquals(5.5, rows.get(2).hours(), DELTA);
        assertEquals(1.0, rows.get(5).hours(), DELTA);
        assertEquals(0.0, rows.get(3).hours(), DELTA);
    }

    @Test
    public void overloadedDaysAreFlaggedAndTheOthersAreNot() {
        service.addAssignment("COMP4220", "Big", TODAY.plusDays(1), 9);
        service.addAssignment("COMP4220", "Exact", TODAY.plusDays(2), 8);
        List<DayRow> rows = presenter.getRows();
        assertTrue(rows.get(1).overloaded());
        assertFalse(rows.get(2).overloaded());
        assertFalse(rows.get(0).overloaded());
    }

    @Test
    public void everyRowCarriesTheCurrentLimit() {
        presenter.setLimit(5);
        for (DayRow row : presenter.getRows()) {
            assertEquals(5.0, row.limit(), DELTA);
        }
    }

    @Test
    public void workBeyondTheFourteenDaysIsNotShown() {
        service.addAssignment("COMP4220", "Far", TODAY.plusDays(14), 20);
        for (DayRow row : presenter.getRows()) {
            assertEquals(0.0, row.hours(), DELTA);
        }
    }

    @Test
    public void rowsAreReadFreshEveryTime() {
        assertEquals(0.0, presenter.getRows().get(1).hours(), DELTA);
        service.addAssignment("COMP4220", "New", TODAY.plusDays(1), 4);
        assertEquals(4.0, presenter.getRows().get(1).hours(), DELTA);
    }

    // The limit

    @Test
    public void limitStartsAtEight() {
        assertEquals(8.0, presenter.getLimit(), DELTA);
    }

    @Test
    public void changingTheLimitChangesWhichDaysAreOverloaded() {
        service.addAssignment("COMP4220", "Work", TODAY.plusDays(1), 6);
        assertFalse(presenter.getRows().get(1).overloaded());
        presenter.setLimit(5);
        assertTrue(presenter.getRows().get(1).overloaded());
        assertEquals(5.0, presenter.getLimit(), DELTA);
    }

    @Test
    public void aBadLimitIsRejectedAndTheOldOneKept() {
        try {
            presenter.setLimit(0);
            fail("Expected a ValidationException");
        } catch (ValidationException expected) {
            // the window shows the message
        }
        assertEquals(8.0, presenter.getLimit(), DELTA);
    }

    // The selected day

    @Test
    public void todayIsSelectedAtFirst() {
        assertEquals(TODAY, presenter.getSelectedDay());
    }

    @Test
    public void aDayInTheViewCanBeSelected() {
        presenter.selectDay(TODAY.plusDays(3));
        assertEquals(TODAY.plusDays(3), presenter.getSelectedDay());
    }

    @Test
    public void lastDayOfTheViewCanBeSelected() {
        presenter.selectDay(TODAY.plusDays(13));
        assertEquals(TODAY.plusDays(13), presenter.getSelectedDay());
    }

    @Test
    public void aDayOutsideTheViewIsIgnored() {
        presenter.selectDay(TODAY.plusDays(3));
        presenter.selectDay(TODAY.plusDays(14));
        assertEquals(TODAY.plusDays(3), presenter.getSelectedDay());
        presenter.selectDay(TODAY.minusDays(1));
        assertEquals(TODAY.plusDays(3), presenter.getSelectedDay());
    }

    @Test
    public void selectingNullGoesBackToToday() {
        presenter.selectDay(TODAY.plusDays(3));
        presenter.selectDay(null);
        assertEquals(TODAY, presenter.getSelectedDay());
    }

    @Test
    public void theSelectedDaysWorkIsListedWithHighPriorityFirst() {
        service.addAssignment("COMP4220", "Low one", TODAY.plusDays(2), 1, Priority.LOW);
        service.addAssignment("COMP4220", "High one", TODAY.plusDays(2), 1, Priority.HIGH);
        service.addAssignment("COMP4220", "Other day", TODAY.plusDays(3), 1);
        presenter.selectDay(TODAY.plusDays(2));
        assertEquals(Arrays.asList("High one", "Low one"), titles(presenter.getSelectedAssignments()));
    }

    @Test
    public void completedWorkIsNotListed() {
        service.addAssignment("COMP4220", "Open", TODAY, 1);
        Assignment done = service.addAssignment("COMP4220", "Done", TODAY, 1);
        service.markCompleted(done.getId(), true);
        assertEquals(Arrays.asList("Open"), titles(presenter.getSelectedAssignments()));
    }

    // Words

    @Test
    public void summaryWhenNoDayIsOverloaded() {
        assertEquals("No day in the next 14 is above the 8.0 h limit.", presenter.summaryText(presenter.getRows()));
    }

    @Test
    public void summaryForOneOverloadedDay() {
        service.addAssignment("COMP4220", "Big", TODAY.plusDays(1), 9);
        assertEquals("1 of the next 14 days is above the 8.0 h limit.", presenter.summaryText(presenter.getRows()));
    }

    @Test
    public void summaryForSeveralOverloadedDays() {
        service.addAssignment("COMP4220", "Big 1", TODAY.plusDays(1), 9);
        service.addAssignment("COMP4220", "Big 2", TODAY.plusDays(4), 10);
        assertEquals("2 of the next 14 days are above the 8.0 h limit.", presenter.summaryText(presenter.getRows()));
    }

    @Test
    public void summaryUsesTheCurrentLimit() {
        presenter.setLimit(6.5);
        assertEquals("No day in the next 14 is above the 6.5 h limit.", presenter.summaryText(presenter.getRows()));
    }

    @Test
    public void dateTextMarksToday() {
        List<DayRow> rows = presenter.getRows();
        assertEquals("2026-11-30 (today)", DayViewPresenter.dateText(rows.get(0)));
        assertEquals("2026-12-01", DayViewPresenter.dateText(rows.get(1)));
    }

    @Test
    public void weekdayTextIsThreeLetters() {
        assertEquals("Mon", DayViewPresenter.weekdayText(TODAY));
        assertEquals("Sun", DayViewPresenter.weekdayText(TODAY.plusDays(6)));
    }

    @Test
    public void hoursTextHasOneDecimalAndTheUnit() {
        assertEquals("6.5 h", DayViewPresenter.hoursText(6.5));
        assertEquals("8.0 h", DayViewPresenter.hoursText(8));
        assertEquals("2.3 h", DayViewPresenter.hoursText(2.25));
    }

    @Test
    public void statusTextSaysOkOrOverloaded() {
        assertEquals("OK", DayViewPresenter.statusText(new DayRow(TODAY, 8, 8, false, false)));
        assertEquals("OVERLOADED (2.0 h over)", DayViewPresenter.statusText(new DayRow(TODAY, 10, 8, true, false)));
    }

    @Test
    public void headingNamesTheSelectedDayAndItsHours() {
        service.addAssignment("COMP4220", "Quiz", TODAY, 2);
        assertEquals("Due on Mon, Nov 30: 2.0 h", presenter.detailHeading(presenter.getRows()));
    }

    @Test
    public void headingOfAnOverloadedDayGivesTheExcess() {
        service.addAssignment("COMP4220", "Big", TODAY.plusDays(1), 9.5);
        presenter.selectDay(TODAY.plusDays(1));
        assertEquals("Due on Tue, Dec 1: 9.5 h, 1.5 h over the 8.0 h limit", presenter.detailHeading(presenter.getRows()));
    }

    @Test
    public void emptyMessageNamesTheSelectedDay() {
        assertEquals("Nothing is due on Mon, Nov 30.", presenter.detailEmptyMessage(new ArrayList<>()));
    }

    @Test
    public void noEmptyMessageWhenSomethingIsDue() {
        service.addAssignment("COMP4220", "Quiz", TODAY, 2);
        assertNull(presenter.detailEmptyMessage(presenter.getSelectedAssignments()));
    }
}
