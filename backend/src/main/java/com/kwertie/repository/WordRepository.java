package com.kwertie.repository;

import com.kwertie.database.DatabaseManager;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

    //queries voor ophalen woordenuit SQL database en heeft onderliggende methods voor aanbieden gesorteerde lijsten aan endpoint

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

    //method sorteert woorden van klein naar groot, in principe staan ze dat al, maar toch netter om dit in aparte functie aan te roepen voor duidelijkheid
    public List<String> getAllWordsAscending(){
        List<String> wordsSmallBig = getAllWords();
        wordsSmallBig.sort(Comparator.comparingInt(String::length));

        return wordsSmallBig;
    }

    //method sorteert lijst van moeilijk naar makkelijk
    public List<String> getAllWordsDescending(){
        List<String> wordsBigSmall = getAllWords();
        wordsBigSmall.sort(Comparator.comparingInt(String::length).reversed());

        return wordsBigSmall;
    }

    public List<String>getAllWordsRandom() {
        List<String> wordsRandom = getAllWords(); 
        wordsRandom.get(ThreadLocalRandom.current().nextInt(wordsRandom.size()));
        return wordsRandom;
}

}