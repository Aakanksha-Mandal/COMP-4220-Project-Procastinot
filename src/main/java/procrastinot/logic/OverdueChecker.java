package procrastinot.logic;

import java.time.Clock;
import java.time.LocalDate;
import procrastinot.model.Assignment;

/**
 * Decides whether an assignment is overdue (S10). Skeleton only: the real check is added in S10.
 * The clock is passed in so tests can fix "today".
 */
public class OverdueChecker {
    private final Clock clock;

    public OverdueChecker(Clock clock) {
        this.clock = clock;
    }

    /** True when the assignment is not completed and its due date is before today. */
    public boolean isOverdue(Assignment assignment) {
        if (assignment.isCompleted()) {
            return false;
        }
        LocalDate today = LocalDate.now(clock);
        return assignment.getDueDate().isBefore(today);
    }
}
