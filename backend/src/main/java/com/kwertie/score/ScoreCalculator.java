package com.kwertie.score;

import com.kwertie.game.session.GameSession;

public interface ScoreCalculator {
    Score calculate(GameSession session);
}
