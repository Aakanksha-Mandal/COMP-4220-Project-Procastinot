package procrastinot.storage;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import procrastinot.model.Assignment;
import procrastinot.model.Course;
import procrastinot.model.Priority;
import procrastinot.logic.PlannerService;

/** The priority field in the real JSON file (skeleton for P-16; S8 adds the full set of file tests). */
public class PriorityFileTest {
    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    @Test
    public void fileWrittenBeforeSprint3HasNoPriorityAndLoadsAsMedium() throws IOException {
        Path file = folder.newFile("old-data.json").toPath();
        Files.writeString(file, "{\"courses\":[{\"name\":\"Software Engineering\",\"code\":\"COMP4220\"}],"
                + "\"assignments\":[{\"id\":\"old-1\",\"courseCode\":\"COMP4220\",\"title\":\"Old quiz\","
                + "\"dueDate\":\"2026-11-20\",\"estimatedHours\":2.0,\"completed\":false}]}",
                StandardCharsets.UTF_8);

        List<Assignment> loaded = new JsonFileRepository(file).loadAssignments();

        assertEquals(1, loaded.size());
        assertEquals(Priority.MEDIUM, loaded.get(0).getPriority());
    }

    @Test
    public void priorityIsSavedAndLoadedByName() throws IOException {
        Path file = folder.getRoot().toPath().resolve("data.json");
        Assignment a = new Assignment("id-1", "COMP4220", "Quiz", LocalDate.of(2026, 11, 20), 2);
        a.setPriority(Priority.LOW);
        List<Course> courses = new ArrayList<>();
        courses.add(new Course("Software Engineering", "COMP4220"));
        List<Assignment> assignments = new ArrayList<>();
        assignments.add(a);

        new JsonFileRepository(file).save(courses, assignments);

        assertTrue(Files.readString(file, StandardCharsets.UTF_8).contains("\"priority\": \"LOW\""));
        assertEquals(Priority.LOW, new JsonFileRepository(file).loadAssignments().get(0).getPriority());
    }

    @Test
    public void eachPrioritySetThroughTheServiceSurvivesANewService() {
        Path file = folder.getRoot().toPath().resolve("service-data.json");
        PlannerService service = new PlannerService(new JsonFileRepository(file));
        service.addCourse("Software Engineering", "COMP4220");
        for (Priority p : Priority.values()) {
            service.addAssignment("COMP4220", "Task " + p, LocalDate.of(2026, 11, 27), 2, p);
        }

        List<Assignment> loaded = new PlannerService(new JsonFileRepository(file)).getAssignments(null);

        assertEquals(3, loaded.size());
        for (Assignment a : loaded) {
            // each title was made from its priority, so they must still match after reloading
            assertEquals("Task " + a.getPriority(), a.getTitle());
        }
    }

    @Test
    public void unknownPriorityInFileLoadsAsMedium() throws IOException {
        Path file = folder.newFile("unknown-priority.json").toPath();
        Files.writeString(file, "{\"courses\":[{\"name\":\"Software Engineering\",\"code\":\"COMP4220\"}],"
                + "\"assignments\":[{\"id\":\"x-1\",\"courseCode\":\"COMP4220\",\"title\":\"Quiz\","
                + "\"dueDate\":\"2026-11-20\",\"estimatedHours\":2.0,\"completed\":false,"
                + "\"priority\":\"URGENT\"}]}",
                StandardCharsets.UTF_8);

        List<Assignment> loaded = new JsonFileRepository(file).loadAssignments();

        assertEquals(Priority.MEDIUM, loaded.get(0).getPriority());
    }
}
