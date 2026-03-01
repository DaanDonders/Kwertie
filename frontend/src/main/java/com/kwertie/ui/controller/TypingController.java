package com.kwertie.ui.controller;

import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.util.Duration;

import java.util.List;

import com.kwertie.api.dto.ScoreCalculationRequest;
import com.kwertie.ui.application.GameEndListener;
import com.kwertie.ui.application.Navigable;
import com.kwertie.ui.application.NavigationManager;
import com.kwertie.ui.domain.Difficulty;
import com.kwertie.ui.domain.GameModeConfig;
import com.kwertie.ui.infrastructure.BackendService;
import com.kwertie.ui.infrastructure.WordProvider;

/**
 * Controller voor de Typing Game view.
 * Beheert tonen van woorden, controleren van user input en wisselen van
 * woorden.
 * WordProvider en GameModeConfig worden geïnjecteerd voor modulariteit en
 * toekomstbestendigheid.
 */
public class TypingController implements Navigable {

    private NavigationManager navigation;
    private GameEndListener gameEndListener;

    private final WordProvider wordProvider;
    private final GameModeConfig config;

    private List<String> wordList;
    private int counter = 0;
    private String currentWord;

    @FXML
    private Label wordLabel;

    @FXML
    private TextField inputField;

    /**
     * Constructor - wordProvider en config worden geleverd door NavigationManager.
     */
    public TypingController(WordProvider wordProvider, GameModeConfig config) {
        this.wordProvider = wordProvider;
        this.config = config;
    }

    @Override
    public void setNavigation(NavigationManager navigation) {
        this.navigation = navigation;
    }

    /**
     * Initialisatie bij FXML-load: laad woordenlijst en stel eerste woord in.
     */
    @FXML
    public void initialize() {
        Difficulty difficulty = config.getDifficulty();
        wordList = wordProvider.getWords(config.getGameMode(), difficulty);
        if (wordList.isEmpty()) {
            wordLabel.setText("Geen woorden beschikbaar");
            return;
        }

        currentWord = wordList.get(counter);
        wordLabel.setText(currentWord);

        // Listener: druk op Enter om het getypte woord te controleren
        inputField.setOnAction(e -> checkWord());

        // focus direct op input
        inputField.requestFocus();
    }

    /**
     * Controleert of het getypte woord correct is en update de styling.
     */
    private void checkWord() {
        String typed = inputField.getText().trim();
        wordLabel.getStyleClass().removeAll("word-correct", "word-wrong");

        if (typed.equals(currentWord)) {
            wordLabel.getStyleClass().add("word-correct");
            PauseTransition pause = new PauseTransition(Duration.millis(300));
            pause.setOnFinished(evt -> loadNewWord());
            pause.play();
        } else {
            wordLabel.getStyleClass().add("word-wrong");
        }

        inputField.clear();
    }

    /**
     * Laadt het volgende woord in de lijst en reset styling/focus.
     */
    @FXML
    private void loadNewWord() {
        counter++;
        if (counter >= wordList.size())
            counter = 0;

        currentWord = wordList.get(counter);
        wordLabel.setText(currentWord);

        wordLabel.getStyleClass().removeAll("word-correct", "word-wrong");
        inputField.requestFocus();
    }

    public void setGameEndListener(GameEndListener listener) {
        this.gameEndListener = listener;
    }

    @FXML
    private void onTestResult() {
        // 1️⃣ Collect dummy stats for now
        ScoreCalculationRequest request = new ScoreCalculationRequest();
        request.setGameMode("TYPING");
        request.setSuccessfulWords(10);
        request.setMissedWords(2);
        request.setSurvivalTime(45000);

        BackendService backendService = new BackendService();

        // 2️⃣ Send request asynchronously
        backendService.calculateScore(request).thenAccept(response -> {
            if (response != null && gameEndListener != null) {
                // Notify listener on JavaFX thread
                javafx.application.Platform.runLater(() -> gameEndListener.onGameEnd(response));
            }
        });
    }
}
