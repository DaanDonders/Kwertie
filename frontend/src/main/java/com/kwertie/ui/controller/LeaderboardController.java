package com.kwertie.ui.controller;

import com.kwertie.ui.infrastructure.BackendService;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;


/**
 * LeaderboardController
 * 
 * Toont alle scores gesorteerd van hoog naar laag
 */
public class LeaderboardController extends BaseController {

    @FXML
    private ListView<String> leaderboardList;

    @FXML
    public void initialize() {
        loadLeaderboard();
    }

    private void loadLeaderboard() {

        backendService.getLeaderboard().thenAccept(entries -> {

            Platform.runLater(() -> {

                leaderboardList.getItems().clear();

                for (int i = 0; i < entries.size(); i++) {

                    BackendService.LeaderboardEntryDto e = entries.get(i);

                    leaderboardList.getItems().add(
                            (i + 1) + ". " + e.getUsername() + " - " + e.getPoints()
                    );
                }
            });
        });
    }
}