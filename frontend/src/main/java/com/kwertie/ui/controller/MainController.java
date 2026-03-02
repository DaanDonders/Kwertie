package com.kwertie.ui.controller;

import javax.lang.model.element.VariableElement;

import com.kwertie.api.dto.AddWordRequest;
import com.kwertie.ui.application.Navigable;
import com.kwertie.ui.application.NavigationManager;
import com.kwertie.ui.domain.Difficulty;
import com.kwertie.ui.domain.GameMode;
import com.kwertie.ui.infrastructure.BackendService;
import com.kwertie.ui.infrastructure.WordProvider;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.TextField;

public class MainController implements Navigable {

    private NavigationManager navigation;

    @FXML
    private ChoiceBox<GameMode> gameModeChoiceBox;

    @FXML
    private ChoiceBox<String> difficultyChoiceBox;

    @FXML
    private Button playButton;

    @FXML 
    private TextField wordField;


    @Override
    public void setNavigation(NavigationManager navigation) {
        this.navigation = navigation;
    }

    @FXML
    private void initialize() {

        gameModeChoiceBox.getItems().setAll(GameMode.values());
        gameModeChoiceBox.getSelectionModel().selectFirst();

        difficultyChoiceBox.setItems(FXCollections.observableArrayList(
                "Easy", "Medium", "Hard"));
        difficultyChoiceBox.getSelectionModel().selectFirst();
        playButton.setOnAction(e -> {
            GameMode selectedMode = gameModeChoiceBox.getValue();
            Difficulty difficulty = switch (difficultyChoiceBox.getValue()) {
                case "Easy" -> Difficulty.EASY;
                case "Medium" -> Difficulty.MEDIUM;
                case "Hard" -> Difficulty.HARD;
                default -> Difficulty.EASY;
            };

            // Simple, uniform call — NavigationManager handles injection internally
            navigation.startGame(selectedMode, difficulty);
        });

    }

    // Convert ChoiceBox value to Difficulty enum
    private Difficulty difficultyChoiceBoxToDifficulty() {
        return switch (difficultyChoiceBox.getValue()) {
            case "Easy" -> Difficulty.EASY;
            case "Medium" -> Difficulty.MEDIUM;
            case "Hard" -> Difficulty.HARD;
            default -> Difficulty.EASY;
        };
    }

    @FXML
    private void addWord() {
        String word = wordField.getText();

        if (word == null || word.isBlank() || word.length() < 50) {
            System.out.println("geen woord ");
            return;
        }
        AddWordRequest request = new AddWordRequest(word);
        BackendService backendService = new BackendService();

        backendService.postWord(request).thenAccept(response -> {
            if (response != null) {
                System.out.println("word addded!");
                // Notify listener on JavaFX thread
                
            }});

        
        System.out.println("Toegevoegd woord: " + word);
        wordField.clear();
    }


}