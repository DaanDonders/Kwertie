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

public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        // Laad AppShell
        FXMLLoader shellLoader = new FXMLLoader(
                getClass().getResource("/shell/AppShell.fxml"));
        Parent root = shellLoader.load();
        AppShellController appShell = shellLoader.getController();

        // Creëer NavigationManager met BackendService
        BackendService backendService = new BackendService();
        NavigationManager navigation = new NavigationManager(appShell, backendService);

        // Set navigation in AppShell
        appShell.setNavigation(navigation);

        // Start op de main screen
        navigation.goTo(AppScreen.MAIN);

        // Toon stage
        Scene scene = new Scene(root);
        stage.setTitle("Kwertie Typing Game");
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        stage.setScene(scene);
        stage.setWidth(1280);
        stage.setHeight(720);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}