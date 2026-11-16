package procrastinot.gui;

import java.nio.file.Path;
import java.nio.file.Paths;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import procrastinot.logic.PlannerService;
import procrastinot.storage.JsonFileRepository;
import procrastinot.storage.PlannerRepository;
import procrastinot.storage.StorageException;

public class App {
    private static final Path DATA_FILE = Paths.get("procrastinot-data.json");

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
        PlannerRepository repository = new JsonFileRepository(DATA_FILE);
        PlannerService service = new PlannerService(repository);
        try {
            // The window reads the saved data when it is built, so a damaged file shows up here.
            new MainFrame(service).setVisible(true);
        } catch (StorageException e) {
            JOptionPane.showMessageDialog(null, e.getMessage()
                            + "\nThe file was not changed. Fix or remove it, then start the app again.",
                    "Procrastinot", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }
}
