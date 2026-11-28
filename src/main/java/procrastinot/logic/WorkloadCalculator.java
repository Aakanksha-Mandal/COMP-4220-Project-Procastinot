package procrastinot.logic;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import procrastinot.model.Assignment;

/**
 * Hours due on each day (S13). Skeleton only: the real calculation is added in S13.
 * An assignment counts on its due date only, as agreed on issue #28.
 */
public class WorkloadCalculator {

    /**
     * Total hours of incomplete assignments due on each day, from firstDay for the given number of days.
     * Every day in the range is in the map, with 0 when nothing is due, in date order.
     */
    public Map<LocalDate, Double> hoursByDay(List<Assignment> assignments, LocalDate firstDay, int days) {
        throw new UnsupportedOperationException("Added in S13");
    }
}
