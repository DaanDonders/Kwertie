package com.kwertie.ui.controller;

import com.kwertie.api.dto.wordlist.AddWordRequest;
import com.kwertie.ui.application.NavigationManager;
import com.kwertie.ui.audio.SoundManager;
import com.kwertie.ui.domain.Difficulty;
import com.kwertie.ui.domain.GameMode;
import com.kwertie.ui.infrastructure.BackendService;

import javafx.util.Duration;

import java.util.Arrays;

import javafx.animation.ScaleTransition;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;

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
    private Button leaderboardButton;

    @FXML
    private ComboBox<GameMode> gameModeComboBox;
    @FXML
    private ComboBox<String> difficultyComboBox;
    @FXML
    private Button playButton;

    @FXML
    private HBox wordPanel;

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
        gameModeComboBox.getItems().setAll(
                Arrays.stream(GameMode.values())
                        .filter(mode -> mode != GameMode.TYPING_RESULT)
                        .toList());
        gameModeComboBox.getSelectionModel().selectFirst();

        difficultyComboBox.setItems(FXCollections.observableArrayList("EASY", "MEDIUM", "HARD", "DIABOLICAL"));
        difficultyComboBox.getSelectionModel().selectFirst();

        // Hover
        gameModeComboBox.setOnMouseEntered(e -> SoundManager.playHover());
        difficultyComboBox.setOnMouseEntered(e -> SoundManager.playHover());

        // Open
        gameModeComboBox.showingProperty().addListener((obs, wasShowing, isShowing) -> {
            if (isShowing)
                SoundManager.playOpen();
        });
        difficultyComboBox.showingProperty().addListener((obs, wasShowing, isShowing) -> {
            if (isShowing)
                SoundManager.playOpen();
        });

        // Selection
        gameModeComboBox.setOnAction(e -> SoundManager.playClickMenu());
        difficultyComboBox.setOnAction(e -> SoundManager.playClickMenu());
    }

    // Stel action handler in voor playButton
    private void setupPlayButton() {
        playButton.setOnAction(e -> {
            SoundManager.playClick();
            GameMode selectedMode = gameModeComboBox.getValue();
            Difficulty difficulty = getSelectedDifficulty();

            // Start spel via NavigationManager
            navigation.startGame(selectedMode, difficulty);
        });

        playButton.setOnMouseEntered(e -> SoundManager.playHover());
    }

    // Converteer geselecteerde string naar Difficulty enum
    private Difficulty getSelectedDifficulty() {
        return Difficulty.valueOf(difficultyComboBox.getValue().toUpperCase());
    }

    @FXML
    private void toggleWordPanel() {
        SoundManager.playOpen();
        if (!wordPanel.isVisible()) {
            wordPanel.setVisible(true);
            wordPanel.setManaged(true);

            wordPanel.setScaleX(0);
            wordPanel.setScaleY(0);

            ScaleTransition st = new ScaleTransition(Duration.millis(200), wordPanel);
            st.setToX(1);
            st.setToY(1);
            st.play();

        } else {
            ScaleTransition st = new ScaleTransition(Duration.millis(150), wordPanel);
            st.setToX(0);
            st.setToY(0);

            st.setOnFinished(e -> {
                wordPanel.setVisible(false);
                wordPanel.setManaged(false);
            });

            st.play();
        }
    }

    @FXML
    private void handleAddWordHover() {
        SoundManager.playHover();
    }

    @FXML
    private void addWord() {
        SoundManager.playClick();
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