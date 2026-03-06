package com.kwertie.ui.controller;

import java.util.List;

import com.kwertie.api.dto.LeaderboardEntry;
import com.kwertie.api.dto.ScoreCalculationResponse;
import com.kwertie.api.dto.SubmitScoreRequest;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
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
    private Button submitButton;
    @FXML
    private TextField usernameField;
    @FXML
    private Label usernameErrorLabel;
    @FXML
    private ListView<String> leaderboardList;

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
        if (scoreLabel == null || breakdownLabel == null)
            return;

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
        if (!username.matches("[A-Z0-9]{3}")) {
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
        int score = (scoreResponse != null) ? scoreResponse.getScore() : 0;

        // Zorg dat backendService en navigation bestaan
        if (backendService == null || navigation == null) {
            if (usernameErrorLabel != null) {
                usernameErrorLabel.setText("Internal error: backend/navigation not set.");
                usernameErrorLabel.setVisible(true);
            }
            return;
        }

        SubmitScoreRequest request = new SubmitScoreRequest();
        request.setUsername(username);
        request.setScore(score);
        request.setGameMode("TYPING");
        request.setAccuracy(100.0); // Placeholder, je zou hier echte accuracy moeten berekenen

        backendService.submitScore(request)
                .thenAccept(response -> Platform.runLater(() -> {
                    // response contains:
                    // - List<LeaderboardEntry> top leaderboard
                    // - player rank
                    leaderboardList.getItems().clear();
                    leaderboardList.getItems().add("HIGH SCORES");
                    leaderboardList.getItems().add("RANK NAME SCORE");

                    int playerRank = response.getPlayerRank(); // if your DTO has this
                    List<LeaderboardEntry> entries = response.getLeaderboard();

                    for (int i = 0; i < entries.size(); i++) {
                        LeaderboardEntry e = entries.get(i);
                        String entryUsername = e.getUsername() != null ? e.getUsername() : "???";

                        leaderboardList.getItems().add(
                                (i + 1) + ". " + e.getUsername() + " - " + e.getScore()
                                        + (entryUsername.equals(username) ? " ← You" : ""));
                    }
                    leaderboardList.getItems().add(playerRank + ". " + username + " - " + score + " ← Your Score");

                    leaderboardList.setVisible(true);
                }))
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

        submitButton.setDisable(true);
        usernameField.setDisable(true);
    }
}