package procrastinot.model;

import java.time.LocalDate;

/** One piece of work for a course. It belongs to a course by course code. */
public class Assignment {
    private String id;
    private String courseCode;
    private String title;
    private LocalDate dueDate;
    private double estimatedHours;
    private boolean completed;

    public Assignment(String id, String courseCode, String title, LocalDate dueDate, double estimatedHours) {
        this.id = id;
        this.courseCode = courseCode;
        this.title = title;
        this.dueDate = dueDate;
        this.estimatedHours = estimatedHours;
        this.completed = false;
    }

    public String getId() {
        return id;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public double getEstimatedHours() {
        return estimatedHours;
    }

    public void setEstimatedHours(double estimatedHours) {
        this.estimatedHours = estimatedHours;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }
}
