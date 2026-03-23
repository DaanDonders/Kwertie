package com.kwertie.ui.controller;

import javafx.util.Duration;
import java.util.UUID;

import com.kwertie.api.dto.game.GameStartRequest;
import com.kwertie.api.dto.game.WordSubmitRequest;
import com.kwertie.api.gamestate.typing.TypingGameState;
import com.kwertie.ui.application.GameEndListener;
import com.kwertie.ui.application.NavigationManager;
import com.kwertie.ui.audio.SoundManager;
import com.kwertie.ui.domain.GameModeConfig;

import javafx.animation.AnimationTimer;
import javafx.animation.PauseTransition;
import javafx.beans.binding.Bindings;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

/**
 * TypingController
 *
 * Controller voor Typing game view:
 * - Beheert tonen van woorden en controleren van input
 * - Wisselt woorden bij correcte input, trekt tijd af bij foute input
 * - Stuurt benodigde data voor score naar backend via BackendService
 */
public class TypingController extends BaseController {

    private GameEndListener gameEndListener;
    private EventHandler<KeyEvent> enterListener;
    private final GameModeConfig config;

    private UUID sessionId; // Stores backend session
    private TypingGameState currentGameState; // Latest game state from backend
    private final IntegerProperty wordsTypedProperty = new SimpleIntegerProperty();
    private final IntegerProperty scoreProperty = new SimpleIntegerProperty();
    private int succesfulWords = 0;
    private int missedWords = 0;

    private AnimationTimer uiTimer;

    @FXML
    private Label wordLabel;
    @FXML
    private TextField inputField;
    @FXML
    private Label timerLabel;
    @FXML
    private Label scoreLabel;
    @FXML
    private Label wordsLabel;
    @FXML
    private Button startButton;
    @FXML
    private Button restartButton;
    @FXML
    private Label gameOverLabel;
    @FXML
    private Label pressEnterLabel;

    public TypingController(GameModeConfig config) {
        this.config = config;
    }

    @Override
    public void setNavigation(NavigationManager navigation) {
        this.navigation = navigation;
    }

    @FXML
    public void initialize() {
        // Set up bindings to properties
        setupBindings();

        // Disable input initially
        inputField.setDisable(true);

        // Enter key triggers word submission
        inputField.setOnAction(e -> submitWord());
    }

    // ==========================
    // Game flow methods
    // ==========================

    @FXML
    private void startGame() {
        gameOverLabel.setVisible(false);
        pressEnterLabel.setVisible(false);
        succesfulWords = 0;
        missedWords = 0;
        wordsTypedProperty.set(0);
        scoreProperty.set(0);

        // Build request for backend
        GameStartRequest request = new GameStartRequest();
        request.setGameMode(config.getGameMode().name());
        request.setDifficulty(config.getDifficulty().name());

        cleanup();

        backendService.startGame(request).thenAccept(update -> {
            runOnFxThread(() -> {
                // Store sessionId from backend
                sessionId = update.getSessionId();

                // Update UI with first word and timer
                currentGameState = (TypingGameState) update.getGameState();
                updateUIFromGameState();
                startUITimer();

                inputField.setDisable(false);
                inputField.requestFocus();
                startButton.setDisable(true);
                restartButton.setDisable(false);
            });
        });
    }

    private void submitWord() {
        if (currentGameState == null || sessionId == null)
            return;

        String typedWord = inputField.getText().trim();
        if (typedWord.isEmpty())
            return;

        WordSubmitRequest request = new WordSubmitRequest();
        request.setSessionId(sessionId.toString());
        request.setTypedWord(typedWord);

        backendService.submitWord(request).thenAccept(update -> {
            runOnFxThread(() -> {
                // Store the update for later
                currentGameState = (TypingGameState) update.getGameState();

                // Flash feedback on the current word BEFORE updating it
                wordLabel.getStyleClass().removeAll("word-correct", "word-wrong");

                if (update.isCorrect()) {
                    SoundManager.playSuccess();
                    succesfulWords++;
                    wordsTypedProperty.set(succesfulWords);
                    wordLabel.getStyleClass().add("word-correct");
                } else {
                    SoundManager.playError();
                    missedWords++;
                    wordLabel.getStyleClass().add("word-wrong");
                }

                inputField.clear();

                // Pause briefly to show the flash
                PauseTransition flash = new PauseTransition(Duration.millis(300));
                flash.setOnFinished(evt -> {
                    // After flash, load the next word and remove the glow
                    wordLabel.setText(currentGameState.currentWord());
                    updateWordLabelStyle(wordLabel.getText());
                    scoreProperty.set(update.getScore());

                    wordLabel.getStyleClass().removeAll("word-correct", "word-wrong");
                    inputField.requestFocus();
                });
                flash.play();

                startUITimer();

                // Game over?
                if (update.isGameOver()) {
                    triggerGameOver();
                }
            });
        });
    }

    private void triggerGameOver() {
        SoundManager.playGameOver();
        inputField.setDisable(true);
        gameOverLabel.setVisible(true);
        pressEnterLabel.setVisible(true);

        startButton.setDisable(false);
        restartButton.setDisable(false);

        Scene scene = inputField.getScene(); // ✅ capture once

        if (scene == null) {
            return; // safety guard (rare but clean)
        }

        // Remove old listener if somehow still present (extra safety)
        if (enterListener != null) {
            scene.removeEventFilter(KeyEvent.KEY_PRESSED, enterListener);
        }

        enterListener = event -> {
            if (event.getCode() == KeyCode.ENTER) {
                SoundManager.playAdvance();
                cleanup();
                onTestResult();
            }
        };

        scene.addEventFilter(KeyEvent.KEY_PRESSED, enterListener);
    }

    @FXML
    private void restartGame() {
        gameOverLabel.setVisible(false);

        // Remove the Enter listener if it exists
        if (enterListener != null && inputField.getScene() != null) {
            inputField.getScene().removeEventFilter(KeyEvent.KEY_PRESSED, enterListener);
            enterListener = null;
        }

        // End the old session if it exists
        if (sessionId != null) {
            backendService.endGame(sessionId)
                    .thenAccept(response -> {
                        // we can ignore the response here since we're restarting
                        runOnFxThread(this::startGame);
                    });
        } else {
            // no active session, just start a new game
            cleanup();
            startGame();
        }
    }

    // ==========================
    // UI helpers
    // ==========================

    private void updateUIFromGameState() {
        if (currentGameState == null)
            return;

        wordLabel.setText(currentGameState.currentWord());
        updateWordLabelStyle(wordLabel.getText());

        wordLabel.getStyleClass().removeAll("word-correct", "word-wrong");
        inputField.requestFocus();
    }

    private void startUITimer() {
        if (currentGameState == null)
            return;

        uiTimer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                long millisLeft = currentGameState.gameEndsAt() - System.currentTimeMillis();
                long seconds = Math.max(0, millisLeft / 1000);
                timerLabel.setText(seconds + "s");

                if (millisLeft <= 0) {
                    stop();
                    triggerGameOver();
                }
            }
        };
        uiTimer.start();
    }

    private void setupBindings() {
        if (wordsLabel != null) {
            wordsLabel.textProperty().bind(Bindings.concat("Words: ", wordsTypedProperty));
        }

        if (scoreLabel != null) {
            scoreLabel.textProperty().bind(Bindings.concat(scoreProperty));
        }

        startButton.setOnMouseEntered(e -> SoundManager.playHover());
        startButton.setOnAction(e -> {
            SoundManager.playClick();
            startGame();
        });

        restartButton.setOnMouseEntered(e -> SoundManager.playHover());
        restartButton.setOnAction(e -> {
            SoundManager.playClick();
            restartGame();
        });

    }

    // Setter for GameEndListener
    public void setGameEndListener(GameEndListener listener) {
        this.gameEndListener = listener;
    }

    // Trigger end-of-game, send end request to backend, notify listener
    @FXML
    private void onTestResult() {
        if (sessionId == null)
            return; // safety check

        backendService.endGame(sessionId).thenAccept(response -> {
            if (response != null && gameEndListener != null) {
                runOnFxThread(() -> gameEndListener.onGameEnd(response));
            }
        });
    }

    private void updateWordLabelStyle(String word) {
        wordLabel.getStyleClass().remove("game-word-label-small");

        if (word != null && word.length() > 10) {
            wordLabel.getStyleClass().add("game-word-label-small");
            wordLabel.setWrapText(true);
            wordLabel.setMaxWidth(1000);
        } else {
            wordLabel.setWrapText(false);
            wordLabel.setMaxWidth(Double.MAX_VALUE);
        }
    }

    // Cleanup any remaining event listeners (Enter key)
    public void cleanup() {
        if (enterListener != null) {
            Scene scene = inputField.getScene();
            if (scene != null) {
                scene.removeEventFilter(KeyEvent.KEY_PRESSED, enterListener);
            }
            enterListener = null;
        }
    }
}
