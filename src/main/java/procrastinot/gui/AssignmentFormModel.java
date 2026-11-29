package procrastinot.gui;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import procrastinot.logic.OverloadWarning;
import procrastinot.logic.PlannerService;
import procrastinot.logic.ValidationException;
import procrastinot.model.Assignment;
import procrastinot.model.Priority;

/**
 * The logic behind the add and edit assignment dialog. It has no Swing code.
 * It turns the typed text into values, asks PlannerService (which uses the validator) to save,
 * and returns the messages to show next to each field. The validator's own wording is shown as is.
 */
public class AssignmentFormModel {

    public enum Field { TITLE, COURSE, DUE_DATE, HOURS, GENERAL }

    static final String DATE_MESSAGE = "Enter the due date as yyyy-MM-dd, for example 2026-11-20";
    static final String HOURS_MESSAGE = "Enter hours as a number, for example 2.5";

    private final PlannerService service;
    private final Assignment existing; // null when adding
    private boolean stored;

    public AssignmentFormModel(PlannerService service, Assignment existing) {
        this.service = service;
        this.existing = existing;
    }

    public boolean isEditing() {
        return existing != null;
    }

    // Starting values for the dialog fields

    public String initialTitle() {
        return existing == null ? "" : existing.getTitle();
    }

    /** The course to pre-select: the edited assignment's course, otherwise the given default (may be null). */
    public String initialCourseCode(String defaultCode) {
        return existing == null ? defaultCode : existing.getCourseCode();
    }

    public String initialDueDateText() {
        return existing == null || existing.getDueDate() == null ? "" : existing.getDueDate().toString();
    }

    public String initialHoursText() {
        if (existing == null) {
            return "";
        }
        double hours = existing.getEstimatedHours();
        return hours == Math.rint(hours) ? String.valueOf((long) hours) : String.valueOf(hours);
    }

    /** The priority to pre-select: the edited assignment's priority, otherwise Medium. */
    public Priority initialPriority() {
        return existing == null ? Priority.MEDIUM : existing.getPriority();
    }

    /** Saves with no priority chosen: a new assignment gets Medium and an edited one keeps its priority. */
    public Map<Field, String> save(String title, String courseCode, String dueDateText, String hoursText) {
        return save(title, courseCode, dueDateText, hoursText, null);
    }

    /**
     * Tries to save, without asking about an overloaded day. Returns an empty map when it worked, otherwise
     * one message per field. Nothing is stored when there is a message. A null priority means "none chosen"
     * (see {@link #initialPriority()}).
     */
    public Map<Field, String> save(String title, String courseCode, String dueDateText, String hoursText,
                                   Priority priority) {
        return save(title, courseCode, dueDateText, hoursText, priority, null);
    }

    /** True when the last call to save stored the assignment. It is false after a message or a "No" answer. */
    public boolean wasStored() {
        return stored;
    }

    /**
     * Like the save above, but when saving would put the due day above the daily limit (S16), it first asks
     * confirmOverload with the warning. The question is asked only after every field is valid. When the answer
     * is false, nothing is stored and the map is empty, so the caller checks {@link #wasStored()}. A null
     * confirmOverload saves without asking.
     */
    public Map<Field, String> save(String title, String courseCode, String dueDateText, String hoursText,
                                   Priority priority, Predicate<OverloadWarning> confirmOverload) {
        stored = false;
        Map<Field, String> messages = new EnumMap<>(Field.class);

        LocalDate dueDate = null;
        String dateText = dueDateText == null ? "" : dueDateText.trim();
        if (!dateText.isEmpty()) {
            try {
                dueDate = LocalDate.parse(dateText);
            } catch (DateTimeParseException e) {
                messages.put(Field.DUE_DATE, DATE_MESSAGE);
            }
        }

        double hours = 0;
        try {
            hours = Double.parseDouble(hoursText == null ? "" : hoursText.trim());
            if (Double.isNaN(hours) || Double.isInfinite(hours)) {
                messages.put(Field.HOURS, HOURS_MESSAGE);
            }
        } catch (NumberFormatException e) {
            messages.put(Field.HOURS, HOURS_MESSAGE);
        }

        if (!messages.isEmpty()) {
            return messages;
        }

        // A blank date goes on as null so the validator gives its own "required" message.
        Priority chosen = priority == null ? initialPriority() : priority;
        try {
            if (confirmOverload != null) {
                Optional<OverloadWarning> warning = service.checkOverload(
                        existing == null ? null : existing.getId(), courseCode, title, dueDate, hours);
                if (warning.isPresent() && !confirmOverload.test(warning.get())) {
                    return messages; // the student answered No: nothing is stored
                }
            }
            if (existing == null) {
                service.addAssignment(courseCode, title, dueDate, hours, chosen);
            } else {
                service.updateAssignment(existing.getId(), courseCode, title, dueDate, hours, chosen);
            }
            stored = true;
        } catch (ValidationException e) {
            messages.put(fieldFor(e.getMessage()), e.getMessage());
        }
        return messages;
    }

    /** Picks the field a validator message belongs to, by the word it uses. Anything else is general. */
    static Field fieldFor(String message) {
        String m = message == null ? "" : message.toLowerCase();
        if (m.contains("title")) {
            return Field.TITLE;
        }
        if (m.contains("due") || m.contains("date")) {
            return Field.DUE_DATE;
        }
        if (m.contains("hour")) {
            return Field.HOURS;
        }
        if (m.contains("course")) {
            return Field.COURSE;
        }
        return Field.GENERAL;
    }
}
