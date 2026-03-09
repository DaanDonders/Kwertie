package com.kwertie.service;

import java.sql.SQLException;
import java.util.List;

import com.kwertie.api.dto.LeaderboardEntry;
import com.kwertie.api.dto.LeaderboardResponse;
import com.kwertie.repository.LeaderboardRepository;

public class LeaderboardService {

    private final LeaderboardRepository repository;

    public LeaderboardService(LeaderboardRepository repository) {
        this.repository = repository;
    }

    /**
     * Submit a new score for a player and return their rank + top leaderboard.
     */
    public LeaderboardResponse submitScore(String username, String gameMode, int score, double accuracy)
            throws SQLException {
        // Insert the new score (WPM not used yet, pass 0)
        repository.insertScore(username, gameMode, score, accuracy, 0);

        // Get player's rank
        int playerRank = repository.getPlayerRank(gameMode, score);

        // Get top 10 leaderboard entries
        List<LeaderboardEntry> topLeaderboard = repository.getTopLeaderboard(gameMode, 10);

        return new LeaderboardResponse(playerRank, topLeaderboard);
    }

    /**
     * Retrieve the top leaderboard for a specific game mode.
     */
    public List<LeaderboardEntry> getTopLeaderboard(String gameMode) throws SQLException {
        return repository.getTopLeaderboard(gameMode, 10);
    }
}
