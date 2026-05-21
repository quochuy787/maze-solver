package ui.gui.theme;

import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;

import javax.swing.BorderFactory;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;

/**
 * Application color palette, typography, and global Swing styling.
 */
public final class AppTheme {

    public static final Color BG = new Color(15, 17, 23);
    public static final Color SURFACE = new Color(26, 29, 38);
    public static final Color SURFACE_ELEVATED = new Color(34, 38, 50);
    public static final Color BORDER = new Color(52, 58, 74);
    public static final Color TEXT = new Color(245, 246, 250);
    public static final Color TEXT_MUTED = new Color(180, 188, 204);

    /** Base body text size (pt). */
    public static final float SIZE_BODY = 15f;
    /** Secondary labels. */
    public static final float SIZE_SMALL = 13f;
    /** Buttons and controls. */
    public static final float SIZE_CONTROL = 14f;
    /** Statistics panel. */
    public static final float SIZE_STATS = 14f;
    /** Card section titles. */
    public static final float SIZE_SECTION = 13f;
    /** Window title. */
    public static final float SIZE_TITLE = 26f;
    /** Window subtitle. */
    public static final float SIZE_SUBTITLE = 14f;
    public static final Color ACCENT = new Color(99, 102, 241);
    public static final Color ACCENT_HOVER = new Color(129, 132, 255);
    public static final Color SUCCESS = new Color(16, 185, 129);
    public static final Color WARNING = new Color(245, 158, 11);
    public static final Color DANGER = new Color(239, 68, 68);
    public static final Color BFS_COLOR = new Color(6, 182, 212);
    public static final Color DFS_COLOR = new Color(168, 85, 247);

    public static final Color MAZE_CANVAS = new Color(18, 20, 28);
    public static final Color MAZE_WALL = new Color(30, 34, 46);
    public static final Color MAZE_PATH = new Color(42, 47, 62);
    public static final Color MAZE_START = new Color(52, 211, 153);
    public static final Color MAZE_END = new Color(248, 113, 113);
    public static final Color MAZE_SOLUTION = new Color(96, 165, 250);
    public static final Color MAZE_VISITED = new Color(251, 191, 36);
    public static final Color MAZE_CURRENT = new Color(244, 114, 182);

    private static final Font UI_FONT = resolveFont();

    private AppTheme() {
    }

    /**
     * Applies theme defaults to Swing UIManager.
     */
    public static void install() {
        UIManager.put("Panel.background", SURFACE);
        UIManager.put("OptionPane.background", SURFACE);
        UIManager.put("OptionPane.messageForeground", TEXT);
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("Label.font", UI_FONT);
        UIManager.put("Button.font", uiFontBold(SIZE_CONTROL));
        UIManager.put("Spinner.font", uiFont(SIZE_CONTROL));
        UIManager.put("Spinner.background", SURFACE_ELEVATED);
        UIManager.put("Spinner.foreground", TEXT);
        UIManager.put("TextArea.font", uiFont(SIZE_STATS));
        UIManager.put("TextArea.foreground", TEXT);
        UIManager.put("TextArea.background", SURFACE_ELEVATED);
        UIManager.put("TextArea.caretForeground", ACCENT);
        UIManager.put("ScrollPane.background", SURFACE);
        UIManager.put("Viewport.background", MAZE_CANVAS);
    }

    /**
     * @return primary UI font
     */
    public static Font uiFont() {
        return UI_FONT.deriveFont(SIZE_BODY);
    }

    /**
     * @param size point size
     * @return UI font at the given size
     */
    public static Font uiFont(float size) {
        return UI_FONT.deriveFont(size);
    }

    /**
     * @param size point size
     * @return bold UI font
     */
    public static Font uiFontBold(float size) {
        return UI_FONT.deriveFont(Font.BOLD, size);
    }

    /**
     * @param title card header text
     * @return border for card panels
     */
    public static Border cardBorder(String title) {
        Border inner = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1, true),
                new EmptyBorder(12, 14, 12, 14));
        if (title == null || title.isEmpty()) {
            return inner;
        }
        return BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(BORDER, 1, true),
                        title,
                        0, 0,
                        uiFontBold(SIZE_SECTION),
                        TEXT),
                new EmptyBorder(8, 10, 10, 10));
    }

    private static Font resolveFont() {
        String[] preferred = {"Segoe UI", "SF Pro Text", "Inter", "Roboto", "Helvetica Neue", "Arial"};
        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
        String[] available = ge.getAvailableFontFamilyNames();
        for (String name : preferred) {
            for (String a : available) {
                if (a.equalsIgnoreCase(name)) {
                    return new Font(a, Font.PLAIN, Math.round(SIZE_BODY));
                }
            }
        }
        return new Font(Font.SANS_SERIF, Font.PLAIN, Math.round(SIZE_BODY));
    }
}
