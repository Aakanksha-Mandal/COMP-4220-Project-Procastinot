package procrastinot.logic;

import java.time.LocalDate;
import java.util.Locale;

/**
 * What the window tells the student before a save that would put a day above the daily limit (S16):
 * which day, how many hours it would hold after the save, and the limit it is compared with.
 */
public record OverloadWarning(LocalDate day, double hoursAfter, double limit) {

    /** How many hours the day would be above the limit. */
    public double hoursOver() {
        return hoursAfter - limit;
    }

    /** The sentence shown in the warning. The window adds the question "Save anyway?". */
    public String message() {
        return String.format(Locale.ROOT,
                "Saving this puts %s at %.1f hours, which is %.1f hours above your daily limit of %.1f hours.",
                day, hoursAfter, hoursOver(), limit);
    }
}
