package com.kwertie.controller.dto;

/**
 * Data Transfer Object (DTO) voor een inkomend scoreberekeningsverzoek.
 * Bevat alle benodigde spelgegevens die door de client worden doorgestuurd.
 * Wordt gebruikt door de controller om een GameSession op te bouwen.
 */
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
