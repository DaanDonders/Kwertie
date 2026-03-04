package com.kwertie.repository;

public class SubmitScoreRequest {

    private String username;
    private int points;

    public SubmitScoreRequest() {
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