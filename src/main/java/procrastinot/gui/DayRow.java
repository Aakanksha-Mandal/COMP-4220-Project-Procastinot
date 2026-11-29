package procrastinot.gui;

import java.time.LocalDate;

/** One line of the day view: a day, the hours due on it, the limit it is compared with and its flags. */
public record DayRow(LocalDate day, double hours, double limit, boolean overloaded, boolean today) {

    /** How many hours the day is above the limit, or 0 when it is not overloaded. */
    public double hoursOver() {
        return overloaded ? hours - limit : 0;
    }
}
