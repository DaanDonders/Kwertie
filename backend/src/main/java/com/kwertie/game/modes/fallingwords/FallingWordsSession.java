package com.kwertie.game.modes.fallingwords;

import java.util.UUID;

import com.kwertie.api.gamestate.GameState;
import com.kwertie.game.enums.Difficulty;
import com.kwertie.game.enums.GameMode;
import com.kwertie.game.session.GameSession;
import com.kwertie.game.session.GameStats;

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
    public boolean processInput(String typedWord) {
        return false;
    }

    @Override
    public boolean isGameOver() {
        return false;
    }
}
