package com.kwertie.api.dto;

public class LeaderboardEntryResponse {

    private String username;
    private int points;

    public LeaderboardEntryResponse() {
    }

    public LeaderboardEntryResponse(String username, int points) {
        this.username = username;
        this.points = points;
    }

    public String getUsername() {
        return username;
    }

    public int getPoints() {
        return points;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setPoints(int points) {
        this.points = points;
    }
}
