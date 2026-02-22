package com.kwertie.service;

import com.kwertie.score.*;

public class ScoreService {

    private final ScoreCalculatorFactory factory = new ScoreCalculatorFactory();

    public Score calculateScore(GameSession session) {

        ScoreCalculator calculator = factory.getCalculator(session.getGameMode());

        return calculator.calculate(session);
    }

}
