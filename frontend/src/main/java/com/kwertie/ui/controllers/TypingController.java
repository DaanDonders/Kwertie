package com.kwertie.ui.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class TypingController {

    @FXML
    private Label wordLabel;

    @FXML
    private TextField inputField;

    private String currentWord = "banana"; // voorbeeld, normaal via backend

    @FXML
    public void initialize(String currentWord) {
        //System.out.println(currentWord);
        wordLabel.setText(currentWord);

        // Listener voor ENTER
        inputField.setOnAction(e -> checkWord(currentWord));
    }

    private void checkWord(String currentWord) {
        String typed = inputField.getText().trim();

        // Reset classes
        wordLabel.getStyleClass().removeAll("word-correct", "word-wrong");

        if (typed.equals(currentWord)) {
            wordLabel.getStyleClass().add("word-correct");
        } else {
            wordLabel.getStyleClass().add("word-wrong");
        }

        inputField.clear();
    }

    @FXML
    private void loadNewWord() {
        // In jouw game komt dit van de backend
        // currentWord = "apple"; 
        // wordLabel.setText(currentWord);

        // Reset kleur
        wordLabel.getStyleClass().removeAll("word-correct", "word-wrong");
    }
}