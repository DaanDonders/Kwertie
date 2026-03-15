package com.kwertie.api.dto.score;

import java.util.UUID;

/**
 * Data Transfer Object (DTO) voor het terugsturen van een berekende score.
 * Bevat de uiteindelijke score en een optionele toelichting of breakdown.
 * Wordt door de controller gebruikt als API-respons richting de client.
 */
public class ScoreCalculationResponse {

    private int score;
    private String breakdown;
    private UUID sessionId;

    public ScoreCalculationResponse() {
    }

    public ScoreCalculationResponse(int score, String breakdown, UUID sessionId) {
        this.score = score;
        this.breakdown = breakdown;
        this.sessionId = sessionId;
    }

    public int getScore() {
        return score;
    }

    public String getBreakdown() {
        return breakdown;
    }

    public UUID getSessionId() {
        return sessionId;
    }
}
