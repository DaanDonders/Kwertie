package com.kwertie.score.impl;

import com.kwertie.game.session.GameSession;
import com.kwertie.score.Score;
import com.kwertie.score.ScoreCalculator;

public class FallingWordsScoreCalculator implements ScoreCalculator {

    @Override
    public Score calculate(GameSession session) {

        int baseScore = session.getStats().getSuccessfulWords() * 10;
        int timeBonus = (int) session.getStats().getRemainingTime() * 2;
        int penalty = session.getStats().getMissedWords() * 5;

        int finalScore = baseScore + timeBonus - penalty;

        String breakdown = "Base: " + baseScore +
                " + Time bonus: " + timeBonus +
                " - Penalty: " + penalty;

        return new Score(finalScore, breakdown);
    }
}
