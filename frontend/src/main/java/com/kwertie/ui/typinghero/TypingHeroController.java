package com.kwertie.ui.typinghero;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.kwertie.api.dto.game.GameStartRequest;
import com.kwertie.api.dto.game.LetterHitRequest;
import com.kwertie.api.dto.score.ScoreCalculationResponse;
import com.kwertie.api.gamestate.typinghero.FallingLetterState;
import com.kwertie.api.gamestate.typinghero.LaneState;
import com.kwertie.api.gamestate.typinghero.TypingHeroGameState;
import com.kwertie.ui.controller.BaseController;
import com.kwertie.ui.controller.TypingResultController;
import com.kwertie.ui.domain.GameMode;
import com.kwertie.ui.domain.GameModeConfig;

import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;

public class TypingHeroController extends BaseController {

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
    @FXML
    private Label scoreLabel;

    private final GameModeConfig config;

    // ---------- Game Components ----------

    private Pane[] lanes;
    private List<Label>[] laneLabels;

    private AnimationTimer gameLoop;

    private TypingHeroGameState currentState;

    private UUID sessionId;

    // ---------- Feedback ----------

    private static final long FEEDBACK_DURATION = 200;
    private long feedbackEndTime = 0;

    private int previousMisses = 0;

    private double hitZoneTop;
    private double hitZoneBottom;

    private final IntegerProperty scoreProperty = new SimpleIntegerProperty();

    // ---------- Render Efficiency Helpers ----------

    private static final long BACKEND_POLL_INTERVAL_MS = 25;

    private volatile TypingHeroGameState latestState;
    private long lastBackendPollTime = 0;

    private boolean hitZoneCurrentlyGlowing = false;

    private int lastVisibleLives = -1;

    private boolean resultShown = false;

    public TypingHeroController(GameModeConfig config) {
        this.config = config;
    }
    // ---------- Initialization ----------

    @FXML
    public void initialize() {

        lanes = new Pane[] { lane0, lane1, lane2, lane3 };

        setupBindings();
        setupSession();
        setupInput();
        setupLayout();
        setupLifeBar(5); // temporary until backend sends max misses
        initializeLaneLabels();

        startGameLoop();
    }

    private void setupBindings() {
        if (scoreLabel != null) {
            scoreLabel.textProperty().bind(Bindings.concat(scoreProperty));
        }
        scoreProperty.set(0);

    }

    private void setupSession() {
        GameStartRequest request = new GameStartRequest();
        request.setGameMode(config.getGameMode().name());
        request.setDifficulty(config.getDifficulty().name());

        // Start the game on the backend and get the session
        backendService.startGame(request).thenAccept(update -> {
            runOnFxThread(() -> {
                if (update == null) {
                    System.err.println("Failed to start TypingHero session");
                    return;
                }

                // Store the sessionId from backend
                sessionId = update.getSessionId();

                // Initialize frontend state with first snapshot
                currentState = (TypingHeroGameState) update.getGameState();
                latestState = currentState;

                render(currentState);

                // Enable input
                hitZone.setFocusTraversable(true);
                hitZone.requestFocus();
            });
        });
    }

    private void setupInput() {

        hitZone.setFocusTraversable(true);

        hitZone.setOnKeyTyped(event -> {

    if (currentState == null || currentState.gameOver() || sessionId == null) {
                return;
            }

            String character = event.getCharacter();
            if (character == null || character.isBlank()) {
                return;
            }
            char typed = event.getCharacter().charAt(0);

            LetterHitRequest request = new LetterHitRequest(sessionId.toString(), String.valueOf(typed));

            backendService.submitLetter(request).thenAccept(update -> {
                runOnFxThread(() -> {
                    if (update == null) {
                        System.err.println("Failed to submit letter");
                        return;
                    }

                    currentState = (TypingHeroGameState) update.getGameState();
                    latestState = currentState;

                    applyFeedback(update.isCorrect() ? HitResult.HIT : HitResult.MISS);
                    scoreProperty.set(update.getScore());

                    if (currentState != null && currentState.gameOver()) {
                        stopGameLoop();
                        handleGameOver();
                    }
                });
            });
        });
    }

    private void setupLayout() {

        Platform.runLater(() -> {
            updateLayout();
            updateHitZone();
        });

        lanesContainer.layoutBoundsProperty()
                .addListener((obs, oldVal, newVal) -> updateHitZone());
    }

    @SuppressWarnings("unchecked")
    private void initializeLaneLabels() {

        laneLabels = new List[lanes.length];

        for (int i = 0; i < lanes.length; i++) {

            laneLabels[i] = new ArrayList<>();
            Pane lanePane = lanes[i];

            for (int j = 0; j < 10; j++) {

                Label label = new Label();
                label.getStyleClass().add("falling-letter");
                label.setVisible(false);

                lanePane.getChildren().add(label);
                laneLabels[i].add(label);
            }
        }
    }

    private void startGameLoop() {
        gameLoop = new AnimationTimer() {

            @Override
            public void handle(long nowNano) {
                long nowMs = System.currentTimeMillis();

                if (sessionId != null && nowMs - lastBackendPollTime >= BACKEND_POLL_INTERVAL_MS) {
                    lastBackendPollTime = nowMs;

                    backendService.getGameState(sessionId).thenAccept(update -> {
                        if (update != null && update.getGameState() != null) {
                            latestState = (TypingHeroGameState) update.getGameState();
                        }
                    });
                }

                if (latestState != null) {
                    currentState = latestState;
                    render(latestState);
                }

                if (latestState != null && latestState.gameOver()) {
                    stopGameLoop();
                    handleGameOver();
                }
            }
        };

        gameLoop.start();
    }

        private void stopGameLoop() {
        if (gameLoop != null) {
            gameLoop.stop();
        }
    }

    private void handleGameOver() {
        if (resultShown || sessionId == null) {
            return;
        }
        resultShown = true;

        backendService.endGame(sessionId).thenAccept(response -> {
            runOnFxThread(() -> {
                if (response == null) {
                    System.err.println("Failed to end Typing Hero game.");
                    return;
                }

                openResultScreen(response);
            });
        });
    }

    private void openResultScreen(ScoreCalculationResponse response) {
        TypingResultController resultController =
                (TypingResultController) navigation.startGame(GameMode.TYPING_RESULT, config.getDifficulty());

        if (resultController != null) {
            resultController.setResponse(response);
        } else {
            System.err.println("Failed to open result screen.");
        }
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

        hitZoneTop = laneHeight * 0.75;
        hitZoneBottom = laneHeight * 0.90;

        double totalWidth = laneWidth * lanes.length +
                lanesContainer.getSpacing() * (lanes.length - 1);

        hitZone.setLayoutX(lanesContainer.getLayoutX());
        hitZone.setLayoutY(hitZoneTop + 35);
        hitZone.setPrefWidth(totalWidth);
        hitZone.setPrefHeight(hitZoneBottom - hitZoneTop);
    }

    // ---------- Rendering ----------

    private void render(TypingHeroGameState state) {

        if (state == null)
            return;

        updateMisses(state.misses());
        updateHitZoneGlow(state);
        renderLetters(state);

        if (feedbackEndTime > 0 && System.currentTimeMillis() >= feedbackEndTime) {
            clearFeedback();
        }
    }

    // ---------- Rendering ----------

    private void renderLetters(TypingHeroGameState state) {

        long now = System.currentTimeMillis();

        for (LaneState lane : state.lanes()) {

            int laneIndex = lane.laneIndex();
            List<Label> labels = laneLabels[laneIndex];
            List<FallingLetterState> letters = lane.letters();
            Pane lanePane = lanes[laneIndex];

            for (int i = 0; i < labels.size(); i++) {
                Label label = labels.get(i);

                if (i < letters.size()) {
                    FallingLetterState note = letters.get(i);

                    double y = note.speed() * ((now - note.spawnTime()) / 1000.0) * lanePane.getHeight();

                    // Only update if necessary
                    boolean textChanged = !label.getText().equals(String.valueOf(note.character()));
                    boolean yChanged = label.getTranslateY() != y;

                    if (!label.isVisible() || textChanged || yChanged) {
                        label.setText(String.valueOf(note.character()));
                        label.setTranslateY(y); // cheaper than LayoutY
                        label.setTranslateX((lanePane.getWidth() - 24) / 2);
                        label.setVisible(true);
                    }

                } else if (label.isVisible()) {
                    label.setVisible(false);
                }
            }
        }
    }

    private void updateHitZoneGlow(TypingHeroGameState state) {

        if (state == null)
            return;

        boolean noteInHitZone = false;
        long now = System.currentTimeMillis();

        outer: for (LaneState lane : state.lanes()) {
            for (FallingLetterState note : lane.letters()) {
                double pos = note.speed() * ((now - note.spawnTime()) / 1000.0);
                if (pos >= state.hitWindowStart() && pos <= state.hitWindowEnd()) {
                    noteInHitZone = true;
                    break outer;
                }
            }
        }

        // Only update FX if the glow state changes
        if (noteInHitZone != hitZoneCurrentlyGlowing) {
            hitZoneCurrentlyGlowing = noteInHitZone;

            if (hitZoneCurrentlyGlowing) {
                if (!hitZone.getStyleClass().contains("glow")) {
                    hitZone.getStyleClass().add("glow");
                }
            } else {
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

        int visibleLives = lifeBar.getChildren().size() - misses;

        if (misses > previousMisses) {
            applyFeedback(HitResult.MISS);
        }
        previousMisses = misses;

        // Only update if the number of visible lives changed
        if (visibleLives != lastVisibleLives) {
            lastVisibleLives = visibleLives;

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
    }

    // ---------- Feedback ----------

    private void applyFeedback(HitResult result) {

        String current = result == HitResult.HIT ? "hit"
                : result == HitResult.MISS ? "miss"
                : null;

        if (current == null)
            return;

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