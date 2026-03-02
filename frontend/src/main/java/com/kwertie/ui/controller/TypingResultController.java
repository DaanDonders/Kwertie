package com.kwertie.ui.controller;

import com.kwertie.api.dto.ScoreCalculationResponse;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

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

    private ScoreCalculationResponse scoreResponse;

    // Constructor: kan gebruikt worden voor dependency injection
    public TypingResultController() {
    }

    @FXML
    public void initialize() {
        // Update UI bij FXML-load
        updateUI();
    }

    // Injecteer backend response en update UI
    public void setResponse(ScoreCalculationResponse response) {
        this.scoreResponse = response;
        updateUI();
    }

    // Werk score en breakdown labels bij
    private void updateUI() {
        if (scoreLabel == null || breakdownLabel == null)
            return; // FXML nog niet geladen

        if (scoreResponse != null) {
            scoreLabel.setText("Score: " + scoreResponse.getScore());
            breakdownLabel.setText("Breakdown: " + scoreResponse.getBreakdown());
        } else {
            scoreLabel.setText("Score: 0");
            breakdownLabel.setText("Breakdown: N/A");
        }
    }
}