package com.kwertie.ui.controller;

import com.kwertie.ui.application.AppScreen;
import com.kwertie.ui.application.NavigationManager;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;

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

    private NavigationManager navigation;

    // Injecteer NavigationManager en configureer knoppen
    public void setNavigation(NavigationManager navigation) {
        this.navigation = navigation;

        // Home-knop navigeert naar main screen
        homeButton.setOnAction(e -> {
            if (this.navigation != null) {
                this.navigation.goTo(AppScreen.MAIN);
            }
        });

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