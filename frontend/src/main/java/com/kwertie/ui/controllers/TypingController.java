package com.kwertie.ui.controllers;

import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import java.util.List;
import com.kwertie.ui.service.BackendService;
import javafx.util.Duration;

/**
 * Controller voor de Typing Game view.
 * Beheert het tonen van woorden, controleren van user input en wisselen van
 * woorden.
 */
public class TypingController {

    private final BackendService backendService = new BackendService();

    private List<String> wordList;
    private int counter = 0;
    private String currentWord;

    @FXML
    private Label wordLabel;

    @FXML
    private TextField inputField;

    /** Initialisatie bij FXML-load: laad woordenlijst en stel eerste woord in. */
    @FXML
    public void initialize() {
        wordList = backendService.fetchWordList();

        if (wordList.isEmpty()) {
            wordLabel.setText("Geen woorden beschikbaar");
            return;
        }

        currentWord = wordList.get(counter);
        wordLabel.setText(currentWord);

        // Listener: druk op Enter om het getypte woord te controleren
        inputField.setOnAction(e -> checkWord());
    }

    /** Controleert of het getypte woord correct is en update de styling. */
    private void checkWord() {
        String typed = inputField.getText().trim();
        wordLabel.getStyleClass().removeAll("word-correct", "word-wrong");

        if (typed.equals(currentWord)) {
            wordLabel.getStyleClass().add("word-correct");
            // korte pauze zodat gebruiker het groene woord ziet
            PauseTransition pause = new PauseTransition(Duration.millis(300));
            pause.setOnFinished(evt -> loadNewWord());
            pause.play();
        } else {
            wordLabel.getStyleClass().add("word-wrong");
        }

        inputField.clear();
    }

    /** Laadt het volgende woord in de lijst en reset styling/focus. */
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
}