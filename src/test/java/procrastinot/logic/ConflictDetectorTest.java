package procrastinot.logic;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.Test;

// Tests for S14: a day is overloaded when its hours are above the limit. Exactly at the limit is fine.
public class ConflictDetectorTest {
    private static final LocalDate DAY1 = LocalDate.of(2026, 12, 1);
    private static final LocalDate DAY2 = LocalDate.of(2026, 12, 2);
    private static final LocalDate DAY3 = LocalDate.of(2026, 12, 3);

    private final ConflictDetector detector = new ConflictDetector();

    private static Map<LocalDate, Double> workload(Object... dayAndHours) {
        Map<LocalDate, Double> map = new LinkedHashMap<>();
        for (int i = 0; i < dayAndHours.length; i += 2) {
            map.put((LocalDate) dayAndHours[i], ((Number) dayAndHours[i + 1]).doubleValue());
        }
        return map;
    }

    @Test
    public void theDefaultLimitIsEightHours() {
        assertEquals(8.0, ConflictDetector.DEFAULT_DAILY_LIMIT, 0.0001);
    }

    @Test
    public void emptyWorkloadHasNoOverloadedDays() {
        assertTrue(detector.findOverloadedDays(new LinkedHashMap<>(), 8).isEmpty());
    }

    @Test
    public void aDayAboveTheLimitIsOverloaded() {
        List<LocalDate> result = detector.findOverloadedDays(workload(DAY1, 8.5), 8);
        assertEquals(Arrays.asList(DAY1), result);
    }

    @Test
    public void aDayExactlyAtTheLimitIsFine() {
        assertTrue(detector.findOverloadedDays(workload(DAY1, 8.0), 8).isEmpty());
    }

    @Test
    public void aDayBelowTheLimitIsFine() {
        assertTrue(detector.findOverloadedDays(workload(DAY1, 7.5, DAY2, 0), 8).isEmpty());
    }

    @Test
    public void justAboveTheLimitIsOverloaded() {
        assertEquals(Arrays.asList(DAY1), detector.findOverloadedDays(workload(DAY1, 8.25), 8));
    }

    @Test
    public void onlyTheDaysAboveTheLimitAreReturned() {
        List<LocalDate> result = detector.findOverloadedDays(workload(DAY1, 9, DAY2, 8, DAY3, 12), 8);
        assertEquals(Arrays.asList(DAY1, DAY3), result);
    }

    @Test
    public void resultIsInDateOrderEvenWhenTheMapIsNot() {
        List<LocalDate> result = detector.findOverloadedDays(workload(DAY3, 10, DAY1, 10, DAY2, 10), 8);
        assertEquals(Arrays.asList(DAY1, DAY2, DAY3), result);
    }

    @Test
    public void aSmallerLimitFlagsMoreDays() {
        Map<LocalDate, Double> hours = workload(DAY1, 3, DAY2, 5);
        assertTrue(detector.findOverloadedDays(hours, 8).isEmpty());
        assertEquals(Arrays.asList(DAY2), detector.findOverloadedDays(hours, 4));
        assertEquals(Arrays.asList(DAY1, DAY2), detector.findOverloadedDays(hours, 2.5));
    }

    @Test
    public void aBiggerLimitFlagsFewerDays() {
        Map<LocalDate, Double> hours = workload(DAY1, 9, DAY2, 13);
        assertEquals(Arrays.asList(DAY1, DAY2), detector.findOverloadedDays(hours, 8));
        assertEquals(Arrays.asList(DAY2), detector.findOverloadedDays(hours, 12));
        assertTrue(detector.findOverloadedDays(hours, 24).isEmpty());
    }

    @Test
    public void tinyRoundingErrorsDoNotMakeADayOverloaded() {
        // Adding decimal hours can leave a total a hair above 8, such as 8.000000000001.
        assertTrue(detector.findOverloadedDays(workload(DAY1, 8.0 + 1e-12), 8).isEmpty());
        assertEquals(Arrays.asList(DAY1), detector.findOverloadedDays(workload(DAY1, 8.001), 8));
    }

    @Test
    public void theGivenWorkloadIsNotChanged() {
        Map<LocalDate, Double> hours = workload(DAY2, 10, DAY1, 1);
        List<LocalDate> keysBefore = new ArrayList<>(hours.keySet());
        detector.findOverloadedDays(hours, 8);
        assertEquals(keysBefore, new ArrayList<>(hours.keySet()));
        assertEquals(10.0, hours.get(DAY2), 0.0001);
    }

    @Test
    public void theReturnedListIsNewEachTime() {
        List<LocalDate> first = detector.findOverloadedDays(workload(DAY1, 10), 8);
        Collections.reverse(first);
        first.add(DAY3);
        assertEquals(Arrays.asList(DAY1), detector.findOverloadedDays(workload(DAY1, 10), 8));
    }
}
