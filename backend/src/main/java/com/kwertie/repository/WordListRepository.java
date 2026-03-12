package com.kwertie.repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * WordListRepository
 *
 * Repository-laag:
 * - Verantwoordelijk voor communicatie met de database.
 * - Bevat SQL queries.
 * - Returnt ruwe data (of eenvoudige objecten) naar de hogere lagen.
 *
 * Belangrijk:
 * - Hier mag GEEN HTTP-logica staan.
 * - Deze class weet niets van Javalin of endpoints.
 * - Alleen database-interactie.
 */

public class WordListRepository {

    private final DataSource dataSource;

    public WordListRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    // Get all words (maintenance)
    public List<String> getAllWords() throws SQLException {
        String sql = "SELECT word, difficulty FROM main_word_list";
        List<String> words = new ArrayList<>();

        try (Connection conn = dataSource.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                String word = rs.getString("word");
                int difficulty = rs.getInt("difficulty");
                words.add(word + " (difficulty " + difficulty + ")");
            }
        }
        return words;
    }

    // Insert word with difficulty
    public void postWordDB(String word, int difficulty) throws SQLException {
        String sql = "INSERT INTO main_word_list (word, difficulty) VALUES (?, ?)";
        try (Connection conn = dataSource.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, word);
            stmt.setInt(2, difficulty);
            stmt.executeUpdate();
        }
    }

    // Fetch all words for a specific difficulty
    public List<String> findByDifficulty(int difficulty) throws SQLException {
        String sql = "SELECT word FROM main_word_list WHERE difficulty = ?";
        List<String> words = new ArrayList<>();

        try (Connection conn = dataSource.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, difficulty);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    words.add(rs.getString("word"));
                }
            }
        }
        return words;
    }

    // Fetch a single random word for a given difficulty (more efficient)
    public String getRandomWordByDifficulty(int difficulty) throws SQLException {
        String sql = "SELECT word FROM main_word_list WHERE difficulty = ? ORDER BY RANDOM() LIMIT 1";
        try (Connection conn = dataSource.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, difficulty);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("word");
                }
            }
        }
        return null;
    }
}
