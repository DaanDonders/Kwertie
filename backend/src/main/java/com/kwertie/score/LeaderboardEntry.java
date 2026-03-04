package com.kwertie.score;

/**
 * Koppelt een username aan een score voor leaderboard
 */
public class LeaderboardEntry {

    private final Username username;
    private final int points;

    public LeaderboardEntry(Username username, int points) {
        this.username = username;
        this.points = points;
    }

    public Username getUsername() {
        return username;
    }

    public int getPoints() {
        return points;
    }
}

