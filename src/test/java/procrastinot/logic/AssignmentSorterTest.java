package procrastinot.logic;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertTrue;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.Before;
import org.junit.Test;
import procrastinot.model.Assignment;
import procrastinot.model.Priority;

/** Tests for S9: sorting by due date, priority and course. */
public class AssignmentSorterTest {
    private static final LocalDate DAY1 = LocalDate.of(2026, 11, 20);
    private static final LocalDate DAY2 = LocalDate.of(2026, 11, 21);
    private static final LocalDate DAY3 = LocalDate.of(2026, 11, 22);

    private AssignmentSorter sorter;
    private Map<String, String> names;

    @Before
    public void setUp() {
        sorter = new AssignmentSorter();
        names = new HashMap<>();
        names.put("COMP4220", "Software Engineering");
        names.put("COMP4990", "Capstone");
        names.put("MATH1250", "algebra");
    }

    private Assignment make(String id, String course, LocalDate due, Priority priority) {
        Assignment a = new Assignment(id, course, "Title " + id, due, 1);
        a.setPriority(priority);
        return a;
    }

    private List<String> ids(List<Assignment> list) {
        List<String> result = new ArrayList<>();
        for (Assignment a : list) {
            result.add(a.getId());
        }
        return result;
    }

    private List<Assignment> listOf(Assignment... items) {
        return new ArrayList<>(Arrays.asList(items));
    }

    // Shared cases

    @Test
    public void emptyListGivesEmptyListForEveryOption() {
        for (SortOption option : SortOption.values()) {
            assertTrue(sorter.sort(new ArrayList<>(), option, names).isEmpty());
        }
    }

    @Test
    public void oneItemComesBackForEveryOption() {
        for (SortOption option : SortOption.values()) {
            List<Assignment> result = sorter.sort(listOf(make("a", "COMP4220", DAY1, Priority.LOW)), option, names);
            assertEquals(Arrays.asList("a"), ids(result));
        }
    }

    @Test
    public void givenListIsNotChangedAndANewListIsReturned() {
        List<Assignment> input = listOf(make("late", "COMP4220", DAY3, Priority.LOW),
                make("early", "COMP4220", DAY1, Priority.LOW));
        List<Assignment> result = sorter.sort(input, SortOption.DUE_DATE, names);
        assertNotSame(input, result);
        assertEquals(Arrays.asList("late", "early"), ids(input));
        assertEquals(Arrays.asList("early", "late"), ids(result));
    }

    @Test(expected = IllegalArgumentException.class)
    public void missingSortOptionIsRejected() {
        sorter.sort(new ArrayList<>(), null, names);
    }

    // Due date, ties by priority

    @Test
    public void dueDateEarliestFirst() {
        List<Assignment> result = sorter.sort(listOf(make("c", "COMP4220", DAY3, Priority.MEDIUM),
                make("a", "COMP4220", DAY1, Priority.MEDIUM), make("b", "COMP4220", DAY2, Priority.MEDIUM)),
                SortOption.DUE_DATE, names);
        assertEquals(Arrays.asList("a", "b", "c"), ids(result));
    }

    @Test
    public void sameDueDateIsOrderedByPriority() {
        List<Assignment> result = sorter.sort(listOf(make("low", "COMP4220", DAY1, Priority.LOW),
                make("high", "COMP4220", DAY1, Priority.HIGH), make("mid", "COMP4220", DAY1, Priority.MEDIUM)),
                SortOption.DUE_DATE, names);
        assertEquals(Arrays.asList("high", "mid", "low"), ids(result));
    }

    @Test
    public void dueDateWinsOverPriority() {
        List<Assignment> result = sorter.sort(listOf(make("lowSoon", "COMP4220", DAY1, Priority.LOW),
                make("highLater", "COMP4220", DAY2, Priority.HIGH)), SortOption.DUE_DATE, names);
        assertEquals(Arrays.asList("lowSoon", "highLater"), ids(result));
    }

    @Test
    public void sameDateAndPriorityKeepTheOriginalOrder() {
        List<Assignment> result = sorter.sort(listOf(make("second", "COMP4220", DAY1, Priority.HIGH),
                make("first", "COMP4220", DAY1, Priority.HIGH)), SortOption.DUE_DATE, names);
        assertEquals(Arrays.asList("second", "first"), ids(result));
    }

    // Priority, ties by due date

    @Test
    public void priorityHighThenMediumThenLow() {
        List<Assignment> result = sorter.sort(listOf(make("low", "COMP4220", DAY1, Priority.LOW),
                make("high", "COMP4220", DAY1, Priority.HIGH), make("mid", "COMP4220", DAY1, Priority.MEDIUM)),
                SortOption.PRIORITY, names);
        assertEquals(Arrays.asList("high", "mid", "low"), ids(result));
    }

    @Test
    public void samePriorityIsOrderedByDueDate() {
        List<Assignment> result = sorter.sort(listOf(make("c", "COMP4220", DAY3, Priority.HIGH),
                make("a", "COMP4220", DAY1, Priority.HIGH), make("b", "COMP4220", DAY2, Priority.HIGH)),
                SortOption.PRIORITY, names);
        assertEquals(Arrays.asList("a", "b", "c"), ids(result));
    }

    @Test
    public void priorityWinsOverDueDate() {
        List<Assignment> result = sorter.sort(listOf(make("lowSoon", "COMP4220", DAY1, Priority.LOW),
                make("highLater", "COMP4220", DAY3, Priority.HIGH)), SortOption.PRIORITY, names);
        assertEquals(Arrays.asList("highLater", "lowSoon"), ids(result));
    }

    @Test
    public void samePriorityAndDateKeepTheOriginalOrder() {
        List<Assignment> result = sorter.sort(listOf(make("second", "COMP4220", DAY1, Priority.LOW),
                make("first", "COMP4220", DAY1, Priority.LOW)), SortOption.PRIORITY, names);
        assertEquals(Arrays.asList("second", "first"), ids(result));
    }

    // Course, alphabetical by course name

    @Test
    public void courseIsGroupedAlphabeticallyByCourseName() {
        List<Assignment> result = sorter.sort(listOf(make("se1", "COMP4220", DAY1, Priority.MEDIUM),
                make("cap1", "COMP4990", DAY1, Priority.MEDIUM), make("se2", "COMP4220", DAY2, Priority.MEDIUM),
                make("cap2", "COMP4990", DAY2, Priority.MEDIUM)), SortOption.COURSE, names);
        assertEquals(Arrays.asList("cap1", "cap2", "se1", "se2"), ids(result));
    }

    @Test
    public void courseNamesAreComparedIgnoringCase() {
        // "algebra" is lower case in the map and must still come before "Capstone" and "Software Engineering".
        List<Assignment> result = sorter.sort(listOf(make("se", "COMP4220", DAY1, Priority.MEDIUM),
                make("alg", "MATH1250", DAY1, Priority.MEDIUM), make("cap", "COMP4990", DAY1, Priority.MEDIUM)),
                SortOption.COURSE, names);
        assertEquals(Arrays.asList("alg", "cap", "se"), ids(result));
    }

    @Test
    public void twoCoursesWithTheSameNameStayGroupedByCode() {
        names.put("COMP4000", "Capstone");
        List<Assignment> result = sorter.sort(listOf(make("a1", "COMP4990", DAY1, Priority.MEDIUM),
                make("b1", "COMP4000", DAY1, Priority.MEDIUM), make("a2", "COMP4990", DAY2, Priority.MEDIUM)),
                SortOption.COURSE, names);
        assertEquals(Arrays.asList("b1", "a1", "a2"), ids(result));
    }

    @Test
    public void courseWithoutANameFallsBackToItsCode() {
        List<Assignment> result = sorter.sort(listOf(make("se", "COMP4220", DAY1, Priority.MEDIUM),
                make("unknown", "ZZZ999", DAY1, Priority.MEDIUM)), SortOption.COURSE, names);
        assertEquals(Arrays.asList("se", "unknown"), ids(result));
    }

    // P-21: no course name map at all
    @Test
    public void courseSortWithoutANameMapFallsBackToCodes() {
        List<Assignment> result = sorter.sort(listOf(make("math", "MATH1250", DAY1, Priority.MEDIUM),
                make("se", "COMP4220", DAY1, Priority.MEDIUM)), SortOption.COURSE, null);
        assertEquals(Arrays.asList("se", "math"), ids(result));
    }

    @Test
    public void otherSortsStillWorkWithoutANameMap() {
        List<Assignment> result = sorter.sort(listOf(make("late", "COMP4220", DAY2, Priority.HIGH),
                make("early", "COMP4220", DAY1, Priority.LOW)), SortOption.DUE_DATE, null);
        assertEquals(Arrays.asList("early", "late"), ids(result));
    }

    @Test
    public void sameCourseKeepsTheOriginalOrder() {
        List<Assignment> result = sorter.sort(listOf(make("second", "COMP4220", DAY3, Priority.LOW),
                make("first", "COMP4220", DAY1, Priority.HIGH)), SortOption.COURSE, names);
        assertEquals(Arrays.asList("second", "first"), ids(result));
    }
}
