package com.kwertie.ui.controller;

import java.util.List;
import java.util.UUID;

import com.kwertie.api.dto.leaderboard.LeaderboardEntry;
import com.kwertie.api.dto.leaderboard.LeaderboardResponse;
import com.kwertie.api.dto.leaderboard.SubmitScoreRequest;
import com.kwertie.api.dto.score.ScoreCalculationResponse;
import com.kwertie.ui.audio.SoundManager;
import com.kwertie.ui.domain.LeaderboardRow;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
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
    @FXML
    private TableView<LeaderboardRow> leaderboardTable;
    @FXML
    private TableColumn<LeaderboardRow, Integer> rankColumn;
    @FXML
    private TableColumn<LeaderboardRow, String> usernameColumn;
    @FXML
    private TableColumn<LeaderboardRow, Integer> scoreColumn;

    private ScoreCalculationResponse scoreResponse;

    // Constructor: kan gebruikt worden voor dependency injection
    public TypingResultController() {
    }

    @FXML
    public void initialize() {
        setupLeaderboardTable();
        setupUsernameEnterKey();
        updateUI();

        submitButton.setOnMouseClicked(e -> SoundManager.playClick());
        submitButton.setOnMouseEntered(e -> SoundManager.playHover());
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
        String username = usernameField.getText().trim().toUpperCase();
        if (!validateUsername(username))
            return;

        int score = (scoreResponse != null) ? scoreResponse.getScore() : 0;

        SubmitScoreRequest request = buildRequest(username, scoreResponse.getSessionId());
        backendService.submitScore(request)
                .thenAccept(response -> Platform.runLater(() -> {
                    SoundManager.playShow();
                    renderLeaderboard(response, username, score);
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

    private void setupLeaderboardTable() {
        rankColumn.setCellValueFactory(new PropertyValueFactory<>("rank"));
        usernameColumn.setCellValueFactory(new PropertyValueFactory<>("username"));
        scoreColumn.setCellValueFactory(new PropertyValueFactory<>("score"));

        leaderboardTable.setRowFactory(table -> new TableRow<>() {
            @Override
            protected void updateItem(LeaderboardRow row, boolean empty) {
                super.updateItem(row, empty);

                if (row == null || empty || !row.isPlayer()) {
                    getStyleClass().remove("player-row");
                } else if (!getStyleClass().contains("player-row")) {
                    getStyleClass().add("player-row");
                }
            }
        });
    }

    private void setupUsernameEnterKey() {
        usernameField.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) {
                submitUsername();
            }
        });
    }

    private boolean validateUsername(String username) {
        if (!username.matches("[A-Z0-9]{3}")) {
            usernameErrorLabel.setText("Username must be exactly 3 letters or numbers.");
            usernameErrorLabel.setVisible(true);
            return false;
        }

        usernameErrorLabel.setVisible(false);
        return true;
    }

    private SubmitScoreRequest buildRequest(String username, UUID sessionId) {
        SubmitScoreRequest request = new SubmitScoreRequest();
        request.setUsername(username);
        request.setSessionId(sessionId);
        return request;
    }

    private void renderLeaderboard(LeaderboardResponse response, String username, int score) {
        leaderboardTable.getItems().clear();

        int playerRank = response.getPlayerRank();
        List<LeaderboardEntry> entries = response.getLeaderboard();

        for (int i = 0; i < entries.size(); i++) {
            LeaderboardEntry e = entries.get(i);
            leaderboardTable.getItems().add(
                    new LeaderboardRow(
                            i + 1,
                            e.getUsername() != null ? e.getUsername() : "???",
                            e.getScore(),
                            (i + 1) == playerRank));
        }
        if (playerRank > entries.size()) {
            leaderboardTable.getItems().add(
                    new LeaderboardRow(playerRank, username, score, true));
        }

        leaderboardTable.setVisible(true);
    }
}