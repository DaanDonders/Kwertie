package com.kwertie.ui;

import com.kwertie.ui.application.AppScreen;
import com.kwertie.ui.application.NavigationManager;
import com.kwertie.ui.controller.AppShellController;
import com.kwertie.ui.infrastructure.BackendService;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * MainApp
 *
 * Frontend entry point:
 * - Laadt AppShell FXML en controller
 * - Initialiseert NavigationManager met BackendService
 * - Start het hoofdscherm en toont de JavaFX stage
 */
public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        // Laad AppShell FXML en haal controller op
        FXMLLoader shellLoader = new FXMLLoader(getClass().getResource("/shell/AppShell.fxml"));
        Parent root = shellLoader.load();
        AppShellController appShell = shellLoader.getController();

        // Creëer NavigationManager met BackendService
        BackendService backendService = new BackendService();
        NavigationManager navigation = new NavigationManager(appShell, backendService);

        // Stel navigation in AppShell
        appShell.setNavigation(navigation);

        // Start op het main screen
        navigation.goTo(AppScreen.MAIN);

        // Toon stage en configureer scene
        Scene scene = new Scene(root);
        stage.setTitle("Kwertie Typing Game");
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        stage.setScene(scene);
        stage.setWidth(1280);
        stage.setHeight(720);
        stage.show();
    }

    public static void main(String[] args) {
        // Start JavaFX application
        launch();
    }
}