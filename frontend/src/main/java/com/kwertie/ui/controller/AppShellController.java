package com.kwertie.ui.controller;

import com.kwertie.ui.application.AppScreen;
import com.kwertie.ui.application.NavigationManager;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;

public class AppShellController {

    @FXML
    private StackPane contentContainer;

    @FXML
    private Button homeButton;

    @FXML
    private Button settingsButton;

    private NavigationManager navigation;

    /** Injected once from MainApp */
    public void setNavigation(NavigationManager navigation) {
        this.navigation = navigation;

        homeButton.setOnAction(e -> {
            if (this.navigation != null) {
                this.navigation.goTo(AppScreen.MAIN);
            }
        });

        settingsButton.setOnAction(e -> {
            // placeholder for future settings
        });
    }

    /** Set new content into the placeholder */
    public void setContent(Node node, boolean showHome) {
        contentContainer.getChildren().setAll(node);
        homeButton.setVisible(showHome);
    }
}
