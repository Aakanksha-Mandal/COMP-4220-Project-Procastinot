package procrastinot.gui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.time.LocalDate;
import java.util.Map;
import org.junit.Before;
import org.junit.Test;
import procrastinot.gui.AssignmentFormModel.Field;
import procrastinot.logic.PlannerService;
import procrastinot.logic.ValidationException;
import procrastinot.model.Assignment;
import procrastinot.model.Priority;
import procrastinot.storage.InMemoryRepository;

/**
 * Tests the dialog logic with no window. The fake service follows the S3 and S4 rules, so these tests
 * do not wait for those stories. The real rules are tested in the validator tests.
 */
public class AssignmentFormModelTest {

    private static class FakeService extends PlannerService {
        int addCalls;
        int updateCalls;
        String lastId;
        String lastCourse;
        String lastTitle;
        LocalDate lastDue;
        double lastHours;
        Priority lastPriority;

        FakeService() {
            super(new InMemoryRepository());
        }

        private void check(String title, LocalDate due, double hours) {
            if (title == null || title.isBlank()) {
                throw new ValidationException("Title cannot be empty");
            }
            if (due == null) {
                throw new ValidationException("Due date is required");
            }
            if (hours <= 0) {
                throw new ValidationException("Estimated hours must be more than 0");
            }
            if (hours > 100) {
                throw new ValidationException("Estimated hours can be at most 100");
            }
        }

        @Override
        public Assignment addAssignment(String courseCode, String title, LocalDate dueDate, double hours,
                                        Priority priority) {
            check(title, dueDate, hours);
            addCalls++;
            lastCourse = courseCode;
            lastTitle = title;
            lastDue = dueDate;
            lastHours = hours;
            lastPriority = priority;
            return new Assignment("new-id", courseCode, title, dueDate, hours);
        }

        @Override
        public Assignment updateAssignment(String id, String courseCode, String title, LocalDate dueDate,
                                           double hours, Priority priority) {
            check(title, dueDate, hours);
            updateCalls++;
            lastId = id;
            lastCourse = courseCode;
            lastTitle = title;
            lastDue = dueDate;
            lastHours = hours;
            lastPriority = priority;
            return new Assignment(id, courseCode, title, dueDate, hours);
        }
    }

    private FakeService service;
    private AssignmentFormModel addForm;

    @Before
    public void setUp() {
        service = new FakeService();
        addForm = new AssignmentFormModel(service, null);
    }

    @Test
    public void emptyTitleGivesTheTitleMessage() {
        Map<Field, String> messages = addForm.save("", "COMP4220", "2026-11-20", "2");
        assertEquals("Title cannot be empty", messages.get(Field.TITLE));
        assertEquals(0, service.addCalls);
    }

    @Test
    public void hoursThatAreNotANumberGiveAClearMessage() {
        Map<Field, String> messages = addForm.save("Essay", "COMP4220", "2026-11-20", "abc");
        assertEquals(AssignmentFormModel.HOURS_MESSAGE, messages.get(Field.HOURS));
        assertEquals(0, service.addCalls);
    }

    @Test
    public void blankHoursGiveTheSameClearMessage() {
        Map<Field, String> messages = addForm.save("Essay", "COMP4220", "2026-11-20", "  ");
        assertEquals(AssignmentFormModel.HOURS_MESSAGE, messages.get(Field.HOURS));
    }

    @Test
    public void hoursZeroGivesTheHoursMessage() {
        Map<Field, String> messages = addForm.save("Essay", "COMP4220", "2026-11-20", "0");
        assertEquals("Estimated hours must be more than 0", messages.get(Field.HOURS));
        assertEquals(0, service.addCalls);
    }

    @Test
    public void hoursOverOneHundredGivesTheHoursMessage() {
        Map<Field, String> messages = addForm.save("Essay", "COMP4220", "2026-11-20", "100.5");
        assertEquals("Estimated hours can be at most 100", messages.get(Field.HOURS));
    }

    @Test
    public void dateInTheWrongFormatGivesTheDateMessage() {
        Map<Field, String> messages = addForm.save("Essay", "COMP4220", "20/11/2026", "2");
        assertEquals(AssignmentFormModel.DATE_MESSAGE, messages.get(Field.DUE_DATE));
        assertEquals(0, service.addCalls);
    }

    @Test
    public void blankDateGetsTheValidatorsRequiredMessage() {
        Map<Field, String> messages = addForm.save("Essay", "COMP4220", "", "2");
        assertEquals("Due date is required", messages.get(Field.DUE_DATE));
    }

    @Test
    public void severalBadFieldsAreAllReportedTogether() {
        Map<Field, String> messages = addForm.save("Essay", "COMP4220", "tomorrow", "lots");
        assertEquals(2, messages.size());
        assertTrue(messages.containsKey(Field.DUE_DATE));
        assertTrue(messages.containsKey(Field.HOURS));
    }

    @Test
    public void validInputGivesNoMessagesAndPassesTheRightValues() {
        Map<Field, String> messages = addForm.save("Essay", "COMP4220", " 2026-11-20 ", " 2.5 ");
        assertTrue(messages.isEmpty());
        assertEquals(1, service.addCalls);
        assertEquals("COMP4220", service.lastCourse);
        assertEquals("Essay", service.lastTitle);
        assertEquals(LocalDate.of(2026, 11, 20), service.lastDue);
        assertEquals(2.5, service.lastHours, 0.0001);
    }

    @Test
    public void pastDatesAreAccepted() {
        assertTrue(addForm.save("Old task", "COMP4220", "2020-01-01", "1").isEmpty());
    }

    @Test
    public void unknownKindOfMessageGoesToTheGeneralField() {
        assertEquals(Field.GENERAL, AssignmentFormModel.fieldFor("Something else went wrong"));
        assertEquals(Field.COURSE, AssignmentFormModel.fieldFor("Unknown course code"));
    }

    @Test
    public void editModeStartsWithTheCurrentValues() {
        Assignment a = new Assignment("id-7", "COMP3150", "ER diagram", LocalDate.of(2026, 11, 22), 3.5);
        AssignmentFormModel editForm = new AssignmentFormModel(service, a);
        assertTrue(editForm.isEditing());
        assertEquals("ER diagram", editForm.initialTitle());
        assertEquals("COMP3150", editForm.initialCourseCode("COMP4220"));
        assertEquals("2026-11-22", editForm.initialDueDateText());
        assertEquals("3.5", editForm.initialHoursText());
    }

    @Test
    public void wholeHoursAreShownWithoutADecimalInEditMode() {
        Assignment a = new Assignment("id-7", "COMP3150", "ER diagram", LocalDate.of(2026, 11, 22), 4);
        assertEquals("4", new AssignmentFormModel(service, a).initialHoursText());
    }

    @Test
    public void addModeStartsEmptyAndUsesTheSelectedCourse() {
        assertFalse(addForm.isEditing());
        assertEquals("", addForm.initialTitle());
        assertEquals("", addForm.initialDueDateText());
        assertEquals("", addForm.initialHoursText());
        assertEquals("COMP4220", addForm.initialCourseCode("COMP4220"));
        assertNull(addForm.initialCourseCode(null));
    }

    @Test
    public void savingInEditModeUpdatesTheSameAssignmentId() {
        Assignment a = new Assignment("id-7", "COMP3150", "ER diagram", LocalDate.of(2026, 11, 22), 3);
        AssignmentFormModel editForm = new AssignmentFormModel(service, a);
        assertTrue(editForm.save("ER diagram v2", "COMP3150", "2026-11-23", "4").isEmpty());
        assertEquals(1, service.updateCalls);
        assertEquals(0, service.addCalls);
        assertEquals("id-7", service.lastId);
        assertEquals("ER diagram v2", service.lastTitle);
    }

    @Test
    public void failedEditDoesNotCallUpdateWhenTextIsBad() {
        Assignment a = new Assignment("id-7", "COMP3150", "ER diagram", LocalDate.of(2026, 11, 22), 3);
        AssignmentFormModel editForm = new AssignmentFormModel(service, a);
        assertFalse(editForm.save("ER diagram", "COMP3150", "2026-11-22", "x").isEmpty());
        assertEquals(0, service.updateCalls);
    }

    // Sprint 3 (S12): the priority picker

    private Assignment existingWith(Priority priority) {
        Assignment a = new Assignment("id-7", "COMP3150", "ER diagram", LocalDate.of(2026, 11, 22), 3);
        a.setPriority(priority);
        return a;
    }

    @Test
    public void addModeStartsOnMedium() {
        assertEquals(Priority.MEDIUM, addForm.initialPriority());
    }

    @Test
    public void addingWithNoPriorityChosenSavesMedium() {
        assertTrue(addForm.save("Essay", "COMP4220", "2026-11-20", "2").isEmpty());
        assertEquals(Priority.MEDIUM, service.lastPriority);
    }

    @Test
    public void addingPassesEachChosenPriorityToTheService() {
        for (Priority p : Priority.values()) {
            assertTrue(addForm.save("Essay", "COMP4220", "2026-11-20", "2", p).isEmpty());
            assertEquals(p, service.lastPriority);
        }
        assertEquals(3, service.addCalls);
    }

    @Test
    public void editModeStartsWithTheCurrentPriority() {
        assertEquals(Priority.HIGH, new AssignmentFormModel(service, existingWith(Priority.HIGH)).initialPriority());
        assertEquals(Priority.LOW, new AssignmentFormModel(service, existingWith(Priority.LOW)).initialPriority());
    }

    @Test
    public void editingWithNoPriorityChosenKeepsTheCurrentOne() {
        AssignmentFormModel editForm = new AssignmentFormModel(service, existingWith(Priority.HIGH));
        assertTrue(editForm.save("ER diagram", "COMP3150", "2026-11-22", "3").isEmpty());
        assertEquals(Priority.HIGH, service.lastPriority);
    }

    @Test
    public void editingCanChangeThePriority() {
        AssignmentFormModel editForm = new AssignmentFormModel(service, existingWith(Priority.HIGH));
        assertTrue(editForm.save("ER diagram", "COMP3150", "2026-11-22", "3", Priority.LOW).isEmpty());
        assertEquals(Priority.LOW, service.lastPriority);
        assertEquals(1, service.updateCalls);
    }

    @Test
    public void aFailedSaveDoesNotCallTheServiceEvenWithAPriorityChosen() {
        Map<Field, String> messages = addForm.save("", "COMP4220", "2026-11-20", "2", Priority.HIGH);
        assertEquals("Title cannot be empty", messages.get(Field.TITLE));
        assertEquals(0, service.addCalls);

        Map<Field, String> bad = addForm.save("Essay", "COMP4220", "not a date", "2", Priority.HIGH);
        assertEquals(AssignmentFormModel.DATE_MESSAGE, bad.get(Field.DUE_DATE));
        assertEquals(0, service.addCalls);
    }
}
