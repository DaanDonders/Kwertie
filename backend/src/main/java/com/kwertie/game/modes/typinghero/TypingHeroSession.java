package com.kwertie.game.modes.typinghero;

import java.util.UUID;

import com.kwertie.api.dto.game.GameUpdate;
import com.kwertie.api.gamestate.GameState;
import com.kwertie.game.enums.Difficulty;
import com.kwertie.game.enums.GameMode;
import com.kwertie.game.session.GameSession;
import com.kwertie.game.session.GameStats;

public class TypingHeroSession implements GameSession {

    private final UUID sessionId;

    public TypingHeroSession(UUID sessionId) {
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

    public GameUpdate handleLetter(char letter) {

        throw new UnsupportedOperationException("Not implemented yet");
    }
}