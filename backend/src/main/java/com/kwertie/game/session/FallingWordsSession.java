package com.kwertie.game.session;

import java.util.UUID;

import com.kwertie.api.gamestate.GameState;
import com.kwertie.game.Enums.Difficulty;
import com.kwertie.game.Enums.GameMode;

public class FallingWordsSession implements GameSession {

    private final UUID sessionId;

    public FallingWordsSession(UUID sessionId) {
        this.sessionId = sessionId;
    }

    @Override
    public UUID getSessionId() {
        return sessionId;
    }

    @Override
    public GameState getGameState() {
        return null;
    }

    @Override
    public GameStats getStats() {
        return null;
    }

    @Override
    public GameMode getGameMode() {
        return null;
    }

    @Override
    public Difficulty getDifficulty() {
        return null;
    }

    @Override
    public boolean submitWord(String typedWord) {
        return false;
    }

    @Override
    public boolean isGameOver() {
        return false;
    }
}
