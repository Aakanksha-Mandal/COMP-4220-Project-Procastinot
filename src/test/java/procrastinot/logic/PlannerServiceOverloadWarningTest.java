package procrastinot.logic;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;
import org.junit.Before;
import org.junit.Test;
import procrastinot.model.Assignment;
import procrastinot.storage.InMemoryRepository;

// Tests for S16: would saving this assignment put its day above the daily limit?
// Today is fixed to Monday Nov 30, 2026 and the limit is 8 hours unless a test changes it.
public class PlannerServiceOverloadWarningTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 11, 30);
    private static final LocalDate DAY = TODAY.plusDays(2);
    private static final double DELTA = 0.0001;

    private PlannerService service;

    private static Clock clockOn(LocalDate day) {
        ZoneId zone = ZoneId.of("UTC");
        return Clock.fixed(day.atStartOfDay(zone).toInstant(), zone);
    }

    @Before
    public void setUp() {
        service = new PlannerService(new InMemoryRepository(), clockOn(TODAY));
        service.addCourse("Software Engineering", "COMP4220");
        service.addCourse("Databases", "COMP3150");
    }

    /** Checks a new assignment on the given day. */
    private Optional<OverloadWarning> checkNew(LocalDate day, double hours) {
        return service.checkOverload(null, "COMP4220", "New work", day, hours);
    }

    private void assertInvalid(String editingId, String course, String title, LocalDate day, double hours) {
        int before = service.getAssignments(null).size();
        try {
            service.checkOverload(editingId, course, title, day, hours);
            fail("Expected a ValidationException");
        } catch (ValidationException expected) {
            // same rules as a save
        }
        assertEquals(before, service.getAssignments(null).size());
    }

    // New assignments

    @Test
    public void aNewAssignmentThatPassesTheLimitGivesAWarning() {
        service.addAssignment("COMP4220", "Essay", DAY, 5);
        OverloadWarning warning = checkNew(DAY, 4).get();
        assertEquals(DAY, warning.day());
        assertEquals(9.0, warning.hoursAfter(), DELTA);
        assertEquals(8.0, warning.limit(), DELTA);
        assertEquals(1.0, warning.hoursOver(), DELTA);
    }

    @Test
    public void landingExactlyOnTheLimitIsFine() {
        service.addAssignment("COMP4220", "Essay", DAY, 5);
        assertFalse(checkNew(DAY, 3).isPresent());
    }

    @Test
    public void stayingBelowTheLimitIsFine() {
        service.addAssignment("COMP4220", "Essay", DAY, 5);
        assertFalse(checkNew(DAY, 1.5).isPresent());
    }

    @Test
    public void oneBigAssignmentOnAnEmptyDayCanBeEnough() {
        OverloadWarning warning = checkNew(DAY, 9).get();
        assertEquals(9.0, warning.hoursAfter(), DELTA);
    }

    @Test
    public void hoursFromEveryCourseAreCounted() {
        service.addAssignment("COMP4220", "Essay", DAY, 4);
        service.addAssignment("COMP3150", "Quiz", DAY, 3);
        assertEquals(9.0, checkNew(DAY, 2).get().hoursAfter(), DELTA);
    }

    @Test
    public void otherDaysAreNotCounted() {
        service.addAssignment("COMP4220", "Essay", DAY.plusDays(1), 7);
        assertFalse(checkNew(DAY, 5).isPresent());
    }

    @Test
    public void completedAssignmentsAreNotCounted() {
        service.addAssignment("COMP4220", "Open", DAY, 5);
        Assignment done = service.addAssignment("COMP4220", "Done", DAY, 6);
        service.markCompleted(done.getId(), true);
        assertFalse(checkNew(DAY, 3).isPresent());
    }

    @Test
    public void aDayThatIsAlreadyOverloadedWarnsAgain() {
        service.addAssignment("COMP4220", "Big", DAY, 9);
        assertEquals(10.0, checkNew(DAY, 1).get().hoursAfter(), DELTA);
    }

    @Test
    public void theWarningFollowsTheChangedLimit() {
        service.addAssignment("COMP4220", "Essay", DAY, 3);
        service.setDailyLimit(5);
        OverloadWarning warning = checkNew(DAY, 3).get();
        assertEquals(5.0, warning.limit(), DELTA);
        assertEquals(6.0, warning.hoursAfter(), DELTA);
        service.setDailyLimit(6);
        assertFalse(checkNew(DAY, 3).isPresent());
    }

    @Test
    public void todayCanBeWarnedAbout() {
        assertTrue(checkNew(TODAY, 9).isPresent());
    }

    @Test
    public void aDayBeyondTheFourteenDayViewIsStillChecked() {
        assertTrue(checkNew(TODAY.plusDays(40), 9).isPresent());
    }

    @Test
    public void aDayThatHasPassedIsNotWarnedAbout() {
        assertFalse(checkNew(TODAY.minusDays(1), 20).isPresent());
    }

    @Test
    public void courseCodeIsMatchedIgnoringCase() {
        assertTrue(service.checkOverload(null, "comp4220", "Work", DAY, 9).isPresent());
    }

    @Test
    public void checkingDoesNotStoreAnything() {
        service.addAssignment("COMP4220", "Essay", DAY, 5);
        checkNew(DAY, 4);
        assertEquals(1, service.getAssignments(null).size());
        assertEquals(5.0, service.workloadByDay(14).get(DAY), DELTA);
    }

    // Editing an assignment

    @Test
    public void raisingHoursPastTheLimitWarns() {
        Assignment a = service.addAssignment("COMP4220", "A", DAY, 5);
        service.addAssignment("COMP4220", "B", DAY, 2);
        OverloadWarning warning = service.checkOverload(a.getId(), "COMP4220", "A", DAY, 7).get();
        assertEquals(9.0, warning.hoursAfter(), DELTA);
    }

    @Test
    public void theOldVersionIsNotCountedTwice() {
        Assignment a = service.addAssignment("COMP4220", "A", DAY, 5);
        service.addAssignment("COMP4220", "B", DAY, 3);
        assertFalse(service.checkOverload(a.getId(), "COMP4220", "A", DAY, 5).isPresent());
        assertEquals(8.5, service.checkOverload(a.getId(), "COMP4220", "A", DAY, 5.5).get().hoursAfter(), DELTA);
    }

    @Test
    public void savingAnOverloadedDayWithTheSameHoursDoesNotAskAgain() {
        Assignment a = service.addAssignment("COMP4220", "A", DAY, 6);
        service.addAssignment("COMP4220", "B", DAY, 5);
        assertFalse(service.checkOverload(a.getId(), "COMP4220", "A renamed", DAY, 6).isPresent());
    }

    @Test
    public void loweringHoursOnAnOverloadedDayDoesNotAsk() {
        Assignment a = service.addAssignment("COMP4220", "A", DAY, 6);
        service.addAssignment("COMP4220", "B", DAY, 5);
        assertFalse(service.checkOverload(a.getId(), "COMP4220", "A", DAY, 5).isPresent());
    }

    @Test
    public void movingOntoAFullDayWarns() {
        Assignment a = service.addAssignment("COMP4220", "A", DAY, 3);
        service.addAssignment("COMP4220", "B", DAY.plusDays(1), 8);
        OverloadWarning warning = service.checkOverload(a.getId(), "COMP4220", "A", DAY.plusDays(1), 3).get();
        assertEquals(DAY.plusDays(1), warning.day());
        assertEquals(11.0, warning.hoursAfter(), DELTA);
    }

    @Test
    public void movingToAQuietDayIsFine() {
        Assignment a = service.addAssignment("COMP4220", "A", DAY, 9);
        assertFalse(service.checkOverload(a.getId(), "COMP4220", "A", DAY.plusDays(1), 6).isPresent());
    }

    @Test
    public void editingACompletedAssignmentNeverWarns() {
        Assignment a = service.addAssignment("COMP4220", "A", DAY, 5);
        service.markCompleted(a.getId(), true);
        assertFalse(service.checkOverload(a.getId(), "COMP4220", "A", DAY, 20).isPresent());
    }

    // Bad input is rejected exactly like a save

    @Test
    public void aBlankTitleIsRejected() {
        assertInvalid(null, "COMP4220", "  ", DAY, 2);
    }

    @Test
    public void anUnknownCourseIsRejected() {
        assertInvalid(null, "NOPE99", "Work", DAY, 2);
    }

    @Test
    public void aMissingDueDateIsRejected() {
        assertInvalid(null, "COMP4220", "Work", null, 2);
    }

    @Test
    public void zeroHoursAreRejected() {
        assertInvalid(null, "COMP4220", "Work", DAY, 0);
    }

    @Test
    public void tooManyHoursAreRejected() {
        assertInvalid(null, "COMP4220", "Work", DAY, 101);
    }

    @Test
    public void anUnknownAssignmentIdIsRejected() {
        assertInvalid("no-such-id", "COMP4220", "Work", DAY, 2);
    }
}
