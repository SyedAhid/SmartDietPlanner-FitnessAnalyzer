package screens;

import application.AppState;
import application.SceneManager;
import components.Animations;
import components.UIComponents;
import javafx.geometry.Insets;
import javafx.geometry.Pos;

import javafx.scene.control.*;
import javafx.scene.layout.*;

public class ProfileScreen {

    public static Region createContent(SceneManager sm) {
        BorderPane root = new BorderPane();
        
        root.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        root.setTop(UIComponents.createNavBar("profile", sm::switchTo));

        ScrollPane scroll = new ScrollPane(buildBody(sm));
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        root.setCenter(scroll);
        
        return root;
    }

    private static VBox buildBody(SceneManager sm) {
        VBox wrapper = new VBox(36);
        wrapper.setAlignment(Pos.TOP_CENTER);
        wrapper.setPadding(new Insets(52, 90, 90, 90));
      
       

        // Header
        VBox header = new VBox(10);
        header.setAlignment(Pos.CENTER);
        Label step = new Label("STEP  1 / 4");
        step.setStyle("-fx-text-fill: #00D4AA; -fx-font-size: 12px; -fx-font-weight: bold;");
        Label title = new Label("Your Health Profile");
        title.getStyleClass().add("heading-2");
        Label sub = new Label("We need a few details to create your personalised diet plan");
        sub.getStyleClass().add("body-text");
        header.getChildren().addAll(step, title, sub);

        // Progress steps
        HBox steps = UIComponents.createProgressSteps(0,"Profile","Analysis","Results","Diet Plan");

        // Form columns
        TextField nameField = new TextField();
        nameField.setPromptText("e.g. Ali");
        nameField.getStyleClass().add("text-field-custom");
        nameField.setPrefHeight(50);

        Spinner<Integer> ageSpinner = new Spinner<>(1, 120, 20);
        ageSpinner.setEditable(true);
        ageSpinner.getStyleClass().add("spinner");
        ageSpinner.setPrefHeight(50);

        HBox genderSelector = UIComponents.createGenderSelector();

        VBox heightBox = UIComponents.createSliderField("Height", 100, 230, 170, "cm");
        VBox weightBox = UIComponents.createSliderField("Weight",  30, 200,  70, "kg");
        Slider hSlider = UIComponents.extractSlider(heightBox);
        Slider wSlider = UIComponents.extractSlider(weightBox);

        // Live BMI preview labels
        Label bmiValLbl = new Label("—");
        Label bmiCatLbl = new Label("Move the sliders above");
        VBox preview = buildLivePreview(bmiValLbl, bmiCatLbl);

        // Wire sliders → live BMI
        Runnable update = () -> {
            double h = hSlider.getValue(), w = wSlider.getValue();
            double bmi = w / Math.pow(h / 100.0, 2);
            String color = bmiColor(bmi);
            String cat   = bmiCat(bmi);
            bmiValLbl.setText(String.format("%.1f", bmi));
            bmiValLbl.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 38px; -fx-font-weight: bold;");
            bmiCatLbl.setText(cat);
            bmiCatLbl.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 13px; -fx-font-weight: bold;");
        };
        hSlider.valueProperty().addListener((o, ov, nv) -> update.run());
        wSlider.valueProperty().addListener((o, ov, nv) -> update.run());
        update.run();

        // Left card
        Label errLbl = new Label();
        errLbl.getStyleClass().add("field-error");
        errLbl.setVisible(false);

        VBox nameBox = buildLabeledField("Full Name", nameField);
        VBox ageBox  = buildLabeledSpinner("Age", ageSpinner);
        VBox genBox  = buildLabeledNode("Gender", genderSelector);
        VBox leftCard = new VBox(22);
        leftCard.getStyleClass().add("profile-form-container");
        leftCard.setMaxWidth(520);
        leftCard.getChildren().addAll(
            sectionTitle("Personal Information"), divider(),
            nameBox, ageBox, genBox);

        // Right card
        VBox rightCard = new VBox(22);
        rightCard.getStyleClass().add("profile-form-container");
        rightCard.setMaxWidth(520);
        rightCard.getChildren().addAll(
            sectionTitle("Body Metrics"), divider(),
            heightBox, weightBox, preview);

        HBox cols = new HBox(28);
        cols.setAlignment(Pos.TOP_CENTER);
        HBox.setHgrow(leftCard, Priority.ALWAYS);
        HBox.setHgrow(rightCard, Priority.ALWAYS);
        cols.getChildren().addAll(leftCard, rightCard);

        // Actions
        HBox actions = new HBox(16);
        actions.setAlignment(Pos.CENTER);
        Button back = UIComponents.createGhostButton("← Back");
        back.setOnAction(e -> sm.switchTo("welcome"));
        Button next = UIComponents.createPrimaryButton("Calculate BMI  →");
        next.setPrefWidth(230); next.setPrefHeight(56);
        next.setStyle("-fx-font-size: 16px;");
        next.setOnAction(e -> {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                errLbl.setText("Please enter your full name.");
                errLbl.setVisible(true);
                Animations.shakeNode(nameField);
                return;
            }
            errLbl.setVisible(false);
            AppState s = AppState.getInstance();
            s.setName(name);
            s.setAge(ageSpinner.getValue());
            s.setGender(UIComponents.getSelectedGender(genderSelector));
            s.setHeight(hSlider.getValue());
            s.setWeight(wSlider.getValue());
            double bmi = wSlider.getValue() / Math.pow(hSlider.getValue() / 100.0, 2);
            s.setBmi(Math.round(bmi * 10.0) / 10.0);
            sm.switchTo("results");
        });
        actions.getChildren().addAll(back, next);

        wrapper.getChildren().addAll(header, steps, cols, errLbl, actions);

        // Staggered entry
        Animations.slideInFromBottom(header, 500, 500);
        Animations.slideInFromBottom(steps,  400, 800);
        Animations.slideInFromLeft (leftCard,  900, 1000);
        Animations.slideInFromRight(rightCard, 900, 1000);
        Animations.slideInFromBottom(actions, 400, 900);

        return wrapper;
    }

    // ── Helpers ──────────────────────────────────────────────────────

    private static VBox buildLivePreview(Label bmiVal, Label bmiCat) {
        VBox box = new VBox(10);
        box.getStyleClass().add("summary-box");
        Label title = new Label("LIVE BMI PREVIEW");
        title.setStyle("-fx-text-fill: #00D4AA; -fx-font-size: 11px; -fx-font-weight: bold;");
        HBox row = new HBox(16);
        row.setAlignment(Pos.CENTER_LEFT);
        bmiVal.setStyle("-fx-text-fill: #DEEAFF; -fx-font-size: 38px; -fx-font-weight: bold;");
        VBox info = new VBox(3);
        Label lbl = new Label("BMI");
        lbl.setStyle("-fx-text-fill: #3B5570; -fx-font-size: 12px;");
        bmiCat.setStyle("-fx-text-fill: #6A8BAD; -fx-font-size: 13px;");
        info.getChildren().addAll(lbl, bmiCat);
        row.getChildren().addAll(bmiVal, info);
        box.getChildren().addAll(title, row);
        return box;
    }

    private static VBox buildLabeledField(String lbl, TextField field) {
        VBox v = new VBox(8);
        Label l = new Label(lbl); l.getStyleClass().add("field-label");
        v.getChildren().addAll(l, field);
        return v;
    }

    private static VBox buildLabeledSpinner(String lbl, Spinner<?> spinner) {
        VBox v = new VBox(8);
        Label l = new Label(lbl); l.getStyleClass().add("field-label");
        spinner.setMaxWidth(Double.MAX_VALUE);
        v.getChildren().addAll(l, spinner);
        return v;
    }

    private static VBox buildLabeledNode(String lbl, javafx.scene.Node node) {
        VBox v = new VBox(8);
        Label l = new Label(lbl); l.getStyleClass().add("field-label");
        v.getChildren().addAll(l, node);
        return v;
    }

    private static Label sectionTitle(String text) {
        Label l = new Label(text); l.getStyleClass().add("section-title");
        return l;
    }

    private static Region divider() {
        Region r = new Region(); r.getStyleClass().add("divider");
        r.setPrefHeight(1); r.setMaxHeight(1);
        VBox.setMargin(r, new Insets(2, 0, 2, 0));
        return r;
    }

    private static String bmiColor(double bmi) {
        if (bmi < 18.5) return "#4B91FF";
        if (bmi < 25.0) return "#00D4AA";
        if (bmi < 30.0) return "#FFB340";
        return "#FF5575";
    }

    private static String bmiCat(double bmi) {
        if (bmi < 18.5) return "Underweight";
        if (bmi < 25.0) return "Normal Weight";
        if (bmi < 30.0) return "Overweight";
        return "Obese";
    }
}