package com.kwertie.game.session;

import java.sql.SQLException;
import java.util.UUID;

import com.kwertie.api.gamestate.GameState;
import com.kwertie.game.Enums.Difficulty;
import com.kwertie.game.Enums.GameMode;

public interface GameSession {

    UUID getSessionId();

    GameMode getGameMode();

    Difficulty getDifficulty();

    GameState getGameState();

    GameStats getStats();

    boolean submitWord(String typedWord) throws SQLException;

    boolean isGameOver();
}