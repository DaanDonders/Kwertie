package com.kwertie.ui.guitarhero.model;

import java.util.List;

public class GameState {

    private final List<Lane> lanes;
    private final double timeAlive;
    private final double speed;
    private final boolean gameOver;
    private int misses;

    public GameState(List<Lane> lanes,
            double timeAlive,
            double speed,
            boolean gameOver,
            int misses) {
        this.lanes = lanes;
        this.timeAlive = timeAlive;
        this.speed = speed;
        this.gameOver = gameOver;
        this.misses = misses;
    }

    public List<Lane> getLanes() {
        return lanes;
    }

    public double getTimeAlive() {
        return timeAlive;
    }

    public double getSpeed() {
        return speed;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public int getMisses() {
        return misses;
    }

    public void setMisses(int misses) {
        this.misses = misses;
    }
}