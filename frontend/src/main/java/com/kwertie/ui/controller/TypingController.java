package com.kwertie.ui.controller;

import java.util.List;

import com.kwertie.api.dto.ScoreCalculationRequest;
import com.kwertie.ui.application.GameEndListener;
import com.kwertie.ui.application.NavigationManager;
import com.kwertie.ui.domain.Difficulty;
import com.kwertie.ui.domain.GameModeConfig;
import com.kwertie.ui.game.GameTimerConfig;

import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.beans.binding.Bindings;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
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
    private final GameModeConfig config;
    private final GameTimerConfig timerConfig = GameTimerConfig.defaultConfig();

    private List<String> wordList;
    private int counter = 0;
    private String currentWord;

    private int succesfulWords = 0;
    private int missedWords = 0;

    private Timeline countdownTimeline;
    private final IntegerProperty timeLeft = new SimpleIntegerProperty();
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
        // Laad woordenlijst voor gekozen game mode & difficulty
        Difficulty difficulty = config.getDifficulty();
        wordList = backendService.getWords(config.getGameMode(), difficulty);

        setupBindings();

        if (wordList.isEmpty()) {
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
        if (timeLeft.get() <= 0)
            return;

        String typed = inputField.getText().trim();
        wordLabel.getStyleClass().removeAll("word-correct", "word-wrong");

        if (typed.equals(currentWord)) {
            succesfulWords++;
            wordsTypedProperty.set(succesfulWords);
            wordLabel.getStyleClass().add("word-correct");

            // Korte pauze en laad nieuw woord
            PauseTransition pause = new PauseTransition(Duration.millis(300));
            pause.setOnFinished(evt -> loadNewWord());
            pause.play();
        } else {
            missedWords++;
            wordLabel.getStyleClass().add("word-wrong");
            applyTimePenalty(timerConfig.getWrongInputDeduction());
        }

        inputField.clear();
    }

    // Laad het volgende woord en reset styling/focus
    private void loadNewWord() {
        counter++;
        if (counter >= wordList.size())
            counter = 0;

        currentWord = wordList.get(counter);
        wordLabel.setText(currentWord);
        wordLabel.getStyleClass().removeAll("word-correct", "word-wrong");
        inputField.requestFocus();
    }

    @FXML
    private void startGame() {
        if (wordList == null || wordList.isEmpty())
            return;
        startNewGame();
    }

    // Herstart de game en reset timer/voortgang
    @FXML
    private void restartGame() {
        if (wordList == null || wordList.isEmpty())
            return;
        startNewGame();
    }

    private void startNewGame() {
        stopTimer();

        succesfulWords = 0;
        missedWords = 0;
        wordsTypedProperty.set(0);
        counter = 0;

        currentWord = wordList.get(counter);
        wordLabel.setText(currentWord);
        wordLabel.getStyleClass().removeAll("word-correct", "word-wrong");

        timeLeft.set(timerConfig.getDefaultTime());
        startTimer();

        inputField.setDisable(false);
        inputField.requestFocus();
        if (startButton != null)
            startButton.setDisable(true);
        if (restartButton != null)
            restartButton.setDisable(false);
    }

    private void resetToStart() {
        stopTimer();
        succesfulWords = 0;
        missedWords = 0;
        wordsTypedProperty.set(0);
        counter = 0;

        currentWord = wordList.get(counter);
        wordLabel.setText(currentWord);
        wordLabel.getStyleClass().removeAll("word-correct", "word-wrong");

        timeLeft.set(timerConfig.getDefaultTime());
        inputField.setDisable(true);
        if (startButton != null)
            startButton.setDisable(false);
        if (restartButton != null)
            restartButton.setDisable(true);
    }

    private void setupBindings() {
        if (timerLabel != null) {
            timerLabel.textProperty().bind(Bindings.format("%ds", timeLeft));
        }
        if (wordsLabel != null) {
            wordsLabel.textProperty().bind(Bindings.concat("Woorden: ", wordsTypedProperty));
        }
    }

    private void applyTimePenalty(int seconds) {
        timeLeft.set(Math.max(0, timeLeft.get() - seconds));
        if (timeLeft.get() == 0) {
            timerExpired();
        }
    }

    private void startTimer() {
        countdownTimeline = new Timeline(
                new KeyFrame(Duration.seconds(1), event -> {
                    timeLeft.set(timeLeft.get() - 1);
                    if (timeLeft.get() <= 0) {
                        timerExpired();
                    }
                }));
        countdownTimeline.setCycleCount(Timeline.INDEFINITE);
        countdownTimeline.play();
    }

    private void stopTimer() {
        if (countdownTimeline != null) {
            countdownTimeline.stop();
        }
    }

    private void timerExpired() {
        stopTimer();
        timeLeft.set(0);
        wordLabel.setText("Time is up!");
        inputField.setDisable(true);
        if (startButton != null)
            startButton.setDisable(false);
        onTestResult();
    }

    // Setter voor GameEndListener
    public void setGameEndListener(GameEndListener listener) {
        this.gameEndListener = listener;
    }

    // Verstuur score naar backend en navigeer naar resultaatscherm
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
}
