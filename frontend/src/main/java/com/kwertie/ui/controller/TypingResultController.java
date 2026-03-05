package com.kwertie.ui.controller;

import com.kwertie.api.dto.ScoreCalculationResponse;
import com.kwertie.ui.application.AppScreen;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;


/**
 * TypingResultController
 *
 * Controller voor het result scherm van Typing mode:
 * - Toont score en breakdown van gespeelde sessie
 * - Ontvangt data van backend via setResponse()
 * - Alleen UI-update, geen business logic
 */
public class TypingResultController extends BaseController {

    @FXML
    private Label scoreLabel;
    @FXML
    private Label breakdownLabel;
    @FXML
    private TextField usernameField;
    @FXML
    private Label usernameErrorLabel;

    private ScoreCalculationResponse scoreResponse;

    // Constructor: kan gebruikt worden voor dependency injection
    public TypingResultController() {
    }

    @FXML
    public void initialize() {
        // Update UI bij FXML-load
        updateUI();

        // Enter = submit
        if (usernameField != null) {
            usernameField.setOnKeyPressed(e -> {
                if (e.getCode() == KeyCode.ENTER) {
                    submitUsername();
                }
            });
        
        }
    }

    // Injecteer backend response en update UI
    public void setResponse(ScoreCalculationResponse response) {
        this.scoreResponse = response;
        updateUI();
    }

    // Werk score en breakdown labels bij
    private void updateUI() {
        if (scoreLabel == null || breakdownLabel == null) return;

        if (scoreResponse != null) {
            scoreLabel.setText("Score: " + scoreResponse.getScore());
            breakdownLabel.setText("Breakdown: " + scoreResponse.getBreakdown());
        } else {
            scoreLabel.setText("Score: 0");
            breakdownLabel.setText("Breakdown: N/A");
        }
    }

    @FXML
    public void submitUsername() {
        String username = (usernameField == null || usernameField.getText() == null)
                ? ""
                : usernameField.getText().trim().toUpperCase();

        // Validatie: exact 3 letters
        if (!username.matches("[a-zA-Z]{3}")) {
            if (usernameErrorLabel != null) {
                usernameErrorLabel.setText("Username must be exactly 3 letters.");
                usernameErrorLabel.setVisible(true);
            }
            return;
        }

        if (usernameErrorLabel != null) {
            usernameErrorLabel.setVisible(false);
        }

        // Score uit de response halen
        int points = (scoreResponse != null) ? scoreResponse.getScore() : 0;

        // Zorg dat backendService en navigation bestaan
        if (backendService == null || navigation == null) {
            if (usernameErrorLabel != null) {
                usernameErrorLabel.setText("Internal error: backend/navigation not set.");
                usernameErrorLabel.setVisible(true);
            }
            return;
        }

        // POST naar backend en pas daarna navigeren
        backendService.submitScore(username, points)
                .thenRun(() -> Platform.runLater(() -> navigation.goTo(AppScreen.LEADERBOARD)))
                .exceptionally(ex -> {
                    Platform.runLater(() -> {
                        if (usernameErrorLabel != null) {
                            String msg = (ex.getCause() != null) ? ex.getCause().getMessage() : ex.getMessage();
                            usernameErrorLabel.setText("Submit failed: " + msg);
                            usernameErrorLabel.setVisible(true);
                        }
                    });
                    return null;
                });
    }
}