package com.kwertie.ui.controllers;

import java.util.List;

import com.kwertie.ui.game.GameTimerConfig;
import com.kwertie.ui.service.BackendService;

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
 * Controller voor de Typing Game view.
 * Beheert het tonen van woorden, controleren van user input en wisselen van
 * woorden.
 * Binding met fxml-velden voor woord, timer en voortgang. Ook een start- en herstart-knop.
 */
public class TypingController {

    private final BackendService backendService = new BackendService();
    private final GameTimerConfig timerConfig = GameTimerConfig.defaultConfig();

    private List<String> wordList;
    private int wordIndex = 0;
    private String currentWord;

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
    private Button restartButton;

    @FXML
    private Button startButton;

    /** Initialisatie bij FXML-load: laad woordenlijst en stel eerste woord in. */
    @FXML
    public void initialize() {
        wordList = backendService.fetchWordList();
        setupBindings();

        if (wordList.isEmpty()) {
            wordLabel.setText("No words available");
            inputField.setDisable(true);
            if (restartButton != null) {
                restartButton.setDisable(true);
            }
            if (startButton != null) {
                startButton.setDisable(true);
            }
            return;
        }

        inputField.setOnAction(input -> checkWord());
        prepareIdleState();
    }

    /** Controleert of het getypte woord juist is */
    private void checkWord() {
        if (timeLeft.get() <= 0) {
            return;
        }

        String typed = inputField.getText().trim();
        wordLabel.getStyleClass().removeAll("Correct", "Try-again");

        if (typed.equals(currentWord)) {
            wordLabel.getStyleClass().add("Correct");
            wordsTypedProperty.set(wordsTypedProperty.get() + 1);

            PauseTransition pause = new PauseTransition(Duration.millis(300));
            pause.setOnFinished(evt -> loadNewWord());
            pause.play();
        } else {
            wordLabel.getStyleClass().add("Try-again");
            applyTimePenalty(timerConfig.getWrongInputDeduction());
        }

        inputField.clear();
    }

    /** Laadt het volgende woord in de lijst en reset styling/focus. */
    private void loadNewWord() {
        if (wordList == null || wordList.isEmpty()) {
            return;
        }

        wordIndex++;
        if (wordIndex >= wordList.size()) {
            wordIndex = 0;
        }

        currentWord = wordList.get(wordIndex);
        wordLabel.setText(currentWord);

        wordLabel.getStyleClass().removeAll("Correct", "Try-again");
        inputField.requestFocus();
    }

    /** Start de game. */
    @FXML
    private void startGame() {
        if (wordList == null || wordList.isEmpty()) {
            return;
        }
        startNewRun();
    }

    /** Herstart de game en reset timer/voortgang. */
    @FXML
    private void restartGame() {
        if (wordList == null || wordList.isEmpty()) {
            return;
        }
        startNewRun();
    }

    private void startNewRun() {
        stopTimer();

        wordsTypedProperty.set(0);
        wordIndex = 0;

        if (wordList != null && !wordList.isEmpty()) {
            currentWord = wordList.get(wordIndex);
            wordLabel.setText(currentWord);
            wordLabel.getStyleClass().removeAll("Correct", "Try-again");
        }

        timeLeft.set(timerConfig.getDefaultTime());
        startTimer();
        inputField.setDisable(false);
        inputField.requestFocus();
        if (startButton != null) {
            startButton.setDisable(true);
        }
        if (restartButton != null) {
            restartButton.setDisable(false);
        }
    }

    private void prepareIdleState() {
        stopTimer();
        wordsTypedProperty.set(0);
        wordIndex = 0;

        if (wordList != null && !wordList.isEmpty()) {
            currentWord = wordList.get(wordIndex);
            wordLabel.setText(currentWord);
            wordLabel.getStyleClass().removeAll("Correct", "Try-again");
        }

        timeLeft.set(timerConfig.getDefaultTime());
        inputField.setDisable(true);
        if (startButton != null) {
            startButton.setDisable(false);
        }
        if (restartButton != null) {
            restartButton.setDisable(true);
        }
    }

    private void setupBindings() {
        if (timerLabel != null) {
            timerLabel.textProperty().bind(Bindings.format("%ds", timeLeft));
        }
        if (wordsLabel != null) {
            wordsLabel.textProperty().bind(Bindings.concat("Words: ", wordsTypedProperty));
        }
    }

    private void applyTimePenalty(int seconds) {
        timeLeft.set(Math.max(0, timeLeft.get() - seconds));
        if (timeLeft.get() == 0) {
            handleTimerExpired();
        }
    }

    private void startTimer() {
        countdownTimeline = new Timeline(
                new KeyFrame(Duration.seconds(1), event -> {
                    timeLeft.set(timeLeft.get() - 1);
                    if (timeLeft.get() <= 0) {
                        handleTimerExpired();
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

    private void handleTimerExpired() {
        stopTimer();
        timeLeft.set(0);
        wordLabel.setText("Out of time!");
        inputField.setDisable(true);
        if (startButton != null) {
            startButton.setDisable(false);
        }
    }
}