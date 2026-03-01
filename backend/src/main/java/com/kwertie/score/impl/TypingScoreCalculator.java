package com.kwertie.score.impl;

import com.kwertie.score.GameSession;
import com.kwertie.score.Score;
import com.kwertie.score.ScoreCalculator;

public class TypingScoreCalculator implements ScoreCalculator {
    @Override
    public Score calculate(GameSession session) {

        int baseScore = session.getSuccessfulWords() * 10;
        int penalty = session.getMissedWords() * 5;

        int finalScore = baseScore - penalty;

        String breakdown = "Base: " + baseScore + " - Penalty: " + penalty;

        return new Score(finalScore, breakdown);
    }
}
