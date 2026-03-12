package com.kwertie.score.impl;

import com.kwertie.game.session.GameSession;
import com.kwertie.game.session.GameStats;
import com.kwertie.score.Score;
import com.kwertie.score.ScoreCalculator;

public class TypingScoreCalculator implements ScoreCalculator {

    @Override
    public Score calculate(GameSession session) {

        GameStats stats = session.getStats();

        int baseScore = stats.getSuccessfulWords() * 10;
        int penalty = stats.getMissedWords() * 5;

        int finalScore = baseScore - penalty;

        String breakdown = "Base: " + baseScore +
                " - Penalty: " + penalty;

        return new Score(finalScore, breakdown);
    }
}
