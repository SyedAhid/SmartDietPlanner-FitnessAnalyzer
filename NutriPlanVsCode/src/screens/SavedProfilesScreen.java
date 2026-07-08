package screens;

import application.AppState;
import application.SceneManager;
import components.Animations;
import components.UIComponents;
import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;

import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

public class SavedProfilesScreen {

    public static Region createContent(SceneManager sm) {
        BorderPane root = new BorderPane();

        root.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        root.setTop(UIComponents.createNavBar("profiles", sm::switchTo));

        AppState.loadProfilesFromFile();
        List<String[]> profiles = AppState.getSavedProfilesAsArrays();

        ScrollPane scroll = new ScrollPane(buildBody(profiles, sm));
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        root.setCenter(scroll);
        return root;
    }

    private static VBox buildBody(List<String[]> profiles, SceneManager sm) {
        VBox wrapper = new VBox(30);
        wrapper.setPadding(new Insets(48, 90, 90, 90));

        HBox stats   = buildStats(profiles);
        Label secLbl = UIComponents.createSectionTitle("All Profiles");

        javafx.scene.Node body = profiles.isEmpty()
            ? UIComponents.createEmptyState("👤","No Profiles Yet",
                "Create your first health profile to see\nyour BMI analysis and diet recommendations.",
                "Create First Profile", () -> sm.switchTo("profile"))
            : buildGrid(profiles, sm);

        // Build header — pass grid reference so search can filter it
        HBox header = buildHeader(profiles, sm,
                profiles.isEmpty() ? null : (FlowPane) body);

        wrapper.getChildren().addAll(header, stats, secLbl, body);

        Animations.slideInFromBottom(header,  420,  600);
        Animations.slideInFromBottom(stats,   380, 900);
        Animations.slideInFromLeft(secLbl,  320, 1200);

        if (!profiles.isEmpty()) {
            FlowPane grid = (FlowPane) body;
            Animations.staggeredScaleIn(new ArrayList<>(grid.getChildren()), 380, 600);
        } else {
            Animations.springPopIn(body, 1700);
        }
        return wrapper;
    }

    // ── HEADER ───────────────────────────────────────────────────────

    private static HBox buildHeader(List<String[]> profiles, SceneManager sm,
                                     FlowPane grid) {
        HBox row = new HBox(16);
        row.setAlignment(Pos.CENTER_LEFT);
        VBox title = new VBox(5);
        Label h = new Label("Saved Profiles"); h.getStyleClass().add("heading-2");
        Label s = new Label("Your previously saved health profiles and analyses"); s.getStyleClass().add("body-text");
        title.getChildren().addAll(h, s);
        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);
        TextField search = UIComponents.createSearchBar("🔍  Search profiles…");
        search.setPrefWidth(270);

        // Wire search — filter grid cards by name (case-insensitive) on every keystroke
        if (grid != null) {
            search.textProperty().addListener((obs, oldVal, newVal) -> {
                String query = newVal == null ? "" : newVal.trim().toLowerCase();
                for (javafx.scene.Node card : grid.getChildren()) {
                    if (card.getUserData() instanceof String) {
                        // Each card stores its profile name in userData (set in buildCard)
                        String cardName = ((String) card.getUserData()).toLowerCase();
                        boolean match = query.isEmpty() || cardName.contains(query);
                        card.setVisible(match);
                        card.setManaged(match); // managed=false removes it from layout flow
                    }
                }
            });
        }

        Button newBtn = UIComponents.createPrimaryButton("+ New Profile");
        newBtn.setPrefHeight(46);
        newBtn.setOnAction(e -> sm.switchTo("profile"));
        row.getChildren().addAll(title, sp, search, newBtn);
        return row;
    }

    // ── STATS ROW ────────────────────────────────────────────────────

    private static HBox buildStats(List<String[]> profiles) {
        long total  = profiles.size();
        double avgB = profiles.stream().mapToDouble(p -> safeD(p[4])).average().orElse(0);
        long normal = profiles.stream().filter(p -> "Normal".equalsIgnoreCase(p[3])).count();
        long attn   = total - normal;

        Object[][] data = {
            {"Total Profiles", total==0?"0":String.valueOf(total),       "#00D4AA"},
            {"Normal Weight",  String.valueOf(normal),                   "#00D4AA"},
            {"Need Attention", String.valueOf(attn),                     "#FFB340"}
        };
        HBox row = new HBox(16);
        for (Object[] d : data) {
            VBox card = new VBox(3);
            card.getStyleClass().add("inset-card");
            card.setPadding(new Insets(18, 24, 18, 24));
            HBox.setHgrow(card, Priority.ALWAYS);
            Label val = new Label((String)d[1]);
            val.setStyle("-fx-text-fill:"+d[2]+"; -fx-font-size:26px; -fx-font-weight:bold;");
            Label lbl = new Label((String)d[0]);
            lbl.setStyle("-fx-text-fill:#3B5570; -fx-font-size:12px;");
            card.getChildren().addAll(val, lbl);
            row.getChildren().add(card);
        }
        return row;
    }

    // ── GRID ─────────────────────────────────────────────────────────

    private static FlowPane buildGrid(List<String[]> profiles, SceneManager sm) {
        FlowPane grid = new FlowPane();
        grid.setHgap(20); grid.setVgap(20);
        for (String[] p : profiles)
            grid.getChildren().add(buildCard(p, grid, sm));
        return grid;
    }

    // ── PROFILE CARD ─────────────────────────────────────────────────

    private static VBox buildCard(String[] p, FlowPane parent, SceneManager sm) {
        VBox card = new VBox(14);
        card.getStyleClass().addAll("card","profile-card");
        card.setPadding(new Insets(22));
        // Store profile name in userData so the search bar can filter by it
        card.setUserData(p[0] != null ? p[0] : "");

        // Avatar row
        String init = (p[0]!=null && !p[0].isEmpty()) ? p[0].substring(0,1).toUpperCase() : "?";
        String hex  = hexForCat(p[3]);
        StackPane avatar = new StackPane();
        avatar.setPrefSize(48, 48); avatar.setMinSize(48, 48);
        Rectangle clip = new Rectangle(48, 48); clip.setArcWidth(48); clip.setArcHeight(48);
        avatar.setClip(clip);
        avatar.setStyle("-fx-background-color: linear-gradient(from 0% 0% to 100% 100%," +
                        hex+"CC," + hex + "88); -fx-background-radius: 24px;");
        Label initL = new Label(init);
        initL.setStyle("-fx-text-fill: #07101C; -fx-font-size:18px; -fx-font-weight:bold;");
        avatar.getChildren().add(initL);

        VBox nameBox = new VBox(2);
        Label nameLbl = new Label(p[0]); nameLbl.getStyleClass().add("profile-name");
        Label detLbl  = new Label(p[1]+" · "+p[2]+" yrs"); detLbl.getStyleClass().add("profile-detail");
        nameBox.getChildren().addAll(nameLbl, detLbl);

        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);
        Button menu = new Button("⋮");
        menu.setStyle("-fx-background-color:transparent; -fx-text-fill:#3B5570;" +
                      "-fx-font-size:20px; -fx-cursor:hand; -fx-border-color:transparent; -fx-padding:0 6;");
        menu.setOnAction(e -> showContextMenu(menu, p, card, parent, sm));

        HBox avatarRow = new HBox(12);
        avatarRow.setAlignment(Pos.CENTER_LEFT);
        avatarRow.getChildren().addAll(avatar, nameBox, sp, menu);

        // BMI row
        HBox bmiRow = new HBox(14);
        bmiRow.setAlignment(Pos.CENTER_LEFT);
        bmiRow.setStyle("-fx-background-color: "+hex+"12; -fx-background-radius:12px; -fx-padding:11 14;");
        Label bmiVal = new Label(p[4]);
        bmiVal.setStyle("-fx-text-fill:"+hex+"; -fx-font-size:26px; -fx-font-weight:bold;");
        VBox bmiInfo = new VBox(2);
        Label bmiLbl = new Label("BMI"); bmiLbl.setStyle("-fx-text-fill:#3B5570; -fx-font-size:11px;");
        Label catLbl = new Label(p[3]); catLbl.setStyle("-fx-text-fill:"+hex+"; -fx-font-size:12px; -fx-font-weight:bold;");
        bmiInfo.getChildren().addAll(bmiLbl, catLbl);
        bmiRow.getChildren().addAll(bmiVal, bmiInfo);

        // Stats chips
        HBox chips = new HBox(14);
        Label hChip = new Label(" 📏 "+p[5]+"cm"); hChip.setStyle("-fx-text-fill:#6A8BAD; -fx-font-size:12px;");
        Label wChip = new Label("⚖ "+p[6]+"kg");  wChip.setStyle("-fx-text-fill:#6A8BAD; -fx-font-size:12px;");
        chips.getChildren().addAll(hChip, wChip);

        // Actions
        HBox actions = new HBox(8);
        Button viewBtn = new Button("View Results");
        viewBtn.getStyleClass().addAll("btn","btn-secondary");
        viewBtn.setStyle("-fx-font-size:12px; -fx-padding:8 16; -fx-background-radius:10px; -fx-border-radius:10px;");
        viewBtn.setPrefHeight(38);
        viewBtn.setOnAction(e -> { AppState.getInstance().loadFromProfile(findProfile(p)); sm.switchTo("results"); });

        Button delBtn = UIComponents.createIconButton("🗑","Delete Profile");
      //  delBtn.setStyle("-fx-text-fill:#FF0000");
        delBtn.setPrefSize(38, 38);
        delBtn.setOnAction(e -> confirmDelete(card, parent, p[0], sm));

        HBox.setHgrow(viewBtn, Priority.ALWAYS);
        actions.getChildren().addAll(viewBtn, delBtn);

        card.getChildren().addAll(avatarRow, bmiRow, chips, actions);
        Animations.addCardHoverEffect(card);
        return card;
    }

    // ── CONTEXT MENU ─────────────────────────────────────────────────

    private static void showContextMenu(Button anchor, String[] p, VBox card,
                                         FlowPane parent, SceneManager sm) {
        ContextMenu menu = new ContextMenu();
        MenuItem view   = new MenuItem("📊  View Results");
        MenuItem delete = new MenuItem("🗑  Delete Profile");
        view.setOnAction(e -> { AppState.getInstance().loadFromProfile(findProfile(p)); sm.switchTo("results"); });
        delete.setOnAction(e -> confirmDelete(card, parent, p[0], sm));
        menu.getItems().addAll(view, new SeparatorMenuItem(), delete);
        menu.show(anchor, javafx.geometry.Side.BOTTOM, 0, 4);
    }

    // ── DELETE ───────────────────────────────────────────────────────

    private static void confirmDelete(VBox card, FlowPane parent, String name, SceneManager sm) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Profile");
        alert.setHeaderText("Delete \"" + name + "\"?");
        alert.setContentText("This action cannot be undone.");
        boolean dark   = application.ThemeManager.isDarkMode();
        String dlgBg   = dark ? "#FFFFFF" : "#FFFFFF";
        String dlgBdr  = dark ? "#1A2F47" : "#C8DFF5";
        alert.getDialogPane().setStyle(
            "-fx-background-color:" + dlgBg + "; -fx-border-color:" + dlgBdr + ";" +
            " -fx-border-width:1px;");
        alert.showAndWait().ifPresent(r -> {
            if (r == ButtonType.OK) {
                AppState.deleteProfileByName(name);
                FadeTransition    f = new FadeTransition(Duration.millis(280), card);
                ScaleTransition   s = new ScaleTransition(Duration.millis(280), card);
                f.setToValue(0); s.setToX(0.86); s.setToY(0.86);
                ParallelTransition exit = new ParallelTransition(f, s);
                exit.setOnFinished(e -> parent.getChildren().remove(card));
                exit.play();
                sm.showToast("Profile \"" + name + "\" deleted.", true);
            }
        });
    }

    // ── HELPERS ──────────────────────────────────────────────────────

    private static model.UserProfile findProfile(String[] p) {
        for (model.UserProfile up : AppState.getSavedProfiles()) {
            try { if (p[0].equals(up.getName())) return up; } catch (Exception ignored) {}
        }
        return null;
    }

    private static String hexForCat(String cat) {
        if (cat == null) return "#6A8BAD";
        switch (cat) {
            case "Underweight": return "#4B91FF";
            case "Normal":      return "#00D4AA";
            case "Overweight":  return "#FFB340";
            case "Obese":       return "#FF5575";
            default:            return "#A67EFF";
        }
    }

    private static double safeD(String s) { try { return Double.parseDouble(s); } catch (Exception e) { return 0; } }
}