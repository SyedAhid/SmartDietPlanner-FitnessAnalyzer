package screens;

import application.AppState;
import application.SceneManager;
import components.Animations;
import components.UIComponents;
import javafx.animation.PauseTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.Duration;
import model.UserProfile;

public class DietScreen {

    public static Region createContent(SceneManager sm) {
        BorderPane root = new BorderPane();
        
        root.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        root.setTop(UIComponents.createNavBar("diet", sm::switchTo));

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

        VBox wrapper = new VBox(28);
        wrapper.setPadding(new Insets(48, 90, 90, 90));
        

        HBox    header  = buildHeader(cat, bmi);
        HBox    macros  = buildMacros(cat);
        Region  div     = UIComponents.createDivider();
        TabPane tabs    = buildTabs(cat);
        HBox    actions = buildActions(sm, state);

        wrapper.getChildren().addAll(header, macros, div, tabs, actions);
       
        Animations.slideInFromBottom(header,  440,  600);
        Animations.slideInFromBottom(macros,  400, 1200);
        Animations.slideInFromBottom(tabs,    460, 2000);
        Animations.slideInFromBottom(actions, 360, 3000);

        return wrapper;
    }

    // ── HEADER ───────────────────────────────────────────────────────

    private static HBox buildHeader(String cat, double bmi) {
        HBox row = new HBox(16);
        row.setAlignment(Pos.CENTER_LEFT);
        VBox title = new VBox(6);
        Label h = new Label("Your Personalised Diet Plan");
        h.getStyleClass().add("heading-2");
        Label s = new Label("Tailored for " + cat + " BMI  ·  BMI " + String.format("%.1f", bmi));
        s.getStyleClass().add("body-text");
        title.getChildren().addAll(h, s);

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        VBox calBox = new VBox(3);
        calBox.setAlignment(Pos.CENTER_RIGHT);
        calBox.setStyle("-fx-background-color: rgba(255,179,64,0.1);" +
                        "-fx-background-radius: 16px;" +
                        "-fx-border-color: rgba(255,179,64,0.3);" +
                        "-fx-border-radius: 16px; -fx-border-width: 1px; -fx-padding: 16 24;");
        Label calVal = new Label(String.valueOf(targetCalories(cat)));
        calVal.setStyle("-fx-text-fill:#FFB340; -fx-font-size:28px; -fx-font-weight:bold;");
        Label calLbl = new Label("Target kcal / day");
        calLbl.setStyle("-fx-text-fill:#6A8BAD; -fx-font-size:12px;");
        calBox.getChildren().addAll(calVal, calLbl);

        row.getChildren().addAll(title, sp, calBox);
        return row;
    }

    // ── MACROS ───────────────────────────────────────────────────────

    private static HBox buildMacros(String cat) {
        HBox row = new HBox(16);
        int[] m = macros(cat);
        Object[][] data = {
            {"🥩","Protein",       m[0]+"g","#00D4AA"},
            {"🌾","Carbohydrates", m[1]+"g","#4B91FF"},
            {"🥑","Healthy Fat",   m[2]+"g","#FFB340"},
            {"🌿","Fibre",         m[3]+"g","#A67EFF"}
        };
        for (Object[] d : data) {
            HBox card = new HBox(12);
            card.getStyleClass().add("inset-card");
            card.setPadding(new Insets(16, 20, 16, 20));
            HBox.setHgrow(card, Priority.ALWAYS);
            Label icon = new Label((String)d[0]); icon.setStyle("-fx-font-size:24px;");
            VBox info = new VBox(2);
            Label val = new Label((String)d[2]);
            val.setStyle("-fx-text-fill:"+d[3]+"; -fx-font-size:20px; -fx-font-weight:bold;");
            Label lbl = new Label((String)d[1]);
            lbl.setStyle("-fx-text-fill:#6A8BAD; -fx-font-size:12px;");
            info.getChildren().addAll(val, lbl);
            card.getChildren().addAll(icon, info);
            Animations.addCardHoverEffect(card);
            row.getChildren().add(card);
        }
        return row;
    }

    // ── MEAL TABS ────────────────────────────────────────────────────

    private static TabPane buildTabs(String cat) {
        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        String[] names = {"🌅  Breakfast","☀️  Lunch","🌙  Dinner","🍎  Snacks"};
        String[] keys  = {"breakfast",    "lunch",    "dinner",    "snacks"};
        for (int i = 0; i < names.length; i++) {
            Tab tab = new Tab(names[i]);
            tab.setContent(buildMealPane(keys[i], cat));
            tabs.getTabs().add(tab);
        }
        return tabs;
    }

    private static VBox buildMealPane(String meal, String cat) {
        VBox pane = new VBox(14);
        pane.setPadding(new Insets(24));
        pane.getStyleClass().add("card-body-bg");
        for (String[] item : getMeals(meal, cat)) {
            HBox card = UIComponents.createFoodCard(item[0], item[1],
                Integer.parseInt(item[2]), item[3].split(","));
            pane.getChildren().add(card);
        }
        return pane;
    }

    // ── ACTIONS ──────────────────────────────────────────────────────

    private static HBox buildActions(SceneManager sm, AppState state) {
        HBox row = new HBox(16);
        row.setAlignment(Pos.CENTER_RIGHT);
        row.setPadding(new Insets(8, 0, 0, 0));

        Button back = UIComponents.createGhostButton("← Back to Results");
        back.setOnAction(e -> sm.switchTo("results"));

        Button save = UIComponents.createPrimaryButton("Save & Finish");
        save.setOnAction(e -> {
            if (!state.hasValidSession()) {
                sm.showToast("No active session — complete the profile first.", false);
                return;
            }
            UserProfile saved = state.saveCurrentProfile();
            if (saved != null) {
                save.setDisable(true);
                save.setText("Saved ✓");
                sm.showToast("✓  Profile \"" + state.getName() + "\" saved!", true);
                PauseTransition delay = new PauseTransition(Duration.millis(1600));
                delay.setOnFinished(ev -> sm.switchTo("profiles"));
                delay.play();
            } else {
                sm.showToast("Save failed — check AppState.buildAndSetCurrentProfile().", false);
            }
        });
        Animations.addHoverScale(save);
        row.getChildren().addAll(back, save);
        return row;
    }

    // ── DATA ─────────────────────────────────────────────────────────

    private static String[][] getMeals(String meal, String cat) {
        switch (meal) {
            case "breakfast": return new String[][]{
                {"Oatmeal Bowl",       "Steel-cut oats, berries, honey & almond milk",  "320","Carbs 54g,Protein 12g,Fat 6g"},
                {"Scrambled Eggs",     "2 whole eggs with whole-wheat toast & avocado",  "295","Protein 18g,Carbs 22g,Fat 14g"},
                {"Greek Yogurt Parfait","Low-fat yogurt, granola, mixed berries",        "250","Protein 15g,Carbs 38g,Fat 3g"},
                {"Smoothie Bowl",      "Banana, spinach, protein powder, chia seeds",   "310","Protein 22g,Carbs 40g,Fat 7g"}};
            case "lunch": return new String[][]{
                {"Grilled Chicken Salad","Mixed greens, cherry tomatoes, cucumber",      "420","Protein 42g,Carbs 18g,Fat 14g"},
                {"Quinoa Buddha Bowl",   "Roasted vegetables, tahini, lemon dressing",  "480","Protein 16g,Carbs 58g,Fat 18g"},
                {"Tuna Sandwich",        "Whole-wheat bread, tuna, avocado, lettuce",   "380","Protein 28g,Carbs 32g,Fat 14g"},
                {"Lentil Soup",          "Red lentils, spinach, cumin, vegetable broth","340","Protein 22g,Carbs 52g,Fat 4g"}};
            case "dinner": return new String[][]{
                {"Baked Salmon",    "Atlantic salmon, steamed broccoli, lemon",          "520","Protein 48g,Carbs 12g,Fat 26g"},
                {"Stir-fry Tofu",   "Firm tofu, bell peppers, snap peas, soy sauce",    "360","Protein 24g,Carbs 28g,Fat 16g"},
                {"Chicken & Quinoa","Grilled breast, quinoa, roasted courgette",         "490","Protein 44g,Carbs 42g,Fat 10g"},
                {"Beef & Veg",      "Lean beef strips, mixed vegetables, brown rice",    "510","Protein 38g,Carbs 48g,Fat 14g"}};
            default: return new String[][]{
                {"Apple & Almond Butter","Medium apple, 2 tbsp almond butter",           "200","Carbs 26g,Fat 9g,Protein 4g"},
                {"Trail Mix",            "Mixed nuts, pumpkin seeds, dried cranberry",   "185","Fat 13g,Carbs 16g,Protein 6g"},
                {"Protein Smoothie",     "Banana, vanilla protein powder, oat milk",     "240","Protein 22g,Carbs 32g,Fat 4g"},
                {"Rice Cakes & Hummus",  "2 rice cakes, hummus, cucumber slices",        "160","Carbs 22g,Protein 6g,Fat 5g"}};
        }
    }

    private static String category(double bmi) {
        if (bmi < 18.5) return "Underweight";
        if (bmi < 25.0) return "Normal";
        if (bmi < 30.0) return "Overweight";
        return "Obese";
    }

    private static int targetCalories(String cat) {
        switch (cat) { case "Underweight": return 2800; case "Normal": return 2200; case "Overweight": return 1800; default: return 1500; }
    }

    private static int[] macros(String cat) {
        switch (cat) { case "Underweight": return new int[]{120,280,80,25}; case "Normal": return new int[]{110,220,65,30}; case "Overweight": return new int[]{130,160,55,35}; default: return new int[]{140,130,50,40}; }
    }
}