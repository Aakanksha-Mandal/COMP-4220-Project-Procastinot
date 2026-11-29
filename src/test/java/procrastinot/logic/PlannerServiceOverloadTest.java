package procrastinot.logic;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.Collections;
import org.junit.Before;
import org.junit.Test;
import procrastinot.model.Assignment;
import procrastinot.storage.InMemoryRepository;

// Tests for S14 through PlannerService: the daily limit and the list of overloaded days.
public class PlannerServiceOverloadTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 11, 30);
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

    private void assertLimitRejected(double hours) {
        double before = service.getDailyLimit();
        try {
            service.setDailyLimit(hours);
            fail("Expected a ValidationException for " + hours);
        } catch (ValidationException expected) {
            assertTrue(expected.getMessage().contains("24"));
        }
        assertEquals(before, service.getDailyLimit(), DELTA);
    }

    // The daily limit

    @Test
    public void limitStartsAtEightHours() {
        assertEquals(8.0, service.getDailyLimit(), DELTA);
    }

    @Test
    public void limitCanBeChanged() {
        service.setDailyLimit(6.5);
        assertEquals(6.5, service.getDailyLimit(), DELTA);
    }

    @Test
    public void limitOf24IsAllowed() {
        service.setDailyLimit(24);
        assertEquals(24.0, service.getDailyLimit(), DELTA);
    }

    @Test
    public void aSmallLimitAboveZeroIsAllowed() {
        service.setDailyLimit(0.5);
        assertEquals(0.5, service.getDailyLimit(), DELTA);
    }

    @Test
    public void limitOfZeroIsRejected() {
        assertLimitRejected(0);
    }

    @Test
    public void negativeLimitIsRejected() {
        assertLimitRejected(-3);
    }

    @Test
    public void limitAbove24IsRejected() {
        assertLimitRejected(24.5);
    }

    @Test
    public void notANumberLimitIsRejected() {
        assertLimitRejected(Double.NaN);
    }

    @Test
    public void infiniteLimitIsRejected() {
        assertLimitRejected(Double.POSITIVE_INFINITY);
    }

    @Test
    public void aRejectedLimitKeepsAChangedLimit() {
        service.setDailyLimit(5);
        assertLimitRejected(30);
        assertEquals(5.0, service.getDailyLimit(), DELTA);
    }

    @Test
    public void eachServiceHasItsOwnLimit() {
        service.setDailyLimit(3);
        PlannerService other = new PlannerService(new InMemoryRepository(), clockOn(TODAY));
        assertEquals(8.0, other.getDailyLimit(), DELTA);
    }

    // Overloaded days

    @Test
    public void nothingPlannedMeansNoOverloadedDays() {
        assertTrue(service.findOverloadedDays(14).isEmpty());
    }

    @Test
    public void aDayAboveTheLimitIsFound() {
        service.addAssignment("COMP4220", "Project", TODAY.plusDays(2), 9);
        assertEquals(Arrays.asList(TODAY.plusDays(2)), service.findOverloadedDays(14));
    }

    @Test
    public void aDayExactlyAtTheLimitIsNotFound() {
        service.addAssignment("COMP4220", "Project", TODAY.plusDays(2), 8);
        assertTrue(service.findOverloadedDays(14).isEmpty());
    }

    @Test
    public void hoursOfSeveralAssignmentsAndCoursesAreAddedUp() {
        LocalDate day = TODAY.plusDays(3);
        service.addAssignment("COMP4220", "Essay", day, 4);
        service.addAssignment("COMP3150", "Quiz", day, 3);
        assertTrue(service.findOverloadedDays(14).isEmpty());
        service.addAssignment("COMP3150", "Lab", day, 1.5);
        assertEquals(Arrays.asList(day), service.findOverloadedDays(14));
    }

    @Test
    public void completedAssignmentsDoNotCount() {
        LocalDate day = TODAY.plusDays(1);
        service.addAssignment("COMP4220", "Essay", day, 5);
        Assignment big = service.addAssignment("COMP4220", "Big lab", day, 6);
        assertEquals(Arrays.asList(day), service.findOverloadedDays(14));
        service.markCompleted(big.getId(), true);
        assertTrue(service.findOverloadedDays(14).isEmpty());
    }

    @Test
    public void overdueWorkIsNotPartOfAnyFutureDay() {
        service.addAssignment("COMP4220", "Late", TODAY.minusDays(1), 20);
        assertTrue(service.findOverloadedDays(14).isEmpty());
    }

    @Test
    public void todayCanBeOverloaded() {
        service.addAssignment("COMP4220", "Due now", TODAY, 10);
        assertEquals(Arrays.asList(TODAY), service.findOverloadedDays(14));
    }

    @Test
    public void onlyTheAskedNumberOfDaysIsChecked() {
        service.addAssignment("COMP4220", "Day 13", TODAY.plusDays(13), 10);
        service.addAssignment("COMP4220", "Day 14", TODAY.plusDays(14), 10);
        assertEquals(Arrays.asList(TODAY.plusDays(13)), service.findOverloadedDays(14));
        assertEquals(Arrays.asList(TODAY.plusDays(13), TODAY.plusDays(14)), service.findOverloadedDays(15));
        assertTrue(service.findOverloadedDays(13).isEmpty());
    }

    @Test
    public void overloadedDaysComeInDateOrder() {
        service.addAssignment("COMP4220", "Later", TODAY.plusDays(5), 9);
        service.addAssignment("COMP4220", "Sooner", TODAY.plusDays(1), 9);
        service.addAssignment("COMP4220", "Middle", TODAY.plusDays(3), 9);
        assertEquals(Arrays.asList(TODAY.plusDays(1), TODAY.plusDays(3), TODAY.plusDays(5)),
                service.findOverloadedDays(14));
    }

    @Test
    public void changingTheLimitChangesTheResult() {
        LocalDate day = TODAY.plusDays(2);
        service.addAssignment("COMP4220", "Essay", day, 6);
        assertTrue(service.findOverloadedDays(14).isEmpty());
        service.setDailyLimit(5);
        assertEquals(Arrays.asList(day), service.findOverloadedDays(14));
        service.setDailyLimit(6);
        assertTrue(service.findOverloadedDays(14).isEmpty());
        service.setDailyLimit(24);
        assertEquals(Collections.emptyList(), service.findOverloadedDays(14));
    }

    @Test
    public void decimalHoursAreComparedWithTheLimit() {
        LocalDate day = TODAY.plusDays(2);
        service.addAssignment("COMP4220", "A", day, 2.4);
        service.addAssignment("COMP4220", "B", day, 2.4);
        service.addAssignment("COMP4220", "C", day, 3.2);
        assertTrue(service.findOverloadedDays(14).isEmpty());
        service.addAssignment("COMP4220", "D", day, 0.25);
        assertEquals(Arrays.asList(day), service.findOverloadedDays(14));
    }

    @Test
    public void editingAnAssignmentMovesTheOverload() {
        LocalDate first = TODAY.plusDays(1);
        LocalDate second = TODAY.plusDays(4);
        Assignment a = service.addAssignment("COMP4220", "Project", first, 9);
        assertEquals(Arrays.asList(first), service.findOverloadedDays(14));
        service.updateAssignment(a.getId(), "COMP4220", "Project", second, 9);
        assertEquals(Arrays.asList(second), service.findOverloadedDays(14));
    }

    @Test
    public void deletingAnAssignmentRemovesTheOverload() {
        Assignment a = service.addAssignment("COMP4220", "Project", TODAY.plusDays(1), 9);
        service.deleteAssignment(a.getId());
        assertTrue(service.findOverloadedDays(14).isEmpty());
    }
}
