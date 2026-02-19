package com.kwertie.ui.controllers;

import com.kwertie.ui.service.BackendService;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.util.List;

/**
 * Controller voor het berichten-venster.
 * Haalt data op van de backend en toont dit in de VBox.
 */
public class MainController {

    private final BackendService backendService = new BackendService();

    @FXML
    private VBox messageContainer;

    /** Initialisatie bij FXML-load: toont een statusbericht over backend data. */
    @FXML
    public void initialize() {
        clearMessages();

        List<String> words = backendService.fetchWordList();

        if (words.isEmpty()) {
            addMessage("Geen woorden ontvangen van backend.");
        } else {
            addMessage("Gelaad " + words.size() + " woorden van backend.");
        }
    }

    /** Voeg een bericht toe aan de VBox met de CSS-klasse "message". */
    public void addMessage(String text) {
        Label messageLabel = new Label(text);
        messageLabel.getStyleClass().add("message");
        messageLabel.setWrapText(true);
        messageContainer.getChildren().add(messageLabel);
    }

    /** Verwijder alle berichten uit de VBox. */
    public void clearMessages() {
        messageContainer.getChildren().clear();
    }
}