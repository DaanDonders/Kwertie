package com.kwertie.controller.dto;

public class ScoreResponse {

    private int score;
    private String breakdown;

    public ScoreResponse(int score, String breakdown) {
        this.score = score;
        this.breakdown = breakdown;
    }

    public int getScore() {
        return score;
    }

    public String getBreakdown() {
        return breakdown;
    }
}
