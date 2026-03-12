package com.kwertie.game.session;

import java.sql.SQLException;
import java.util.UUID;

import com.kwertie.api.gamestate.GameState;
import com.kwertie.api.gamestate.TypingGameState;
import com.kwertie.game.Enums.GameMode;
import com.kwertie.game.config.TypingConfig;
import com.kwertie.game.word.WordProvider;

public class TypingGameSession implements GameSession {

    private final UUID sessionId;
    private final TypingConfig config;
    private final WordProvider wordProvider;
    private final GameMode gameMode = GameMode.TYPING;

    private String currentWord;
    private long startTimeMillis;
    private int timeModifier;
    private final GameStats stats = new GameStats();

    public TypingGameSession(UUID sessionId,
            TypingConfig config,
            WordProvider wordProvider) throws SQLException {

        this.sessionId = sessionId;
        this.config = config;
        this.wordProvider = wordProvider;

        this.startTimeMillis = System.currentTimeMillis();
        this.timeModifier = config.startTimeSeconds();

        this.nextWord();

        System.out.println("Start time: " + config.startTimeSeconds());
    }

    @Override
    public boolean submitWord(String typedWord) throws SQLException {
        if (getRemainingTime() <= 0) {
            return false;
        }
        boolean correct = typedWord.equalsIgnoreCase(currentWord);

        if (correct) {
            stats.recordSuccess();
            timeModifier += config.correctWordTimeBonus();
        } else {
            stats.recordMiss();
            timeModifier -= config.wrongWordTimePenalty();
        }

        nextWord();
        return correct;
    }

    private void nextWord() throws SQLException {
        currentWord = wordProvider.getNextWord(config);
    }

    // --- Public getters ---
    @Override
    public GameState getGameState() {
        return new TypingGameState(
                currentWord,
                getRemainingTime());
    }

    public int getRemainingTime() {

        long elapsedSeconds = (System.currentTimeMillis() - startTimeMillis) / 1000;

        return Math.max(0, timeModifier - (int) elapsedSeconds);
    }

    public GameStats getStats() {
        return stats;
    }

    public GameMode getGameMode() {
        return gameMode;
    }

    public UUID getSessionId() {
        return sessionId;
    }
}