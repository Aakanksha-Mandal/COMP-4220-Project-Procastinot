package procrastinot.gui;

import java.nio.file.Path;
import java.nio.file.Paths;
import javax.swing.SwingUtilities;
import procrastinot.logic.PlannerService;
import procrastinot.storage.JsonFileRepository;
import procrastinot.storage.PlannerRepository;
import procrastinot.storage.StorageException;

public class App {
    private static final Path DATA_FILE = Paths.get("procrastinot-data.json");

    public static void main(String[] args) {
        // On a Mac these must be set before the first window is made: the menu goes in the screen's menu bar
        // and the app shows its own name instead of the class name.
        System.setProperty("apple.laf.useScreenMenuBar", "true");
        System.setProperty("apple.awt.application.name", "Procrastinot");
        SwingUtilities.invokeLater(App::start);
    }

    private static void start() {
        Theme.install();
        Ui.scaleFonts(1.35f);
        setDockIcon();
        PlannerRepository repository = new JsonFileRepository(DATA_FILE);
        PlannerService service = new PlannerService(repository);
        try {
            // The window reads the saved data when it is built, so a damaged file shows up here.
            new MainFrame(service).setVisible(true);
        } catch (StorageException e) {
            String text = String.valueOf(e.getMessage()).replace("&", "&amp;").replace("<", "&lt;")
                    .replace(">", "&gt;");
            Dialogs.error(null, "Could not read the data file",
                    text + "<br><br>The file was not changed. Fix or remove it, then start the app again.");
            System.exit(1);
        }
    }

    /** Shows the app icon in the Dock or task bar where the system allows it. */
    private static void setDockIcon() {
        try {
            if (java.awt.Taskbar.isTaskbarSupported()
                    && java.awt.Taskbar.getTaskbar().isSupported(java.awt.Taskbar.Feature.ICON_IMAGE)) {
                java.awt.Taskbar.getTaskbar().setIconImage(AppIcon.image(256));
            }
        } catch (Exception | LinkageError ignored) {
            // the icon is only decoration
        }
    }
}
