package com.kwertie.ui.typinghero;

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

    public static TypingHeroSettings defaultSettings() {
        return new TypingHeroSettings(
                0.25,
                0.02,
                1.2,
                0.01,
                0.75,
                0.92,
                5);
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
