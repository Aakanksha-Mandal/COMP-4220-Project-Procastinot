package procrastinot.storage;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import procrastinot.model.Assignment;
import procrastinot.model.Course;

// Tests for S5: saving and loading the planner as a JSON file.
public class JsonFileRepositoryTest {
    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    private Path file() {
        return new File(folder.getRoot(), "data/procrastinot-data.json").toPath();
    }

    private void writeFile(String text) throws IOException {
        Files.createDirectories(file().getParent());
        Files.writeString(file(), text, StandardCharsets.UTF_8);
    }

    @Test
    public void savedDataLoadsBackTheSame() {
        Course c = new Course("Agile", "COMP4220");
        Assignment a = new Assignment("a1", "COMP4220", "Essay", LocalDate.of(2026, 11, 20), 3.5);
        a.setCompleted(true);
        new JsonFileRepository(file()).save(List.of(c), List.of(a));

        JsonFileRepository reloaded = new JsonFileRepository(file());
        assertEquals(1, reloaded.loadCourses().size());
        assertEquals("Agile", reloaded.loadCourses().get(0).getName());
        assertEquals("COMP4220", reloaded.loadCourses().get(0).getCode());
        Assignment back = reloaded.loadAssignments().get(0);
        assertEquals("a1", back.getId());
        assertEquals("COMP4220", back.getCourseCode());
        assertEquals("Essay", back.getTitle());
        assertEquals(LocalDate.of(2026, 11, 20), back.getDueDate());
        assertEquals(3.5, back.getEstimatedHours(), 0.0001);
        assertTrue(back.isCompleted());
    }

    @Test
    public void missingFileGivesEmptyData() {
        JsonFileRepository repo = new JsonFileRepository(file());
        assertTrue(repo.loadCourses().isEmpty());
        assertTrue(repo.loadAssignments().isEmpty());
    }

    @Test(expected = StorageException.class)
    public void emptyFileThrowsStorageException() throws IOException {
        writeFile("");
        new JsonFileRepository(file()).loadCourses();
    }

    @Test(expected = StorageException.class)
    public void damagedFileThrowsClearError() throws IOException {
        writeFile("{ this is not json");
        new JsonFileRepository(file()).loadCourses();
    }

    @Test
    public void errorMessageNamesTheFile() throws IOException {
        writeFile("[[[");
        try {
            new JsonFileRepository(file()).loadCourses();
            fail("Expected a StorageException");
        } catch (StorageException e) {
            assertTrue(e.getMessage().contains("procrastinot-data.json"));
        }
    }

    @Test
    public void fileIsNotChangedAfterFailedLoad() throws IOException {
        writeFile("{ this is not json");
        try {
            new JsonFileRepository(file()).loadCourses();
            fail("Expected a StorageException");
        } catch (StorageException expected) {
        }
        assertEquals("{ this is not json", Files.readString(file(), StandardCharsets.UTF_8));
    }

    @Test
    public void savingTwiceOverwritesCleanly() {
        JsonFileRepository repo = new JsonFileRepository(file());
        repo.save(List.of(new Course("First", "AAA1")), List.of());
        repo.save(List.of(new Course("Second", "BBB2")), List.of());

        List<Course> courses = new JsonFileRepository(file()).loadCourses();
        assertEquals(1, courses.size());
        assertEquals("BBB2", courses.get(0).getCode());
    }

    @Test
    public void specialCharactersSurviveRoundTrip() {
        Course c = new Course("Génie logiciel", "GL101");
        Assignment a = new Assignment("a1", "GL101", "Essay \"draft\" – café", LocalDate.of(2026, 11, 20), 2);
        new JsonFileRepository(file()).save(List.of(c), List.of(a));

        JsonFileRepository reloaded = new JsonFileRepository(file());
        assertEquals("Génie logiciel", reloaded.loadCourses().get(0).getName());
        assertEquals("Essay \"draft\" – café", reloaded.loadAssignments().get(0).getTitle());
    }

    @Test
    public void parentFolderIsCreated() {
        assertFalse(Files.exists(file().getParent()));
        new JsonFileRepository(file()).save(List.of(), List.of());
        assertTrue(Files.exists(file()));
    }

    @Test
    public void dateIsStoredAsPlainText() throws IOException {
        Assignment a = new Assignment("a1", "X1", "T", LocalDate.of(2026, 11, 20), 1);
        new JsonFileRepository(file()).save(List.of(new Course("Y", "X1")), List.of(a));
        String text = Files.readString(file(), StandardCharsets.UTF_8);
        assertTrue(text.contains("2026-11-20"));
    }

    @Test
    public void noTempFileLeftBehind() {
        new JsonFileRepository(file()).save(List.of(), List.of());
        assertFalse(Files.exists(file().resolveSibling("procrastinot-data.json.tmp")));
    }

    @Test
    public void fileWithMissingListsStillLoads() throws IOException {
        writeFile("{}");
        JsonFileRepository repo = new JsonFileRepository(file());
        assertTrue(repo.loadCourses().isEmpty());
        assertTrue(repo.loadAssignments().isEmpty());
    }

    @Test
    public void onlyNullGivesClearError() throws IOException {
        writeFile("null");
        try {
            new JsonFileRepository(file()).loadCourses();
            fail("Expected a StorageException");
        } catch (StorageException e) {
            assertTrue(e.getMessage().contains("procrastinot-data.json"));
        }
    }

    @Test
    public void onlyNullIsNotChanged() throws IOException {
        writeFile("null");
        try {
            new JsonFileRepository(file()).loadCourses();
            fail("Expected a StorageException");
        } catch (StorageException expected) {
        }
        assertEquals("null", Files.readString(file(), StandardCharsets.UTF_8));
    }
}