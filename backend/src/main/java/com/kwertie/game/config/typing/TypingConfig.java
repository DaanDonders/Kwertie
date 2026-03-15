package com.kwertie.game.config.typing;

import java.util.Map;

import com.kwertie.game.config.GameConfig;

public record TypingConfig(
                int startTimeSeconds,
                int correctWordTimeBonus,
                int wrongWordTimePenalty,
                Map<Integer, Double> wordDifficultyWeights) implements GameConfig {
}
