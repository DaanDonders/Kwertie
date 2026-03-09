package com.kwertie.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource;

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

    public List<String> getAllWords() throws SQLException {
        String sql = "SELECT word FROM main_word_list";
        List<String> words = new ArrayList<>();

        try (Connection conn = dataSource.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                words.add(rs.getString("word"));
            }
        }
        return words;
    }

    public void postWordDB(String word) throws SQLException {
        String sql = "INSERT INTO main_word_list (word) VALUES (?)";
        // vult SQL query aan met op de positie ? als parameter index met waarde 1
        try (Connection conn = dataSource.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, word);
            stmt.executeUpdate();
        }
    }
}
