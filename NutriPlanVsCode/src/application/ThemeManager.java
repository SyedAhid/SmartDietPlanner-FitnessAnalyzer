package application;

import javafx.scene.Scene;
import javafx.scene.control.Button;

/**
 * NutriPlan — Theme Manager  (v2 — toggle fully wired)
 *
 * Tracks the active theme as a static field so it survives screen
 * transitions. SceneManager calls applyTheme(scene) on every new
 * Scene, ensuring the chosen theme is always applied.
 *
 * Usage — toggle button in the NavBar:
 *   Button btn = ThemeManager.createToggleButton(btn.getScene());
 *
 * Usage — programmatic switch:
 *   ThemeManager.toggleTheme(stage.getScene());
 */
public class ThemeManager {

    // ── Theme enum ────────────────────────────────────────────────────
    public enum Theme { DARK, LIGHT }

    // ── State ─────────────────────────────────────────────────────────
    private static Theme current = Theme.DARK;

    // Paths relative to the resources root
    private static final String CSS_DARK  = "/application/application.css";
    private static final String CSS_LIGHT = "/application/application-light.css";

    // ── Core API ──────────────────────────────────────────────────────

    /**
     * Applies the currently active theme stylesheet to a scene.
     * Called by SceneManager on every scene switch.
     */
    public static void applyTheme(Scene scene) {
        if (scene == null) return;
        scene.getStylesheets().clear();

        String path = (current == Theme.DARK) ? CSS_DARK : CSS_LIGHT;
        try {
            String url = ThemeManager.class.getResource(path).toExternalForm();
            scene.getStylesheets().add(url);
        } catch (NullPointerException ex) {
            // Fallback to dark if light CSS not found yet
            try {
                scene.getStylesheets().add(
                    ThemeManager.class.getResource(CSS_DARK).toExternalForm());
            } catch (Exception ignored) {
                System.err.println("[ThemeManager] CSS file not found: " + path);
            }
        }
    }

    /**
     * Flips between DARK ↔ LIGHT and immediately re-applies to the given scene.
     * Also updates any registered toggle button icon.
     *
     * @param scene  The currently displayed scene. Pass null to only flip the
     *               enum without applying (useful in tests).
     */
    public static void toggleTheme(Scene scene) {
        current = (current == Theme.DARK) ? Theme.LIGHT : Theme.DARK;
        if (scene != null) applyTheme(scene);
        System.out.println("[ThemeManager] Switched to " + current);
    }

    // ── Convenience ───────────────────────────────────────────────────

    public static Theme   getCurrentTheme()  { return current; }
    public static boolean isDarkMode()       { return current == Theme.DARK; }

    /** Emoji icon for the toggle button — updates to reflect the CURRENT theme. */
    public static String getThemeIcon() {
        return current == Theme.DARK ? "🔆" : "🌙";
    }

    /** Tooltip text for the toggle button. */
    public static String getThemeTooltip() {
        return current == Theme.DARK ? "Switch to Light Mode" : "Switch to Dark Mode";
    }

    /**
     * Creates a self-updating toggle button suitable for placement in the NavBar.
     *
     * The button:
     *  • Shows ☀️ when dark mode is active  (click → switch to light)
     *  • Shows 🌙 when light mode is active (click → switch to dark)
     *  • Automatically updates its own icon after toggling
     *  • Re-applies the stylesheet to the scene it belongs to
     *
     * Add to any HBox/VBox — no extra wiring needed.
     */
    public static Button createToggleButton() {
        Button btn = new Button(getThemeIcon());
        btn.getStyleClass().addAll("btn", "btn-icon");
        btn.setStyle("-fx-font-size: 16px; -fx-min-width: 42px; -fx-min-height: 42px;");
        javafx.scene.control.Tooltip.install(btn,
            new javafx.scene.control.Tooltip(getThemeTooltip()));

        btn.setOnAction(e -> {
            // getScene() is safe here because the button is already mounted
            Scene scene = btn.getScene();
            toggleTheme(scene);
            // Update icon and tooltip to reflect new state
            btn.setText(getThemeIcon());
            javafx.scene.control.Tooltip.install(btn,
                new javafx.scene.control.Tooltip(getThemeTooltip()));
        });

        return btn;
    }
}