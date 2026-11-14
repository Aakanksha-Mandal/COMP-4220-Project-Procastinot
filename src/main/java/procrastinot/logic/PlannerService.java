package procrastinot.logic;

import java.time.LocalDate;
import java.util.List;
import procrastinot.model.Assignment;
import procrastinot.model.Course;
import procrastinot.storage.PlannerRepository;

/**
 * The single entry point the GUI uses. Course methods are filled in by S1 and S2,
 * assignment methods by S3 and S4. Until then they are stubs.
 */
public class PlannerService {
    private final PlannerRepository repository;

    public PlannerService(PlannerRepository repository) {
        this.repository = repository;
    }

    protected PlannerRepository getRepository() {
        return repository;
    }

    // Courses (S1, S2)

    public Course addCourse(String name, String code) {
        throw new UnsupportedOperationException("S1");
    }

    public Course updateCourse(String oldCode, String name, String newCode) {
        throw new UnsupportedOperationException("S2");
    }

    public void deleteCourse(String code) {
        throw new UnsupportedOperationException("S2");
    }

    public List<Course> getCourses() {
        throw new UnsupportedOperationException("S1");
    }

    // Assignments (S3, S4)

    public Assignment addAssignment(String courseCode, String title, LocalDate dueDate, double estimatedHours) {
        throw new UnsupportedOperationException("S3");
    }

    public Assignment updateAssignment(String id, String courseCode, String title,
                                       LocalDate dueDate, double estimatedHours) {
        throw new UnsupportedOperationException("S4");
    }

    public void deleteAssignment(String id) {
        throw new UnsupportedOperationException("S4");
    }

    public List<Assignment> getAssignments(String courseCode) {
        throw new UnsupportedOperationException("S3");
    }

    public void markCompleted(String id, boolean completed) {
        throw new UnsupportedOperationException("S4");
    }
}
