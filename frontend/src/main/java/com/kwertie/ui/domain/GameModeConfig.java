package com.kwertie.ui.domain;

/**
 * GameModeConfig
 *
 * Simpele configuratieklasse:
 * - Houdt de gekozen game mode en difficulty bij
 * - Wordt gebruikt door controllers om settings door te geven
 */
public class GameModeConfig {
    private final GameMode gameMode;
    private final Difficulty difficulty;

    public GameModeConfig(GameMode gameMode, Difficulty difficulty) {
        this.gameMode = gameMode;
        this.difficulty = difficulty;
    }

    public GameMode getGameMode() {
        return gameMode;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }
}
