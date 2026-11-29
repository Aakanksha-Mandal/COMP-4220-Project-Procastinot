package procrastinot.logic;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import procrastinot.model.Assignment;
import procrastinot.model.Course;
import procrastinot.model.Priority;
import procrastinot.storage.PlannerRepository;

/**
 * The single entry point the GUI uses. Course methods are filled in by S1 and S2,
 * assignment methods by S3 and S4. Until then they are stubs.
 */
public class PlannerService {
    private final PlannerRepository repository;
    private final Clock clock;
    private final ConflictDetector conflictDetector = new ConflictDetector();
    private double dailyLimit = ConflictDetector.DEFAULT_DAILY_LIMIT;

    public PlannerService(PlannerRepository repository) {
        this(repository, Clock.systemDefaultZone());
    }

    /** The clock decides what "today" is for overdue and "due this week". Tests pass a fixed clock. */
    public PlannerService(PlannerRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    protected PlannerRepository getRepository() {
        return repository;
    }

    // Courses (S1, S2)

    public Course addCourse(String name, String code) {
        String cleanName = CourseValidator.validateName(name);
        String cleanCode = CourseValidator.validateCode(code);
        for (Course existing : repository.loadCourses()) {
            if (existing.getCode().equalsIgnoreCase(cleanCode)) {
                throw new ValidationException("A course with code " + cleanCode + " already exists.");
            }
        }
        Course course = new Course(cleanName, cleanCode);
        List<Course> courses = repository.loadCourses();
        courses.add(course);
        repository.save(courses, repository.loadAssignments());
        return course;
    }

    public Course updateCourse(String oldCode, String name, String newCode) {
        String stored = requireExistingCourse(oldCode);
        String cleanName = CourseValidator.validateName(name);
        String cleanCode = CourseValidator.validateCode(newCode);

        List<Course> courses = repository.loadCourses();
        Course target = null;
        for (Course c : courses) {
            if (c.getCode().equals(stored)) {
                target = c;
            } else if (c.getCode().equalsIgnoreCase(cleanCode)) {
                throw new ValidationException("A course with code " + cleanCode + " already exists.");
            }
        }

        target.setName(cleanName);
        target.setCode(cleanCode);
        List<Assignment> assignments = repository.loadAssignments();
        for (Assignment a : assignments) {
            if (a.getCourseCode().equals(stored)) {
                a.setCourseCode(cleanCode);
            }
        }
        repository.save(courses, assignments);
        return target;
    }

    public void deleteCourse(String code) {
        String stored = requireExistingCourse(code);
        List<Course> courses = repository.loadCourses();
        courses.removeIf(c -> c.getCode().equals(stored));
        List<Assignment> assignments = repository.loadAssignments();
        assignments.removeIf(a -> a.getCourseCode().equals(stored));
        repository.save(courses,assignments);
    }

    public List<Course> getCourses() {
        return repository.loadCourses();
    }

    // Assignments (S3, S4)

    /** Adds an assignment with the default priority, MEDIUM. */
    public Assignment addAssignment(String courseCode, String title, LocalDate dueDate, double estimatedHours) {
        return addAssignment(courseCode, title, dueDate, estimatedHours, Priority.MEDIUM);
    }

    /** Adds an assignment with the chosen priority. A null priority gives MEDIUM. */
    public Assignment addAssignment(String courseCode, String title, LocalDate dueDate,
                                    double estimatedHours, Priority priority) {
        String code = requireExistingCourse(courseCode);
        String cleanTitle = AssignmentValidator.validateTitle(title);
        AssignmentValidator.validateDueDate(dueDate);
        AssignmentValidator.validateHours(estimatedHours);

        Assignment assignment = new Assignment(UUID.randomUUID().toString(), code, cleanTitle, dueDate, estimatedHours);
        assignment.setPriority(priority);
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

    /** Changes an assignment and keeps its current priority. */
    public Assignment updateAssignment(String id, String courseCode, String title,
                                       LocalDate dueDate, double estimatedHours) {
        return updateAssignment(id, courseCode, title, dueDate, estimatedHours, null);
    }

    /**
     * Changes an assignment. A null priority keeps the current one. Everything is checked first,
     * so a failed edit leaves the stored one as it was.
     */
    public Assignment updateAssignment(String id, String courseCode, String title,
                                       LocalDate dueDate, double estimatedHours, Priority priority) {
        List<Assignment> assignments = repository.loadAssignments();
        int index = indexOfAssignment(assignments, id);
        String code = requireExistingCourse(courseCode);
        String cleanTitle = AssignmentValidator.validateTitle(title);
        AssignmentValidator.validateDueDate(dueDate);
        AssignmentValidator.validateHours(estimatedHours);

        Assignment old = assignments.get(index);
        Assignment updated = new Assignment(id, code, cleanTitle, dueDate, estimatedHours);
        updated.setCompleted(old.isCompleted());
        updated.setPriority(priority != null ? priority : old.getPriority());
        assignments.set(index, updated);
        repository.save(repository.loadCourses(), assignments);
        return updated;
    }

    public void deleteAssignment(String id) {
        List<Assignment> assignments = repository.loadAssignments();
        assignments.remove(indexOfAssignment(assignments, id));
        repository.save(repository.loadCourses(), assignments);
    }

    private int indexOfAssignment(List<Assignment> assignments, String id) {
        for (int i = 0; i < assignments.size(); i++) {
            if (assignments.get(i).getId().equals(id)) {
                return i;
            }
        }
        throw new ValidationException("Assignment not found.");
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
        List<Assignment> assignments = repository.loadAssignments();
        assignments.get(indexOfAssignment(assignments, id)).setCompleted(completed);
        repository.save(repository.loadCourses(), assignments);
    }

    // Sprint 3 (F2). Skeleton only: each method is filled in by the story named next to it.

    /**
     * The same assignments as {@link #getAssignments(String)}, sorted. The stored data is not changed.
     * Sorting by course uses the course names, so the service looks them up here.
     */
    public List<Assignment> getAssignments(String courseCode, SortOption sort) {
        Map<String, String> courseNames = new HashMap<>();
        for (Course course : repository.loadCourses()) {
            courseNames.put(course.getCode(), course.getName());
        }
        return new AssignmentSorter().sort(getAssignments(courseCode), sort, courseNames);
    }

    /** True when the assignment is overdue today. Added in S10. */
    public boolean isOverdue(Assignment assignment) {
        return new OverdueChecker(clock).isOverdue(assignment);
    }

    /** Assignments due this week, plus overdue ones, for one course or all when courseCode is null. Added in S11. */
    public List<Assignment> getDueThisWeek(String courseCode) {
        return new WeekFilter(clock).dueThisWeek(getAssignments(courseCode));
    }

    // Sprint 4 (F3). Skeleton only: each method is filled in by the story named next to it.

    /**
     * Hours due on each day for every course, from today for the given number of days. Every day is
     * in the map, 0 when nothing is due. Added in S13.
     */
    public Map<LocalDate, Double> workloadByDay(int days) {
        return new WorkloadCalculator().hoursByDay(getAssignments(null), LocalDate.now(clock), days);
    }

    /** Today's date by the service's clock. The day view starts from it. Added in S15. */
    public LocalDate today() {
        return LocalDate.now(clock);
    }

    /**
     * The incomplete assignments due on one day, for every course: High priority first, then by title
     * (ignoring case). The stored data is not changed. Added in S15.
     */
    public List<Assignment> getDueOn(LocalDate day) {
        List<Assignment> result = new ArrayList<>();
        for (Assignment assignment : repository.loadAssignments()) {
            if (!assignment.isCompleted() && day != null && day.equals(assignment.getDueDate())) {
                result.add(assignment);
            }
        }
        result.sort(Comparator.comparing(Assignment::getPriority)
                .thenComparing(Assignment::getTitle, String.CASE_INSENSITIVE_ORDER));
        return result;
    }

    /**
     * Checks, before anything is saved, whether saving this assignment would put its due day above the
     * daily limit. Pass the id of the assignment being edited, or null for a new one, so the old version
     * of an edited assignment is not counted twice. The fields are checked first, with the same rules and
     * messages as a save, and nothing is stored. Added in S16.
     *
     * <p>A warning is given only when the day ends above the limit and the save adds hours to it, so
     * changing only the title of an assignment on an already full day does not ask again. There is no warning
     * for a day that has already passed, or for an assignment that is completed, because neither adds work.
     */
    public Optional<OverloadWarning> checkOverload(String editingId, String courseCode, String title,
                                                   LocalDate dueDate, double hours) {
        requireExistingCourse(courseCode);
        AssignmentValidator.validateTitle(title);
        AssignmentValidator.validateDueDate(dueDate);
        AssignmentValidator.validateHours(hours);

        List<Assignment> assignments = repository.loadAssignments();
        if (editingId != null && assignments.get(indexOfAssignment(assignments, editingId)).isCompleted()) {
            return Optional.empty();
        }
        if (dueDate.isBefore(today())) {
            return Optional.empty();
        }

        double before = 0;
        double fromOthers = 0;
        for (Assignment other : assignments) {
            if (other.isCompleted() || !dueDate.equals(other.getDueDate())) {
                continue;
            }
            before += other.getEstimatedHours();
            if (!other.getId().equals(editingId)) {
                fromOthers += other.getEstimatedHours();
            }
        }
        double after = fromOthers + hours;
        boolean addsHours = after > before + 1e-9;
        if (addsHours && conflictDetector.isOverloaded(after, dailyLimit)) {
            return Optional.of(new OverloadWarning(dueDate, after, dailyLimit));
        }
        return Optional.empty();
    }

    /** The overloaded days from today for the given number of days, in date order. Added in S14. */
    public List<LocalDate> findOverloadedDays(int days) {
        return conflictDetector.findOverloadedDays(workloadByDay(days), dailyLimit);
    }

    /** The hours a day can hold before it counts as overloaded. Starts at 8. Added in S14. */
    public double getDailyLimit() {
        return dailyLimit;
    }

    /**
     * Changes the daily limit. It must be above 0 and at most 24, otherwise a ValidationException is
     * thrown and the limit stays as it was. The limit is kept while the app is open. Added in S14.
     */
    public void setDailyLimit(double hours) {
        if (Double.isNaN(hours) || hours <= 0 || hours > ConflictDetector.MAX_DAILY_LIMIT) {
            throw new ValidationException("The daily limit must be above 0 and at most "
                    + (int) ConflictDetector.MAX_DAILY_LIMIT + " hours.");
        }
        this.dailyLimit = hours;
    }
}
