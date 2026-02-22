package com.kwertie.score;

public class Score {

    private int scoreValue;
    private String breakdown;

    public Score(int scoreValue, String breakdown) {
        this.scoreValue = scoreValue;
        this.breakdown = breakdown;
    }

    public int getValue() {
        return scoreValue;
    }

    public String getBreakdown() {
        return breakdown;
    }

}
