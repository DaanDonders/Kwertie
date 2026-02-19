package com.kwertie.ui.controllers;

import com.kwertie.ui.controllers.*;

import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import java.util.List;
import javafx.util.Duration;



public class TypingController {
    EndpointController endpointController = new EndpointController();
    final List<String> wordList = endpointController.fetchListFromBackend();
    int counter = 0;
    String currentWord = wordList.get(counter);
    @FXML
    private Label wordLabel;

    @FXML
    private TextField inputField;


    @FXML
    public void initialize() {
        
        wordLabel.setText(currentWord);
        System.out.println(counter);
        // Listener voor ENTER
        inputField.setOnAction(e -> checkWord());
    }

    private void checkWord() {
        String typed = inputField.getText().trim();
        wordLabel.getStyleClass().remove("word-wrong");
        // Reset classes
        wordLabel.getStyleClass().removeAll("word-correct", "word-wrong");

        if (typed.equals(currentWord)) {
            wordLabel.getStyleClass().add("word-correct");
            // wait a short moment so the user sees the green word
            PauseTransition pause = new PauseTransition(Duration.millis(300));
            pause.setOnFinished(evt -> loadNewWord());
            pause.play();
        } else {
            wordLabel.getStyleClass().add("word-wrong");
            // don't load a new word, let user try again
        }

        inputField.clear();
    }

    @FXML
    private void loadNewWord() {
        // advance the counter and update the current word
        counter++;
        if (counter >= wordList.size()) {
            counter = 0; // or handle end‑of‑list
        }
        currentWord = wordList.get(counter);
        wordLabel.setText(currentWord);

        // remove any colouring so the new word starts in the default style
        wordLabel.getStyleClass().removeAll("word-correct", "word-wrong");

        // put focus back into the field so the user can start typing immediately
        inputField.requestFocus();
    }
    
}