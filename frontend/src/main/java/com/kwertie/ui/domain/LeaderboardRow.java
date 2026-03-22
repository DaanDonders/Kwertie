package com.kwertie.ui.domain;

public class LeaderboardRow {

    private final int rank;
    private final String username;
    private final int score;
    private final boolean player;

    public LeaderboardRow(int rank, String username, int score, boolean player) {
        this.rank = rank;
        this.username = username;
        this.score = score;
        this.player = player;
    }

    public int getRank() {
        return rank;
    }

    public String getUsername() {
        return username;
    }

    public int getScore() {
        return score;
    }

    public boolean isPlayer() {
        return player;
    }
}