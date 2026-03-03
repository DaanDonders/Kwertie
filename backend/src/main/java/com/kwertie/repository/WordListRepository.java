package com.kwertie.repository;

import com.kwertie.database.DatabaseManager;

import java.util.ArrayList;
import java.util.List;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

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

    public List<String> getAllWords() {

        String sql = "SELECT word FROM main_word_list";
        List<String> words = new ArrayList<>();

        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                words.add(rs.getString("word"));
            }

        } catch (SQLException e) {
            // Databasefouten worden hier afgehandeld
            e.printStackTrace();
            words.add("Error fetching main_word_list from database");
        }

        return words;
    }

    public void postWordDB(String word){
        String sql = "INSERT INTO main_word_list (word) VALUES (?)";
        //vult SQL query aan met op de positie ?  als parameter index met waarde 1        
        try (Connection conn = DatabaseManager.getConnection(); 
            PreparedStatement stmt = conn.prepareStatement(sql)){
            stmt.setString(1, word);
            stmt.executeUpdate();

        } catch (SQLException e) {
            // Databasefouten worden hier afgehandeld
            e.printStackTrace();
        }
        
    
    }

}
