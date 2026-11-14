package procrastinot.logic;

import java.time.LocalDate;

/** Rules for an assignment's title, due date and estimated hours. */
public final class AssignmentValidator {
    public static final int MAX_TITLE_LENGTH = 100;
    public static final double MAX_HOURS = 100;

    private AssignmentValidator() {
    }

    /** Returns the title without surrounding spaces, or throws if it breaks a rule. */
    public static String validateTitle(String title) {
        String trimmed = title == null ? "" : title.trim();
        if (trimmed.isEmpty()) {
            throw new ValidationException("Title is required.");
        }
        if (trimmed.length() > MAX_TITLE_LENGTH) {
            throw new ValidationException("Title must be at most " + MAX_TITLE_LENGTH + " characters.");
        }
        return trimmed;
    }

    /** Past dates are allowed, so only a missing date is rejected. */
    public static void validateDueDate(LocalDate dueDate) {
        if (dueDate == null) {
            throw new ValidationException("Due date is required.");
        }
    }

    public static void validateHours(double hours) {
        if (Double.isNaN(hours) || hours <= 0 || hours > MAX_HOURS) {
            throw new ValidationException("Hours must be above 0 and at most " + (int) MAX_HOURS + ".");
        }
    }
}
