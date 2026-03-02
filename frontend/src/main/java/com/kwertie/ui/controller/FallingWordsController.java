package com.kwertie.ui.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

/**
 * FallingWordsController
 *
 * Controller voor Falling Words view:
 * - Beheert UI van deze game mode
 * - Voor nu enkel placeholder text tonen
 */
public class FallingWordsController extends BaseController {

    @FXML
    private Label placeholderLabel;

    @FXML
    private void initialize() {
        placeholderLabel.setText("Falling Words Game Mode — placeholder");
    }
}