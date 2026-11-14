package procrastinot;

import static org.junit.Assert.assertEquals;
import org.junit.Test;

/** Temporary: proves CI goes red when a test fails. Removed before merge. */
public class TempFailTest {
    @Test
    public void deliberatelyFails() {
        assertEquals(1, 2);
    }
}
