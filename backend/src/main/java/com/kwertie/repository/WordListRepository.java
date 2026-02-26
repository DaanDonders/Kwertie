package com.kwertie.repository;

import com.kwertie.database.DatabaseManager;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collections;

//query voor ophalen wordList uit SQL database 

public class WordListRepository {


    public List<String> getAllWords() {

        String sql = "SELECT word FROM public.\"main_word_list\"";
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
