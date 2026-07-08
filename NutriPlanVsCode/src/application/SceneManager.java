package application;

import javafx.animation.*;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;
import screens.*;

import java.util.HashMap;
import java.util.Map;

/**
 * NutriPlan — Scene Manager  v3  (single-scene + directional slide transitions)
 *
 * ARCHITECTURE CHANGE from v2:
 *   - One permanent Scene is mounted on the Stage at startup.
 *   - A StackPane (layerPane) is always the scene root.
 *   - Screens expose createContent(SceneManager) → Region (no Scene creation).
 *   - Both outgoing and incoming content live in layerPane simultaneously
 *     during transition, enabling true slide animations.
 *
 * TRANSITION LOGIC:
 *   Screens are ordered 0-4 (welcome→profile→results→diet→profiles).
 *   Going to a higher index: outgoing slides LEFT, incoming slides from RIGHT.
 *   Going to a lower index: outgoing slides RIGHT, incoming slides from LEFT.
 *   profiles ↔ welcome always treat profiles as index 4 (consistent direction).
 */
public class SceneManager {

    // ── Constants ─────────────────────────────────────────────────────
    public  static final int    W          = 1280;
    public  static final int    H          = 800;
    private static final int    SLIDE_DIST = 55;   // px
    private static final int    T_EXIT     = 40;   // ms
    private static final int    T_ENTER    = 60;   // ms

    private static final Map<String, Integer> ORDER = new HashMap<>();
    static {
        ORDER.put("welcome",  0);
        ORDER.put("profile",  1);
        ORDER.put("results",  2);
        ORDER.put("diet",     3);
        ORDER.put("profiles", 4);
    }

    // ── State ─────────────────────────────────────────────────────────
    private final Stage     stage;
    private final StackPane layerPane = new StackPane();
    private final Scene     mainScene;
    private       String    currentScreen = "";
    private       boolean   transitioning = false;

    // ── Constructor ───────────────────────────────────────────────────
    public SceneManager(Stage stage) {
        this.stage = stage;
        // layerPane owns the theme background — screens are transparent
        layerPane.getStyleClass().add("screen-root");
        layerPane.setAlignment(javafx.geometry.Pos.TOP_LEFT);
 
        // Screen-aware sizing — prevents window exceeding available desktop area
        javafx.geometry.Rectangle2D screen =
            javafx.stage.Screen.getPrimary().getVisualBounds();
        double w = Math.min(W, screen.getWidth()  * 0.94);
        double h = Math.min(H, screen.getHeight() * 0.92);
        mainScene = new Scene(layerPane, w, h);
        ThemeManager.applyTheme(mainScene);
        stage.setScene(mainScene);
        stage.setMinWidth(960);
        stage.setMinHeight(640);
    }

    // ── Public API ────────────────────────────────────────────────────

    public void switchTo(String screen) {
        if (screen == null || screen.equals(currentScreen) || transitioning) return;

        Node incoming = buildContent(screen);
        if (incoming == null) {
            System.err.println("[SceneManager] Unknown screen: " + screen);
            return;
        }

        updateTitle(screen);

        if (layerPane.getChildren().isEmpty()) {
            firstLaunch(incoming);
        } else {
            transitioning = true;
            animateTransition(layerPane.getChildren().get(0), incoming, screen);
        }

        currentScreen = screen;
    }

    /** Toggle dark/light theme on the live scene. */
    public void toggleTheme() {
        ThemeManager.toggleTheme(mainScene);
    }

    /** Show a toast notification anchored to the permanent layer pane. */
    public void showToast(String message, boolean success) {
        components.Animations.showToast(layerPane, message, success);
    }

    public Scene  getMainScene()      { return mainScene;      }
    public Stage  getStage()          { return stage;          }
    public String getCurrentScreen()  { return currentScreen;  }

    // ── Screen factory ────────────────────────────────────────────────

    private Node buildContent(String name) {
        switch (name) {
            case "welcome":  return screens.WelcomeScreen.createContent(this);
            case "profile":  return screens.ProfileScreen.createContent(this);
            case "results":  return screens.ResultScreen.createContent(this);
            case "diet":     return screens.DietScreen.createContent(this);
            case "profiles": return screens.SavedProfilesScreen.createContent(this);
            default:         return null;
        }
    }

    // ── First launch (no transition) ──────────────────────────────────

    private void firstLaunch(Node content) {
        content.setOpacity(0);
        layerPane.getChildren().add(content);
        FadeTransition ft = new FadeTransition(Duration.millis(450), content);
        ft.setFromValue(0);
        ft.setToValue(1);
        ft.setInterpolator(Interpolator.EASE_OUT);
        ft.play();
    }

    // ── Directional slide transition ──────────────────────────────────

    private void animateTransition(Node outgoing, Node incoming, String newScreen) {
        boolean forward = ORDER.getOrDefault(newScreen, 0)
                        > ORDER.getOrDefault(currentScreen, 0);
 
        double startX = forward ?  SLIDE_DIST : -SLIDE_DIST;
        double exitX  = forward ? -SLIDE_DIST :  SLIDE_DIST;
 
        // Prime incoming: positioned off-screen, invisible
        incoming.setTranslateX(startX);
        incoming.setOpacity(0);
        layerPane.getChildren().add(incoming);
 
        // ── EXIT: outgoing slides + fades ────────────────────────────
        TranslateTransition exitSlide = new TranslateTransition(
            Duration.millis(T_EXIT), outgoing);
        exitSlide.setToX(exitX * 0.6);
        exitSlide.setInterpolator(Interpolator.EASE_IN);
 
        FadeTransition exitFade = new FadeTransition(
            Duration.millis(T_EXIT), outgoing);
        exitFade.setToValue(0);
        exitFade.setInterpolator(Interpolator.EASE_IN);
 
        ParallelTransition exit = new ParallelTransition(exitSlide, exitFade);
 
        // ── ENTER: incoming slides in + fades ────────────────────────
        TranslateTransition enterSlide = new TranslateTransition(
            Duration.millis(T_ENTER), incoming);
        enterSlide.setFromX(startX);
        enterSlide.setToX(0);
        enterSlide.setInterpolator(Interpolator.EASE_OUT);
 
        FadeTransition enterFade = new FadeTransition(
            Duration.millis(T_ENTER), incoming);
        enterFade.setFromValue(0);
        enterFade.setToValue(1);
        enterFade.setInterpolator(Interpolator.EASE_OUT);
 
        ParallelTransition enter = new ParallelTransition(enterSlide, enterFade);
 
        // ── Both play simultaneously ──────────────────────────────────
        ParallelTransition full = new ParallelTransition(exit, enter);
        full.setOnFinished(e -> {
            layerPane.getChildren().remove(outgoing);
            outgoing.setTranslateX(0);
            outgoing.setOpacity(1);
            transitioning = false;
        });
        full.play();
    }
    // ── Spring Interpolator (natural deceleration) ────────────────────

    private static class SpringInterpolator extends Interpolator {
        @Override
        protected double curve(double t) {
            // Slightly overshoots then settles — feels physical
            double s = 1.70158;
            t -= 1;
            return t * t * ((s + 1) * t + s) + 1;
        }
    }
    // ── Helpers ───────────────────────────────────────────────────────

    private void updateTitle(String screen) {
        String suffix;
        switch (screen) {
            case "welcome":  suffix = "Home";            break;
            case "profile":  suffix = "My Profile";      break;
            case "results":  suffix = "BMI Results";     break;
            case "diet":     suffix = "Diet Plan";       break;
            case "profiles": suffix = "Saved Profiles";  break;
            default:         suffix = screen;
        }
        stage.setTitle("FitFusion — " + suffix);
    }
}