package com.kwertie.ui.guitarhero.model;

/**
 * Represents the visual hit zone box where player input is registered.
 * Tracks position, dimensions, and normalized hit window boundaries.
 */
public class HitZone {

    private double x; // layoutX - horizontal position
    private double y; // layoutY - vertical position
    private double width; // total width spanning all lanes
    private double height; // height of the hit zone

    private double startNormalized; // normalized start position (0.0 - 1.0)
    private double endNormalized; // normalized end position (0.0 - 1.0)

    /**
     * Creates a HitZone with specified dimensions and normalized boundaries.
     */
    public HitZone(double x, double y, double width, double height,
            double startNormalized, double endNormalized) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.startNormalized = startNormalized;
        this.endNormalized = endNormalized;
    }

    /**
     * Creates an empty HitZone with default values.
     */
    public HitZone() {
        this(0, 0, 0, 0, 0.80, 0.90);
    }

    // Getters and Setters
    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    public double getWidth() {
        return width;
    }

    public void setWidth(double width) {
        this.width = width;
    }

    public double getHeight() {
        return height;
    }

    public void setHeight(double height) {
        this.height = height;
    }

    public double getStartNormalized() {
        return startNormalized;
    }

    public void setStartNormalized(double startNormalized) {
        this.startNormalized = startNormalized;
    }

    public double getEndNormalized() {
        return endNormalized;
    }

    public void setEndNormalized(double endNormalized) {
        this.endNormalized = endNormalized;
    }

    /**
     * Checks if a normalized position is within the hit zone.
     */
    public boolean isInHitZone(double normalizedPosition) {
        return normalizedPosition >= startNormalized && normalizedPosition <= endNormalized;
    }

    /**
     * Returns the visual bottom boundary of the hit zone (y + height).
     */
    public double getBottom() {
        return y + height;
    }

    /**
     * Returns the visual right boundary of the hit zone (x + width).
     */
    public double getRight() {
        return x + width;
    }
}
