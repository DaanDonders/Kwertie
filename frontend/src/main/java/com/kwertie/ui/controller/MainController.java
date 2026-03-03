package com.kwertie.ui.controller;

import com.kwertie.ui.application.NavigationManager;
import com.kwertie.ui.domain.Difficulty;
import com.kwertie.ui.domain.GameMode;
import com.kwertie.ui.infrastructure.BackendService;
import javax.lang.model.element.VariableElement;

import com.kwertie.api.dto.AddWordRequest;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.TextField;

/**
 * MainController
 *
 * Controller voor het hoofdmenu:
 * - Beheert keuze van game mode en difficulty
 * - Start spel via NavigationManager
 * - Alleen UI-logica, geen backend interactie
 */
public class MainController extends BaseController {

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
        // Stel ChoiceBoxes en play button in
        setupChoiceBoxes();
        setupPlayButton();
    }

    // Vul ChoiceBoxes met opties en selecteer eerste item
    private void setupChoiceBoxes() {
        gameModeChoiceBox.getItems().setAll(GameMode.values());
        gameModeChoiceBox.getSelectionModel().selectFirst();

        difficultyChoiceBox.setItems(FXCollections.observableArrayList("Easy", "Medium", "Hard"));
        difficultyChoiceBox.getSelectionModel().selectFirst();
    }

    // Stel action handler in voor playButton
    private void setupPlayButton() {
        playButton.setOnAction(e -> {
            GameMode selectedMode = gameModeChoiceBox.getValue();
            Difficulty difficulty = getSelectedDifficulty();

            // Start spel via NavigationManager
            navigation.startGame(selectedMode, difficulty);
        });
    }

    // Converteer geselecteerde string naar Difficulty enum
    private Difficulty getSelectedDifficulty() {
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

        if (word == null || word.isBlank() || word.length() > 50) {
            System.out.println("geen woord ");
            return;
        }
        AddWordRequest request = new AddWordRequest(word);
        BackendService backendService = new BackendService();

        backendService.postWord(request).thenAccept(response -> {
            if (response != null) {
                System.out.println("word addded!");
                // Notify listener on JavaFX thread

            }
        });

        System.out.println("Toegevoegd woord: " + word);
        wordField.clear();
    }

}