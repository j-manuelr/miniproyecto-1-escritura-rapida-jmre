package com.example.typeGame.model;

/**
 * Contract for the main game model of "Escritura Rápida".
 *
 * <p>Defines all business-logic operations that the controller may invoke
 * without knowing the concrete implementation. This interface enables
 * dependency inversion, keeping the controller decoupled from specific
 * model classes and making unit testing with mock objects straightforward.</p>
 *
 * @author Juan Rosero
 * @version 1.0
 */
public interface IGameModel {

    // ── Lifecycle ──────────────────────────────────────────────────────────────

    /**
     * Resets the game entirely: level, score, timer, and word bank are all
     * restored to their initial state.
     */
    void resetGame();

    /**
     * Marks the game as active so the timer and input validation can run.
     */
    void startGame();

    // ── Validation and progression ─────────────────────────────────────────────

    /**
     * Checks whether the player's input matches the current word exactly.
     *
     * <p>The comparison is case-sensitive and whitespace-sensitive;
     * every character, space, and punctuation mark must match.</p>
     *
     * @param playerInput the text typed by the player
     * @return {@code true} if the input matches the current word exactly,
     *         {@code false} otherwise
     */
    boolean validateAnswer(String playerInput);

    /**
     * Applies the result of a correct answer: increments the level and score,
     * updates the time limit according to the progression rule,
     * and loads the next word.
     */
    void applyCorrectAnswer();

    /**
     * Applies the result of a wrong answer or timeout: marks the game as over.
     */
    void applyWrongAnswer();

    /**
     * Decrements the remaining time by one second.
     *
     * @return {@code true} if the time has reached zero, {@code false} otherwise
     */
    boolean tickTimer();

    // ── State queries ──────────────────────────────────────────────────────────

    /**
     * Returns the player's current level.
     *
     * @return current level, starting at 1
     */
    int getCurrentLevel();

    /**
     * Returns the accumulated score (number of levels completed).
     *
     * @return current score
     */
    int getScore();

    /**
     * Returns the number of seconds remaining in the current level.
     *
     * @return remaining time in seconds
     */
    int getRemainingTime();

    /**
     * Returns the total time allowed for the current level.
     *
     * @return time limit in seconds for the current level
     */
    int getTimePerLevel();

    /**
     * Returns the word or phrase the player must type in the current level.
     *
     * @return current target word
     */
    String getCurrentWord();

    /**
     * Indicates whether a game session is currently in progress.
     *
     * @return {@code true} if the game is active, {@code false} otherwise
     */
    boolean isGameActive();

    /**
     * Indicates whether the game session has ended (by error or timeout).
     *
     * @return {@code true} if the game is over, {@code false} otherwise
     */
    boolean isGameOver();
}
