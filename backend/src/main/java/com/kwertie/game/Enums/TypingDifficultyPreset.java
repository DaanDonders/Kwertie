package com.kwertie.game.enums;

import java.util.Map;

import com.kwertie.game.config.typing.TypingConfig;

public enum TypingDifficultyPreset {
    EASY(60,
            3,
            1,
            Map.of(
                    1, 0.25,
                    2, 0.25,
                    3, 0.20,
                    4, 0.15,
                    5, 0.10,
                    6, 0.05)),
    MEDIUM(45,
            2,
            2,
            Map.of(
                    3, 0.20,
                    4, 0.20,
                    5, 0.20,
                    6, 0.20,
                    7, 0.15,
                    8, 0.05)),
    HARD(30,
            1,
            3,
            Map.of(
                    5, 0.20,
                    6, 0.20,
                    7, 0.20,
                    8, 0.20,
                    9, 0.15,
                    10, 0.05)),
    DIABOLICAL(30,
            1,
            3,
            Map.of(
                    5, 0.20,
                    6, 0.20,
                    7, 0.20,
                    8, 0.20,
                    9, 0.15,
                    10, 0.05));

    private final TypingConfig config;

    TypingDifficultyPreset(int time, int bonus, int penalty, Map<Integer, Double> weights) {
        this.config = new TypingConfig(time, bonus, penalty, weights);
    }

    public TypingConfig getConfig() {
        return config;
    }

    public static TypingConfig of(Difficulty difficulty) {
        return valueOf(difficulty.name()).getConfig();
    }
}
