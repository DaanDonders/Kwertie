package com.kwertie.ui;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/TypingView.fxml"));

        Scene scene = new Scene(loader.load());

        stage.setTitle("Kwertie Typing Game");
        stage.setScene(scene);
        stage.setWidth(1280);
        stage.setHeight(720);
        stage.show();
    } 

    public static void main(String[] args) {
        launch();
    }
}