package procrastinot.logic;

/** Thrown when input breaks a rule. The message is written so the GUI can show it as is. */
public class ValidationException extends RuntimeException {

    public ValidationException(String message) {
        super(message);
    }
}
