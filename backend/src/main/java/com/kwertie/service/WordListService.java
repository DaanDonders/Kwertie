package com.kwertie.service;

import com.kwertie.repository.WordListRepository;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * WordListService
 *
 * Service-laag:
 * - Beheert de logica rondom woordenlijsten
 * - Roept de repository aan voor database operaties
 * - Kan woorden sorteren of randomiseren
 */
public class WordListService {

    private final WordListRepository wordListRepository;

    public WordListService(WordListRepository wordListRepository) {
        this.wordListRepository = wordListRepository;
    }

    /**
     * Haalt alle woorden op uit de database en sorteert van kort naar lang
     */
    public List<String> getAllWordsAscending() throws SQLException {
        List<String> wordList = wordListRepository.getAllWords();
        List<String> sorted = new ArrayList<>(wordList);
        sorted.sort(Comparator.comparingInt(String::length));
        return sorted;
    }

    /**
     * Haalt alle woorden op uit de database en sorteert van lang naar kort
     */
    public List<String> getAllWordsDescending() throws SQLException {
        List<String> wordList = wordListRepository.getAllWords();
        List<String> sorted = new ArrayList<>(wordList);
        sorted.sort(Comparator.comparingInt(String::length).reversed());
        return sorted;
    }

    /**
     * Haalt alle woorden op uit de database en geeft een willekeurige volgorde
     */
    public List<String> getAllWordsRandom() throws SQLException {
        List<String> wordList = wordListRepository.getAllWords();
        List<String> shuffled = new ArrayList<>(wordList);
        Collections.shuffle(shuffled);
        return shuffled;
    }

    /**
     * Voegt een nieuw woord toe aan de database
     */
    public void postWord(String word) throws SQLException {
        wordListRepository.postWordDB(word, 1); // standaard moeilijkheid 1, kan later uitgebreid worden
    }
}