package procrastinot.gui;

import procrastinot.model.Priority;

/** The words the window shows for each priority. The enum names are for the file, these are for people. */
public final class PriorityLabels {
    private PriorityLabels() {
    }

    public static String label(Priority priority) {
        if (priority == null) {
            return label(Priority.MEDIUM);
        }
        switch (priority) {
            case HIGH:
                return "High";
            case LOW:
                return "Low";
            case MEDIUM:
            default:
                return "Medium";
        }
    }
}
