package com.kwertie.ui.game;

import javafx.util.Duration;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;

public class GameTimer {
    private final GameTimerConfig config;
    private final IntegerProperty timeLeft = new SimpleIntegerProperty();
    private Timeline countdownTimeline;

    private Runnable onExpired;

    public GameTimer(GameTimerConfig config) {
        this.config = config;
    }

    public void startTimer() {
        timeLeft.set(config.getDefaultTime());

        countdownTimeline = new Timeline(
                new KeyFrame(Duration.seconds(1), e -> {
                    timeLeft.set(timeLeft.get() - 1);
                    if (timeLeft.get() <= 0) {
                        stop();
                        if (onExpired != null) {
                            onExpired.run();
                        }
                    }
                }));

        countdownTimeline.setCycleCount(Timeline.INDEFINITE);
        countdownTimeline.play();
    }

    public void stop() {
        if (countdownTimeline != null) {
            countdownTimeline.stop();
        }
    }

    public void reset() {
        stop();
        timeLeft.set(config.getDefaultTime());
    }

    public void applyTimeReward() {
        timeLeft.set(Math.max(0, timeLeft.get() + config.getCorrectInputAddition()));
        System.out.println("time left apply reward time: " + timeLeft);
    }

    public void applyTimePenalty() {
        timeLeft.set(Math.max(0, timeLeft.get() - config.getWrongInputDeduction()));
        System.out.println("time left penalty time: " + timeLeft);
    }

    public IntegerProperty timeLeftProperty() {
        return timeLeft;
    }

    public void setOnExpired(Runnable onExpired) {
        this.onExpired = onExpired;
    }
}
