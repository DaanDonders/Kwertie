package com.kwertie.repository;

public class StoredLeaderboardEntry {
    private String username;
    private int points;

    public StoredLeaderboardEntry() {

    }

    public StoredLeaderboardEntry(String username, int points) {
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
