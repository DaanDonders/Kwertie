package com.kwertie.repository;

import java.sql.*;
import java.util.*;
import javax.sql.DataSource;

import com.kwertie.api.dto.leaderboard.LeaderboardEntry;
import com.kwertie.game.enums.Difficulty;

public class LeaderboardRepository {

    private final DataSource dataSource;

    public LeaderboardRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    // 1. Insert a new score
    public void insertScore(String username, String gameMode, Difficulty difficulty, int score, double accuracy,
            int wpm) throws SQLException {
        String sql = """
                    INSERT INTO leaderboard_entries (username, game_mode, difficulty, score, accuracy, wpm)
                    VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = dataSource.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, gameMode);
            ps.setString(3, difficulty.name());
            ps.setInt(4, score);
            ps.setDouble(5, accuracy);
            ps.setInt(6, wpm);
            ps.executeUpdate();
        }
    }

    // 2. Get top N leaderboard entries for a game mode
    public List<LeaderboardEntry> getTopLeaderboard(String gameMode, Difficulty difficulty, int limit)
            throws SQLException {
        String sql = """
                    SELECT username, score, accuracy, wpm
                    FROM leaderboard_entries
                    WHERE game_mode = ?
                    AND difficulty = ?
                    ORDER BY score DESC
                    LIMIT ?
                """;

        List<LeaderboardEntry> entries = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, gameMode);
            ps.setString(2, difficulty.name());
            ps.setInt(3, limit);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    entries.add(new LeaderboardEntry(
                            rs.getString("username"),
                            rs.getInt("score"),
                            rs.getDouble("accuracy"),
                            rs.getInt("wpm")));
                }
            }
        }

        return entries;
    }

    // 3. Get rank for a specific score in a game mode and difficulty
    public int getPlayerRank(String gameMode, Difficulty difficulty, int score) throws SQLException {

        String sql = """
                    SELECT rank FROM (
                        SELECT score, RANK() OVER (ORDER BY score DESC) AS rank
                        FROM leaderboard_entries
                        WHERE game_mode = ?
                        AND difficulty = ?
                    ) ranked
                    WHERE score = ?
                    LIMIT 1
                """;

        try (Connection conn = dataSource.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, gameMode);
            ps.setString(2, difficulty.name()); // ← add difficulty
            ps.setInt(3, score);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("rank");
                } else {
                    return -1;
                }
            }
        }
    }
}