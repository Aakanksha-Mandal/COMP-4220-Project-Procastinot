package procrastinot.logic;

import java.time.Clock;
import java.util.List;
import procrastinot.model.Assignment;

/**
 * The "due this week" filter (S11). Skeleton only: the real filter is added in S11.
 * The clock is passed in so tests can fix "today".
 */
public class WeekFilter {
    private final Clock clock;

    public WeekFilter(Clock clock) {
        this.clock = clock;
    }

    /**
     * Keeps incomplete assignments due from today through today plus 6 days, plus overdue
     * incomplete ones. Returns a new list.
     */
    public List<Assignment> dueThisWeek(List<Assignment> assignments) {
        throw new UnsupportedOperationException("Week filter is added in S11");
    }
}
