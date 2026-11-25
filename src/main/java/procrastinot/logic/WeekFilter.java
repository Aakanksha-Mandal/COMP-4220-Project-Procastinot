package procrastinot.logic;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import procrastinot.model.Assignment;

/**
 * The "due this week" filter (S11). The window shows seven days: today and the next six.
 * Overdue work that is not finished is kept too, because it is still waiting for the student.
 * The clock is passed in so tests can fix "today".
 */
public class WeekFilter {
    /** Today plus this many days is the last day of the week window (day 6; day 7 is not included). */
    static final int LAST_DAY_OFFSET = 6;

    private final Clock clock;

    public WeekFilter(Clock clock) {
        this.clock = clock;
    }

    /**
     * Keeps incomplete assignments due from today through today plus 6 days, plus overdue
     * incomplete ones. Returns a new list in the same order and leaves the given list unchanged.
     */
    public List<Assignment> dueThisWeek(List<Assignment> assignments) {
        LocalDate lastDay = LocalDate.now(clock).plusDays(LAST_DAY_OFFSET);
        List<Assignment> result = new ArrayList<>();
        for (Assignment assignment : assignments) {
            if (assignment.isCompleted() || assignment.getDueDate() == null) {
                continue;
            }
            // Anything before today is overdue and stays in; anything after the last day is left out.
            if (!assignment.getDueDate().isAfter(lastDay)) {
                result.add(assignment);
            }
        }
        return result;
    }
}
