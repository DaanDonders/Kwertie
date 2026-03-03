package com.kwertie.api.dto;

/**
 * Data Transfer Object (DTO) voor een inkomend scoreberekeningsverzoek.
 * Bevat alle benodigde spelgegevens die door de client worden doorgestuurd.
 * Wordt gebruikt door de controller om een GameSession op te bouwen.
 */
public class ScoreCalculationRequest {

    private String gameMode;
    private int successfulWords;
    private int missedWords;
    private int survivalTime;
    private String username;

    public String getGameMode() {
        return gameMode;
    }

    public int getSuccessfulWords() {
        return successfulWords;
    }

    public int getMissedWords() {
        return missedWords;
    }

    public int getSurvivalTime() {
        return survivalTime;
    }

    public String getUsername() {
        return username;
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

    public void setSurvivalTime(int survivalTime) {
        this.survivalTime = survivalTime;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}

