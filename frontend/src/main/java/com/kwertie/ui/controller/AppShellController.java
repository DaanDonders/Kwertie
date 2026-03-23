package com.kwertie.ui.controller;

import com.kwertie.ui.application.AppScreen;
import com.kwertie.ui.application.NavigationManager;
import com.kwertie.ui.audio.SoundManager;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

/**
 * AppShellController
 *
 * Controller voor de hoofdstructuur van de applicatie:
 * - Beheert content placeholder en navigatieknoppen
 * - Stuurt navigatie via NavigationManager
 * - Geen business logic, puur UI beheer
 */
public class AppShellController {

    @FXML
    private StackPane contentContainer;
    @FXML
    private Button homeButton;
    @FXML
    private Button settingsButton;
    @FXML
    private Text brandText;

    @FXML
    public void initialize() {
        contentContainer.setPickOnBounds(false);

        // Load Orbitron SAFELY
        var fontStream = getClass().getResourceAsStream("/fonts/Orbitron-Regular.ttf");

        if (fontStream != null) {
            Font orbitron = Font.loadFont(fontStream, 200);
            brandText.setFont(orbitron);
        }

        brandText.setStyle(
                "-fx-fill: rgba(0,245,255,0.06);" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,245,255,0.15), 40, 0.5, 0, 0);" +
                        "-fx-letter-spacing: 4%;");

        SoundManager.playBackgroundMusic("main_background");
    }

    private NavigationManager navigation;

    // Injecteer NavigationManager en configureer knoppen
    public void setNavigation(NavigationManager navigation) {
        this.navigation = navigation;

        // Home-knop navigeert naar main screen
        homeButton.setOnAction(e -> {
            SoundManager.playClick();

            if (this.navigation != null) {
                this.navigation.goTo(AppScreen.MAIN);
            }
            SoundManager.playBackgroundMusic("main_background");
        });

        homeButton.setOnMouseEntered(e -> SoundManager.playHover());

        // Settings-knop placeholder voor toekomstige functionaliteit
        settingsButton.setOnAction(e -> {
        });
    }

    // Vervang content in de container en toon/verberg home-knop
    public void setContent(Node node, boolean showHome) {
        contentContainer.getChildren().setAll(node);
        homeButton.setVisible(showHome);
    }
}