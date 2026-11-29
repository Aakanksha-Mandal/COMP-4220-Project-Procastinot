package procrastinot.gui;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import procrastinot.logic.PlannerService;
import procrastinot.model.Assignment;

/**
 * Holds what the Day view tab shows (S15): the next 14 days with the hours due on each, which days
 * are overloaded, which day is selected and what is due on it. It has no Swing code, so it can be unit
 * tested. It only asks PlannerService: the window never adds up hours or decides "overloaded" itself.
 */
public class DayViewPresenter {
    /** How many days the view shows, starting with today. */
    public static final int DAYS = 14;

    private static final DateTimeFormatter WEEKDAY = DateTimeFormatter.ofPattern("EEE", Locale.ENGLISH);
    private static final DateTimeFormatter LONG_DAY = DateTimeFormatter.ofPattern("EEE, MMM d", Locale.ENGLISH);

    private final PlannerService service;
    private LocalDate selectedDay;

    public DayViewPresenter(PlannerService service) {
        this.service = service;
    }

    /** One row per day, today first, in date order. Read fresh from the service on every call. */
    public List<DayRow> getRows() {
        LocalDate today = service.today();
        double limit = service.getDailyLimit();
        Map<LocalDate, Double> workload = service.workloadByDay(DAYS);
        Set<LocalDate> overloaded = new HashSet<>(service.findOverloadedDays(DAYS));
        List<DayRow> rows = new ArrayList<>();
        for (Map.Entry<LocalDate, Double> entry : workload.entrySet()) {
            LocalDate day = entry.getKey();
            rows.add(new DayRow(day, entry.getValue(), limit, overloaded.contains(day), day.equals(today)));
        }
        return rows;
    }

    public double getLimit() {
        return service.getDailyLimit();
    }

    /** Changes the daily limit through the service. A ValidationException is left for the window to show. */
    public void setLimit(double hours) {
        service.setDailyLimit(hours);
    }

    // Selected day

    /** The selected day. It is today until a day in the view is chosen. */
    public LocalDate getSelectedDay() {
        LocalDate today = service.today();
        if (selectedDay == null || selectedDay.isBefore(today) || selectedDay.isAfter(today.plusDays(DAYS - 1L))) {
            return today;
        }
        return selectedDay;
    }

    /** Selects a day. A day outside the 14 shown is ignored, and null goes back to today. */
    public void selectDay(LocalDate day) {
        LocalDate today = service.today();
        if (day == null) {
            selectedDay = null;
        } else if (!day.isBefore(today) && !day.isAfter(today.plusDays(DAYS - 1L))) {
            selectedDay = day;
        }
    }

    /** What is due on the selected day: incomplete work only, High priority first. */
    public List<Assignment> getSelectedAssignments() {
        return service.getDueOn(getSelectedDay());
    }

    // Words shown in the window

    /** One line above the table, such as "2 of the next 14 days are above the 8.0 h limit." */
    public String summaryText(List<DayRow> rows) {
        int count = 0;
        for (DayRow row : rows) {
            if (row.overloaded()) {
                count++;
            }
        }
        String limit = hoursText(service.getDailyLimit());
        if (count == 0) {
            return "No day in the next " + DAYS + " is above the " + limit + " limit.";
        }
        String verb = count == 1 ? "is" : "are";
        return count + " of the next " + DAYS + " days " + verb + " above the " + limit + " limit.";
    }

    /** The date column, with a marker on today. */
    public static String dateText(DayRow row) {
        return row.today() ? row.day() + " (today)" : row.day().toString();
    }

    public static String weekdayText(LocalDate day) {
        return day.format(WEEKDAY);
    }

    /** Hours with one decimal and the unit, such as "6.5 h". */
    public static String hoursText(double hours) {
        return String.format(Locale.ROOT, "%.1f h", hours);
    }

    /** The status column. Overloaded days say it in words, so the state is not only a colour. */
    public static String statusText(DayRow row) {
        if (row.overloaded()) {
            return "OVERLOADED (" + hoursText(row.hoursOver()) + " over)";
        }
        return "OK";
    }

    /** The heading above the list of what is due on the selected day. */
    public String detailHeading(List<DayRow> rows) {
        LocalDate day = getSelectedDay();
        String text = "Due on " + day.format(LONG_DAY);
        for (DayRow row : rows) {
            if (row.day().equals(day)) {
                text += ": " + hoursText(row.hours());
                if (row.overloaded()) {
                    text += ", " + hoursText(row.hoursOver()) + " over the " + hoursText(row.limit()) + " limit";
                }
            }
        }
        return text;
    }

    /** Text for the empty list on the right, or null when something is due on the selected day. */
    public String detailEmptyMessage(List<Assignment> due) {
        if (!due.isEmpty()) {
            return null;
        }
        return "Nothing is due on " + getSelectedDay().format(LONG_DAY) + ".";
    }
}
