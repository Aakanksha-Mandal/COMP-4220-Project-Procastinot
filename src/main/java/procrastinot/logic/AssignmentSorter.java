package procrastinot.logic;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import procrastinot.model.Assignment;

/**
 * Sorts assignments by due date, priority or course (S9). It never changes the list it is given.
 * Assignments that are equal for the chosen sort keep the order they had.
 */
public class AssignmentSorter {

    private static final Comparator<Assignment> BY_DUE_DATE = Comparator.comparing(Assignment::getDueDate);
    private static final Comparator<Assignment> BY_PRIORITY = Comparator.comparing(Assignment::getPriority);

    // Each order names its tie rule here, so the rule is written once.
    private static final Comparator<Assignment> DUE_DATE_THEN_PRIORITY = BY_DUE_DATE.thenComparing(BY_PRIORITY);
    private static final Comparator<Assignment> PRIORITY_THEN_DUE_DATE = BY_PRIORITY.thenComparing(BY_DUE_DATE);

    /**
     * Returns a new, sorted list and leaves the given list unchanged.
     *
     * @param courseNamesByCode course name for each course code, used when sorting by course,
     *                          because an assignment stores only the course code
     */
    public List<Assignment> sort(List<Assignment> assignments, SortOption option,
                                 Map<String, String> courseNamesByCode) {
        if (option == null) {
            throw new IllegalArgumentException("A sort option is required.");
        }
        List<Assignment> sorted = new ArrayList<>(assignments);
        sorted.sort(comparatorFor(option, courseNamesByCode));
        return sorted;
    }

    private Comparator<Assignment> comparatorFor(SortOption option, Map<String, String> courseNamesByCode) {
        return switch (option) {
            case DUE_DATE -> DUE_DATE_THEN_PRIORITY;
            case PRIORITY -> PRIORITY_THEN_DUE_DATE;
            case COURSE -> byCourse(courseNamesByCode);
        };
    }

    /** Alphabetical by course name, ignoring case. The code breaks ties so each course stays together. */
    private Comparator<Assignment> byCourse(Map<String, String> courseNamesByCode) {
        return Comparator
                .comparing((Assignment a) -> courseNameOf(a, courseNamesByCode), String.CASE_INSENSITIVE_ORDER)
                .thenComparing(Assignment::getCourseCode);
    }

    /** The course name, or the code itself when no name is known or no map was given. */
    private String courseNameOf(Assignment assignment, Map<String, String> courseNamesByCode) {
        String name = courseNamesByCode == null ? null : courseNamesByCode.get(assignment.getCourseCode());
        return name == null ? assignment.getCourseCode() : name;
    }
}
