package procrastinot.gui;

import java.awt.Color;
import java.awt.Font;
import javax.swing.UIManager;
import procrastinot.model.Priority;

/**
 * The look of the app in one place: colours, fonts and the look and feel. Every styled piece of the
 * window takes its colours from here, so changing the look means changing this file.
 */
public final class Theme {
    public static final Color ACCENT = new Color(0x3B6FE0);
    public static final Color ACCENT_DARK = new Color(0x2D58B8);
    public static final Color ACCENT_SOFT = new Color(0xE7EEFD);
    public static final Color SELECTION = new Color(0xD9E5FC);

    public static final Color BACKGROUND = new Color(0xF4F5F7);
    public static final Color SURFACE = Color.WHITE;
    public static final Color STRIPE = new Color(0xFAFBFC);
    public static final Color BORDER = new Color(0xDCE0E6);
    public static final Color BORDER_SOFT = new Color(0xEAECF0);

    public static final Color TEXT = new Color(0x1F2937);
    public static final Color TEXT_MUTED = new Color(0x6B7280);
    public static final Color TEXT_FAINT = new Color(0x9CA3AF);

    public static final Color FIELD_BORDER = new Color(0xCBD1DA);
    public static final Color SHADOW = new Color(16, 24, 40, 20);
    public static final Color DANGER = new Color(0xC62828);
    public static final Color DANGER_SOFT = new Color(0xFDECEC);
    public static final Color WARNING = new Color(0xB45309);
    public static final Color WARNING_SOFT = new Color(0xFEF3C7);
    public static final Color SUCCESS = new Color(0x1B7F3B);
    public static final Color SUCCESS_SOFT = new Color(0xE3F4E8);

    /** Colours given to courses, so each course keeps the same colour every time the app starts. */
    private static final Color[] COURSE_COLORS = {
        new Color(0x4F6BED), new Color(0x0E9F8E), new Color(0xE8710A), new Color(0xD6336C),
        new Color(0x2F9E44), new Color(0x7048E8), new Color(0x1098AD), new Color(0xA0522D),
        new Color(0xC2255C), new Color(0x5C940D)
    };

    /** The course codes in list order (upper case). A course takes the colour at its place in this list. */
    private static final java.util.Map<String, Integer> COURSE_ORDER = new java.util.HashMap<>();

    private Theme() {
    }

    /**
     * Tells the theme which courses exist and in what order, so that each course gets its own colour (the first
     * course the first colour, the second the second, and so on). The window calls this whenever the courses change.
     */
    public static void setCourseOrder(java.util.List<String> courseCodes) {
        COURSE_ORDER.clear();
        for (String code : courseCodes) {
            if (code != null) {
                COURSE_ORDER.putIfAbsent(code.trim().toUpperCase(java.util.Locale.ROOT), COURSE_ORDER.size());
            }
        }
    }

    /**
     * The colour of a course: the one for its place in the course list, whatever the letter case. A code that is
     * not in the list gets a colour from its letters, so the same code always has the same colour.
     */
    public static Color courseColor(String courseCode) {
        if (courseCode == null || courseCode.trim().isEmpty()) {
            return TEXT_FAINT;
        }
        String key = courseCode.trim().toUpperCase(java.util.Locale.ROOT);
        Integer place = COURSE_ORDER.get(key);
        int index = place != null ? place : key.hashCode();
        return COURSE_COLORS[Math.floorMod(index, COURSE_COLORS.length)];
    }

    /** Text colour of a priority pill. */
    public static Color priorityText(Priority priority) {
        switch (priority == null ? Priority.MEDIUM : priority) {
            case HIGH:
                return DANGER;
            case LOW:
                return SUCCESS;
            case MEDIUM:
            default:
                return WARNING;
        }
    }

    /** Background colour of a priority pill. */
    public static Color priorityBackground(Priority priority) {
        switch (priority == null ? Priority.MEDIUM : priority) {
            case HIGH:
                return DANGER_SOFT;
            case LOW:
                return SUCCESS_SOFT;
            case MEDIUM:
            default:
                return WARNING_SOFT;
        }
    }

    /** Corner radius of cards and dialogs, in pixels. */
    public static final int RADIUS = 14;

    /** Fonts the app likes, best first. The first one this computer has is used; otherwise the default stays. */
    private static final String[] PREFERRED_FONTS = {
        "Inter", "SF Pro Text", "Helvetica Neue", "Segoe UI", "Roboto", "Noto Sans", "Ubuntu"
    };

    /** The first preferred font that is in the given set of installed font names, or null when none is. */
    static String pickFontFamily(java.util.Collection<String> installed) {
        for (String family : PREFERRED_FONTS) {
            if (installed.contains(family)) {
                return family;
            }
        }
        return null;
    }

    /**
     * Gives every default font the same family and keeps its style and size. All fonts are read first and then
     * replaced, like Ui.scaleFonts, so nothing is changed twice.
     */
    static void applyFontFamily(String family) {
        if (family == null) {
            return;
        }
        java.util.Map<Object, javax.swing.plaf.FontUIResource> fonts = new java.util.LinkedHashMap<>();
        for (Object key : java.util.Collections.list(UIManager.getDefaults().keys())) {
            Object value = UIManager.get(key);
            if (value instanceof javax.swing.plaf.FontUIResource) {
                fonts.put(key, (javax.swing.plaf.FontUIResource) value);
            }
        }
        for (java.util.Map.Entry<Object, javax.swing.plaf.FontUIResource> entry : fonts.entrySet()) {
            javax.swing.plaf.FontUIResource old = entry.getValue();
            javax.swing.plaf.FontUIResource next = new javax.swing.plaf.FontUIResource(
                    new Font(family, old.getStyle(), old.getSize()));
            UIManager.put(entry.getKey(), next);
            UIManager.getLookAndFeelDefaults().put(entry.getKey(), next);
        }
    }

    /** The Inter font files that ship inside the jar (SIL Open Font License, see resources/fonts). */
    private static final String[] BUNDLED_FONTS = {"/fonts/Inter-Regular.otf", "/fonts/Inter-Bold.otf"};

    /** Makes the bundled fonts available to Swing, so the app looks the same on every computer. Never fails. */
    static void registerBundledFonts() {
        try {
            java.awt.GraphicsEnvironment env = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment();
            for (String path : BUNDLED_FONTS) {
                try (java.io.InputStream in = Theme.class.getResourceAsStream(path)) {
                    if (in != null) {
                        env.registerFont(Font.createFont(Font.TRUETYPE_FONT, in));
                    }
                }
            }
        } catch (Exception | LinkageError ignored) {
            // the system fonts are used instead
        }
    }

    /** The default font at another weight or size (so the font scaling done at start-up still applies). */
    public static Font font(int style, float sizeFactor) {
        Font base = UIManager.getFont("Label.font");
        if (base == null) {
            base = new Font(Font.SANS_SERIF, Font.PLAIN, 13);
        }
        return base.deriveFont(style, base.getSize2D() * sizeFactor);
    }

    /**
     * Installs the look and feel. FlatLaf is used when it is on the class path (add it as a dependency to get
     * it, no code change needed); otherwise the built-in Nimbus look is used with this theme's colours.
     */
    public static void install() {
        registerBundledFonts();
        if (!installFlatLaf()) {
            installNimbus();
        }
        UIManager.put("OptionPane.background", SURFACE);
        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("ToolTip.background", new Color(0x111827));
        UIManager.put("ToolTip.foreground", Color.WHITE);
        UIManager.put("ToolTip.border", javax.swing.BorderFactory.createEmptyBorder(5, 9, 5, 9));
        UIManager.put("PopupMenu.background", SURFACE);
        UIManager.put("PopupMenu.border", javax.swing.BorderFactory.createLineBorder(BORDER));
        UIManager.put("MenuItem.background", SURFACE);
        UIManager.put("MenuBar.background", SURFACE);
        try {
            applyFontFamily(pickFontFamily(new java.util.HashSet<>(java.util.Arrays.asList(
                    java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()))));
        } catch (RuntimeException ignored) {
            // the default font is fine
        }
    }

    private static boolean installFlatLaf() {
        try {
            Object ok = Class.forName("com.formdev.flatlaf.FlatLightLaf").getMethod("setup").invoke(null);
            return Boolean.TRUE.equals(ok);
        } catch (Exception | LinkageError e) {
            return false;
        }
    }

    private static void installNimbus() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.put("control", BACKGROUND);
                    UIManager.put("nimbusBase", new Color(0x2F4A82));
                    UIManager.put("nimbusBlueGrey", new Color(0xAEB6C4));
                    UIManager.put("nimbusFocus", ACCENT);
                    UIManager.put("nimbusSelectionBackground", ACCENT);
                    UIManager.put("nimbusLightBackground", SURFACE);
                    UIManager.put("text", TEXT);
                    UIManager.setLookAndFeel(info.getClassName());
                    return;
                }
            }
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
            // the default look is fine
        }
    }
}
