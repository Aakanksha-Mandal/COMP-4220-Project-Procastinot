package procrastinot.logic;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.time.LocalDate;
import org.junit.Test;

// Tests for S16: the facts and the words of the overload warning, plus the shared limit check.
public class OverloadWarningTest {
    private static final LocalDate DAY = LocalDate.of(2026, 12, 2);

    @Test
    public void keepsTheDayTheHoursAndTheLimit() {
        OverloadWarning warning = new OverloadWarning(DAY, 9.5, 8);
        assertEquals(DAY, warning.day());
        assertEquals(9.5, warning.hoursAfter(), 0.0001);
        assertEquals(8.0, warning.limit(), 0.0001);
    }

    @Test
    public void hoursOverIsTheExcessAboveTheLimit() {
        assertEquals(1.5, new OverloadWarning(DAY, 9.5, 8).hoursOver(), 0.0001);
    }

    @Test
    public void messageNamesTheDayTheHoursAndTheLimit() {
        assertEquals("Saving this puts 2026-12-02 at 9.5 hours, which is 1.5 hours above your daily limit of 8.0 hours.",
                new OverloadWarning(DAY, 9.5, 8).message());
    }

    @Test
    public void messageFollowsADifferentLimit() {
        assertEquals("Saving this puts 2026-12-02 at 7.0 hours, which is 2.0 hours above your daily limit of 5.0 hours.",
                new OverloadWarning(DAY, 7, 5).message());
    }

    @Test
    public void limitCheckSaysAboveMeansOverloaded() {
        ConflictDetector detector = new ConflictDetector();
        assertTrue(detector.isOverloaded(8.5, 8));
        assertTrue(detector.isOverloaded(8.001, 8));
    }

    @Test
    public void limitCheckSaysAtOrBelowIsFine() {
        ConflictDetector detector = new ConflictDetector();
        assertFalse(detector.isOverloaded(8, 8));
        assertFalse(detector.isOverloaded(7.5, 8));
        assertFalse(detector.isOverloaded(0, 8));
    }

    @Test
    public void limitCheckIgnoresTinyRoundingErrors() {
        assertFalse(new ConflictDetector().isOverloaded(8.0 + 1e-12, 8));
    }
}
