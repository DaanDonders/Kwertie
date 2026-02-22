package com.kwertie.controller.dto;

public class ScoreCalculationRequest {

    private String gameMode;
    private int successfulWords;
    private int missedWords;
    private long survivalTime;

    public String getGameMode() {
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

    // Setters voor tests
    public void setGameMode(String gameMode) {
        this.gameMode = gameMode;
    }

    public void setSuccessfulWords(int successfulWords) {
        this.successfulWords = successfulWords;
    }

    public void setMissedWords(int missedWords) {
        this.missedWords = missedWords;
    }

    public void setSurvivalTimeSeconds(int survivalTime) {
        this.survivalTime = survivalTime;
    }
}
