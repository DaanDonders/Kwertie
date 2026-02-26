package com.kwertie.repository;

import com.kwertie.database.DatabaseManager;

import java.util.ArrayList;
import java.util.List;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class WordRepository {

    public List<String> getAllWords() {

        String sql = "SELECT word FROM public.\"MainWordList\"";
        List<String> words = new ArrayList<>();

        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                words.add(rs.getString("word"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return words;
    }
}