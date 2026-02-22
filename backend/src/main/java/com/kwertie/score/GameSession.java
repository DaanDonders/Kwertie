package com.kwertie.score;

import com.kwertie.configuration.GameMode;

public class GameSession {

    private GameMode gameMode;
    private int successfulWords;
    private int missedWords;
    private long survivalTime;

    public GameSession(GameMode gameMode,
            int successfulWords,
            int missedWords,
            long survivalTime) {
        this.gameMode = gameMode;
        this.successfulWords = successfulWords;
        this.missedWords = missedWords;
        this.survivalTime = survivalTime;
    }

    public GameMode getGameMode() {
        return gameMode;
    }

    public int getSuccessfulWords() {
        return successfulWords;
    }

    public int getMissedWords() {
        return missedWords;
    }

    public long getSurvivalTime() {
        return survivalTime;
    }
}
