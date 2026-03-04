package com.kwertie.ui.controller;

import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.util.Duration;

import java.util.List;

import com.kwertie.api.dto.ScoreCalculationRequest;
import com.kwertie.ui.application.GameEndListener;
import com.kwertie.ui.application.NavigationManager;
import com.kwertie.ui.domain.Difficulty;
import com.kwertie.ui.domain.GameModeConfig;
import com.kwertie.ui.infrastructure.BackendService;

/**
 * TypingController
 *
 * Controller voor Typing game view:
 * - Beheert tonen van woorden en controleren van input
 * - Wisselt woorden bij correcte/missende input
 * - Stuurt benodigde data voor score naar backend via BackendService
 */
public class TypingController extends BaseController {

    private GameEndListener gameEndListener;
    private final GameModeConfig config;

    private List<String> wordList;
    private int counter = 0;
    private String currentWord;

    private int succesfulWords = 0;
    private int missedWords = 0;

    @FXML
    private Label wordLabel;
    @FXML
    private TextField inputField;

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

    }

    @Override
    public void setBackendService(BackendService backendService) {
        super.setBackendService(backendService);
        initGame();
    }

    /**
     * Start de game zodra backendService aanwezig is.
     */
    private void initGame() {
        if (wordLabel == null || inputField == null) {
            return;
        }

        Difficulty difficulty = config.getDifficulty();
        wordList = backendService.getWords(config.getGameMode(), difficulty);

        if (wordList == null || wordList.isEmpty()) {
            wordLabel.setText("Geen woorden beschikbaar");
            return;
        }

        // Stel eerste woord in en focus input field
        currentWord = wordList.get(counter);
        wordLabel.setText(currentWord);

        inputField.setOnAction(e -> checkWord());
        inputField.requestFocus();
    }

    // Controleer user input en update styling
    private void checkWord() {
        String typed = inputField.getText().trim();
        wordLabel.getStyleClass().removeAll("word-correct", "word-wrong");

        if (typed.equals(currentWord)) {
            succesfulWords++;
            wordLabel.getStyleClass().add("word-correct");

            // Korte pauze en laad nieuw woord
            PauseTransition pause = new PauseTransition(Duration.millis(300));
            pause.setOnFinished(evt -> loadNewWord());
            pause.play();
        } else {
            missedWords++;
            wordLabel.getStyleClass().add("word-wrong");
        }

        inputField.clear();
    }

    // Laad het volgende woord en reset styling/focus
    @FXML
    private void loadNewWord() {
        if (wordList == null || wordList.isEmpty()) return;

        counter++;
        if (counter >= wordList.size()) counter = 0;

        currentWord = wordList.get(counter);
        wordLabel.setText(currentWord);
        wordLabel.getStyleClass().removeAll("word-correct", "word-wrong");
        inputField.requestFocus();
    }

    // Setter voor GameEndListener
    public void setGameEndListener(GameEndListener listener) {
        this.gameEndListener = listener;
    }

    @FXML
    private void onTestResult() {
        // Maak score request
        ScoreCalculationRequest request = new ScoreCalculationRequest();
        request.setGameMode("TYPING");
        request.setSuccessfulWords(succesfulWords);
        request.setMissedWords(missedWords);
        request.setSurvivalTime(60);

        // Verstuur naar backend en notify listener op JavaFX thread
        backendService.calculateScore(request).thenAccept(response -> {
            if (response != null && gameEndListener != null) {
                runOnFxThread(() -> gameEndListener.onGameEnd(response));
            }
        });
    }
}
