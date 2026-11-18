package procrastinot.logic;

public final class CourseValidator {
    public static final int MAX_NAME_LENGTH = 60;
    public static final int MIN_CODE_LENGTH = 2;
    public static final int MAX_CODE_LENGTH = 10;

    private CourseValidator() {
    }

    public static String validateName(String name) {
        String trimmed = name == null ? "" : name.trim();
        if (trimmed.isEmpty()) {
            throw new ValidationException("Course name is required.");
        }
        if (trimmed.length() > MAX_NAME_LENGTH) {
            throw new ValidationException("Course name must be at most " + MAX_NAME_LENGTH + " characters.");
        }
        return trimmed;
    }

    public static String validateCode(String code) {
        String trimmed = code == null ? "" : code.trim();
        if (!trimmed.matches("[A-Za-z0-9]{2,10}")) {
            throw new ValidationException(
                    "Course code must be " + MIN_CODE_LENGTH + " to " + MAX_CODE_LENGTH + " letters or digits.");
        }
        return trimmed.toUpperCase();
    }
}