package com.example.typeGame.view;

import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/**
 * JavaFX implementation of {@link IGameView} for "Escritura Rápida".
 *
 * <p>Centralises every visual update to the interface nodes, keeping
 * all presentation logic in one place and away from the controller.
 * This class holds no business logic; it only manipulates the state
 * and appearance of JavaFX nodes and plays UI animations.</p>
 *
 * @author Juan Rosero
 * @version 1.0
 * @see IGameView
 */
public class GameStage implements IGameView {

    // ── Color palette ──────────────────────────────────────────────────────────

    /** White – default text color. */
    private static final String COLOR_WHITE  = "#ffffff";

    /** Neon cyan – timer and accent elements. */
    private static final String COLOR_CYAN   = "#00ffe7";

    /** Neon purple – score display. */
    private static final String COLOR_PURPLE = "#c084fc";

    /** Neon red – errors and warnings. */
    private static final String COLOR_RED    = "#ff4f6e";

    /** Neon green – correct answers. */
    private static final String COLOR_GREEN  = "#39ff14";

    /** Yellow – low-time warning. */
    private static final String COLOR_YELLOW = "#ffe500";

    // ── Reusable input-field styles ────────────────────────────────────────────

    /** Default style applied when no game state is active. */
    private static final String INPUT_STYLE_NORMAL =
            "-fx-background-color: #1a1a35;"
            + "-fx-background-radius: 12;"
            + "-fx-border-color: #3a3a70;"
            + "-fx-border-radius: 12;"
            + "-fx-border-width: 1.5;"
            + "-fx-text-fill: #ffffff;"
            + "-fx-prompt-text-fill: #555577;"
            + "-fx-padding: 0 16 0 16;"
            + "-fx-focus-color: #00ffe7;"
            + "-fx-faint-focus-color: transparent;";

    /** Style applied when the player's answer is wrong. */
    private static final String INPUT_STYLE_ERROR =
            "-fx-background-color: #2a0a12;"
            + "-fx-background-radius: 12;"
            + "-fx-border-color: #ff4f6e;"
            + "-fx-border-radius: 12;"
            + "-fx-border-width: 2;"
            + "-fx-text-fill: #ffffff;"
            + "-fx-prompt-text-fill: #555577;"
            + "-fx-padding: 0 16 0 16;";

    /** Style applied when the player's answer is correct. */
    private static final String INPUT_STYLE_SUCCESS =
            "-fx-background-color: #0a2a12;"
            + "-fx-background-radius: 12;"
            + "-fx-border-color: #39ff14;"
            + "-fx-border-radius: 12;"
            + "-fx-border-width: 2;"
            + "-fx-text-fill: #ffffff;"
            + "-fx-prompt-text-fill: #555577;"
            + "-fx-padding: 0 16 0 16;";

    // ── JavaFX node references ─────────────────────────────────────────────────

    /** Label that shows the remaining time for the current level. */
    private final Label timerLabel;

    /** Label that shows the player's accumulated score. */
    private final Label scoreLabel;

    /** Label that displays the word or phrase the player must type. */
    private final Label wordLabel;

    /** Text field where the player types their answer. */
    private final TextField inputField;

    /** Main button that cycles through START / VALIDATE / RESTART states. */
    private final Button validateButton;

    /** Dynamically injected label used to display feedback messages. */
    private final Label feedbackLabel;

    // ── Constructor ────────────────────────────────────────────────────────────

    /**
     * Creates a new {@code GameStage} with references to all interface nodes
     * that this view is responsible for updating.
     *
     * @param timerLabel     label showing the remaining time
     * @param scoreLabel     label showing the current score
     * @param wordLabel      label showing the target word
     * @param inputField     text field for the player's input
     * @param validateButton main action button
     * @param feedbackLabel  label for feedback messages
     */
    public GameStage(Label timerLabel, Label scoreLabel, Label wordLabel,
                     TextField inputField, Button validateButton,
                     Label feedbackLabel) {
        this.timerLabel     = timerLabel;
        this.scoreLabel     = scoreLabel;
        this.wordLabel      = wordLabel;
        this.inputField     = inputField;
        this.validateButton = validateButton;
        this.feedbackLabel  = feedbackLabel;
    }

    // ── IGameView: on-screen data updates ─────────────────────────────────────

    /**
     * {@inheritDoc}
     *
     * <p>Color thresholds: red at 5 s or less, yellow at 10 s or less,
     * cyan otherwise.</p>
     */
    @Override
    public void updateTimer(int seconds) {
        timerLabel.setText(seconds + "s");
        String color = (seconds <= 5)  ? COLOR_RED
                     : (seconds <= 10) ? COLOR_YELLOW
                     : COLOR_CYAN;
        timerLabel.setStyle("-fx-text-fill: " + color + "; -fx-font-weight: bold;");
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void updateScore(int score) {
        scoreLabel.setText(String.valueOf(score));
    }

    /**
     * {@inheritDoc}
     *
     * <p>A fade-in transition is applied when the new word appears.</p>
     */
    @Override
    public void showWord(String word) {
        wordLabel.setText(word);
        playFadeIn(wordLabel);
    }

    // ── IGameView: player feedback ─────────────────────────────────────────────

    /**
     * {@inheritDoc}
     *
     * <p>A fade-in transition is applied when the message appears.</p>
     */
    @Override
    public void showFeedback(String message, boolean isSuccess) {
        String color = isSuccess ? COLOR_GREEN : COLOR_RED;
        feedbackLabel.setText(message);
        feedbackLabel.setStyle(
                "-fx-text-fill: " + color + "; -fx-font-size: 15px; -fx-font-weight: bold;");
        feedbackLabel.setVisible(true);
        playFadeIn(feedbackLabel);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void hideFeedback() {
        feedbackLabel.setVisible(false);
        feedbackLabel.setText("");
    }

    // ── IGameView: input field state ───────────────────────────────────────────

    /**
     * {@inheritDoc}
     */
    @Override
    public void resetInputField() {
        inputField.clear();
        inputField.setStyle(INPUT_STYLE_NORMAL);
        inputField.requestFocus();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void markInputAsError() {
        inputField.setStyle(INPUT_STYLE_ERROR);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void markInputAsSuccess() {
        inputField.setStyle(INPUT_STYLE_SUCCESS);
    }

    // ── IGameView: game flow screens ───────────────────────────────────────────

    /**
     * {@inheritDoc}
     */
    @Override
    public void showStartScreen() {
        wordLabel.setText("¡Bienvenido!");
        wordLabel.setStyle(
                "-fx-text-fill: " + COLOR_WHITE
                + "; -fx-effect: dropshadow(gaussian, #00ffe7, 10, 0.4, 0, 0);");
        timerLabel.setText("20s");
        timerLabel.setStyle("-fx-text-fill: " + COLOR_CYAN + "; -fx-font-weight: bold;");
        scoreLabel.setText("0");
        validateButton.setText("INICIAR");
        hideFeedback();
        inputField.setPromptText("Presiona INICIAR para jugar…");
        inputField.setDisable(true);
        inputField.setStyle(INPUT_STYLE_NORMAL);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void showGameScreen() {
        validateButton.setText("VALIDAR");
        inputField.setDisable(false);
        inputField.setPromptText("Escribe la palabra EXACTA…");
        resetInputField();
        hideFeedback();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void showGameOverScreen(int score, int remainingTime) {
        wordLabel.setText("GAME OVER");
        wordLabel.setStyle(
                "-fx-text-fill: " + COLOR_RED
                + "; -fx-effect: dropshadow(gaussian, #ff4f6e, 18, 0.6, 0, 0);");
        inputField.setDisable(true);
        inputField.clear();

        String summary = "Niveles completados: " + score
                + "\nTiempo restante: " + remainingTime + "s"
                + "\n¡Presiona REINICIAR para jugar de nuevo!";
        feedbackLabel.setText(summary);
        feedbackLabel.setStyle("-fx-text-fill: " + COLOR_PURPLE + "; -fx-font-size: 14px;");
        feedbackLabel.setVisible(true);
        validateButton.setText("REINICIAR");
    }

    // ── IGameView: animations ──────────────────────────────────────────────────

    /**
     * {@inheritDoc}
     */
    @Override
    public void playShakeAnimation() {
        Timeline shake = new Timeline(
            new KeyFrame(Duration.millis(0),   new KeyValue(inputField.translateXProperty(),  0)),
            new KeyFrame(Duration.millis(60),  new KeyValue(inputField.translateXProperty(), -8)),
            new KeyFrame(Duration.millis(120), new KeyValue(inputField.translateXProperty(),  8)),
            new KeyFrame(Duration.millis(180), new KeyValue(inputField.translateXProperty(), -6)),
            new KeyFrame(Duration.millis(240), new KeyValue(inputField.translateXProperty(),  6)),
            new KeyFrame(Duration.millis(300), new KeyValue(inputField.translateXProperty(),  0))
        );
        shake.play();
    }

    // ── IGameView: dynamic component injection ─────────────────────────────────

    /**
     * {@inheritDoc}
     */
    @Override
    public void injectFeedbackLabel(VBox container, int afterIndex) {
        if (!container.getChildren().contains(feedbackLabel)) {
            feedbackLabel.setVisible(false);
            feedbackLabel.setWrapText(true);
            feedbackLabel.setMaxWidth(460);
            feedbackLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");
            feedbackLabel.setAlignment(Pos.CENTER);
            int index = Math.min(afterIndex, container.getChildren().size());
            container.getChildren().add(index, feedbackLabel);
        }
    }

    // ── Private helpers ────────────────────────────────────────────────────────

    /**
     * Plays a fade-in transition on the given node over 300 milliseconds.
     *
     * @param node the JavaFX node to animate
     */
    private void playFadeIn(Node node) {
        FadeTransition fade = new FadeTransition(Duration.millis(300), node);
        fade.setFromValue(0.0);
        fade.setToValue(1.0);
        fade.play();
    }
}
