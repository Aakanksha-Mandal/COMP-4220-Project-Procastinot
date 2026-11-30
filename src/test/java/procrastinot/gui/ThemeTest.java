package procrastinot.gui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.awt.Color;
import java.awt.Font;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.After;
import org.junit.Test;
import procrastinot.model.Priority;

/** The colours of the app: the same course always gets the same colour, and courses get different ones. */
public class ThemeTest {

    @After
    public void clearCourseOrder() {
        Theme.setCourseOrder(List.of());
    }

    @Test
    public void theSameCourseCodeAlwaysGetsTheSameColour() {
        assertEquals(Theme.courseColor("COMP4220"), Theme.courseColor("COMP4220"));
    }

    @Test
    public void letterCaseAndSpacesDoNotChangeTheColour() {
        assertEquals(Theme.courseColor("COMP4220"), Theme.courseColor(" comp4220 "));
    }

    @Test
    public void aMissingCodeGetsTheQuietGreyColour() {
        assertEquals(Theme.TEXT_FAINT, Theme.courseColor(null));
        assertEquals(Theme.TEXT_FAINT, Theme.courseColor("   "));
    }

    @Test
    public void coursesInTheListGetDifferentColoursInListOrder() {
        Theme.setCourseOrder(List.of("COMP4220", "COMP3150", "COMP3300", "COMP4990"));
        Set<Color> colours = new HashSet<>();
        for (String code : List.of("COMP4220", "COMP3150", "COMP3300", "COMP4990")) {
            colours.add(Theme.courseColor(code));
        }
        assertEquals(4, colours.size());
    }

    @Test
    public void tenCoursesStillAllHaveDifferentColours() {
        List<String> codes = List.of("A1", "B2", "C3", "D4", "E5", "F6", "G7", "H8", "I9", "J10");
        Theme.setCourseOrder(codes);
        Set<Color> colours = new HashSet<>();
        for (String code : codes) {
            colours.add(Theme.courseColor(code));
        }
        assertEquals(10, colours.size());
    }

    @Test
    public void theColourFollowsThePlaceInTheListNotTheName() {
        Theme.setCourseOrder(List.of("COMP4220", "COMP3150"));
        Color first = Theme.courseColor("COMP4220");
        Theme.setCourseOrder(List.of("COMP3150", "COMP4220"));
        assertEquals(first, Theme.courseColor("COMP3150"));
    }

    @Test
    public void courseCodesInTheListAreMatchedIgnoringLetterCase() {
        Theme.setCourseOrder(List.of("comp4220", "COMP3150"));
        assertNotEquals(Theme.courseColor("COMP4220"), Theme.courseColor("comp3150"));
        assertEquals(Theme.courseColor("comp4220"), Theme.courseColor("COMP4220"));
    }

    @Test
    public void aCodeNotInTheListStillGetsAStableColour() {
        Theme.setCourseOrder(List.of("COMP4220"));
        assertEquals(Theme.courseColor("MATH1000"), Theme.courseColor("MATH1000"));
        assertNotNull(Theme.courseColor("MATH1000"));
    }

    @Test
    public void everyPriorityHasItsOwnTextColour() {
        Set<Color> colours = new HashSet<>();
        for (Priority p : Priority.values()) {
            colours.add(Theme.priorityText(p));
        }
        assertEquals(3, colours.size());
    }

    @Test
    public void everyPriorityHasItsOwnBackgroundColour() {
        Set<Color> colours = new HashSet<>();
        for (Priority p : Priority.values()) {
            colours.add(Theme.priorityBackground(p));
        }
        assertEquals(3, colours.size());
    }

    @Test
    public void noPriorityIsShownLikeMedium() {
        assertEquals(Theme.priorityText(Priority.MEDIUM), Theme.priorityText(null));
        assertEquals(Theme.priorityBackground(Priority.MEDIUM), Theme.priorityBackground(null));
    }

    @Test
    public void highPriorityIsRedAndLowPriorityIsGreen() {
        assertEquals(Theme.DANGER, Theme.priorityText(Priority.HIGH));
        assertEquals(Theme.SUCCESS, Theme.priorityText(Priority.LOW));
    }

    @Test
    public void fontsCanBeAskedForAtAnotherWeightAndSize() {
        Font bold = Theme.font(Font.BOLD, 2.0f);
        Font plain = Theme.font(Font.PLAIN, 1.0f);
        assertTrue(bold.isBold());
        assertTrue(bold.getSize2D() > plain.getSize2D());
    }
}
