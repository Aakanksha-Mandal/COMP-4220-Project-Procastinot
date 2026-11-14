package procrastinot.gui;

import java.util.ArrayList;
import java.util.List;
import procrastinot.logic.PlannerService;
import procrastinot.model.Assignment;
import procrastinot.model.Course;

/**
 * Holds what the main window shows: which course is selected and which rows the table has.
 * It has no Swing code, so it can be unit tested. It only calls PlannerService.
 */
public class PlannerPresenter {
    private final PlannerService service;
    private String selectedCode; // null means show all courses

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

    /** Assignments of the selected course, or of every course when nothing is selected. */
    public List<Assignment> getRows() {
        List<Assignment> rows = new ArrayList<>();
        if (selectedCode != null) {
            rows.addAll(service.getAssignments(selectedCode));
            return rows;
        }
        for (Course c : service.getCourses()) {
            rows.addAll(service.getAssignments(c.getCode()));
        }
        return rows;
    }

    /** Text for the empty table, or null when there are rows to show. */
    public String emptyMessage(List<Assignment> rows) {
        if (!rows.isEmpty()) {
            return null;
        }
        if (service.getCourses().isEmpty()) {
            return "No courses yet. Click \"Add course\" on the left to create one, then add your assignments.";
        }
        if (selectedCode != null) {
            return "No assignments for " + selectedCode + " yet. Click \"Add assignment\" to create one.";
        }
        return "No assignments yet. Click \"Add assignment\" to create one.";
    }

    public String statusText(List<Assignment> rows) {
        String scope = selectedCode == null ? "all courses" : selectedCode;
        return rows.size() + " assignment(s) shown for " + scope;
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

    public void deleteAssignment(String id) {
        service.deleteAssignment(id);
    }
}
