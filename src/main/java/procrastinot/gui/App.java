package procrastinot.gui;

import java.util.ArrayList;
import java.util.List;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import procrastinot.logic.PlannerService;
import procrastinot.model.Assignment;
import procrastinot.model.Course;
import procrastinot.storage.PlannerRepository;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(App::start);
    }

    private static void start() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // the default look is fine
        }
        Ui.scaleFonts(1.35f);
        PlannerService service = new PlannerService(createRepository());
        new MainFrame(service).setVisible(true);
    }

    /**
     * TODO after S5 is merged: replace the body with
     *     return new procrastinot.storage.JsonFileRepository(java.nio.file.Paths.get("procrastinotdata.json"));
     * and catch StorageException in start() to show its message. Until then data lives only while the app runs.
     */
    private static PlannerRepository createRepository() {
        return new SessionRepository();
    }

    /** Keeps data in memory for the current run only. Replaced by the JSON file repository from S5. */
    private static class SessionRepository implements PlannerRepository {
        private List<Course> courses = new ArrayList<>();
        private List<Assignment> assignments = new ArrayList<>();

        @Override
        public List<Course> loadCourses() {
            return new ArrayList<>(courses);
        }

        @Override
        public List<Assignment> loadAssignments() {
            return new ArrayList<>(assignments);
        }

        @Override
        public void save(List<Course> courses, List<Assignment> assignments) {
            this.courses = new ArrayList<>(courses);
            this.assignments = new ArrayList<>(assignments);
        }
    }
}
