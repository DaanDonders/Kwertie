package com.kwertie.game.session;

public class GameStats {

    private int successfulWords;
    private int missedWords;
    private int score;

    public void recordSuccess() {
        successfulWords++;
    }

    public void recordMiss() {
        missedWords++;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public int getSuccessfulWords() {
        return successfulWords;
    }

    public int getMissedWords() {
        return missedWords;
    }

    public int getScore() {
        return score;
    }
}
