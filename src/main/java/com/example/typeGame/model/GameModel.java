package com.example.typeGame.model;

/**
 * Main game model for "Escritura Rápida".
 *
 * <p>Implements {@link IGameModel} and encapsulates all business logic:
 * level progression, time management, score tracking, and answer validation.
 * This class has no dependency on JavaFX or the view layer,
 * keeping its single responsibility clear.</p>
 *
 * <p>Game rules:</p>
 * <ul>
 *   <li>Initial time per level: {@value #INITIAL_TIME} seconds.</li>
 *   <li>Every {@value #LEVELS_PER_REDUCTION} levels completed, the time limit
 *       decreases by {@value #TIME_REDUCTION} seconds.</li>
 *   <li>The minimum time per level is {@value #MIN_TIME} seconds.</li>
 *   <li>A wrong answer or timeout ends the game immediately.</li>
 * </ul>
 *
 * @author Juan Rosero
 * @version 1.0
 * @see IGameModel
 * @see IWordProvider
 */
public class GameModel implements IGameModel {

    // ── Constants ──────────────────────────────────────────────────────────────

    /** Starting time in seconds granted for each level. */
    public static final int INITIAL_TIME = 20;

    /** Seconds removed from the time limit after every group of levels. */
    public static final int TIME_REDUCTION = 2;

    /** Number of levels that must be completed before the time limit decreases. */
    public static final int LEVELS_PER_REDUCTION = 5;

    /** Lowest possible time limit allowed for any level, in seconds. */
    public static final int MIN_TIME = 2;

    // ── Game state ─────────────────────────────────────────────────────────────

    /** The player's current level, starting at 1. */
    private int currentLevel;

    /** Accumulated score equal to the number of levels successfully completed. */
    private int score;

    /** Time limit assigned to the current level, in seconds. */
    private int timePerLevel;

    /** Seconds remaining in the current level. */
    private int remainingTime;

    /** The word or phrase the player must type in the current level. */
    private String currentWord;

    /** Whether a game session is currently running. */
    private boolean gameActive;

    /** Whether the game has ended due to a wrong answer or timeout. */
    private boolean gameOver;

    /**
     * Word provider used to retrieve target words.
     * Declared as the {@link IWordProvider} interface to allow any
     * implementation to be injected without modifying this class.
     */
    private final IWordProvider wordProvider;

    // ── Constructors ───────────────────────────────────────────────────────────

    /**
     * Creates a new {@code GameModel} with the given word provider.
     *
     * <p>Use this constructor when a custom or mock word provider is needed,
     * for example during unit tests.</p>
     *
     * @param wordProvider the word provider to use; must not be {@code null}
     */
    public GameModel(IWordProvider wordProvider) {
        this.wordProvider = wordProvider;
        resetGame();
    }

    /**
     * Creates a new {@code GameModel} using the default {@link WordBank}.
     *
     * <p>Convenience constructor for normal application usage.</p>
     */
    public GameModel() {
        this(new WordBank());
    }

    // ── IGameModel implementation ──────────────────────────────────────────────

    /**
     * {@inheritDoc}
     */
    @Override
    public void resetGame() {
        currentLevel  = 1;
        score         = 0;
        timePerLevel  = INITIAL_TIME;
        remainingTime = timePerLevel;
        gameActive    = false;
        gameOver      = false;
        wordProvider.reset();
        currentWord = wordProvider.getNextWord();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void startGame() {
        gameActive    = true;
        gameOver      = false;
        remainingTime = timePerLevel;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Comparison is exact: letter case, whitespace, and punctuation all matter.</p>
     */
    @Override
    public boolean validateAnswer(String playerInput) {
        if (playerInput == null) return false;
        return currentWord.equals(playerInput.trim());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void applyCorrectAnswer() {
        score++;
        currentLevel++;
        updateTimeForLevel();
        remainingTime = timePerLevel;
        currentWord   = wordProvider.getNextWord();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void applyWrongAnswer() {
        gameActive = false;
        gameOver   = true;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean tickTimer() {
        if (remainingTime > 0) {
            remainingTime--;
        }
        return remainingTime <= 0;
    }

    // ── Private helpers ────────────────────────────────────────────────────────

    /**
     * Recalculates the time limit for the current level based on how many
     * reduction thresholds the player has crossed.
     *
     * <p>The result is clamped to {@link #MIN_TIME} so the game remains playable
     * at high levels.</p>
     */
    private void updateTimeForLevel() {
        int reductions     = (currentLevel - 1) / LEVELS_PER_REDUCTION;
        int calculatedTime = INITIAL_TIME - (reductions * TIME_REDUCTION);
        timePerLevel       = Math.max(calculatedTime, MIN_TIME);
    }

    // ── Getters ────────────────────────────────────────────────────────────────

    /** {@inheritDoc} */
    @Override
    public int getCurrentLevel() { return currentLevel; }

    /** {@inheritDoc} */
    @Override
    public int getScore() { return score; }

    /** {@inheritDoc} */
    @Override
    public int getRemainingTime() { return remainingTime; }

    /** {@inheritDoc} */
    @Override
    public int getTimePerLevel() { return timePerLevel; }

    /** {@inheritDoc} */
    @Override
    public String getCurrentWord() { return currentWord; }

    /** {@inheritDoc} */
    @Override
    public boolean isGameActive() { return gameActive; }

    /** {@inheritDoc} */
    @Override
    public boolean isGameOver() { return gameOver; }
}
