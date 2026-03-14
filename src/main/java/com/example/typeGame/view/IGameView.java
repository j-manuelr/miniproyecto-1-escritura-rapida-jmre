package com.example.typeGame.view;

import javafx.scene.layout.VBox;

/**
 * Contract for the presentation layer of "Escritura Rápida".
 *
 * <p>Defines every visual operation the controller needs to perform on the UI,
 * without coupling it to any specific JavaFX implementation. Benefits include:</p>
 * <ul>
 *   <li>The visual implementation can be replaced without touching the controller.</li>
 *   <li>Mock views can be injected for unit testing.</li>
 *   <li>Responsibilities are clearly separated between layers.</li>
 * </ul>
 *
 * @author Juan Rosero
 * @version 1.0
 */
public interface IGameView {

    // ── On-screen data updates ─────────────────────────────────────────────────

    /**
     * Updates the timer indicator with the remaining seconds.
     *
     * <p>Implementations should change the visual style to reflect urgency:
     * for example, red when very little time remains.</p>
     *
     * @param seconds remaining seconds to display
     */
    void updateTimer(int seconds);

    /**
     * Updates the score indicator with the current accumulated score.
     *
     * @param score current score to display
     */
    void updateScore(int score);

    /**
     * Displays the word or phrase the player must type.
     *
     * @param word the target word or phrase for the current level
     */
    void showWord(String word);

    // ── Player feedback ────────────────────────────────────────────────────────

    /**
     * Shows a feedback message styled according to the result.
     *
     * @param message   the text to display
     * @param isSuccess {@code true} for a correct answer (positive style),
     *                  {@code false} for a wrong answer or timeout (error style)
     */
    void showFeedback(String message, boolean isSuccess);

    /**
     * Hides the feedback message and clears its text.
     */
    void hideFeedback();

    // ── Input field state ──────────────────────────────────────────────────────

    /**
     * Clears the input field, restores its default style, and requests focus
     * so the player can start typing immediately.
     */
    void resetInputField();

    /**
     * Applies the error visual style to the input field.
     */
    void markInputAsError();

    /**
     * Applies the success visual style to the input field.
     */
    void markInputAsSuccess();

    // ── Game flow screens ──────────────────────────────────────────────────────

    /**
     * Shows the welcome screen displayed before the game starts.
     */
    void showStartScreen();

    /**
     * Configures the UI for an active game session.
     */
    void showGameScreen();

    /**
     * Shows the game-over screen with the player's final statistics.
     *
     * @param score         total levels completed during the session
     * @param remainingTime seconds remaining when the game ended (may be 0)
     */
    void showGameOverScreen(int score, int remainingTime);

    // ── Animations ─────────────────────────────────────────────────────────────

    /**
     * Plays a horizontal shake animation on the input field to signal an error.
     */
    void playShakeAnimation();

    // ── Dynamic component injection ────────────────────────────────────────────

    /**
     * Inserts the feedback label into the given container.
     *
     * <p>Must be called exactly once during controller initialization,
     * before any feedback is shown.</p>
     *
     * @param container  the {@link VBox} that will hold the feedback label
     * @param afterIndex insertion index within the container's children list
     */
    void injectFeedbackLabel(VBox container, int afterIndex);
}
