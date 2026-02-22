package com.kwertie.score;

import com.kwertie.configuration.GameMode;
import com.kwertie.score.impl.FallingWordsScoreCalculator;

public class ScoreCalculatorFactory {
    public ScoreCalculator getCalculator(GameMode gameMode) {

        return switch (gameMode) {
            case FALLING_WORDS -> new FallingWordsScoreCalculator();
        };
    }
}
