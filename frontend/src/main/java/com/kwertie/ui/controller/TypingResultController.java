package com.kwertie.ui.controller;

import com.kwertie.api.dto.ScoreCalculationResponse;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class TypingResultController {

    @FXML
    private Label scoreLabel;
    @FXML
    private Label breakdown = new Label();

    private ScoreCalculationResponse scoreResponse;

    // Inject via constructor
    public TypingResultController() {

    }

    @FXML
    public void initialize() {
        if (scoreResponse != null) {
            scoreLabel.setText("Score: " + scoreResponse.getScore());
            breakdown.setText("Breakdown: " + scoreResponse.getBreakdown());
        } else {
            // Fallback for dummy/test values
            scoreLabel.setText("Score: 0");
            breakdown.setText("Breakdown: N/A");
        }
    }

    // Simple setter for injecting backend data
    public void setResponse(ScoreCalculationResponse response) {
        this.scoreResponse = response;
        // If initialize() already ran, update UI immediately
        if (scoreLabel != null) {
            scoreLabel.setText("Score: " + response.getScore());
            breakdown.setText("Breakdown: " + response.getBreakdown());
        }
    }
}