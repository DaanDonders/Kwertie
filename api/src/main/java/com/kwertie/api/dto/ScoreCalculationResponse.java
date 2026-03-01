package com.kwertie.api.dto;

/**
 * Data Transfer Object (DTO) voor het terugsturen van een berekende score.
 * Bevat de uiteindelijke score en een optionele toelichting of breakdown.
 * Wordt door de controller gebruikt als API-respons richting de client.
 */
public class ScoreCalculationResponse {

    private int score;
    private String breakdown;

    public ScoreCalculationResponse() {
    }

    public ScoreCalculationResponse(int score, String breakdown) {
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
