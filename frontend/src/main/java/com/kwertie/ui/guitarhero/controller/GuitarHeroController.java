package com.kwertie.ui.guitarhero.controller;

import java.util.ArrayList;
import java.util.List;

import com.kwertie.ui.controller.BaseController;
import com.kwertie.ui.guitarhero.config.GuitarHeroSettings;
import com.kwertie.ui.guitarhero.engine.GuitarHeroEngine;
import com.kwertie.ui.guitarhero.model.FallingLetter;
import com.kwertie.ui.guitarhero.model.GameState;
import com.kwertie.ui.guitarhero.model.HitResult;
import com.kwertie.ui.guitarhero.model.Lane;

import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;

import javafx.scene.layout.HBox;

public class GuitarHeroController extends BaseController {

    // ---------- FXML ----------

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

    // ---------- Game Components ----------

    private Pane[] lanes;
    private GuitarHeroEngine engine;
    private GuitarHeroSettings settings;
    private AnimationTimer gameLoop;
    private List<Label>[] laneLabels;
    private int initialMisses = 0;
    // ---------- Timing ----------

    private long lastUpdate = 0;

    // ---------- Feedback ----------

    private static final long FEEDBACK_DURATION = 200;
    private long feedbackEndTime = 0;

    private double hitZoneTop; // y coordinate in pixels
    private double hitZoneBottom; // y coordinate in pixels

    // ---------- Initialization ----------

    @FXML
    public void initialize() {

        lanes = new Pane[] { lane0, lane1, lane2, lane3 };

        setupEngine();
        setupInput();
        setupLayout();
        setupLifeBar(settings.getMaxMisses());
        initializeLaneLabels();

        startGameLoop();
    }

    private void setupEngine() {
        settings = GuitarHeroSettings.defaultSettings();
        engine = new GuitarHeroEngine(settings);
    }

    private void setupInput() {

        hitZone.setFocusTraversable(true);

        hitZone.setOnKeyTyped(event -> {
            char typed = event.getCharacter().charAt(0);
            HitResult result = engine.handleInput(typed);
            updateMisses(engine.getState().getMisses());
            applyFeedback(result);
        });
    }

    private void setupLayout() {
        System.out.println("setuplayout wordt uitgevoerd");
        Platform.runLater(() -> {
            updateLayout();
            updateHitZone();
        });

        lanesContainer.layoutBoundsProperty().addListener((obs, oldVal, newVal) -> updateHitZone());
    }

    @SuppressWarnings("unchecked")
    private void initializeLaneLabels() {
        laneLabels = new List[lanes.length];

        for (int i = 0; i < lanes.length; i++) {
            laneLabels[i] = new ArrayList<>();
            Pane lanePane = lanes[i];

            for (int j = 0; j < 10; j++) { // max 10 letters visible per lane, adjust as needed
                Label label = new Label();
                label.setStyle("-fx-text-fill: white; -fx-font-size: 24;");
                label.setVisible(false);
                lanePane.getChildren().add(label);
                laneLabels[i].add(label);
            }
        }
    }

    private void startGameLoop() {

        gameLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {

                if (lastUpdate > 0) {
                    double deltaTime = (now - lastUpdate) / 1_000_000_000.0;

                    engine.update(deltaTime);
                    render(engine.getState());

                    if (engine.isGameOver()) {
                        stop();
                        // TODO trigger result screen
                    }
                }

                lastUpdate = now;
            }
        };

        gameLoop.start();
    }

    // ---------- Layout ----------

    private void updateLayout() {

        double laneWidth = 120;
        double laneHeight = lanesContainer.getScene().getHeight();

        lanesContainer.setLayoutX(
                (lanesContainer.getScene().getWidth()
                        - (laneWidth * lanes.length + 10 * (lanes.length - 1))) / 2);

        lanesContainer.setLayoutY(0);

        for (Pane lane : lanes) {
            lane.setPrefWidth(laneWidth);
            lane.setPrefHeight(laneHeight);
        }
    }

    private void updateHitZone() {

        double laneHeight = lane0.getPrefHeight();
        double laneWidth = lane0.getPrefWidth();

        // Manual control: tweak these values for feel
        hitZoneTop = laneHeight * 0.75; // start of visual hitzone
        hitZoneBottom = laneHeight * 0.90; // end of visual hitzone

        double totalWidth = laneWidth * lanes.length +
                lanesContainer.getSpacing() * (lanes.length - 1);

        hitZone.setLayoutX(lanesContainer.getLayoutX());
        hitZone.setLayoutY(hitZoneTop + 35);
        hitZone.setPrefWidth(totalWidth);
        hitZone.setPrefHeight(hitZoneBottom - hitZoneTop);
    }

    // ---------- Rendering ----------

    private void render(GameState state) {
        updateMisses(state.getMisses());
        updateHitZoneGlow(state);
        renderLetters(state);

        if (feedbackEndTime > 0 && System.currentTimeMillis() >= feedbackEndTime) {
            clearFeedback();
        }
    }

    // ---------- Rendering ----------

    private void renderLetters(GameState state) {
        for (Lane lane : state.getLanes()) {

            List<Label> labels = laneLabels[lane.getIndex()];
            List<FallingLetter> letters = lane.getLetters();
            Pane lanePane = lanes[lane.getIndex()];

            // Update visible letters
            for (int i = 0; i < labels.size(); i++) {
                Label label = labels.get(i);

                if (i < letters.size()) {
                    FallingLetter note = letters.get(i);

                    // Calculate Y once
                    double y = note.getPosition() * lanePane.getHeight();

                    // Only update label if letter or position changed
                    if (!label.isVisible() || !label.getText().equals(String.valueOf(note.getLetter()))
                            || label.getLayoutY() != y) {

                        label.setText(String.valueOf(note.getLetter()));
                        label.setLayoutY(y);

                        // Approximate horizontal center (single letters only, avoid prefWidth calc)
                        label.setLayoutX((lanePane.getWidth() - 24) / 2);

                        label.setVisible(true);
                    }
                } else if (label.isVisible()) {
                    // Hide unused labels
                    label.setVisible(false);
                }
            }
        }
    }

    private void updateHitZoneGlow(GameState state) {

        boolean noteInHitZone = false;

        outer: for (Lane lane : state.getLanes()) {
            for (FallingLetter note : lane.getLetters()) {

                double pos = note.getPosition();

                if (pos >= settings.getHitWindowStart() && pos <= settings.getHitWindowEnd()) {
                    noteInHitZone = true;
                    break outer; // exit both loops immediately
                }

            }
        }

        // Only modify style if it changed
        if (noteInHitZone) {
            if (!hitZone.getStyleClass().contains("glow")) {
                hitZone.getStyleClass().add("glow");
            }
        } else {
            if (hitZone.getStyleClass().contains("glow")) {
                hitZone.getStyleClass().remove("glow");
            }
        }
    }

    // ---------- Life Bar ----------

    private void setupLifeBar(int lives) {

        lifeBar.getChildren().clear();

        for (int i = 0; i < lives; i++) {
            Pane life = new Pane();
            life.getStyleClass().add("life-cell");
            lifeBar.getChildren().add(life);
        }
    }

    private void updateMisses(int misses) {
        int visibleLives = settings.getMaxMisses() - misses;

        for (int i = 0; i < lifeBar.getChildren().size(); i++) {
            Pane life = (Pane) lifeBar.getChildren().get(i);
            boolean shouldBeMissed = i >= visibleLives;
            if (shouldBeMissed) {
                if (!life.getStyleClass().contains("missed")) {
                    life.getStyleClass().add("missed");
                }
            } else {
                life.getStyleClass().remove("missed");
            }
        }
    }

    // ---------- Feedback ----------

    private void applyFeedback(HitResult result) {
        String current = result == HitResult.HIT ? "hit" : result == HitResult.MISS ? "miss" : null;
        if (current == null)
            return;

        // Remove previous feedback only if a different one is applied
        if (!hitZone.getStyleClass().contains(current)) {
            hitZone.getStyleClass().removeAll("hit", "miss");
            hitZone.getStyleClass().add(current);
        }

        feedbackEndTime = System.currentTimeMillis() + FEEDBACK_DURATION;

    }

    private void clearFeedback() {
        hitZone.getStyleClass().removeAll("hit", "miss");
        feedbackEndTime = 0;
    }
}