package screens;

import application.AppState;
import application.SceneManager;
import components.Animations;
import components.UIComponents;
import javafx.animation.SequentialTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;

import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.shape.Rectangle;
import model.UserProfile;

import java.util.Arrays;

public class ResultScreen {

    public static Region createContent(SceneManager sm) {
        BorderPane root = new BorderPane();
        
        root.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        root.setTop(UIComponents.createNavBar("results", sm::switchTo));

        ScrollPane scroll = new ScrollPane(buildBody(sm));
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        root.setCenter(scroll);
        return root;
    }

    private static VBox buildBody(SceneManager sm) {
        AppState state = AppState.getInstance();
        double   bmi   = state.getBmi();
        String   cat   = category(bmi);
        String   hex   = hex(bmi);

        VBox wrapper = new VBox(0);
        

        // Full-width banner
        StackPane banner = buildBanner(bmi, cat, hex);

        // Body content
        VBox body = new VBox(30);
        body.setPadding(new Insets(48, 90, 90, 90));
        

        HBox steps   = UIComponents.createProgressSteps(2,"Profile","Analysis","Results","Diet Plan");
        Label mTitle = UIComponents.createSectionTitle("Health Metrics");
        HBox metrics = buildMetrics(bmi, cat);
        HBox twoCol  = buildTwoColumns(cat, bmi);
        HBox actions = buildActions(sm, state, hex);

        body.getChildren().addAll(steps, mTitle, metrics, twoCol, actions);
        wrapper.getChildren().addAll(banner, body);

        // Entry animations
        Animations.slideInFromBottom(steps,  380,  400);
        Animations.slideInFromBottom(mTitle, 340, 700);
        SequentialTransition rev = Animations.buildRevealSequence(
            Arrays.asList(metrics.getChildren().toArray(new javafx.scene.Node[0])), 900);
        rev.setDelay(javafx.util.Duration.millis(200));
        rev.play();
        Animations.slideInFromLeft (twoCol.getChildren().get(0), 500, 1200);
        Animations.slideInFromRight(twoCol.getChildren().get(1), 500, 1200);
        Animations.slideInFromBottom(actions, 380, 1400);

        return wrapper;
    }

    // ── BANNER ───────────────────────────────────────────────────────

    private static StackPane buildBanner(double bmi, String cat, String hex) {
        StackPane banner = new StackPane();
        banner.setMinHeight(290);
        banner.setPadding(new Insets(52, 90, 52, 90));

        // ── Helper: recomputes all theme-dependent inline styles on banner ──
        // Called once at build time AND again whenever the scene's stylesheet
        // list changes (i.e. every theme toggle). This is Option B: scene
        // stylesheet listener instead of routing through CSS classes.
        Runnable applyThemeStyles = () -> {
            boolean dark = application.ThemeManager.isDarkMode();

            // Banner background gradient — the original bug: was computed once at
            // build time, so toggling theme left the banner frozen on the old gradient
            String b1 = dark ? "#060C18" : "#DFF0FF";
            String b2 = dark ? "#0D1929" : "#EEF9F5";
            banner.setStyle("-fx-background-color: linear-gradient(from 0% 0% to 100% 100%,"
                            + b1 + ", " + b2 + ", " + hex + "14);");
        };

        // Apply immediately at build time
        applyThemeStyles.run();

        HBox content = new HBox(80);
        content.setAlignment(Pos.CENTER);

        StackPane gauge = UIComponents.createBMIGauge(bmi);
        Animations.springPopIn(gauge, 140);

        // Heading and desc text colors are also theme-dependent — store refs so
        // the listener below can update them on toggle too
        boolean dark = application.ThemeManager.isDarkMode();
        String headingColor = dark ? "#DEEAFF" : "#08172E";
        String descColor    = dark ? "#6A8BAD" : "#2C4860";

        VBox info = new VBox(16);
        info.setAlignment(Pos.CENTER_LEFT);
        Label done = new Label("Analysis Complete!");
        done.setStyle("-fx-text-fill:" + hex + "; -fx-font-size:13px; -fx-font-weight:bold;");
        Label heading = new Label("Your BMI Result");
        heading.setStyle("-fx-text-fill:" + headingColor + "; -fx-font-size:32px; -fx-font-weight:bold;");
        Label badge   = UIComponents.createBMIBadge(cat);
        Label desc    = new Label(description(cat));
        desc.setStyle("-fx-text-fill:" + descColor + "; -fx-font-size:14px;");
        desc.setWrapText(true); desc.setMaxWidth(440);
        info.getChildren().addAll(done, heading, badge, desc);
        Animations.slideInFromRight(info, 500, 300);

        content.getChildren().addAll(gauge, info);
        banner.getChildren().add(content);

        // ── Scene stylesheet listener ────────────────────────────────────────
        // JavaFX fires a change on scene.getStylesheets() every time
        // ThemeManager.applyTheme() calls scene.getStylesheets().clear() + add().
        // We hook into that to re-run all inline style updates above.
        // sceneProperty() starts null and resolves once the node is added to
        // the scene graph, so we wait for that first.
        banner.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                // Stylesheet list changes = theme was toggled
                newScene.getStylesheets().addListener(
                    (javafx.collections.ListChangeListener<String>) change -> {
                        // Re-apply banner gradient with fresh isDarkMode() value
                        applyThemeStyles.run();

                        // Re-apply heading + desc text colors
                        boolean isDark = application.ThemeManager.isDarkMode();
                        heading.setStyle("-fx-text-fill:" + (isDark ? "#DEEAFF" : "#08172E")
                                        + "; -fx-font-size:32px; -fx-font-weight:bold;");
                        desc.setStyle("-fx-text-fill:" + (isDark ? "#6A8BAD" : "#2C4860")
                                     + "; -fx-font-size:14px;");
                    }
                );
            }
        });

        return banner;
    }

    // ── METRICS ──────────────────────────────────────────────────────

    private static HBox buildMetrics(double bmi, String cat) {
        HBox grid = new HBox(16);
        grid.setAlignment(Pos.CENTER_LEFT);
        String[][] data = {
            {"BMI",       String.format("%.1f", bmi), "kg/m²", "metric-card-green"},
            {"Category",  cat,                        "",       "metric-card-blue"},
            {"Ideal BMI", "18.5 – 24.9",              "",       "metric-card-amber"},
            {"Status",    statusText(bmi),             "",       "metric-card-"+statusColor(bmi)}
        };
        for (String[] d : data) {
            VBox card = UIComponents.createMetricCard(d[0], d[1], d[2], d[3]);
            HBox.setHgrow(card, Priority.ALWAYS);
            grid.getChildren().add(card);
        }
        return grid;
    }

    // ── TWO COLUMNS ──────────────────────────────────────────────────

    private static HBox buildTwoColumns(String cat, double bmi) {
        HBox row = new HBox(24);
        VBox recCard   = buildRecommendationsCard(cat);
        VBox scaleCard = buildScaleCard(bmi, cat);
        HBox.setHgrow(recCard,   Priority.ALWAYS);
        HBox.setHgrow(scaleCard, Priority.ALWAYS);
        row.getChildren().addAll(recCard, scaleCard);
        return row;
    }

    private static VBox buildRecommendationsCard(String cat) {
        VBox card = new VBox(18);
        card.getStyleClass().add("card");
        card.setPadding(new Insets(30));
        HBox titleRow = new HBox(10);
        titleRow.setAlignment(Pos.CENTER_LEFT);
        Label icon = new Label("💡"); icon.setStyle("-fx-font-size:20px;");
        Label ttl  = UIComponents.createSectionTitle("Recommendations");
        titleRow.getChildren().addAll(icon, ttl);
        Region div = UIComponents.createDivider();
        VBox items = new VBox(10);
        String[] recs = recommendations(cat);
        for (int i = 0; i < recs.length; i++) {
            HBox row = new HBox(12);
            row.setAlignment(Pos.TOP_LEFT);
            row.getStyleClass().add("recommendation-card");
            Label arrow = new Label("→");
            arrow.setStyle("-fx-text-fill:#00D4AA; -fx-font-weight:bold; -fx-font-size:14px;");
            Label txt = new Label(recs[i]);
            txt.getStyleClass().add("recommendation-item");
            txt.setWrapText(true);
            row.getChildren().addAll(arrow, txt);
            items.getChildren().add(row);
            final int idx = i;
            Animations.slideInFromLeft(row, 360, 550 + idx * 60);
        }
        card.getChildren().addAll(titleRow, div, items);
        return card;
    }

    private static VBox buildScaleCard(double bmi, String currentCat) {
        VBox card = new VBox(18);
        card.getStyleClass().add("card");
        card.setPadding(new Insets(30));
        HBox titleRow = new HBox(10);
        titleRow.setAlignment(Pos.CENTER_LEFT);
        Label icon = new Label("📊"); icon.setStyle("-fx-font-size:20px;");
        Label ttl  = UIComponents.createSectionTitle("BMI Scale");
        titleRow.getChildren().addAll(icon, ttl);
        Region div = UIComponents.createDivider();
        VBox scale = new VBox(9);
        Object[][] ranges = {
            {"< 18.5",      "Underweight", "#4B91FF"},
            {"18.5 – 24.9", "Normal",      "#00D4AA"},
            {"25.0 – 29.9", "Overweight",  "#FFB340"},
            {"≥ 30.0",      "Obese",       "#FF5575"}
        };
        for (int i = 0; i < ranges.length; i++) {
            String catTxt = (String) ranges[i][1];
            String color  = (String) ranges[i][2];
            boolean active = currentCat.equalsIgnoreCase(catTxt);
            HBox row = new HBox(12);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setPadding(new Insets(11, 18, 11, 18));
            String bg = active ? color + "1A" : "rgba(255,255,255,0.025)";
            String bd = active ? color + "55" : "#1A2F47";
            row.setStyle("-fx-background-color:" + bg + "; -fx-border-color:" + bd +
                         "; -fx-border-radius:12px; -fx-background-radius:12px; -fx-border-width:1px;");
            Rectangle dot = new Rectangle(9, 9);
            dot.setArcWidth(9); dot.setArcHeight(9);
            dot.setFill(javafx.scene.paint.Color.web(color));
            Label rangeL = new Label((String) ranges[i][0]);
            rangeL.setStyle("-fx-text-fill:#6A8BAD; -fx-font-size:13px; -fx-min-width:110px;");
            Label catL = new Label(catTxt);
            catL.setStyle("-fx-text-fill:" + (active ? color : "#DEEAFF") +
                          "; -fx-font-size:14px; -fx-font-weight:" + (active ? "bold" : "normal") + ";");
            row.getChildren().addAll(dot, rangeL, catL);
            if (active) {
                Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);
                Label you = new Label("← You");
                you.setStyle("-fx-text-fill:" + color + "; -fx-font-size:11px; -fx-font-weight:bold;");
                row.getChildren().addAll(sp, you);
            }
            scale.getChildren().add(row);
            final int idx = i;
            Animations.slideInFromRight(row, 360, 560 + idx * 60);
        }
        card.getChildren().addAll(titleRow, div, scale);
        return card;
    }

    // ── ACTIONS ──────────────────────────────────────────────────────

    private static HBox buildActions(SceneManager sm, AppState state, String hex) {
        HBox row = new HBox(16);
        row.setAlignment(Pos.CENTER);

        Button back = UIComponents.createGhostButton("← Back to Profile");
        back.setOnAction(e -> sm.switchTo("profile"));

        Button save = UIComponents.createSecondaryButton("Save Profile");
        save.setOnAction(e -> {
            if (!state.hasValidSession()) {
                sm.showToast("Complete your profile first.", false);
                return;
            }
            UserProfile saved = state.saveCurrentProfile();
            if (saved != null) {
                sm.showToast("✓  Profile \"" + state.getName() + "\" saved!", true);
                save.setDisable(true);
                save.setText("Saved ✓");
            } else {
                sm.showToast("Save failed — check AppState.buildAndSetCurrentProfile().", false);
            }
        });

        Button diet = UIComponents.createPrimaryButton("View Diet Plan  →");
        diet.setPrefWidth(230);
        diet.setOnAction(e -> sm.switchTo("diet"));
        Animations.addHoverScale(diet);

        row.getChildren().addAll(back, save, diet);
        return row;
    }

    // ── DATA HELPERS ─────────────────────────────────────────────────

    private static String category(double bmi) {
        if (bmi < 18.5) return "Underweight";
        if (bmi < 25.0) return "Normal";
        if (bmi < 30.0) return "Overweight";
        return "Obese";
    }

    private static String hex(double bmi) {
        if (bmi < 18.5) return "#4B91FF";
        if (bmi < 25.0) return "#00D4AA";
        if (bmi < 30.0) return "#FFB340";
        return "#FF5575";
    }

    private static String statusText(double bmi)  {
        if (bmi < 18.5) return "Below Range";
        if (bmi < 25.0) return "Optimal ✓";
        if (bmi < 30.0) return "Above Range";
        return "High Risk";
    }

    private static String statusColor(double bmi) {
        if (bmi < 18.5) return "blue";
        if (bmi < 25.0) return "green";
        if (bmi < 30.0) return "amber";
        return "red";
    }

    private static String description(String cat) {
        switch (cat) {
            case "Underweight": return "Your BMI suggests underweight.\nA personalised plan to reach a healthy weight is ready.";
            case "Normal":      return "Excellent! Your BMI is in the healthy range.\nMaintain your lifestyle with our balanced diet plan.";
            case "Overweight":  return "Your BMI indicates overweight.\nA structured diet and exercise plan will help.";
            default:            return "Your BMI indicates obesity.\nWe recommend consulting a professional alongside this plan.";
        }
    }

    private static String[] recommendations(String cat) {
        switch (cat) {
            case "Underweight": return new String[]{"Increase daily intake by 300–500 kcal","Focus on nutrient-dense, high-protein foods","Incorporate strength training 3× per week","Eat 5–6 smaller meals throughout the day","Track progress every 2 weeks"};
            case "Normal":      return new String[]{"Maintain your current balanced habits","Aim for 150 min of moderate exercise weekly","Stay hydrated with 8+ glasses of water daily","Include a variety of fruits and vegetables","Get 7–9 hours of quality sleep each night"};
            case "Overweight":  return new String[]{"Create a 300–500 kcal daily caloric deficit","Prioritise lean proteins and fibre-rich foods","Limit processed foods and added sugars","Aim for 30 min of cardio 5× per week","Monitor portion sizes consistently"};
            default:            return new String[]{"Consult a healthcare provider for guidance","Reduce caloric intake by 500–750 kcal/day","Start with low-impact exercises (walking, swimming)","Eliminate sugary beverages and fast food","Track meals using a food diary or app"};
        }
    }
}