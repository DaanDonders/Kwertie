package com.kwertie.service;

import com.kwertie.game.session.GameSession;
import com.kwertie.score.*;

/**
 * Serviceklasse verantwoordelijk voor het berekenen van een score.
 * Bepaalt op basis van de gekozen game mode welke ScoreCalculator gebruikt moet
 * worden.
 * Delegeert de daadwerkelijke berekening aan de juiste calculator via de
 * factory.
 */
public class ScoreService {

    private final ScoreCalculatorFactory factory = new ScoreCalculatorFactory();

    public Score calculateScore(GameSession session) {

        ScoreCalculator calculator = factory.getCalculator(session.getGameMode());

        return calculator.calculate(session);
    }
}