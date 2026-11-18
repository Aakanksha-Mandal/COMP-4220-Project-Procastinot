package procrastinot.logic;

import java.util.List;
import java.util.Map;
import procrastinot.model.Assignment;

/**
 * Sorts assignments by due date, priority or course (S9). Skeleton only: the real
 * sorting is added in S9.
 */
public class AssignmentSorter {

    /**
     * Returns a new, sorted list and leaves the given list unchanged.
     *
     * @param courseNamesByCode course name for each course code, used when sorting by course,
     *                          because an assignment stores only the course code
     */
    public List<Assignment> sort(List<Assignment> assignments, SortOption option,
                                 Map<String, String> courseNamesByCode) {
        throw new UnsupportedOperationException("Sorting is added in S9");
    }
}
