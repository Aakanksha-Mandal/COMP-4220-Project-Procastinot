package procrastinot.gui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import org.junit.Before;
import org.junit.Test;
import procrastinot.logic.OverloadWarning;
import procrastinot.logic.PlannerService;
import procrastinot.model.Assignment;
import procrastinot.model.Priority;
import procrastinot.storage.InMemoryRepository;

// Tests for S16: the add and edit form asks before a save that overloads a day. No window is opened.
// Today is Monday Nov 30, 2026. The day used below already holds 5 hours and the limit is 8.
public class AssignmentFormModelOverloadTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 11, 30);
    private static final LocalDate DAY = TODAY.plusDays(2);
    private static final String DAY_TEXT = DAY.toString();
    private static final double DELTA = 0.0001;

    private PlannerService service;
    private Assignment base;

    /** Records the warnings it is asked about and answers the same way every time. */
    private static class Answer implements Predicate<OverloadWarning> {
        final boolean reply;
        final List<OverloadWarning> asked = new ArrayList<>();

        Answer(boolean reply) {
            this.reply = reply;
        }

        @Override
        public boolean test(OverloadWarning warning) {
            asked.add(warning);
            return reply;
        }
    }

    @Before
    public void setUp() {
        ZoneId zone = ZoneId.of("UTC");
        service = new PlannerService(new InMemoryRepository(), Clock.fixed(TODAY.atStartOfDay(zone).toInstant(), zone));
        service.addCourse("Software Engineering", "COMP4220");
        base = service.addAssignment("COMP4220", "Base work", DAY, 5);
    }

    private Assignment stored(String title) {
        for (Assignment a : service.getAssignments(null)) {
            if (a.getTitle().equals(title)) {
                return a;
            }
        }
        return null;
    }

    private Map<AssignmentFormModel.Field, String> saveNew(String title, String dateText, String hoursText,
                                                           Predicate<OverloadWarning> confirm) {
        return new AssignmentFormModel(service, null).save(title, "COMP4220", dateText, hoursText, Priority.HIGH, confirm);
    }

    // Adding

    @Test
    public void whenTheDayWouldBeOverloadedTheWarningIsAsked() {
        Answer yes = new Answer(true);
        saveNew("Lab", DAY_TEXT, "4", yes);
        assertEquals(1, yes.asked.size());
        assertEquals(DAY, yes.asked.get(0).day());
        assertEquals(9.0, yes.asked.get(0).hoursAfter(), DELTA);
        assertEquals(8.0, yes.asked.get(0).limit(), DELTA);
    }

    @Test
    public void yesSavesTheAssignment() {
        AssignmentFormModel model = new AssignmentFormModel(service, null);
        Map<AssignmentFormModel.Field, String> messages =
                model.save("Lab", "COMP4220", DAY_TEXT, "4", Priority.HIGH, new Answer(true));
        assertTrue(messages.isEmpty());
        assertTrue(model.wasStored());
        assertNotNull(stored("Lab"));
        assertEquals(Priority.HIGH, stored("Lab").getPriority());
        assertEquals(9.0, service.workloadByDay(14).get(DAY), DELTA);
    }

    @Test
    public void noStoresNothingAndGivesNoMessage() {
        AssignmentFormModel model = new AssignmentFormModel(service, null);
        Map<AssignmentFormModel.Field, String> messages =
                model.save("Lab", "COMP4220", DAY_TEXT, "4", Priority.HIGH, new Answer(false));
        assertTrue(messages.isEmpty());
        assertFalse(model.wasStored());
        assertEquals(1, service.getAssignments(null).size());
        assertEquals(5.0, service.workloadByDay(14).get(DAY), DELTA);
    }

    @Test
    public void noQuestionWhenTheDayStaysUnderTheLimit() {
        Answer no = new Answer(false);
        AssignmentFormModel model = new AssignmentFormModel(service, null);
        Map<AssignmentFormModel.Field, String> messages =
                model.save("Small", "COMP4220", DAY_TEXT, "2", Priority.MEDIUM, no);
        assertTrue(messages.isEmpty());
        assertTrue(no.asked.isEmpty());
        assertTrue(model.wasStored());
        assertNotNull(stored("Small"));
    }

    @Test
    public void noQuestionWhenTheDayLandsExactlyOnTheLimit() {
        Answer no = new Answer(false);
        saveNew("Exact", DAY_TEXT, "3", no);
        assertTrue(no.asked.isEmpty());
        assertNotNull(stored("Exact"));
    }

    // The question comes only after the fields are valid

    @Test
    public void aBlankTitleShowsItsMessageAndAsksNothing() {
        Answer yes = new Answer(true);
        Map<AssignmentFormModel.Field, String> messages = saveNew("  ", DAY_TEXT, "4", yes);
        assertTrue(messages.containsKey(AssignmentFormModel.Field.TITLE));
        assertTrue(yes.asked.isEmpty());
        assertEquals(1, service.getAssignments(null).size());
    }

    @Test
    public void aBadDateShowsItsMessageAndAsksNothing() {
        Answer yes = new Answer(true);
        Map<AssignmentFormModel.Field, String> messages = saveNew("Lab", "tomorrow", "4", yes);
        assertTrue(messages.containsKey(AssignmentFormModel.Field.DUE_DATE));
        assertTrue(yes.asked.isEmpty());
    }

    @Test
    public void aBlankDateShowsItsMessageAndAsksNothing() {
        Answer yes = new Answer(true);
        Map<AssignmentFormModel.Field, String> messages = saveNew("Lab", "", "4", yes);
        assertTrue(messages.containsKey(AssignmentFormModel.Field.DUE_DATE));
        assertTrue(yes.asked.isEmpty());
    }

    @Test
    public void badHoursShowTheirMessageAndAskNothing() {
        Answer yes = new Answer(true);
        assertTrue(saveNew("Lab", DAY_TEXT, "lots", yes).containsKey(AssignmentFormModel.Field.HOURS));
        assertTrue(saveNew("Lab", DAY_TEXT, "0", yes).containsKey(AssignmentFormModel.Field.HOURS));
        assertTrue(yes.asked.isEmpty());
    }

    @Test
    public void anUnknownCourseShowsItsMessageAndAsksNothing() {
        Answer yes = new Answer(true);
        Map<AssignmentFormModel.Field, String> messages = new AssignmentFormModel(service, null)
                .save("Lab", "NOPE99", DAY_TEXT, "4", Priority.HIGH, yes);
        assertTrue(messages.containsKey(AssignmentFormModel.Field.COURSE));
        assertTrue(yes.asked.isEmpty());
    }

    // Editing

    @Test
    public void changingOnlyTheTitleOnAFullDayDoesNotAsk() {
        service.addAssignment("COMP4220", "Other", DAY, 3);
        Answer no = new Answer(false);
        AssignmentFormModel model = new AssignmentFormModel(service, base);
        Map<AssignmentFormModel.Field, String> messages =
                model.save("Base renamed", "COMP4220", DAY_TEXT, "5", Priority.MEDIUM, no);
        assertTrue(messages.isEmpty());
        assertTrue(no.asked.isEmpty());
        assertNotNull(stored("Base renamed"));
    }

    @Test
    public void raisingHoursPastTheLimitAsksAndNoKeepsTheOldHours() {
        service.addAssignment("COMP4220", "Other", DAY, 2);
        Answer no = new Answer(false);
        AssignmentFormModel model = new AssignmentFormModel(service, base);
        model.save("Base work", "COMP4220", DAY_TEXT, "7", Priority.MEDIUM, no);
        assertEquals(1, no.asked.size());
        assertEquals(9.0, no.asked.get(0).hoursAfter(), DELTA);
        assertFalse(model.wasStored());
        assertEquals(5.0, stored("Base work").getEstimatedHours(), DELTA);
    }

    @Test
    public void raisingHoursPastTheLimitAndYesSavesTheNewHours() {
        service.addAssignment("COMP4220", "Other", DAY, 2);
        AssignmentFormModel model = new AssignmentFormModel(service, base);
        model.save("Base work", "COMP4220", DAY_TEXT, "7", Priority.MEDIUM, new Answer(true));
        assertTrue(model.wasStored());
        assertEquals(7.0, stored("Base work").getEstimatedHours(), DELTA);
    }

    // Saving without a question

    @Test
    public void withoutAnAnswerFunctionItSavesWithoutAsking() {
        AssignmentFormModel model = new AssignmentFormModel(service, null);
        Map<AssignmentFormModel.Field, String> messages =
                model.save("Lab", "COMP4220", DAY_TEXT, "4", Priority.HIGH, null);
        assertTrue(messages.isEmpty());
        assertTrue(model.wasStored());
        assertNotNull(stored("Lab"));
    }

    @Test
    public void theEarlierSaveMethodsStillSaveWithoutAsking() {
        AssignmentFormModel model = new AssignmentFormModel(service, null);
        assertTrue(model.save("Lab", "COMP4220", DAY_TEXT, "4", Priority.HIGH).isEmpty());
        assertTrue(model.wasStored());
        assertTrue(new AssignmentFormModel(service, null).save("Lab 2", "COMP4220", DAY_TEXT, "4").isEmpty());
        assertNotNull(stored("Lab"));
        assertNotNull(stored("Lab 2"));
    }

    @Test
    public void wasStoredStartsFalseAndResetsOnTheNextSave() {
        AssignmentFormModel model = new AssignmentFormModel(service, null);
        assertFalse(model.wasStored());
        model.save("Fine", "COMP4220", DAY_TEXT, "1", Priority.LOW, new Answer(true));
        assertTrue(model.wasStored());
        model.save("", "COMP4220", DAY_TEXT, "1", Priority.LOW, new Answer(true));
        assertFalse(model.wasStored());
    }
}
