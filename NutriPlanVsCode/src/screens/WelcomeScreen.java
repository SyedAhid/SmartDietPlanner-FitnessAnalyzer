package screens;

import application.SceneManager;
import components.Animations;
import components.UIComponents;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

public class WelcomeScreen {

    public static Region createContent(SceneManager sm) {
        BorderPane root = new BorderPane();
        ScrollPane scroll = new ScrollPane(buildBody(sm));
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        // transparent so SceneManager's layerPane background shows through
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        root.setCenter(scroll);
        return root;
    }
    // ── BODY ─────────────────────────────────────────────────────────────────
    private static StackPane buildBody(SceneManager sm) {
        // bgDeco sits at z=0 behind wrapper so circles don't affect layout flow
        Pane bgDeco = buildBgDecorations();
        bgDeco.setMouseTransparent(true);

        HBox nav    = UIComponents.createNavBar("welcome", sm::switchTo);
        VBox hero   = buildHero(sm);
        HBox feats  = buildFeatures();
        HBox footer = buildFooter();

        // Single VBox — no negative paddings, no hacks. Natural top-to-bottom flow.
        VBox wrapper = new VBox(0);
        wrapper.setAlignment(Pos.TOP_CENTER);
        wrapper.getChildren().addAll(nav, hero, feats, footer);

        StackPane layered = new StackPane();
        layered.setAlignment(Pos.TOP_CENTER);
        layered.getChildren().addAll(bgDeco, wrapper);

        // Entry animations
        Animations.slideInFromBottom(nav, 380, 0);
        for (int i = 0; i < hero.getChildren().size(); i++)
            Animations.slideInFromBottom(hero.getChildren().get(i), 480, 40 + i * 60);
        for (int i = 0; i < feats.getChildren().size(); i++)
            Animations.scaleIn(feats.getChildren().get(i), 400, 260 + i * 50);

        return layered;
    }

    // ── BACKGROUND DECORATIONS ───────────────────────────────────────────────
    private static Pane buildBgDecorations() {
        Pane p = new Pane();
        addCircle(p, 300, "#00D4AA", 0.09,  1060,  50);
        addCircle(p, 220, "#4B91FF", 0.07,   -40, 280);
        addCircle(p, 140, "#FFB340", 0.05,   640, 240);
        addCircle(p, 90,  "#A67EFF", 0.08,  1200, 360);
        Animations.addFloatAnimation(p.getChildren().get(0));
        Animations.addFloatAnimation(p.getChildren().get(1));
        return p;
    }

    private static void addCircle(Pane p, double r, String hex,
                                   double opacity, double lx, double ly) {
        Circle c = new Circle(r, Color.web(hex, opacity));
        c.setLayoutX(lx);
        c.setLayoutY(ly);
        p.getChildren().add(c);
    }

    // ── HERO ─────────────────────────────────────────────────────────────────
    private static VBox buildHero(SceneManager sm) {
        VBox hero = new VBox(14);           // 14px between each child — balanced, not cramped
        hero.setAlignment(Pos.CENTER);
        // top 36: comfortable gap below navbar
        // bottom 28: snug handoff to feature cards — no big void
        hero.setPadding(new Insets(50, 90, 28, 90));
        // Intentionally NOT adding hero-section CSS class — it adds unwanted
        // ── Pill tag ──
        HBox pill = new HBox(8);
        pill.setAlignment(Pos.CENTER);
        pill.setMaxWidth(Region.USE_PREF_SIZE);
        pill.setStyle(
            "-fx-background-color: rgba(0,212,170,0.12);" +
            "-fx-background-radius: 50px;" +
            "-fx-border-color: rgba(0,212,170,0.3);" +
            "-fx-border-radius: 50px;" +
            "-fx-border-width: 1px;" +
            "-fx-padding: 5 16;"
        );
        Label dot  = new Label("●");
        dot.setStyle("-fx-text-fill: #00D4AA; -fx-font-size: 9px;");
        Label ptxt = new Label("Real-Time Health Analytics");
        ptxt.setStyle("-fx-text-fill: #00D4AA; -fx-font-size: 12px; -fx-font-weight: bold;");
        pill.getChildren().addAll(dot, ptxt);
        Animations.addShimmer(pill);

        // ── Title ──
        VBox titleBox = new VBox(2);
        titleBox.setAlignment(Pos.CENTER);
        Label line1 = new Label("Smart Diet Planning");
        line1.setStyle("-fx-text-fill: #8691b3; -fx-font-size: 46px; -fx-font-weight: bold;");
        Label line2 = new Label("& Fitness Analysis");
        line2.setStyle("-fx-text-fill: #00D4AA; -fx-font-size: 46px; -fx-font-weight: bold;");
        titleBox.getChildren().addAll(line1, line2);

        // ── Subtitle ──
        Label sub = new Label("Know your Body, Fuel it Right...");
        sub.setStyle("-fx-text-fill: #6A8BAD; -fx-font-size: 15px;");
        sub.setAlignment(Pos.CENTER);

        // ── CTA buttons ──
        HBox cta = new HBox(16);
        cta.setAlignment(Pos.CENTER);

        Button start = new Button("Start Analysis  →");
        start.getStyleClass().addAll("btn", "btn-primary");
        start.setPrefWidth(210);
        start.setPrefHeight(48);
        start.setStyle("-fx-font-size: 15px;");
        start.setOnAction(e -> sm.switchTo("profile"));
        Animations.addHoverScale(start);
        Animations.addPulseAnimation(start);

        Button view = new Button("Saved Profiles");
        view.getStyleClass().addAll("btn", "btn-secondary");
        view.setPrefWidth(180);
        view.setPrefHeight(48);
        view.setStyle("-fx-font-size: 15px;");
        view.setOnAction(e -> sm.switchTo("profiles"));
        Animations.addHoverScale(view);

        cta.getChildren().addAll(start, view);

        // ── Stats band ──
        HBox stats = buildStatsBand();

        hero.getChildren().addAll(pill, titleBox, sub, cta, stats);
        return hero;
    }

    // ── STATS BAND ───────────────────────────────────────────────────────────
    private static HBox buildStatsBand() {
        HBox row = new HBox(0);
        row.setAlignment(Pos.CENTER);
        row.setPadding(new Insets(8, 0, 0, 0));

        Object[][] data = {
            {"4",    "BMI Categories"},
            {"20+", "Diet Items"},
            {"∞",    "Profiles"}
        };

        for (int i = 0; i < data.length; i++) {
            VBox stat = new VBox(3);
            stat.setAlignment(Pos.CENTER);
            stat.setPadding(new Insets(0, 36, 0, 36));

            Label v = new Label((String) data[i][0]);
            v.setStyle("-fx-text-fill: #00D4AA; -fx-font-size: 26px; -fx-font-weight: bold;");
            Label l = new Label((String) data[i][1]);
            l.setStyle("-fx-text-fill: #3B5570; -fx-font-size: 12px;");
            stat.getChildren().addAll(v, l);
            row.getChildren().add(stat);

            if (i < 2) {
                Region div = new Region();
                div.setPrefSize(1, 32);
                div.setStyle("-fx-background-color: #1A2F47;");
                row.getChildren().add(div);
            }
        }
        return row;
    }

    // ── FEATURE CARDS ────────────────────────────────────────────────────────
    private static HBox buildFeatures() {
        HBox row = new HBox(16);
        row.setAlignment(Pos.CENTER);
        // top 0: hero bottom padding already handles the gap
        // bottom 32: footer gap — visible but not vast
        row.setPadding(new Insets(0, 60, 32, 60));

        Object[][] cards = {
            {"📊", "BMI Analysis",  "Calculate your Body Mass Index and track your health category."},
            {"🥗", "Diet Planning",    "Build personalized meal plans tailored to your nutritional goals."},
            {"💪", "Fitness Insights",   "Track your workouts and view progress analytics."},
            {"👤", "Profile Management",  "Update your personal details,    goals, and account settings."}
        };

        for (Object[] c : cards) {
            VBox card = new VBox(10);
            card.getStyleClass().add("feature-card");
            card.setPrefWidth(240);
            card.setPadding(new Insets(22));
            card.setAlignment(Pos.CENTER);

            Label icon  = new Label((String) c[0]);
            icon.getStyleClass().add("feature-icon");

            Label title = new Label((String) c[1]);
            title.getStyleClass().add("feature-title");

            Label desc  = new Label((String) c[2]);
            desc.getStyleClass().add("feature-desc");
            desc.setWrapText(true);

            card.getChildren().addAll(icon, title, desc);
            Animations.addCardHoverEffect(card);
            row.getChildren().add(card);
        }
        return row;
    }

 // ── FOOTER ───────────────────────────────────────────────────────────────
    private static HBox buildFooter() {
        HBox f = new HBox();
        f.setAlignment(Pos.CENTER);
        f.setPadding(new Insets(16, 56, 16, 56)); 
        f.setStyle("-fx-border-color: #1A2F47 transparent transparent transparent;" +"-fx-border-width: 1 0 0 0;");
        
        VBox footerTextContainer = new VBox(6); // 6px vertical gap between the lines
        footerTextContainer.setAlignment(Pos.CENTER);
        Label txt = new Label("© 2026 FitFusion  ·  Smart Diet & Fitness Analyzer  ·  Built with JavaFX");
        txt.setStyle("-fx-text-fill: #3B5570; -fx-font-size: 12px;");
        Label credits = new Label("Developed by Syed Aahid Ali & Muzammil Khan");
        credits.setStyle("-fx-text-fill: #4A627D; -fx-font-size: 11px; -fx-font-weight: bold;");
        footerTextContainer.getChildren().addAll(txt, credits);
        f.getChildren().add(footerTextContainer);
        return f;
    }
}