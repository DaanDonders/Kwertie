package com.kwertie.score.impl;

import com.kwertie.game.session.GameSession;
import com.kwertie.score.Score;
import com.kwertie.score.ScoreCalculator;

public class FallingWordsScoreCalculator implements ScoreCalculator {

    @Override
    public Score calculate(GameSession session) {

        int baseScore = session.getStats().getSuccessfulWords() * 10;
        int penalty = session.getStats().getMissedWords() * 5;

        int finalScore = baseScore - penalty;

        String breakdown = "Base: " + baseScore +
                " - Penalty: " + penalty;

        return new Score(finalScore, breakdown);
    }
}
