package com.kwertie.ui.guitarhero.controller;

import com.kwertie.ui.controller.BaseController;
import com.kwertie.ui.domain.Difficulty;
import com.kwertie.ui.guitarhero.config.GuitarHeroSettings;
import com.kwertie.ui.guitarhero.engine.GuitarHeroEngine;
import com.kwertie.ui.guitarhero.model.FallingLetter;
import com.kwertie.ui.guitarhero.model.GameState;
import com.kwertie.ui.guitarhero.model.Lane;

import javafx.animation.AnimationTimer;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;

public class GuitarHeroController extends BaseController {

    @FXML
    private Pane lane0;
    @FXML
    private Pane lane1;
    @FXML
    private Pane lane2;
    @FXML
    private Pane lane3;

    private Pane[] lanes;

    private GuitarHeroEngine engine;
    private AnimationTimer gameLoop;
    private long lastUpdate = 0;

    @FXML
    public void initialize() {
        lanes = new Pane[] { lane0, lane1, lane2, lane3 };
    }

    public void startGame(Difficulty difficulty) {
        GuitarHeroSettings settings = GuitarHeroSettings.forDifficulty(difficulty);
        engine = new GuitarHeroEngine(settings);

        lastUpdate = 0;
        // Setup animation timer
        gameLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (lastUpdate > 0) {
                    double deltaTime = (now - lastUpdate) / 1_000_000_000.0;
                    engine.update(deltaTime);
                    render(engine.getState());
                    if (engine.isGameOver()) {
                        stop();
                        System.out.println("Game Over!");
                        // TODO: trigger NavigationManager to show result screen
                    }
                }
                lastUpdate = now;
            }
        };
        gameLoop.start();
    }

    private void render(GameState state) {
        // Clear all lanes
        for (Pane lane : lanes) {
            lane.getChildren().clear();
        }

        // Render each note as a simple label
        for (Lane lane : state.getLanes()) {
            Pane lanePane = lanes[lane.getIndex()];
            for (FallingLetter note : lane.getLetters()) {
                Label label = new Label(String.valueOf(note.getLetter()));
                label.setStyle("-fx-text-fill: white; -fx-font-size: 24;");

                // Convert normalized position (0.0 - 1.0) to pixel position
                double y = note.getPosition() * lanePane.getHeight();
                label.setLayoutY(y);
                label.setLayoutX((lanePane.getWidth() - 24) / 2); // center horizontally
                lanePane.getChildren().add(label);
            }
        }
    }
}