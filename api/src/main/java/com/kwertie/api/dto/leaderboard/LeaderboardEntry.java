package com.kwertie.api.dto.leaderboard;

public class LeaderboardEntry {
    private String username;
    private int score;
    private double accuracy;
    private int wpm;

    public LeaderboardEntry() {
    }

    public LeaderboardEntry(String username, int score, double accuracy, int wpm) {
        this.username = username;
        this.score = score;
        this.accuracy = accuracy;
        this.wpm = wpm;
    }

    public String getUsername() {
        return username;
    }

    public int getScore() {
        return score;
    }

    public double getAccuracy() {
        return accuracy;
    }

    public int getWpm() {
        return wpm;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public void setAccuracy(double accuracy) {
        this.accuracy = accuracy;
    }

    public void setWpm(int wpm) {
        this.wpm = wpm;
    }
}