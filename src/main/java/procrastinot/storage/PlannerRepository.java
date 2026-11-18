package procrastinot.storage;

import java.util.List;
import procrastinot.model.Assignment;
import procrastinot.model.Course;

/** Where the planner data is kept. The app uses a JSON file, tests use an in memory copy. */
public interface PlannerRepository {

    /** Returns all saved courses, or an empty list when nothing is saved yet. */
    List<Course> loadCourses();

    /** Returns all saved assignments, or an empty list when nothing is saved yet. */
    List<Assignment> loadAssignments();

    /** Replaces everything that is saved with the given data. */
    void save(List<Course> courses, List<Assignment> assignments);
}
