package application;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * NutriPlan — Application Entry Point  v3
 *
 * STARTUP SEQUENCE:
 *   1. Load profiles.txt → AppState.savedProfiles (in-memory list)
 *   2. Create SceneManager — builds the single permanent 1280×800 Scene
 *      and mounts it on the Stage immediately
 *   3. Navigate to "welcome" — triggers the first-launch fade-in
 *   4. Show the Stage
 *
 * The SceneManager owns the Scene; screens call createContent() and
 * return a Region that gets slide-animated into the layerPane.
 */
public class Main extends Application {

    @Override
    public void start(Stage stage) {

        // ── Load persisted profiles before any screen is built ────────
        AppState.loadProfilesFromFile();

        // ── Window configuration ──────────────────────────────────────
        stage.setTitle("NutriPlan — Smart Diet & Fitness Analyzer");
        stage.setMinWidth(960);
        stage.setMaxHeight(780);
        // Optional: fix to design size
        // stage.setWidth(1280);
        // stage.setHeight(800);

        // ── Single-scene architecture: SceneManager owns the Scene ────
        // The Stage gets its Scene inside the SceneManager constructor.
        SceneManager sm = new SceneManager(stage);
        sm.switchTo("welcome");
        stage.show();
    }
    public static void main(String[] args) {
        launch(args);
    }
}