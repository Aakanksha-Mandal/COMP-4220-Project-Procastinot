package procrastinot.gui;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import procrastinot.logic.PlannerService;
import procrastinot.logic.SortOption;
import procrastinot.model.Assignment;
import procrastinot.model.Course;

/**
 * Holds what the main window shows: which course is selected, how the rows are sorted, whether only
 * work due this week is shown, and which rows the table has. It has no Swing code, so it can be
 * unit tested. It only calls PlannerService: the window never sorts, filters or decides "overdue" itself.
 */
public class PlannerPresenter {
    private final PlannerService service;
    private String selectedCode; // null means show all courses
    private SortOption sortOption = SortOption.DUE_DATE;
    private boolean dueThisWeekOnly;

    public PlannerPresenter(PlannerService service) {
        this.service = service;
    }

    public List<Course> getCourses() {
        return service.getCourses();
    }

    public String getSelectedCode() {
        return selectedCode;
    }

    public void selectCourse(String code) {
        this.selectedCode = code;
    }

    public void showAll() {
        this.selectedCode = null;
    }

    /** Drops the selection when the selected course no longer exists (for example after a delete). */
    public void reconcileSelection() {
        if (selectedCode == null) {
            return;
        }
        for (Course c : service.getCourses()) {
            if (c.getCode().equals(selectedCode)) {
                return;
            }
        }
        selectedCode = null;
    }

    // Sort and "due this week"

    public SortOption getSortOption() {
        return sortOption;
    }

    /** Setting null puts the sort back to the default, due date. */
    public void setSortOption(SortOption option) {
        this.sortOption = option == null ? SortOption.DUE_DATE : option;
    }

    public boolean isDueThisWeekOnly() {
        return dueThisWeekOnly;
    }

    public void setDueThisWeekOnly(boolean dueThisWeekOnly) {
        this.dueThisWeekOnly = dueThisWeekOnly;
    }

    /** The words the sort control shows for each option. */
    public static String sortLabel(SortOption option) {
        switch (option) {
            case PRIORITY:
                return "Priority";
            case COURSE:
                return "Course";
            case DUE_DATE:
            default:
                return "Due date";
        }
    }

    /**
     * Assignments of the selected course, or of every course when nothing is selected, in the chosen
     * sort order. With "due this week" on, only the rows the service says are due this week (or
     * overdue) are kept, still in the chosen sort order.
     */
    public List<Assignment> getRows() {
        List<Assignment> sorted = service.getAssignments(selectedCode, sortOption);
        if (!dueThisWeekOnly) {
            return new ArrayList<>(sorted);
        }
        Set<String> dueIds = new HashSet<>();
        for (Assignment a : service.getDueThisWeek(selectedCode)) {
            dueIds.add(a.getId());
        }
        List<Assignment> rows = new ArrayList<>();
        for (Assignment a : sorted) {
            if (dueIds.contains(a.getId())) {
                rows.add(a);
            }
        }
        return rows;
    }

    /** True when the service says this assignment is overdue today. The window uses it to colour the row. */
    public boolean isOverdue(Assignment assignment) {
        return service.isOverdue(assignment);
    }

    /** Text for the empty table, or null when there are rows to show. */
    public String emptyMessage(List<Assignment> rows) {
        if (!rows.isEmpty()) {
            return null;
        }
        if (service.getCourses().isEmpty()) {
            return "No courses yet. Click \"Add course\" on the left to create one, then add your assignments.";
        }
        if (dueThisWeekOnly) {
            String scope = selectedCode == null ? "" : " for " + selectedCode;
            return "Nothing is due this week" + scope + ", and nothing is overdue. "
                    + "Turn off \"Due this week\" to see every assignment.";
        }
        if (selectedCode != null) {
            return "No assignments for " + selectedCode + " yet. Click \"Add assignment\" to create one.";
        }
        return "No assignments yet. Click \"Add assignment\" to create one.";
    }

    public String statusText(List<Assignment> rows) {
        String scope = selectedCode == null ? "all courses" : selectedCode;
        StringBuilder text = new StringBuilder(rows.size() + " assignment(s) shown for " + scope);
        if (dueThisWeekOnly) {
            text.append(" (due this week)");
        }
        int overdue = 0;
        for (Assignment a : rows) {
            if (service.isOverdue(a)) {
                overdue++;
            }
        }
        if (overdue > 0) {
            text.append(", ").append(overdue).append(" overdue");
        }
        return text.toString();
    }

    /** The three numbers on the summary cards above the table. */
    public record Summary(int overdue, int dueThisWeek, int overloadedDays) {
    }

    /**
     * Counts across every course (not only the selected one): overdue assignments, assignments due in the
     * next 7 days that are not overdue yet, and overloaded days in the next 14. All of it comes from PlannerService.
     */
    public Summary getSummary() {
        int overdue = 0;
        for (Assignment a : service.getAssignments(null)) {
            if (service.isOverdue(a)) {
                overdue++;
            }
        }
        int dueSoon = 0;
        for (Assignment a : service.getDueThisWeek(null)) {
            if (!service.isOverdue(a)) { // the week list also holds the overdue ones
                dueSoon++;
            }
        }
        return new Summary(overdue, dueSoon, service.findOverloadedDays(DayViewPresenter.DAYS).size());
    }

    // Actions. Each one passes straight to PlannerService. A ValidationException is left for the window to show.

    public Course addCourse(String name, String code) {
        return service.addCourse(name, code);
    }

    public Course updateCourse(String oldCode, String name, String newCode) {
        Course updated = service.updateCourse(oldCode, name, newCode);
        if (oldCode.equals(selectedCode)) {
            selectedCode = updated.getCode();
        }
        return updated;
    }

    public void deleteCourse(String code) {
        service.deleteCourse(code);
        reconcileSelection();
    }

    /** Marks an assignment as done or not done. The service keeps the change in the file. */
    public void setCompleted(String id, boolean completed) {
        service.markCompleted(id, completed);
    }

    public void deleteAssignment(String id) {
        service.deleteAssignment(id);
    }
}
