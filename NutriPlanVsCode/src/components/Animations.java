package components;

import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.util.Duration;

/**
 * NutriPlan — Animation Library  v3
 * Rich, smooth animations for every interaction in the application.
 */
public class Animations {

    // ═══════════════════════════════════════════════════════════════
    // ENTRY — FADE
    // ═══════════════════════════════════════════════════════════════

    public static void fadeIn(Node node, double ms) { fadeIn(node, ms, 0); }

    public static void fadeIn(Node node, double ms, double delay) {
        node.setOpacity(0);
        FadeTransition ft = new FadeTransition(Duration.millis(ms), node);
        ft.setFromValue(0); ft.setToValue(1);
        ft.setDelay(Duration.millis(delay));
        ft.setInterpolator(Interpolator.EASE_OUT);
        ft.play();
    }

    public static void fadeOut(Node node, double ms, Runnable onFinished) {
        FadeTransition ft = new FadeTransition(Duration.millis(ms), node);
        ft.setFromValue(node.getOpacity()); ft.setToValue(0);
        ft.setInterpolator(Interpolator.EASE_IN);
        if (onFinished != null) ft.setOnFinished(e -> onFinished.run());
        ft.play();
    }

    // ═══════════════════════════════════════════════════════════════
    // ENTRY — SLIDE + FADE
    // ═══════════════════════════════════════════════════════════════

    public static void slideInFromBottom(Node node, double ms) { slideInFromBottom(node, ms, 0); }

    public static void slideInFromBottom(Node node, double ms, double delay) {
        node.setOpacity(0); node.setTranslateY(34);
        FadeTransition      f = new FadeTransition(Duration.millis(ms), node);
        TranslateTransition t = new TranslateTransition(Duration.millis(ms), node);
        f.setFromValue(0); f.setToValue(1);
        t.setFromY(34);    t.setToY(0);
        ParallelTransition pt = new ParallelTransition(f, t);
        pt.setDelay(Duration.millis(delay));
        pt.setInterpolator(Interpolator.EASE_OUT);
        pt.play();
    }

    public static void slideInFromLeft(Node node, double ms, double delay) {
        node.setOpacity(0); node.setTranslateX(-40);
        FadeTransition      f = new FadeTransition(Duration.millis(ms), node);
        TranslateTransition t = new TranslateTransition(Duration.millis(ms), node);
        f.setFromValue(0); f.setToValue(1);
        t.setFromX(-40);   t.setToX(0);
        ParallelTransition pt = new ParallelTransition(f, t);
        pt.setDelay(Duration.millis(delay));
        pt.setInterpolator(Interpolator.EASE_OUT);
        pt.play();
    }

    public static void slideInFromRight(Node node, double ms, double delay) {
        node.setOpacity(0); node.setTranslateX(40);
        FadeTransition      f = new FadeTransition(Duration.millis(ms), node);
        TranslateTransition t = new TranslateTransition(Duration.millis(ms), node);
        f.setFromValue(0); f.setToValue(1);
        t.setFromX(40);    t.setToX(0);
        ParallelTransition pt = new ParallelTransition(f, t);
        pt.setDelay(Duration.millis(delay));
        pt.setInterpolator(Interpolator.EASE_OUT);
        pt.play();
    }

    // ═══════════════════════════════════════════════════════════════
    // ENTRY — SCALE POP  (spring overshoot feel)
    // ═══════════════════════════════════════════════════════════════

    public static void scaleIn(Node node, double ms, double delay) {
        node.setOpacity(0); node.setScaleX(0.82); node.setScaleY(0.82);
        FadeTransition  f = new FadeTransition(Duration.millis(ms), node);
        ScaleTransition s = new ScaleTransition(Duration.millis(ms), node);
        f.setFromValue(0);  f.setToValue(1);
        s.setFromX(0.82);   s.setToX(1.0);
        s.setFromY(0.82);   s.setToY(1.0);
        ParallelTransition pt = new ParallelTransition(f, s);
        pt.setDelay(Duration.millis(delay));
        pt.setInterpolator(new BackOutInterpolator(1.8));
        pt.play();
    }

    /** Spring pop — slight overshoot then settle. */
    public static void springPopIn(Node node, double delay) {
        node.setOpacity(0); node.setScaleX(0.6); node.setScaleY(0.6);
        FadeTransition  f = new FadeTransition(Duration.millis(480), node);
        ScaleTransition s = new ScaleTransition(Duration.millis(480), node);
        f.setFromValue(0);  f.setToValue(1);
        s.setFromX(0.6);    s.setToX(1.0);
        s.setFromY(0.6);    s.setToY(1.0);
        ParallelTransition pt = new ParallelTransition(f, s);
        pt.setDelay(Duration.millis(delay));
        pt.setInterpolator(new SpringInterpolator(2.2));
        pt.play();
    }
    // ═══════════════════════════════════════════════════════════════
    // STAGGERED LIST REVEAL
    // ═══════════════════════════════════════════════════════════════

    public static void staggeredSlideIn(java.util.List<? extends Node> nodes,
                                         double ms, double stagger) {
        for (int i = 0; i < nodes.size(); i++)
            slideInFromBottom(nodes.get(i), ms, i * stagger);
    }

    public static void staggeredScaleIn(java.util.List<? extends Node> nodes,
                                         double ms, double stagger) {
        for (int i = 0; i < nodes.size(); i++)
            scaleIn(nodes.get(i), ms, i * stagger);
    }

    /** Sequential reveal — each node waits for the previous to finish. */
    public static SequentialTransition buildRevealSequence(
            java.util.List<? extends Node> nodes, double perNodeMs) {
        SequentialTransition seq = new SequentialTransition();
        for (Node n : nodes) {
            n.setOpacity(0); n.setTranslateY(16);
            FadeTransition      f = new FadeTransition(Duration.millis(perNodeMs), n);
            TranslateTransition t = new TranslateTransition(Duration.millis(perNodeMs), n);
            f.setFromValue(0); f.setToValue(1);
            t.setFromY(16);    t.setToY(0);
            ParallelTransition pt = new ParallelTransition(f, t);
            pt.setInterpolator(Interpolator.EASE_OUT);
            seq.getChildren().add(pt);
        }
        return seq;
    }

    // ═══════════════════════════════════════════════════════════════
    // HOVER EFFECTS
    // ═══════════════════════════════════════════════════════════════

    public static void addHoverScale(Node node) { addHoverScale(node, 1.06); }

    public static void addHoverScale(Node node, double to) {
        node.setOnMouseEntered(e -> {
            ScaleTransition s = new ScaleTransition(Duration.millis(140), node);
            s.setToX(to); s.setToY(to);
            s.setInterpolator(Interpolator.EASE_OUT);
            s.play();
        });
        node.setOnMouseExited(e -> {
            ScaleTransition s = new ScaleTransition(Duration.millis(140), node);
            s.setToX(1.0); s.setToY(1.0);
            s.setInterpolator(Interpolator.EASE_OUT);
            s.play();
        });
    }

    public static void addCardHoverEffect(Region card) {
        card.setOnMouseEntered(e -> {
            ScaleTransition s = new ScaleTransition(Duration.millis(180), card);
            s.setToX(1.025); s.setToY(1.025);
            s.setInterpolator(Interpolator.EASE_OUT);
            s.play();
        });
        card.setOnMouseExited(e -> {
            ScaleTransition s = new ScaleTransition(Duration.millis(200), card);
            s.setToX(1.0); s.setToY(1.0);
            s.setInterpolator(Interpolator.EASE_OUT);
            s.play();
        });
    }

    // ═══════════════════════════════════════════════════════════════
    // CONTINUOUS EFFECTS
    // ═══════════════════════════════════════════════════════════════

    /** Gentle infinite vertical float (for hero elements). */
    public static void addFloatAnimation(Node node) {
        TranslateTransition tt = new TranslateTransition(Duration.millis(2800), node);
        tt.setFromY(0); tt.setToY(-9);
        tt.setAutoReverse(true);
        tt.setCycleCount(Animation.INDEFINITE);
        tt.setInterpolator(Interpolator.EASE_BOTH);
        tt.play();
    }

    /** Infinite CTA pulse. */
    public static void addPulseAnimation(Node node) {
        ScaleTransition s = new ScaleTransition(Duration.millis(1200), node);
        s.setFromX(1.0); s.setFromY(1.0);
        s.setToX(1.05);  s.setToY(1.05);
        s.setAutoReverse(true);
        s.setCycleCount(Animation.INDEFINITE);
        s.setInterpolator(Interpolator.EASE_BOTH);
        s.play();
    }

    /** Breathing glow on the BMI arc. */
    public static void addGlowPulse(Node node) {
        FadeTransition ft = new FadeTransition(Duration.millis(1800), node);
        ft.setFromValue(0.72); ft.setToValue(1.0);
        ft.setAutoReverse(true);
        ft.setCycleCount(Animation.INDEFINITE);
        ft.setInterpolator(Interpolator.EASE_BOTH);
        ft.play();
    }

    /** Animated gradient shimmer effect via opacity flicker (decorative). */
    public static void addShimmer(Node node) {
        FadeTransition ft = new FadeTransition(Duration.millis(600), node);
        ft.setFromValue(0.6); ft.setToValue(1.0);
        ft.setAutoReverse(true);
        ft.setCycleCount(Animation.INDEFINITE);
        ft.setInterpolator(Interpolator.EASE_BOTH);
        ft.play();
    }

    // ═══════════════════════════════════════════════════════════════
    // ANIMATED NUMBER COUNTER
    // ═══════════════════════════════════════════════════════════════

    public static void animateNumber(Label label, double endValue, String format) {
        final long start = System.currentTimeMillis();
        final long dur   = 1400;
        AnimationTimer timer = new AnimationTimer() {
            @Override public void handle(long now) {
                double elapsed  = System.currentTimeMillis() - start;
                double progress = Math.min(1.0, elapsed / dur);
                double eased    = 1.0 - Math.pow(1.0 - progress, 3.5); // ease-out quart
                label.setText(String.format(format, endValue * eased));
                if (progress >= 1.0) {
                    label.setText(String.format(format, endValue));
                    stop();
                }
            }
        };
        timer.start();
    }

    // ═══════════════════════════════════════════════════════════════
    // ERROR / FEEDBACK
    // ═══════════════════════════════════════════════════════════════

    public static void shakeNode(Node node) {
        double ox = node.getTranslateX();
        TranslateTransition s = new TranslateTransition(Duration.millis(46), node);
        s.setFromX(ox); s.setByX(10);
        s.setCycleCount(6); s.setAutoReverse(true);
        s.setOnFinished(e -> node.setTranslateX(ox));
        s.play();
    }

    // ═══════════════════════════════════════════════════════════════
    // TOAST NOTIFICATION
    // ═══════════════════════════════════════════════════════════════

    public static void showToast(StackPane parent, String message, boolean success) {
        HBox toast = new HBox(10);
        toast.getStyleClass().add(success ? "toast-success" : "toast-error");
        toast.setPadding(new Insets(15, 28, 15, 28));
        toast.setAlignment(Pos.CENTER);
        toast.setMaxWidth(1150);

        Label msg = new Label((success ? "  " : "✗   ") + message);
        msg.getStyleClass().add("toast-text");
        msg.setWrapText(true);
        toast.getChildren().add(msg);

        StackPane.setAlignment(toast, Pos.BOTTOM_CENTER);
        StackPane.setMargin(toast, new Insets(0, 0, 40, 0));
        parent.getChildren().add(toast);

        toast.setOpacity(0);
        toast.setTranslateY(24);

        FadeTransition      fi = new FadeTransition(Duration.millis(300), toast);
        TranslateTransition si = new TranslateTransition(Duration.millis(300), toast);
        fi.setFromValue(0); fi.setToValue(1);
        si.setFromY(24);    si.setToY(0);
        ParallelTransition enter = new ParallelTransition(fi, si);
        enter.setInterpolator(Interpolator.EASE_OUT);

        PauseTransition hold = new PauseTransition(Duration.seconds(2.8));
        FadeTransition fo = new FadeTransition(Duration.millis(280), toast);
        fo.setFromValue(1); fo.setToValue(0);
        fo.setOnFinished(e -> parent.getChildren().remove(toast));

        new SequentialTransition(enter, hold, fo).play();
    }

    // ═══════════════════════════════════════════════════════════════
    // LOADING DOTS
    // ═══════════════════════════════════════════════════════════════

    public static Timeline createLoadingDots(Label label, String base) {
        Timeline t = new Timeline(
            new KeyFrame(Duration.ZERO,         e -> label.setText(base)),
            new KeyFrame(Duration.millis(400),  e -> label.setText(base + ".")),
            new KeyFrame(Duration.millis(800),  e -> label.setText(base + "..")),
            new KeyFrame(Duration.millis(1200), e -> label.setText(base + "..."))
        );
        t.setCycleCount(Animation.INDEFINITE);
        return t;
    }

    // ═══════════════════════════════════════════════════════════════
    // CUSTOM INTERPOLATORS
    // ═══════════════════════════════════════════════════════════════

    /** Back-out: slightly overshoots then settles. */
    public static class BackOutInterpolator extends Interpolator {
        private final double s;
        public BackOutInterpolator(double overshoot) { this.s = overshoot; }
        @Override protected double curve(double t) {
            t -= 1;
            return t * t * ((s + 1) * t + s) + 1;
        }
    }

    /** Spring: natural elastic deceleration with one small rebound. */
    public static class SpringInterpolator extends Interpolator {
        private final double tension;
        public SpringInterpolator(double tension) { this.tension = tension; }
        @Override protected double curve(double t) {
            return 1 - Math.exp(-tension * t)
                     * Math.cos(tension * 2.4 * t);
        }
    }
}