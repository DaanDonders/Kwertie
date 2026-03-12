package com.kwertie.ui.guitarhero.controller;

import com.kwertie.ui.controller.BaseController;
import com.kwertie.ui.guitarhero.config.GuitarHeroSettings;
import com.kwertie.ui.guitarhero.engine.GuitarHeroEngine;
import com.kwertie.ui.guitarhero.model.FallingLetter;
import com.kwertie.ui.guitarhero.model.GameState;
import com.kwertie.ui.guitarhero.model.HitResult;
import com.kwertie.ui.guitarhero.model.HitZone;
import com.kwertie.ui.guitarhero.model.Lane;

import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;

import javafx.scene.layout.HBox;

public class GuitarHeroController extends BaseController {

    @FXML
    private Pane hitZone;
    @FXML
    private Pane lane0;
    @FXML
    private Pane lane1;
    @FXML
    private Pane lane2;
    @FXML
    private Pane lane3;
    @FXML
    private HBox lanesContainer;
    @FXML
    private HBox lifeBar;

    private Pane[] lanes;

    private GuitarHeroEngine engine;
    private AnimationTimer gameLoop;

    private long lastUpdate = 0;
    private GuitarHeroSettings settings;
    private long feedbackEndTime = 0;
    private static final long FEEDBACK_DURATION = 200; // milliseconds
    private HitZone hitZoneModel;

    @FXML
    public void initialize() {

        Platform.runLater(() -> {
            updateHitZone();
        });

        hitZone.setFocusTraversable(true);

        hitZone.setOnKeyTyped(event -> {
            char typed = event.getCharacter().charAt(0);
            HitResult result = engine.handleInput(typed);
            applyFeedback(result);
            System.out.println(typed);
        });

        lanes = new Pane[] { lane0, lane1, lane2, lane3 };

        // Initialize engine with default settings
        settings = GuitarHeroSettings.defaultSettings();
        engine = new GuitarHeroEngine(settings);

        // Create HitZone model object
        hitZoneModel = new HitZone(0, 0, 0, 0, settings.getHitWindowStart(), settings.getHitWindowEnd());
        System.out.println("HitZone initialized with boundaries - Start: " + settings.getHitWindowStart() + ", End: "
                + settings.getHitWindowEnd());

        // Setup levensbalk
        setupLifeBar(settings.getMaxMisses());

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

        updateMisses(state.getMisses());

        // Check if any notes are passing through hitzone
        boolean noteInHitZone = false;
        for (Lane lane : state.getLanes()) {
            for (FallingLetter note : lane.getLetters()) {
                double pos = note.getPosition();
                if (pos >= settings.getHitWindowStart() && pos <= settings.getHitWindowEnd()) {
                    noteInHitZone = true;
                    break;
                }
            }
            if (noteInHitZone)
                break;
        }

        // Apply glow if note in hitzone
        if (noteInHitZone && !hitZone.getStyleClass().contains("glow")) {
            hitZone.getStyleClass().add("glow");
        } else if (!noteInHitZone && hitZone.getStyleClass().contains("glow")) {
            hitZone.getStyleClass().remove("glow");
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

        // Clear feedback after duration
        if (feedbackEndTime > 0 && System.currentTimeMillis() >= feedbackEndTime) {
            clearFeedback();
        }

    }

    private void setupLifeBar(int lives) {
        lifeBar.getChildren().clear();
        for (int i = 0; i < lives; i++) {
            Pane life = new Pane();
            System.out.println(life);
            life.getStyleClass().add("life-cell");
            lifeBar.getChildren().add(life);
        }
    }

    public void updateMisses(int lives) {
        int misses = engine.getState().getMisses();

        for (int i = 0; i < lifeBar.getChildren().size(); i++) {
            Pane miss = (Pane) lifeBar.getChildren().get(i);
            if (i < settings.getMaxMisses() - misses) {
                miss.getStyleClass().remove("missed");
            } else {
                if (!miss.getStyleClass().contains("missed")) {
                    miss.getStyleClass().add("missed");
                }
            }
        }
    }

    private void updateHitZone() {

        double laneHeight = lane0.getHeight();
        double laneWidth = lane0.getWidth();

        double startNorm = settings.getHitWindowStart();
        double endNorm = settings.getHitWindowEnd();

        double yTop = laneHeight * startNorm;
        double height = laneHeight * (endNorm - startNorm);

        double totalWidth = laneWidth * lanes.length +
                lanesContainer.getSpacing() * (lanes.length - 1);

        hitZone.setLayoutY(yTop);
        hitZone.resize(totalWidth, height);

        // private void updateHitZone() {

        // double laneHeight = lane0.getHeight();
        // double laneWidth = lane0.getWidth();

        // double startNorm = settings.getHitWindowStart();
        // double endNorm = settings.getHitWindowEnd();

        // double yTop = lanesContainer.getLayoutY() + laneHeight * startNorm;
        // double height = laneHeight * (endNorm - startNorm);

        // double totalWidth = laneWidth * 4 + 10 * 3;

        // double rootWidth = ((Pane) lane0.getScene().getRoot()).getWidth();
        // double lanesContainerX = (rootWidth - totalWidth) / 2;

        // lanesContainer.setLayoutX(lanesContainerX);

        // hitZone.setLayoutX(lanesContainerX);
        // hitZone.setLayoutY(yTop);
        // hitZone.resize(totalWidth, height);
        // // Apply to Pane - position in absolute coordinate space
        // hitZone.setPrefWidth(totalWidth);
        // hitZone.setPrefHeight(height);
        // hitZone.setMinWidth(totalWidth);
        // hitZone.setMinHeight(height);
        // hitZone.setMaxWidth(totalWidth);
        // hitZone.setMaxHeight(height);

        // Debug output
        System.out.println("=== HitZone Calculation (Absolute Positioning) ===");
        // System.out.println("Root Width: " + rootWidth);
        System.out.println("Lane Height: " + laneHeight);
        System.out.println("Lane Width: " + laneWidth);
        // System.out.println("Lanes Container X: " + lanesContainerX);
        System.out.println("Start Norm: " + startNorm + " → Y: " + yTop);
        System.out.println("End Norm: " + endNorm + " → Y: " + (laneHeight * endNorm));
        System.out.println("Hitzone Height: " + height);
        System.out.println("Total Width: " + totalWidth);
        // System.out.println("Hitzone layoutX: " + lanesContainerX);
        System.out.println("Hitzone layoutY: " + yTop);
        System.out.println("=== Note Position Tests ===");
        System.out.println("pos=0.80 renders at y=" + (laneHeight * 0.80) + " → should match hitzone top");
        System.out.println("pos=0.85 renders at y=" + (laneHeight * 0.85) + " → should be in middle");
        System.out.println("pos=0.90 renders at y=" + (laneHeight * 0.90) + " → should match hitzone bottom");
        System.out.println("================================================");
    }

    private void applyFeedback(HitResult result) {
        if (result == HitResult.HIT) {
            clearFeedback();
            hitZone.getStyleClass().add("hit");
            feedbackEndTime = System.currentTimeMillis() + FEEDBACK_DURATION;
        } else if (result == HitResult.MISS) {
            clearFeedback();
            hitZone.getStyleClass().add("miss");
            feedbackEndTime = System.currentTimeMillis() + FEEDBACK_DURATION;
        }
    }

    private void clearFeedback() {
        hitZone.getStyleClass().removeAll("hit", "miss");
        feedbackEndTime = 0;
    }

}
