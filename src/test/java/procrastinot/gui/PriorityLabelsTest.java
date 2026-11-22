package procrastinot.gui;

import static org.junit.Assert.assertEquals;

import org.junit.Test;
import procrastinot.model.Priority;

/** The words the window shows for each priority. */
public class PriorityLabelsTest {

    @Test
    public void everyPriorityHasAReadableLabel() {
        assertEquals("High", PriorityLabels.label(Priority.HIGH));
        assertEquals("Medium", PriorityLabels.label(Priority.MEDIUM));
        assertEquals("Low", PriorityLabels.label(Priority.LOW));
    }

    @Test
    public void noPriorityIsShownAsMedium() {
        assertEquals("Medium", PriorityLabels.label(null));
    }
}
