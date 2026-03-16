package com.kwertie.game.modes.typing;

import java.sql.SQLException;
import java.util.UUID;

import com.kwertie.api.gamestate.GameState;
import com.kwertie.api.gamestate.typing.TypingGameState;
import com.kwertie.game.enums.Difficulty;
import com.kwertie.game.enums.GameMode;
import com.kwertie.game.config.typing.TypingConfig;
import com.kwertie.game.session.GameSession;
import com.kwertie.game.session.GameStats;
import com.kwertie.game.word.WordProvider;

public class TypingGameSession implements GameSession {

    private final UUID sessionId;
    private final TypingConfig config;
    private final WordProvider wordProvider;
    private final GameMode gameMode = GameMode.TYPING;
    private final Difficulty difficulty;

    private String currentWord;
    private long endTimeMillis;

    private final GameStats stats = new GameStats();

    public TypingGameSession(UUID sessionId,
            Difficulty difficulty,
            TypingConfig config,
            WordProvider wordProvider) throws SQLException {

        this.sessionId = sessionId;
        this.difficulty = difficulty;
        this.config = config;
        this.wordProvider = wordProvider;

        // Start timer
        this.endTimeMillis = System.currentTimeMillis()
                + config.startTimeSeconds() * 1000L;

        nextWord();
    }

    @Override
    public boolean processInput(String typedWord) throws SQLException {

        if (getRemainingTime() <= 0) {
            return false;
        }

        boolean correct = typedWord.equalsIgnoreCase(currentWord);

        if (correct) {
            stats.recordSuccess();
            addTime(config.correctWordTimeBonus());
        } else {
            stats.recordMiss();
            subtractTime(config.wrongWordTimePenalty());
        }

        nextWord();
        return correct;
    }

    private void addTime(int seconds) {
        endTimeMillis += seconds * 1000L;
    }

    private void subtractTime(int seconds) {

        endTimeMillis -= seconds * 1000L;

        // Prevent timer from going into the past
        long now = System.currentTimeMillis();
        if (endTimeMillis < now) {
            endTimeMillis = now;
        }
    }

    private void nextWord() throws SQLException {
        currentWord = wordProvider.getNextWord(config);
    }

    // --- Public getters ---

    @Override
    public GameState getGameState() {
        return new TypingGameState(
                currentWord,
                getRemainingTime(),
                getGameEndsAt());
    }

    public int getRemainingTime() {

        long remainingMillis = endTimeMillis - System.currentTimeMillis();

        return (int) Math.max(0, remainingMillis / 1000);
    }

    public long getGameEndsAt() {
        return endTimeMillis;
    }

    public GameStats getStats() {
        return stats;
    }

    public GameMode getGameMode() {
        return gameMode;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public UUID getSessionId() {
        return sessionId;
    }

    @Override
    public boolean isGameOver() {
        return getRemainingTime() <= 0;
    }
}