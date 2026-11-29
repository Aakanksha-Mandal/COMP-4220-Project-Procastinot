package procrastinot.gui;

import static org.junit.Assert.assertEquals;

import java.time.LocalDate;
import org.junit.Test;

public class DayRowTest {
    private static final LocalDate DAY = LocalDate.of(2026, 12, 1);

    @Test
    public void hoursOverIsTheExcessOnAnOverloadedDay() {
        DayRow row = new DayRow(DAY, 9.5, 8, true, false);
        assertEquals(1.5, row.hoursOver(), 0.0001);
    }

    @Test
    public void hoursOverIsZeroWhenNotOverloaded() {
        assertEquals(0.0, new DayRow(DAY, 8, 8, false, false).hoursOver(), 0.0001);
        assertEquals(0.0, new DayRow(DAY, 3, 8, false, true).hoursOver(), 0.0001);
    }
}
