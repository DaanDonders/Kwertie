package com.kwertie.ui.typinghero;

import com.kwertie.ui.domain.Difficulty;

public class TypingHeroSettings {

    private final double baseSpeed;
    private final double speedIncreasePerSecond;

    private final double baseSpawnInterval;
    private final double spawnAccelerationPerSecond;

    private final double hitWindowStart;
    private final double hitWindowEnd;

    private final int maxMisses;

    public TypingHeroSettings(double baseSpeed,
            double speedIncreasePerSecond,
            double baseSpawnInterval,
            double spawnAccelerationPerSecond,
            double hitWindowStart,
            double hitWindowEnd,
            int maxMisses) {
        this.baseSpeed = baseSpeed;
        this.speedIncreasePerSecond = speedIncreasePerSecond;
        this.baseSpawnInterval = baseSpawnInterval;
        this.spawnAccelerationPerSecond = spawnAccelerationPerSecond;
        this.hitWindowStart = hitWindowStart;
        this.hitWindowEnd = hitWindowEnd;
        this.maxMisses = maxMisses;
    }

    public static TypingHeroSettings easy() {
        return new TypingHeroSettings(
                0.25,
                0.02,
                1.2,
                0.01,
                0.75,
                0.92,
                5);
    }

    public static TypingHeroSettings medium() {
        return new TypingHeroSettings(
                0.40,
                0.03,
                0.9,
                0.02,
                0.82,
                0.90,
                7);
    }

    public static TypingHeroSettings hard() {
        return new TypingHeroSettings(
                0.55,
                0.04,
                0.7,
                0.03,
                0.84,
                0.88,
                4);
    }

    public static TypingHeroSettings forDifficulty(Difficulty difficulty) {
        return switch (difficulty) {
            case EASY -> easy();
            case MEDIUM -> medium();
            case HARD -> hard();
            default -> throw new IllegalArgumentException("Unknown difficulty: " + difficulty);
        };

    }

    public double getBaseSpeed() {
        return baseSpeed;
    }

    public double getSpeedIncreasePerSecond() {
        return speedIncreasePerSecond;
    }

    public double getBaseSpawnInterval() {
        return baseSpawnInterval;
    }

    public double getSpawnAccelerationPerSecond() {
        return spawnAccelerationPerSecond;
    }

    public double getHitWindowStart() {
        return hitWindowStart;
    }

    public double getHitWindowEnd() {
        return hitWindowEnd;
    }

    public int getMaxMisses() {
        return maxMisses;
    }
}
