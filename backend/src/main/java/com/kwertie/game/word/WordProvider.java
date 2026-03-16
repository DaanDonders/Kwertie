package com.kwertie.game.word;

import com.kwertie.game.config.typing.TypingConfig;
import com.kwertie.repository.WordListRepository;

import java.sql.SQLException;
import java.util.*;

/**
 * Provides words for a GameSession based on difficulty weights.
 * Decouples GameSession from database access.
 */
public class WordProvider {

    private final WordListRepository repository;
    private final Random random = new Random();

    // Keeps track of recently used words to avoid immediate repeats
    private final Deque<String> recentWords = new ArrayDeque<>();
    private final int recentWordsCacheSize = 20;

    public WordProvider(WordListRepository repository) {
        this.repository = repository;
    }

    /**
     * Returns the next word based on the provided difficulty config.
     * 
     * @param config The TypingDifficultyConfig containing weights per rating.
     * @return The selected word.
     * @throws SQLException If a database access error occurs.
     */
    public String getNextWord(TypingConfig config) throws SQLException {
        // Step 1: pick a rating according to the weights
        int rating = rollRating(config.wordDifficultyWeights());

        // Step 2: get a random word for this rating
        String word = null;
        int attempts = 0;
        while (attempts < 10) { // prevent infinite loops
            word = repository.getRandomWordByDifficulty(rating);
            if (word == null) {
                throw new RuntimeException("No words found for rating: " + rating);
            }
            if (!recentWords.contains(word))
                break;
            attempts++;
        }

        // Step 3: update recent words cache
        recentWords.addLast(word);
        if (recentWords.size() > recentWordsCacheSize) {
            recentWords.removeFirst();
        }

        return word;
    }

    /**
     * Rolls a rating based on the weights in TypingDifficultyConfig.
     * 
     * @param weights Map of rating -> probability weight
     * @return Selected rating
     */
    private int rollRating(Map<Integer, Double> weights) {
        NavigableMap<Double, Integer> cumulativeMap = new TreeMap<>();
        double sum = 0.0;
        for (Map.Entry<Integer, Double> entry : weights.entrySet()) {
            sum += entry.getValue();
            cumulativeMap.put(sum, entry.getKey());
        }

        double roll = random.nextDouble() * sum;
        return cumulativeMap.ceilingEntry(roll).getValue();
    }
}
