package com.kwertie.ui.domain;

import com.kwertie.api.dto.ScoreCalculationResponse;

public class GameModeConfig {
    private final GameMode gameMode;
    private final Difficulty difficulty;

    private ScoreCalculationResponse scoreResponse;

    public GameModeConfig(GameMode gameMode, Difficulty difficulty) {
        this.gameMode = gameMode;
        this.difficulty = difficulty;
    }

    public GameMode getGameMode() {
        return gameMode;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public void setScoreResponse(ScoreCalculationResponse response) {
        this.scoreResponse = response;
    }

    public ScoreCalculationResponse getScoreResponse() {
        return scoreResponse;
    }
}
