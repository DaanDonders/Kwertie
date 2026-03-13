package com.kwertie.api.dto.game;

import java.util.UUID;

import com.kwertie.api.gamestate.GameState;

public class GameUpdate {

    private UUID sessionId;
    private boolean correct;
    private GameState gameState;
    private int score;
    private boolean gameOver;

    public GameUpdate() {
    }

    public GameUpdate(UUID sessionId,
            boolean correct,
            GameState gameState,
            int score, boolean gameOver) {

        this.sessionId = sessionId;
        this.correct = correct;
        this.gameState = gameState;
        this.score = score;
        this.gameOver = gameOver;
    }

    public UUID getSessionId() {
        return sessionId;
    }

    public boolean isCorrect() {
        return correct;
    }

    public GameState getGameState() {
        return gameState;
    }

    public int getScore() {
        return score;
    }

    public boolean isGameOver() {
        return gameOver;
    }
}