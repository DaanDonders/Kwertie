package com.kwertie.service;

import java.sql.SQLException;
import java.util.List;

import com.kwertie.api.dto.leaderboard.LeaderboardEntry;
import com.kwertie.api.dto.leaderboard.LeaderboardResponse;
import com.kwertie.game.enums.Difficulty;
import com.kwertie.repository.LeaderboardRepository;

public class LeaderboardService {

    private final LeaderboardRepository repository;

    public LeaderboardService(LeaderboardRepository repository) {
        this.repository = repository;
    }

    /**
     * Submit a new score for a player and return their rank + top leaderboard.
     */
    public LeaderboardResponse submitScore(String username, String gameMode, Difficulty difficulty, int score,
            double accuracy)
            throws SQLException {
        // Insert the new score (WPM not used yet, pass 0)
        repository.insertScore(username, gameMode, difficulty, score, accuracy, 0);

        // Get player's rank
        int playerRank = repository.getPlayerRank(gameMode, difficulty, score);

        // Get top 10 leaderboard entries
        List<LeaderboardEntry> topLeaderboard = repository.getTopLeaderboard(gameMode, difficulty, 10);

        return new LeaderboardResponse(playerRank, topLeaderboard);
    }

    /**
     * Retrieve the top leaderboard for a specific game mode.
     */
    public List<LeaderboardEntry> getTopLeaderboard(String gameMode, Difficulty difficulty) throws SQLException {
        return repository.getTopLeaderboard(gameMode, difficulty, 10);
    }
}
