package procrastinot.logic;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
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
        String code = requireExistingCourse(courseCode);
        String cleanTitle = AssignmentValidator.validateTitle(title);
        AssignmentValidator.validateDueDate(dueDate);
        AssignmentValidator.validateHours(estimatedHours);

        Assignment assignment = new Assignment(UUID.randomUUID().toString(), code, cleanTitle, dueDate, estimatedHours);
        List<Assignment> assignments = repository.loadAssignments();
        assignments.add(assignment);
        repository.save(repository.loadCourses(), assignments);
        return assignment;
    }

    /** Returns the stored code of an existing course, matching ignoring case and spaces. */
    private String requireExistingCourse(String courseCode) {
        String wanted = courseCode == null ? "" : courseCode.trim();
        for (Course course : repository.loadCourses()) {
            if (course.getCode().equalsIgnoreCase(wanted)) {
                return course.getCode();
            }
        }
        throw new ValidationException("Course not found: " + wanted);
    }

    public Assignment updateAssignment(String id, String courseCode, String title,
                                       LocalDate dueDate, double estimatedHours) {
        throw new UnsupportedOperationException("S4");
    }

    public void deleteAssignment(String id) {
        throw new UnsupportedOperationException("S4");
    }

    /** Assignments of one course, or of every course when courseCode is null. */
    public List<Assignment> getAssignments(String courseCode) {
        List<Assignment> result = new ArrayList<>();
        for (Assignment assignment : repository.loadAssignments()) {
            if (courseCode == null || assignment.getCourseCode().equalsIgnoreCase(courseCode.trim())) {
                result.add(assignment);
            }
        }
        return result;
    }

    public void markCompleted(String id, boolean completed) {
        throw new UnsupportedOperationException("S4");
    }
}
