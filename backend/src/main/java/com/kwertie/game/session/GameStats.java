package com.kwertie.game.session;

public class GameStats {

    private int successfulWords;
    private int missedWords;

    public void recordSuccess() {
        successfulWords++;
    }

    public void recordMiss() {
        missedWords++;
    }

    public int getSuccessfulWords() {
        return successfulWords;
    }

    public int getMissedWords() {
        return missedWords;
    }
}
