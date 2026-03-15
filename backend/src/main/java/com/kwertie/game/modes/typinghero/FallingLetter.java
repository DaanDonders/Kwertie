package com.kwertie.game.modes.typinghero;

public class FallingLetter {

    private char letter;
    private int laneIndex;
    private double position;

    public FallingLetter(char letter, int laneIndex, double position) {
        this.letter = letter;
        this.laneIndex = laneIndex;
        this.position = position;
    }

    public char getLetter() {
        return letter;
    }

    public int getLaneIndex() {
        return laneIndex;
    }

    public double getPosition() {
        return position;
    }

    public void setPosition(double position) {
        this.position = position;
    }
}
