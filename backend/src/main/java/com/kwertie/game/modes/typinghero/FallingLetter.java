package com.kwertie.game.modes.typinghero;

import java.util.UUID;

public class FallingLetter {

    private UUID id;
    private char letter;
    private int laneIndex;
    private long spawnTime;
    private double speed;

    public FallingLetter(UUID id, char letter, int laneIndex, long spawnTime, double speed) {
        this.id = id;
        this.letter = letter;
        this.laneIndex = laneIndex;
        this.spawnTime = spawnTime;
        this.speed = speed;
    }

    public UUID getId() {
        return id;
    }

    public char getLetter() {
        return letter;
    }

    public int getLaneIndex() {
        return laneIndex;
    }

    public long getSpawnTime() {
        return spawnTime;
    }

    public double getSpeed() {
        return speed;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public void setSpawnTime(long position) {
        this.spawnTime = position;
    }

}
