package procrastinot.logic;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Finds overloaded days (S14). Skeleton only: the real check is added in S14.
 * A day is overloaded when its hours are above the limit. Exactly at the limit is fine.
 */
public class ConflictDetector {
    /** The daily limit the app starts with, in hours. */
    public static final double DEFAULT_DAILY_LIMIT = 8.0;

    /** The days whose hours are above the limit, in date order. */
    public List<LocalDate> findOverloadedDays(Map<LocalDate, Double> workload, double limit) {
        throw new UnsupportedOperationException("Added in S14");
    }
}
