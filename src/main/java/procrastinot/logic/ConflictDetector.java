package procrastinot.logic;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Finds overloaded days (S14).
 * A day is overloaded when its hours are above the limit. Exactly at the limit is fine.
 */
public class ConflictDetector {
    /** The daily limit the app starts with, in hours. */
    public static final double DEFAULT_DAILY_LIMIT = 8.0;

    /** The largest daily limit the app accepts, in hours (there are only 24 hours in a day). */
    public static final double MAX_DAILY_LIMIT = 24.0;

    /** Hours are added as decimals, so a total can be a hair above the limit because of rounding. */
    private static final double TOLERANCE = 1e-9;

    /** True when the hours are above the limit. Exactly at the limit is fine. */
    public boolean isOverloaded(double hours, double limit) {
        return hours > limit + TOLERANCE;
    }

    /** The days whose hours are above the limit, in date order. The given map is not changed. */
    public List<LocalDate> findOverloadedDays(Map<LocalDate, Double> workload, double limit) {
        List<LocalDate> overloaded = new ArrayList<>();
        for (Map.Entry<LocalDate, Double> entry : workload.entrySet()) {
            Double hours = entry.getValue();
            if (hours != null && isOverloaded(hours, limit)) {
                overloaded.add(entry.getKey());
            }
        }
        Collections.sort(overloaded);
        return overloaded;
    }
}
