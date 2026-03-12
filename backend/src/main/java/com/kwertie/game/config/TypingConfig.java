package com.kwertie.game.config;

import java.util.Map;

public record TypingConfig(
        int startTimeSeconds,
        int correctWordTimeBonus,
        int wrongWordTimePenalty,
        Map<Integer, Double> wordDifficultyWeights) implements GameConfig {
}
