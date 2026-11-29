package procrastinot.gui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import org.junit.Before;
import org.junit.Test;
import procrastinot.logic.PlannerService;
import procrastinot.storage.InMemoryRepository;

// Tests for S15: the Day view panel builds and follows the presenter. No window is opened.
public class DayViewPanelTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 11, 30);

    private PlannerService service;
    private DayViewPanel panel;

    @Before
    public void setUp() {
        ZoneId zone = ZoneId.of("UTC");
        service = new PlannerService(new InMemoryRepository(), Clock.fixed(TODAY.atStartOfDay(zone).toInstant(), zone));
        service.addCourse("Software Engineering", "COMP4220");
        service.addAssignment("COMP4220", "Quiz", TODAY, 2);
        service.addAssignment("COMP4220", "Essay", TODAY.plusDays(2), 5);
        service.addAssignment("COMP4220", "Lab", TODAY.plusDays(2), 4.5);
        panel = new DayViewPanel(service);
    }

    @Test
    public void showsFourteenDayRowsWithTodaySelected() {
        assertEquals(14, panel.getDayTable().getRowCount());
        assertEquals(0, panel.getDayTable().getSelectedRow());
        assertEquals(1, panel.getDueTable().getRowCount());
    }

    @Test
    public void clickingADayListsWhatIsDueOnIt() {
        panel.getDayTable().setRowSelectionInterval(2, 2);
        assertEquals(TODAY.plusDays(2), panel.getPresenter().getSelectedDay());
        assertEquals(2, panel.getDueTable().getRowCount());
    }

    @Test
    public void aDayWithNothingDueHasAnEmptyList() {
        panel.getDayTable().setRowSelectionInterval(1, 1);
        assertEquals(0, panel.getDueTable().getRowCount());
    }

    @Test
    public void overloadedDayIsMarkedInTheTable() {
        assertEquals("OVERLOADED (1.5 h over)", panel.getDayTable().getValueAt(2, 3));
        assertEquals("OK", panel.getDayTable().getValueAt(0, 3));
    }

    @Test
    public void refreshPicksUpNewWorkAndKeepsTheSelectedDay() {
        panel.getDayTable().setRowSelectionInterval(4, 4);
        service.addAssignment("COMP4220", "Report", TODAY.plusDays(4), 3);
        panel.refresh();
        assertEquals(4, panel.getDayTable().getSelectedRow());
        assertEquals(1, panel.getDueTable().getRowCount());
        assertEquals("3.0", panel.getDayTable().getValueAt(4, 2));
    }

    @Test
    public void refreshFollowsAChangedLimit() {
        service.setDailyLimit(10);
        panel.refresh();
        assertEquals("OK", panel.getDayTable().getValueAt(2, 3));
        service.setDailyLimit(2);
        panel.refresh();
        assertTrue(panel.getDayTable().getValueAt(0, 3).toString().startsWith("OK"));
        assertTrue(panel.getDayTable().getValueAt(2, 3).toString().startsWith("OVERLOADED"));
    }
}
