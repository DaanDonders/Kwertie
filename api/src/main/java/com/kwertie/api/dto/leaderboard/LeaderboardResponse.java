package com.kwertie.api.dto.leaderboard;

import java.util.List;

public class LeaderboardResponse {
    private int playerRank;
    private List<LeaderboardEntry> leaderboard;

    public LeaderboardResponse() {
    }

    public LeaderboardResponse(int playerRank, List<LeaderboardEntry> leaderboard) {
        this.playerRank = playerRank;
        this.leaderboard = leaderboard;
    }

    public int getPlayerRank() {
        return playerRank;
    }

    public List<LeaderboardEntry> getLeaderboard() {
        return leaderboard;
    }

    public void setPlayerRank(int playerRank) {
        this.playerRank = playerRank;
    }

    public void setLeaderboard(List<LeaderboardEntry> leaderboard) {
        this.leaderboard = leaderboard;
    }
}