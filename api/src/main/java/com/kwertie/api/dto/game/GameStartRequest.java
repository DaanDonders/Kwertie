package com.kwertie.api.dto.game;

public class GameStartRequest {

    private String gameMode;
    private String difficulty;

    public GameStartRequest() {
    }

    public String getGameMode() {
        return gameMode;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setGameMode(String gameMode) {
        this.gameMode = gameMode;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

}
