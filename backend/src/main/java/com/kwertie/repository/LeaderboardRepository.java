package com.kwertie.repository;

import java.sql.*;
import java.util.*;
import javax.sql.DataSource;

import com.kwertie.api.dto.LeaderboardEntry;

public class LeaderboardRepository {

    private final DataSource dataSource;

    public LeaderboardRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    // 1. Insert a new score
    public void insertScore(String username, String gameMode, int score, double accuracy, int wpm) throws SQLException {
        String sql = """
                    INSERT INTO leaderboard_entries (username, game_mode, score, accuracy, wpm)
                    VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection conn = dataSource.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, gameMode);
            ps.setInt(3, score);
            ps.setDouble(4, accuracy);
            ps.setInt(5, wpm);
            ps.executeUpdate();
        }
    }

    // 2. Get top N leaderboard entries for a game mode
    public List<LeaderboardEntry> getTopLeaderboard(String gameMode, int limit) throws SQLException {
        String sql = """
                    SELECT username, score, accuracy, wpm
                    FROM leaderboard_entries
                    WHERE game_mode = ?
                    ORDER BY score DESC
                    LIMIT ?
                """;

        List<LeaderboardEntry> entries = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, gameMode);
            ps.setInt(2, limit);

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

    // 3. Get rank for a specific score in a game mode
    public int getPlayerRank(String gameMode, int score) throws SQLException {
        String sql = """
                    SELECT rank FROM (
                        SELECT score, RANK() OVER (ORDER BY score DESC) AS rank
                        FROM leaderboard_entries
                        WHERE game_mode = ?
                    ) ranked
                    WHERE score = ?
                    LIMIT 1
                """;

        try (Connection conn = dataSource.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, gameMode);
            ps.setInt(2, score);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("rank");
                } else {
                    // If not found (very low score), assume rank after last
                    return -1;
                }
            }
        }
    }
}