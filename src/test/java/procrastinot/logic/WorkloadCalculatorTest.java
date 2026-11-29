package procrastinot.logic;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.junit.Test;
import procrastinot.model.Assignment;
import procrastinot.storage.InMemoryRepository;

// Tests for S13: hours due on each day, counted on the due date only.
public class WorkloadCalculatorTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 11, 28);
    private static final double DELTA = 0.001;

    private static Clock clockOn(LocalDate day) {
        ZoneId zone = ZoneId.of("UTC");
        return Clock.fixed(day.atStartOfDay(zone).toInstant(), zone);
    }

    private static Assignment dueOn(String id, LocalDate day, double hours) {
        return new Assignment(id, "COMP4220", "Essay", day, hours);
    }

    private static Assignment completedDueOn(String id, LocalDate day, double hours) {
        Assignment a = dueOn(id, day, hours);
        a.setCompleted(true);
        return a;
    }

    private final WorkloadCalculator calculator = new WorkloadCalculator();

    @Test
    public void emptyListGivesZeroForEveryDay() {
        Map<LocalDate, Double> hours = calculator.hoursByDay(new ArrayList<>(), TODAY, 3);
        assertEquals(3, hours.size());
        assertEquals(0.0, hours.get(TODAY), DELTA);
        assertEquals(0.0, hours.get(TODAY.plusDays(1)), DELTA);
        assertEquals(0.0, hours.get(TODAY.plusDays(2)), DELTA);
    }

    @Test
    public void dayWithNothingDueShowsZero() {
        List<Assignment> list = Arrays.asList(dueOn("a1", TODAY, 2));
        Map<LocalDate, Double> hours = calculator.hoursByDay(list, TODAY, 2);
        assertEquals(2.0, hours.get(TODAY), DELTA);
        assertEquals(0.0, hours.get(TODAY.plusDays(1)), DELTA);
    }

    @Test
    public void hoursDueOnTheSameDayAreAddedUp() {
        LocalDate day = TODAY.plusDays(1);
        List<Assignment> list = Arrays.asList(dueOn("a1", day, 2), dueOn("a2", day, 3), dueOn("a3", day, 1));
        Map<LocalDate, Double> hours = calculator.hoursByDay(list, TODAY, 3);
        assertEquals(6.0, hours.get(day), DELTA);
    }

    @Test
    public void decimalHoursAreKept() {
        List<Assignment> list = Arrays.asList(dueOn("a1", TODAY, 1.5), dueOn("a2", TODAY, 0.25));
        Map<LocalDate, Double> hours = calculator.hoursByDay(list, TODAY, 1);
        assertEquals(1.75, hours.get(TODAY), DELTA);
    }

    @Test
    public void completedAssignmentsAreLeftOut() {
        List<Assignment> list = Arrays.asList(dueOn("a1", TODAY, 2), completedDueOn("a2", TODAY, 5));
        Map<LocalDate, Double> hours = calculator.hoursByDay(list, TODAY, 1);
        assertEquals(2.0, hours.get(TODAY), DELTA);
    }

    @Test
    public void assignmentsOutsideTheDaysAreNotCounted() {
        List<Assignment> list = Arrays.asList(dueOn("late", TODAY.minusDays(1), 4),
                dueOn("later", TODAY.plusDays(3), 5));
        Map<LocalDate, Double> hours = calculator.hoursByDay(list, TODAY, 3);
        assertEquals(3, hours.size());
        assertEquals(0.0, hours.get(TODAY), DELTA);
        assertEquals(0.0, hours.get(TODAY.plusDays(1)), DELTA);
        assertEquals(0.0, hours.get(TODAY.plusDays(2)), DELTA);
    }

    @Test
    public void daysComeInDateOrderStartingFromTheFirstDay() {
        List<Assignment> list = Arrays.asList(dueOn("a1", TODAY.plusDays(2), 1), dueOn("a2", TODAY, 1));
        Map<LocalDate, Double> hours = calculator.hoursByDay(list, TODAY, 3);
        assertEquals(Arrays.asList(TODAY, TODAY.plusDays(1), TODAY.plusDays(2)), new ArrayList<>(hours.keySet()));
    }

    @Test
    public void zeroDaysGivesAnEmptyMap() {
        List<Assignment> list = Arrays.asList(dueOn("a1", TODAY, 2));
        assertTrue(calculator.hoursByDay(list, TODAY, 0).isEmpty());
    }


    @Test
    public void serviceCountsFromTodayForTheGivenDays() {
        PlannerService service = new PlannerService(new InMemoryRepository(), clockOn(TODAY));
        service.addCourse("Software Engineering", "COMP4220");
        service.addAssignment("COMP4220", "Essay", TODAY, 2);
        service.addAssignment("COMP4220", "Lab", TODAY.plusDays(2), 3.5);

        Map<LocalDate, Double> hours = service.workloadByDay(14);
        assertEquals(14, hours.size());
        assertEquals(2.0, hours.get(TODAY), DELTA);
        assertEquals(0.0, hours.get(TODAY.plusDays(1)), DELTA);
        assertEquals(3.5, hours.get(TODAY.plusDays(2)), DELTA);
    }

    @Test
    public void serviceAddsUpEveryCourseAndLeavesOutCompleted() {
        PlannerService service = new PlannerService(new InMemoryRepository(), clockOn(TODAY));
        service.addCourse("Software Engineering", "COMP4220");
        service.addCourse("Databases", "COMP3150");
        service.addAssignment("COMP4220", "Essay", TODAY, 2);
        service.addAssignment("COMP3150", "Quiz", TODAY, 1.5);
        Assignment done = service.addAssignment("COMP4220", "Old lab", TODAY, 4);
        service.markCompleted(done.getId(), true);

        assertEquals(3.5, service.workloadByDay(1).get(TODAY), DELTA);
    }
}