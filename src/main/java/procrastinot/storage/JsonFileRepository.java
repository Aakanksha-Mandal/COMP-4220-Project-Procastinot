package procrastinot.storage;

import java.nio.file.Path;
import java.util.List;
import procrastinot.model.Assignment;
import procrastinot.model.Course;

public class JsonFileRepository implements PlannerRepository {
    private final Path file;

    public JsonFileRepository(Path file) {
        this.file = file;
    }

    @Override
    public List<Course> loadCourses() {
        throw new UnsupportedOperationException("S5");
    }

    @Override
    public List<Assignment> loadAssignments() {
        throw new UnsupportedOperationException("S5");
    }

    @Override
    public void save(List<Course> courses, List<Assignment> assignments) {
        throw new UnsupportedOperationException("S5");
    }
}