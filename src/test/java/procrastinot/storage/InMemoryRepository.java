package procrastinot.storage;

import java.util.ArrayList;
import java.util.List;
import procrastinot.model.Assignment;
import procrastinot.model.Course;

/** Keeps data in memory only. Used by tests so they do not touch the disk. */
public class InMemoryRepository implements PlannerRepository {
    private List<Course> courses = new ArrayList<>();
    private List<Assignment> assignments = new ArrayList<>();

    @Override
    public List<Course> loadCourses() {
        return new ArrayList<>(courses);
    }

    @Override
    public List<Assignment> loadAssignments() {
        return new ArrayList<>(assignments);
    }

    @Override
    public void save(List<Course> courses, List<Assignment> assignments) {
        this.courses = new ArrayList<>(courses);
        this.assignments = new ArrayList<>(assignments);
    }
}
