package com.kwertie.ui.controller;

import java.util.List;

import com.kwertie.api.dto.ScoreCalculationRequest;
import com.kwertie.ui.application.GameEndListener;
import com.kwertie.ui.application.NavigationManager;
import com.kwertie.ui.domain.Difficulty;
import com.kwertie.ui.domain.GameModeConfig;
import com.kwertie.ui.game.GameTimer;
import com.kwertie.ui.game.GameTimerConfig;

import javafx.animation.PauseTransition;
import javafx.beans.binding.Bindings;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.util.Duration;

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
    private GameTimer gameTimer;
    private final GameTimerConfig timerConfig = GameTimerConfig.defaultConfig();

    private List<String> wordList;
    private int counter = 0;
    private String currentWord;
    private int succesfulWords = 0;
    private int missedWords = 0;
    private final IntegerProperty wordsTypedProperty = new SimpleIntegerProperty();

    @FXML
    private Label wordLabel;
    @FXML
    private TextField inputField;
    @FXML
    private Label timerLabel;
    @FXML
    private Label wordsLabel;
    @FXML
    private Button startButton;
    @FXML
    private Button restartButton;
    @FXML
    private Button testResultButton;
    @FXML
    private Label gameOverLabel;
    @FXML
    private Label pressEnterLabel;

    // Constructor: ontvang GameModeConfig van NavigationManager
    public TypingController(GameModeConfig config) {
        this.config = config;
    }

    @Override
    public void setNavigation(NavigationManager navigation) {
        this.navigation = navigation;
    }

    @FXML
    public void initialize() {
        if (wordLabel == null || inputField == null) {
            return;
        }

        Difficulty difficulty = config.getDifficulty();
        wordList = backendService.getWords(config.getGameMode(), difficulty);
        gameTimer = new GameTimer(timerConfig);

        setupBindings();

        if (wordList == null || wordList.isEmpty()) {
            wordLabel.setText("Geen woorden beschikbaar");
            inputField.setDisable(true);
            if (startButton != null)
                startButton.setDisable(true);
            if (restartButton != null)
                restartButton.setDisable(true);
            return;
        }
        inputField.setOnAction(e -> checkWord());
        resetToStart();
    }

    // Controleer user input en update styling
    private void checkWord() {
        if (gameTimer.timeLeftProperty().get() <= 0)
            return;

        String typed = inputField.getText().trim();
        wordLabel.getStyleClass().removeAll("word-correct", "word-wrong");

        if (typed.equals(currentWord)) {
            succesfulWords++;
            wordsTypedProperty.set(succesfulWords);
            wordLabel.getStyleClass().add("word-correct");
            gameTimer.applyTimeReward();
            System.out.println();

            // Korte pauze en laad nieuw woord
            PauseTransition pause = new PauseTransition(Duration.millis(300));
            pause.setOnFinished(evt -> loadNewWord());
            pause.play();
        } else {
            missedWords++;
            wordLabel.getStyleClass().add("word-wrong");
            gameTimer.applyTimePenalty();
        }

        inputField.clear();
    }

    // Laad het volgende woord en reset styling/focus
    private void loadNewWord() {
        if (wordList == null || wordList.isEmpty())
            return;

        counter++;
        if (counter >= wordList.size())
            counter = 0;

        currentWord = wordList.get(counter).trim();
        wordLabel.setText(currentWord);
        updateWordLabelStyle(currentWord);
        wordLabel.getStyleClass().removeAll("word-correct", "word-wrong");
        inputField.requestFocus();
    }

    @FXML
    private void startGame() {
        gameOverLabel.setVisible(false);

        if (wordList == null || wordList.isEmpty())
            return;
        startNewGame();
    }

    // Herstart de game en reset timer/voortgang
    @FXML
    private void restartGame() {
        gameOverLabel.setVisible(false);
        // Remove the Enter listener if it exists
        if (enterListener != null) {
            inputField.getScene().removeEventFilter(KeyEvent.KEY_PRESSED, enterListener);
            enterListener = null;
        }

        if (wordList == null || wordList.isEmpty())
            return;
        startNewGame();
    }

    private void startNewGame() {
        succesfulWords = 0;
        missedWords = 0;
        wordsTypedProperty.set(0);
        counter = 0;

        currentWord = wordList.get(counter).trim();
        wordLabel.setText(currentWord);
        updateWordLabelStyle(currentWord);
        wordLabel.getStyleClass().removeAll("word-correct", "word-wrong");
        gameTimer.reset();
        gameTimer.startTimer();

        inputField.setDisable(false);
        inputField.requestFocus();
        if (startButton != null)
            startButton.setDisable(true);
        if (restartButton != null)
            restartButton.setDisable(false);
        // Remove the Enter listener if it exists
        if (enterListener != null) {
            inputField.getScene().removeEventFilter(KeyEvent.KEY_PRESSED, enterListener);
            enterListener = null;
        }
    }

    private void resetToStart() {
        gameTimer.reset();
        succesfulWords = 0;
        missedWords = 0;
        wordsTypedProperty.set(0);
        counter = 0;

        currentWord = wordList.get(counter);
        wordLabel.setText(currentWord);
        updateWordLabelStyle(currentWord);
        wordLabel.getStyleClass().removeAll("word-correct", "word-wrong");

        inputField.setDisable(true);
        if (startButton != null)
            startButton.setDisable(false);
        if (restartButton != null)
            restartButton.setDisable(true);

    }

    private void setupBindings() {
        if (timerLabel != null) {
            timerLabel.textProperty().bind(Bindings.format("%ds", gameTimer.timeLeftProperty()));
        }
        gameTimer.setOnExpired(this::timerExpired);

        if (wordsLabel != null) {
            wordsLabel.textProperty().bind(Bindings.concat("Words: ", wordsTypedProperty));
        }
    }

    private void timerExpired() {
        inputField.setDisable(true);
        gameTimer.stop();
        gameOverLabel.setVisible(true);
        pressEnterLabel.setVisible(true);

        if (startButton != null) {
            startButton.setDisable(false);
        }

        // Create listener and store it in the field
        enterListener = event -> {
            if (event.getCode() == KeyCode.ENTER) {
                // Remove listener
                inputField.getScene().removeEventFilter(KeyEvent.KEY_PRESSED, enterListener);
                enterListener = null;

                // Proceed to results
                onTestResult();
            }
        };

        inputField.getScene().addEventFilter(KeyEvent.KEY_PRESSED, enterListener);
    }

    // Setter voor GameEndListener
    public void setGameEndListener(GameEndListener listener) {
        this.gameEndListener = listener;
    }

    // Verstuur score naar backend en navigeer naar resultaatscherm
    @FXML
    private void onTestResult() {
        ScoreCalculationRequest request = new ScoreCalculationRequest();
        request.setGameMode("TYPING");
        request.setSuccessfulWords(succesfulWords);
        request.setMissedWords(missedWords);
        request.setSurvivalTime(timerConfig.getDefaultTime());

        backendService.calculateScore(request).thenAccept(response -> {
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


    public void cleanup() {
        if (enterListener != null && inputField.getScene() != null) {
            inputField.getScene().removeEventFilter(KeyEvent.KEY_PRESSED, enterListener);
            enterListener = null;
        }
    }
}


