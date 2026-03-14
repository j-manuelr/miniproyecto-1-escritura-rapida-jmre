package com.example.typeGame.controller;

import com.example.typeGame.model.GameModel;
import com.example.typeGame.model.IGameModel;
import com.example.typeGame.view.GameStage;
import com.example.typeGame.view.IGameView;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Main controller for the "Escritura Rápida" game.
 *
 * <p>Acts as the MVC intermediary between the model layer ({@link IGameModel})
 * and the view layer ({@link IGameView}). It depends exclusively on interfaces,
 * satisfying the Dependency Inversion Principle and making the class
 * straightforward to test with mock objects.</p>
 *
 * <p>Game flow managed by this controller:</p>
 * <ol>
 *   <li>The player presses START – the first word is loaded and the timer begins.</li>
 *   <li>The timer counts down one second at a time.</li>
 *   <li>The player types an answer and presses VALIDATE or the Enter key.</li>
 *   <li>Correct answer – the level advances; wrong answer – the game ends.</li>
 *   <li>Timeout – the current input is validated automatically.</li>
 * </ol>
 *
 * <p>Anonymous inner classes and lambdas used as event handlers:</p>
 * <ul>
 *   <li>{@link #setupTimer()} – lambda passed as {@code EventHandler<ActionEvent>}
 *       inside a {@link KeyFrame}.</li>
 *   <li>{@link #setupKeyboardEvents()} – lambda as {@code EventHandler<KeyEvent>}
 *       on the input field.</li>
 *   <li>{@link #handleCorrectAnswer()} and {@link #handleWrongAnswer(String)} –
 *       lambdas inside short {@link Timeline} instances for visual pauses.</li>
 * </ul>
 *
 * @author Juan Rosero
 * @version 1.0
 * @see IGameModel
 * @see IGameView
 */
public class GameController implements Initializable {

    // ── FXML-injected nodes ────────────────────────────────────────────────────

    /** Label that displays the remaining time for the current level. */
    @FXML private Label timerLabel;

    /** Label that displays the player's accumulated score. */
    @FXML private Label scoreLabel;

    /** Label that displays the word or phrase the player must type. */
    @FXML private Label wordLabel;

    /** Text field where the player enters their answer. */
    @FXML private TextField inputField;

    /** Main button that cycles through START, VALIDATE, and RESTART states. */
    @FXML private Button validateButton;

    /** Central VBox container used to inject the feedback label at runtime. */
    @FXML private VBox centerVBox;

    // ── MVC dependencies (declared as interfaces) ──────────────────────────────

    /**
     * Game model reference.
     * Declared as {@link IGameModel} so the controller never depends on
     * the concrete {@link GameModel} class.
     */
    private IGameModel gameModel;

    /**
     * View helper reference.
     * Declared as {@link IGameView} for the same reason as {@code gameModel}.
     */
    private IGameView gameView;

    /** Feedback label created at runtime and injected into the view. */
    private Label feedbackLabel;

    // ── Timer ──────────────────────────────────────────────────────────────────

    /** JavaFX timeline that fires one tick per second while the game is active. */
    private Timeline gameTimer;

    // ── Initialization ─────────────────────────────────────────────────────────

    /**
     * Called automatically by JavaFX after the FXML file is loaded.
     *
     * <p>Instantiates the concrete model and view objects (composition root),
     * injects the feedback label into the layout, wires up the timer and
     * keyboard events, and shows the welcome screen.</p>
     *
     * @param location  URL of the FXML resource (not used)
     * @param resources localization resource bundle (not used)
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        feedbackLabel = new Label();

        gameModel = new GameModel();
        gameView  = new GameStage(
                timerLabel, scoreLabel, wordLabel,
                inputField, validateButton, feedbackLabel
        );

        gameView.injectFeedbackLabel(centerVBox, centerVBox.getChildren().size());

        setupTimer();
        setupKeyboardEvents();

        gameView.showStartScreen();
    }

    // ── Event wiring ───────────────────────────────────────────────────────────

    /**
     * Creates the one-second game timer.
     *
     * <p>Uses a <b>lambda as an anonymous {@code EventHandler<ActionEvent>}</b>
     * inside a {@link KeyFrame}: each tick asks the model to decrement time,
     * refreshes the timer label, and triggers automatic validation when the
     * time reaches zero.</p>
     */
    private void setupTimer() {
        gameTimer = new Timeline(
            new KeyFrame(Duration.seconds(1), event -> {
                boolean timeIsUp = gameModel.tickTimer();
                gameView.updateTimer(gameModel.getRemainingTime());
                if (timeIsUp) {
                    handleTimeUp();
                }
            })
        );
        gameTimer.setCycleCount(Timeline.INDEFINITE);
    }

    /**
     * Registers a keyboard listener on the input field.
     *
     * <p>Uses a <b>lambda as an anonymous {@code EventHandler<KeyEvent>}</b>:
     * pressing the Enter key has the same effect as clicking the VALIDATE button.</p>
     */
    private void setupKeyboardEvents() {
        inputField.setOnKeyPressed(keyEvent -> {
            if (keyEvent.getCode() == KeyCode.ENTER) {
                handleValidateAction();
            }
        });
    }

    // ── Action handlers ────────────────────────────────────────────────────────

    /**
     * Handles every click on the main button (START / VALIDATE / RESTART).
     *
     * <p>Connected to {@code onAction} in the FXML. Delegates to the appropriate
     * private method based on the current game state.</p>
     */
    @FXML
    private void handleValidateAction() {
        if (!gameModel.isGameActive() && !gameModel.isGameOver()) {
            startGame();
        } else if (gameModel.isGameOver()) {
            restartGame();
        } else {
            validatePlayerInput();
        }
    }

    /**
     * Starts a new game session: activates the model, updates the view,
     * and launches the countdown timer.
     */
    private void startGame() {
        gameModel.startGame();
        gameView.showGameScreen();
        gameView.showWord(gameModel.getCurrentWord());
        gameView.updateTimer(gameModel.getRemainingTime());
        gameView.updateScore(gameModel.getScore());
        gameTimer.play();
    }

    /**
     * Reads the current input field text and asks the model to validate it.
     * Delegates to {@link #handleCorrectAnswer()} or
     * {@link #handleWrongAnswer(String)} based on the result.
     */
    private void validatePlayerInput() {
        String playerInput = inputField.getText();
        boolean isCorrect  = gameModel.validateAnswer(playerInput);

        if (isCorrect) {
            handleCorrectAnswer();
        } else {
            handleWrongAnswer("¡Incorrecto! La palabra era: \"" + gameModel.getCurrentWord() + "\"");
        }
    }

    /**
     * Handles a timer expiration event.
     *
     * <p>Stops the timer and validates whatever the player has typed so far.
     * An empty or incorrect answer triggers {@link #handleWrongAnswer(String)}.</p>
     */
    private void handleTimeUp() {
        gameTimer.stop();
        boolean isCorrect = gameModel.validateAnswer(inputField.getText());

        if (isCorrect) {
            handleCorrectAnswer();
        } else {
            handleWrongAnswer("¡Tiempo agotado!");
        }
    }

    /**
     * Applies the result of a correct answer.
     *
     * <p>Updates both the model and the view, then schedules a 0.8-second
     * visual pause before loading the next level. The pause uses a
     * <b>lambda as an anonymous {@code EventHandler<ActionEvent>}</b>
     * inside a short {@link Timeline}.</p>
     */
    private void handleCorrectAnswer() {
        gameTimer.stop();
        gameView.markInputAsSuccess();
        gameView.showFeedback("¡Correcto! ¡Nivel superado! 🎉", true);
        gameModel.applyCorrectAnswer();
        gameView.updateScore(gameModel.getScore());

        Timeline pause = new Timeline(
            new KeyFrame(Duration.millis(800), e -> {
                gameView.showWord(gameModel.getCurrentWord());
                gameView.updateTimer(gameModel.getRemainingTime());
                gameView.resetInputField();
                gameView.hideFeedback();
                gameTimer.play();
            })
        );
        pause.play();
    }

    /**
     * Applies the result of a wrong answer or timeout.
     *
     * <p>Stops the game, plays the error animations, and schedules a 1.2-second
     * pause before showing the game-over screen. The pause uses a
     * <b>lambda as an anonymous {@code EventHandler<ActionEvent>}</b>
     * inside a short {@link Timeline}.</p>
     *
     * @param errorMessage human-readable description of why the player lost
     */
    private void handleWrongAnswer(String errorMessage) {
        gameTimer.stop();
        gameView.markInputAsError();
        gameView.playShakeAnimation();
        gameView.showFeedback(errorMessage, false);
        gameModel.applyWrongAnswer();

        Timeline pause = new Timeline(
            new KeyFrame(Duration.millis(1200), e ->
                gameView.showGameOverScreen(
                        gameModel.getScore(),
                        gameModel.getRemainingTime()
                )
            )
        );
        pause.play();
    }

    /**
     * Fully resets the game: stops the timer, resets the model,
     * and returns to the welcome screen.
     */
    private void restartGame() {
        gameTimer.stop();
        gameModel.resetGame();
        gameView.showStartScreen();
    }
}
