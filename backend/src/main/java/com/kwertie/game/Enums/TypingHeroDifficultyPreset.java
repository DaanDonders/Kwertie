package com.kwertie.game.enums;

import com.kwertie.game.config.typinghero.TypingHeroConfig;

public enum TypingHeroDifficultyPreset {
        EASY(0.25,
                        0.02,
                        1.2,
                        0.01,
                        0.75,
                        0.92,
                        5),
        MEDIUM(0.40,
                        0.03,
                        0.9,
                        0.02,
                        0.75,
                        0.92,
                        5),
        HARD(0.55,
                        0.04,
                        0.7,
                        0.03,
                        0.75,
                        0.92,
                        5),
        DIABOLICAL(0.55,
                        0.04,
                        0.7,
                        0.03,
                        0.75,
                        0.92,
                        5);

        private final TypingHeroConfig config;

        TypingHeroDifficultyPreset(double baseSpeed,
                        double speedIncreasePerSecond,
                        double baseSpawnInterval,
                        double spawnAccelerationPerSecond,
                        double hitWindowStart,
                        double hitWindowEnd,
                        int maxMisses) {
                this.config = new TypingHeroConfig(baseSpeed, speedIncreasePerSecond, baseSpawnInterval,
                                spawnAccelerationPerSecond, hitWindowStart, hitWindowEnd, maxMisses);
        }

        public TypingHeroConfig getConfig() {
                return config;
        }

        public static TypingHeroConfig of(Difficulty difficulty) {
                return valueOf(difficulty.name()).getConfig();
        }

}
