package com.kwertie.game.config.typinghero;

import com.kwertie.game.config.GameConfig;

public record TypingHeroConfig(double baseSpeed,
        double speedIncreasePerSecond,
        double baseSpawnInterval,
        double spawnAccelerationPerSecond,
        double hitWindowStart,
        double hitWindowEnd,
        int maxMisses) implements GameConfig {

}
