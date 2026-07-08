package components;

import application.ThemeManager;
import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;

/**
 * NutriPlan — UI Component Library  v3
 * All factory methods use the Aurora Dark / Crystal Light design tokens.
 */
public class UIComponents {

    // ═══════════════════════════════════════════════════════════════
    // NAV BAR  — includes theme toggle
    // ═══════════════════════════════════════════════════════════════

    public static HBox createNavBar(String current,
                                     java.util.function.Consumer<String> onNav) {
        HBox bar = new HBox(4);
        bar.getStyleClass().add("nav-bar");
        bar.setPadding(new Insets(0, 44, 0, 44));
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPrefHeight(64);
        bar.setMaxWidth(Double.MAX_VALUE);

        // Logo
        HBox logo = new HBox(10);
        logo.setAlignment(Pos.CENTER_LEFT);
        Label emoji = new Label("💪");
        emoji.setStyle("-fx-text-fill: #8691b3;-fx-font-size:22px;");
        Label name = new Label("FitFusion");
        name.getStyleClass().add("nav-logo");
        logo.getChildren().addAll(emoji, name);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Nav links
        String[][] links = {{"Home","welcome"},{"My Profile","profile"},
                            {"Results","results"},{"Diet","diet"},{"Profiles","profiles"}};
        HBox links_box = new HBox(2);
        links_box.setAlignment(Pos.CENTER);
        for (String[] l : links) {
            Button btn = new Button(l[0]);
            btn.getStyleClass().add("nav-link");
            if (current.equalsIgnoreCase(l[1])) btn.getStyleClass().add("nav-link-active");
            btn.setOnAction(e -> onNav.accept(l[1]));
            links_box.getChildren().add(btn);
        }

        // Theme toggle — self-wired via ThemeManager
        Button themeBtn = ThemeManager.createToggleButton();
        HBox.setMargin(themeBtn, new Insets(0, 0, 0, 10));

        bar.getChildren().addAll(logo, spacer, links_box, themeBtn);
        return bar;
    }

    // ═══════════════════════════════════════════════════════════════
    // BUTTONS
    // ═══════════════════════════════════════════════════════════════

    public static Button createPrimaryButton(String text) {
        Button btn = new Button(text);
        btn.getStyleClass().addAll("btn", "btn-primary");
        btn.setPrefHeight(52);
        btn.setMinWidth(180);
        Animations.addHoverScale(btn);
        return btn;
    }

    public static Button createSecondaryButton(String text) {
        Button btn = new Button(text);
        btn.getStyleClass().addAll("btn", "btn-secondary");
        btn.setPrefHeight(52);
        btn.setMinWidth(160);
        Animations.addHoverScale(btn);
        return btn;
    }

    public static Button createGhostButton(String text) {
        Button btn = new Button(text);
        btn.getStyleClass().addAll("btn", "btn-ghost");
        btn.setPrefHeight(46);
        Animations.addHoverScale(btn, 1.04);
        return btn;
    }

    public static Button createDangerButton(String text) {
        Button btn = new Button(text);
        btn.getStyleClass().addAll("btn", "btn-danger");
        btn.setPrefHeight(46);
        Animations.addHoverScale(btn);
        return btn;
    }

    public static Button createIconButton(String emoji, String tip) {
        Button btn = new Button(emoji);
        btn.getStyleClass().addAll("btn", "btn-icon");
        btn.setPrefSize(42, 42);
        Tooltip.install(btn, new Tooltip(tip));
        Animations.addHoverScale(btn, 1.08);
        return btn;
    }

    // ═══════════════════════════════════════════════════════════════
    // CARDS
    // ═══════════════════════════════════════════════════════════════

    public static VBox createCard(String title, String subtitle) {
        VBox card = new VBox(12);
        card.getStyleClass().add("card");
        card.setPadding(new Insets(26));
        if (title   != null && !title.isEmpty())    { Label t = new Label(title);    t.getStyleClass().add("card-title");    card.getChildren().add(t); }
        if (subtitle != null && !subtitle.isEmpty()) { Label s = new Label(subtitle); s.getStyleClass().add("card-subtitle"); card.getChildren().add(s); }
        Animations.addCardHoverEffect(card);
        return card;
    }

    public static VBox createMetricCard(String label, String value,
                                         String unit, String colorClass) {
        VBox card = new VBox(6);
        card.getStyleClass().addAll("card", "metric-card", colorClass);
        card.setPadding(new Insets(22));
        card.setAlignment(Pos.CENTER_LEFT);

        Label lbl = new Label(label);
        lbl.getStyleClass().add("metric-label");

        HBox row = new HBox(4);
        row.setAlignment(Pos.BASELINE_LEFT);
        Label val = new Label(value);
        val.getStyleClass().add("metric-value");
        if (!unit.isEmpty()) {
            Label u = new Label(unit);
            u.getStyleClass().add("metric-unit");
            row.getChildren().addAll(val, u);
        } else {
            row.getChildren().add(val);
        }
        card.getChildren().addAll(lbl, row);
        Animations.addCardHoverEffect(card);
        return card;
    }

    // ═══════════════════════════════════════════════════════════════
    // FORM FIELDS
    // ═══════════════════════════════════════════════════════════════

    public static VBox createFormField(String lbl, String placeholder) {
        VBox box = new VBox(8);
        box.getStyleClass().add("form-field");
        Label l = new Label(lbl); l.getStyleClass().add("field-label");
        TextField field = new TextField();
        field.setPromptText(placeholder);
        field.getStyleClass().add("text-field-custom");
        field.setPrefHeight(50);
        box.getChildren().addAll(l, field);
        return box;
    }

    public static VBox createSliderField(String labelText, double min,
                                          double max, double initial, String unit) {
        VBox box = new VBox(10);
        box.getStyleClass().add("form-field");

        HBox top = new HBox();
        top.setAlignment(Pos.CENTER_LEFT);
        Label lbl  = new Label(labelText); lbl.getStyleClass().add("field-label");
        Region sp  = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);
        Label live = new Label(String.format("%.0f %s", initial, unit));
        live.getStyleClass().add("slider-value");
        top.getChildren().addAll(lbl, sp, live);

        Slider slider = new Slider(min, max, initial);
        slider.getStyleClass().add("custom-slider");
        slider.setMaxWidth(Double.MAX_VALUE);
        slider.valueProperty().addListener((o, ov, nv) ->
            live.setText(String.format("%.0f %s", nv.doubleValue(), unit)));

        box.getChildren().addAll(top, slider);
        return box;
    }

    public static Slider    extractSlider   (VBox v) { return (Slider)    v.lookup(".custom-slider");    }
    public static TextField extractTextField(VBox v) { return (TextField) v.lookup(".text-field-custom"); }

    // ═══════════════════════════════════════════════════════════════
    // GENDER SELECTOR
    // ═══════════════════════════════════════════════════════════════

    public static HBox createGenderSelector() {
        ToggleGroup group = new ToggleGroup();
        HBox box = new HBox(0);
        box.getStyleClass().add("gender-selector");
        box.setAlignment(Pos.CENTER);

        ToggleButton male   = new ToggleButton("♂  Male");
        ToggleButton female = new ToggleButton("♀  Female");
        male.getStyleClass().addAll("gender-btn","gender-btn-left");
        female.getStyleClass().addAll("gender-btn","gender-btn-right");
        male.setToggleGroup(group);
        female.setToggleGroup(group);
        male.setSelected(true);

        box.getChildren().addAll(male, female);
        box.setUserData(group);
        return box;
    }

    public static String getSelectedGender(HBox sel) {
        ToggleGroup g = (ToggleGroup) sel.getUserData();
        if (g == null || g.getSelectedToggle() == null) return "Male";
        return ((ToggleButton) g.getSelectedToggle()).getText()
               .replace("♂  ","").replace("♀  ","").trim();
    }

    // ═══════════════════════════════════════════════════════════════
    // BMI GAUGE  (arc-alignment fix: arcs inside a fixed Pane)
    // ═══════════════════════════════════════════════════════════════

    public static StackPane createBMIGauge(double bmi) {
        StackPane root = new StackPane();
        root.setPrefSize(220, 220);
        root.setMaxSize(220, 220);
        root.setMinSize(220, 220);

        String hex = bmiHex(bmi);
        Color  col = Color.web(hex);

        // ── Background track ─────────────────────────────────────────
        Arc bgArc = new Arc(110, 110, 88, 88, 255, -210);
        bgArc.setType(ArcType.OPEN);
        bgArc.setFill(Color.TRANSPARENT);
        bgArc.setStroke(Color.web(ThemeManager.isDarkMode() ? "#1C3050" : "#D8ECF0"));
        bgArc.setStrokeWidth(18);
        bgArc.setStrokeLineCap(StrokeLineCap.ROUND);

        // ── Foreground value arc ──────────────────────────────────────
        double pct         = Math.min(1.0, Math.max(0.0, (bmi - 10.0) / 30.0));
        double targetSweep = pct * 210.0;

        // Start sweep at 0 — AnimationTimer below fills it to targetSweep
        Arc fgArc = new Arc(110, 110, 88, 88, 255, 0);
        fgArc.setType(ArcType.OPEN);
        fgArc.setFill(Color.TRANSPARENT);
        fgArc.setStroke(col);
        fgArc.setStrokeWidth(18);
        fgArc.setStrokeLineCap(StrokeLineCap.ROUND);

        DropShadow glow = new DropShadow();
        glow.setColor(col); glow.setRadius(22); glow.setSpread(0.28);
        fgArc.setEffect(glow);
        Animations.addGlowPulse(fgArc);

        // Arc fill animation — mirrors animateNumber's ease-out curve so the
        // arc sweep and the label counter stay perfectly in sync visually
        final long arcStart = System.currentTimeMillis();
        final long arcDur   = 1400; // match animateNumber duration exactly
        javafx.animation.AnimationTimer arcTimer = new javafx.animation.AnimationTimer() {
            @Override public void handle(long now) {
                double elapsed  = System.currentTimeMillis() - arcStart;
                double progress = Math.min(1.0, elapsed / arcDur);
                double eased    = 1.0 - Math.pow(1.0 - progress, 3.5); // same ease-out quart
                fgArc.setLength(-(targetSweep * eased)); // negative = clockwise fill
                if (progress >= 1.0) {
                    fgArc.setLength(-targetSweep); // snap to exact final value
                    stop();
                }
            }
        };
        arcTimer.start();

        // ── KEY FIX: wrap arcs in a Pane pinned to 220×220 ───────────
        // Arc layout-bounds = bounding box of the *visible* path only.
        // StackPane would mis-centre them. A fixed Pane keeps them at
        // their absolute (cx=110, cy=110) positions.
        Pane arcPane = new Pane(bgArc, fgArc);
        arcPane.setPrefSize(220, 220);
        arcPane.setMaxSize(220, 220);
        arcPane.setMinSize(220, 220);

        // ── Centre labels — VBox also pinned 220×220 ─────────────────
        Label valLabel = new Label("—");
        valLabel.setStyle("-fx-font-size:42px; -fx-font-weight:bold; -fx-text-fill:" + hex + ";");
        Label bmiLbl = new Label("BMI");
        bmiLbl.getStyleClass().add("bmi-gauge-label");
        Label catLbl = new Label(bmiCategory(bmi));
        catLbl.setStyle("-fx-font-size:14px; -fx-font-weight:bold; -fx-text-fill:" + hex + ";");

        VBox centre = new VBox(3);
        centre.setAlignment(Pos.CENTER);
        centre.setPrefSize(220, 220);
        centre.setMaxSize(220, 220);
        centre.getChildren().addAll(valLabel, bmiLbl, catLbl);

        root.getChildren().addAll(arcPane, centre);
        Animations.animateNumber(valLabel, bmi, "%.1f");
        return root;
    }

    // ═══════════════════════════════════════════════════════════════
    // PROGRESS STEPS
    // ═══════════════════════════════════════════════════════════════

    public static HBox createProgressSteps(int current, String... steps) {
        HBox container = new HBox(0);
        container.setAlignment(Pos.CENTER);
        container.setPadding(new Insets(4, 0, 4, 0));

        for (int i = 0; i < steps.length; i++) {
            StackPane circle = new StackPane();
            circle.setPrefSize(36, 36);
            if (i < current) {
                circle.getStyleClass().addAll("step-circle","step-completed");
                Label check = new Label("✓"); check.getStyleClass().add("step-check");
                circle.getChildren().add(check);
            } else if (i == current) {
                circle.getStyleClass().addAll("step-circle","step-active");
                Label num = new Label(String.valueOf(i+1)); num.getStyleClass().add("step-number");
                circle.getChildren().add(num);
            } else {
                circle.getStyleClass().addAll("step-circle","step-inactive");
                Label num = new Label(String.valueOf(i+1)); num.getStyleClass().add("step-number-inactive");
                circle.getChildren().add(num);
            }
            Label stepLbl = new Label(steps[i]);
            stepLbl.getStyleClass().add(i <= current ? "step-label-active" : "step-label-inactive");
            VBox stepBox = new VBox(6);
            stepBox.setAlignment(Pos.CENTER);
            stepBox.getChildren().addAll(circle, stepLbl);
            container.getChildren().add(stepBox);

            if (i < steps.length - 1) {
                Region line = new Region();
                line.setPrefSize(80, 3);
                line.setMaxHeight(3);
                line.getStyleClass().add(i < current ? "step-line-completed" : "step-line-inactive");
                VBox.setMargin(line, new Insets(0,0,20,0));
                container.getChildren().add(line);
            }
        }
        return container;
    }

    // ═══════════════════════════════════════════════════════════════
    // FOOD CARD
    // ═══════════════════════════════════════════════════════════════

    public static HBox createFoodCard(String mealName, String description,
                                       int calories, String[] macros) {
        HBox card = new HBox(18);
        card.getStyleClass().addAll("card","food-card");
        card.setPadding(new Insets(20));
        card.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(card, Priority.ALWAYS);

        StackPane iconBubble = new StackPane();
        iconBubble.setPrefSize(52,52); iconBubble.setMinSize(52,52);
        iconBubble.getStyleClass().add("food-icon-container");
        Label icon = new Label(foodEmoji(mealName)); icon.setStyle("-fx-font-size:26px;");
        iconBubble.getChildren().add(icon);

        VBox info = new VBox(5);
        HBox.setHgrow(info, Priority.ALWAYS);
        Label nameLbl = new Label(mealName); nameLbl.getStyleClass().add("food-name");
        Label descLbl = new Label(description); descLbl.getStyleClass().add("food-description"); descLbl.setWrapText(true);
        HBox macroRow = new HBox(6);
        for (String m : macros) { Label chip = new Label(m); chip.getStyleClass().add("macro-chip"); macroRow.getChildren().add(chip); }
        info.getChildren().addAll(nameLbl, descLbl, macroRow);

        VBox calBox = new VBox(2);
        calBox.setAlignment(Pos.CENTER_RIGHT);
        Label calVal = new Label(String.valueOf(calories)); calVal.getStyleClass().add("food-calories-value");
        Label calLbl = new Label("kcal");                  calLbl.getStyleClass().add("food-calories-label");
        calBox.getChildren().addAll(calVal, calLbl);

        card.getChildren().addAll(iconBubble, info, calBox);
        Animations.addCardHoverEffect(card);
        return card;
    }

    // ═══════════════════════════════════════════════════════════════
    // LABELS / TYPOGRAPHY HELPERS
    // ═══════════════════════════════════════════════════════════════

    public static Label createSectionTitle(String text) {
        Label l = new Label(text); l.getStyleClass().add("section-title"); return l;
    }

    public static Label createBodyText(String text) {
        Label l = new Label(text); l.getStyleClass().add("body-text"); l.setWrapText(true); return l;
    }

    public static Label createCaption(String text) {
        Label l = new Label(text); l.getStyleClass().add("caption"); return l;
    }

    public static Label createBMIBadge(String category) {
        Label badge = new Label(category);
        badge.getStyleClass().addAll("bmi-badge",
            "bmi-" + category.toLowerCase().replace(" ","-"));
        return badge;
    }

    // ═══════════════════════════════════════════════════════════════
    // LAYOUT HELPERS
    // ═══════════════════════════════════════════════════════════════

    public static Region createDivider() {
        Region d = new Region(); d.getStyleClass().add("divider");
        d.setPrefHeight(1); d.setMaxHeight(1);
        VBox.setMargin(d, new Insets(4,0,4,0));
        return d;
    }

    public static Region createVerticalSpacer() {
        Region r = new Region(); VBox.setVgrow(r, Priority.ALWAYS); return r;
    }

    public static Region createHorizontalSpacer() {
        Region r = new Region(); HBox.setHgrow(r, Priority.ALWAYS); return r;
    }

    // ═══════════════════════════════════════════════════════════════
    // EMPTY STATE
    // ═══════════════════════════════════════════════════════════════

    public static VBox createEmptyState(String emoji, String title,
                                         String subtitle, String btnText,
                                         Runnable onButton) {
        VBox box = new VBox(20);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(80));

        Label eLbl = new Label(emoji); eLbl.setStyle("-fx-font-size:64px;");
        Label tLbl = new Label(title); tLbl.getStyleClass().add("heading-3");
        Label sLbl = new Label(subtitle); sLbl.getStyleClass().add("body-text");
        sLbl.setAlignment(Pos.CENTER); sLbl.setTextAlignment(TextAlignment.CENTER);
        sLbl.setWrapText(true); sLbl.setMaxWidth(400);

        box.getChildren().addAll(eLbl, tLbl, sLbl);
        if (btnText != null && onButton != null) {
            Button btn = createPrimaryButton(btnText);
            btn.setOnAction(e -> onButton.run());
            box.getChildren().add(btn);
        }
        return box;
    }

    // ═══════════════════════════════════════════════════════════════
    // SEARCH BAR  /  SPINNER
    // ═══════════════════════════════════════════════════════════════

    public static TextField createSearchBar(String placeholder) {
        TextField tf = new TextField();
        tf.setPromptText(placeholder);
        tf.getStyleClass().addAll("text-field-custom","search-field");
        tf.setPrefWidth(280); tf.setPrefHeight(46);
        return tf;
    }

    public static StackPane createLoadingSpinner(double size) {
        StackPane root = new StackPane();
        root.setPrefSize(size, size);
        double r = size/2 - 4, cx = size/2;
        Arc arc = new Arc(cx, cx, r, r, 90, 270);
        arc.setType(ArcType.OPEN);
        arc.setStroke(Color.web("#00D4AA"));
        arc.setStrokeWidth(3.5);
        arc.setFill(Color.TRANSPARENT);
        arc.setStrokeLineCap(StrokeLineCap.ROUND);
        RotateTransition spin = new RotateTransition(Duration.millis(900), arc);
        spin.setByAngle(360); spin.setCycleCount(Animation.INDEFINITE);
        spin.setInterpolator(Interpolator.LINEAR); spin.play();
        root.getChildren().add(arc);
        root.setUserData(spin);
        return root;
    }

    // ═══════════════════════════════════════════════════════════════
    // PRIVATE HELPERS
    // ═══════════════════════════════════════════════════════════════

    private static String bmiCategory(double bmi) {
        if (bmi < 18.5) return "Underweight";
        if (bmi < 25.0) return "Normal";
        if (bmi < 30.0) return "Overweight";
        return "Obese";
    }

    private static String bmiHex(double bmi) {
        if (bmi < 18.5) return "#4B91FF";
        if (bmi < 25.0) return "#00D4AA";
        if (bmi < 30.0) return "#FFB340";
        return "#FF5575";
    }

    private static String foodEmoji(String n) {
        String l = n.toLowerCase();
        if (l.contains("oat")||l.contains("cereal"))     return "🥣";
        if (l.contains("egg"))                           return "🍳";
        if (l.contains("chicken"))                       return "🍗";
        if (l.contains("fish")||l.contains("salmon"))   return "🐟";
        if (l.contains("salad")||l.contains("veg"))     return "🥗";
        if (l.contains("fruit")||l.contains("apple"))   return "🍎";
        if (l.contains("rice")||l.contains("grain"))    return "🍚";
        if (l.contains("smoothie")||l.contains("juice"))return "🥤";
        if (l.contains("bread")||l.contains("sandwich"))return "🥪";
        if (l.contains("lentil")||l.contains("soup"))   return "🍲";
        if (l.contains("tofu")||l.contains("stir"))     return "🥘";
        if (l.contains("nut")||l.contains("trail"))     return "🥜";
        if (l.contains("yogurt")||l.contains("parfait"))return "🍦";
        if (l.contains("tuna"))                         return "🥫";
        if (l.contains("quinoa")||l.contains("buddha")) return "🫙";
        if (l.contains("protein")||l.contains("shake")) return "🧉";
        if (l.contains("beef"))                         return "🥩";
        if (l.contains("hummus")||l.contains("rice cake"))return "🫓";
        return "🍽️";
    }
}