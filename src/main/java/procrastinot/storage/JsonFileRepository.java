package procrastinot.storage;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import procrastinot.model.Assignment;
import procrastinot.model.Course;


public class JsonFileRepository implements PlannerRepository {
    private static class FileData {
        List<Course> courses = new ArrayList<>();
        List<Assignment> assignments = new ArrayList<>();
    }

    private final Path file;
    private final Gson gson;

    public JsonFileRepository(Path file) {
        this.file = file;
        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .registerTypeAdapter(LocalDate.class,
                        (JsonSerializer<LocalDate>) (d, t, c) -> new JsonPrimitive(d.toString()))
                .registerTypeAdapter(LocalDate.class,
                        (JsonDeserializer<LocalDate>) (j, t, c) -> LocalDate.parse(j.getAsString()))
                .create();
    }

    @Override
    public List<Course> loadCourses() {
        return new ArrayList<>(read().courses);
    }

    @Override
    public List<Assignment> loadAssignments() {
        return new ArrayList<>(read().assignments);
    }

    @Override
    public void save(List<Course> courses, List<Assignment> assignments) {
        FileData d = new FileData();
        d.courses = new ArrayList<>(courses);
        d.assignments = new ArrayList<>(assignments);
        write(d);
    }

    private FileData read() {
        try {
            if (!Files.exists(file)) {
                return new FileData();
            }
            String text = Files.readString(file, StandardCharsets.UTF_8);
            if (text.isBlank()) {
                throw new StorageException("The data file " + file + " is empty", null);
            }
            FileData parsed = gson.fromJson(text, FileData.class);
            if (parsed == null) {
                throw new StorageException("The data file " + file + " has no planner data in it", null);
            }
            if (parsed.courses == null) {
                parsed.courses = new ArrayList<>();
            }
            if (parsed.assignments == null) {
                parsed.assignments = new ArrayList<>();
            }
            return parsed;
        } catch (IOException | JsonParseException e) {
            throw new StorageException("Could not read the data file " + file, e);
        }
    }

    private void write(FileData d) {
        try {
            Path parent = file.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Path temp = file.resolveSibling(file.getFileName() + ".tmp");
            Files.writeString(temp, gson.toJson(d), StandardCharsets.UTF_8);
            try {
                Files.move(temp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new StorageException("Could not save the data file " + file, e);
        }
    }
}