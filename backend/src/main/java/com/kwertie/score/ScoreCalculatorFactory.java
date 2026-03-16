package com.kwertie.score;

import com.kwertie.configuration.GameMode;
import com.kwertie.score.impl.FallingWordsScoreCalculator;
import com.kwertie.score.impl.LetterHeroScoreCalculator;
import com.kwertie.score.impl.TypingScoreCalculator;

/**
 * Factoryklasse voor het aanmaken van de juiste ScoreCalculator.
 * Selecteert op basis van de gekozen GameMode de bijbehorende implementatie.
 * Centraliseert de het creëren van ScoreCalculator implementaties zodat de
 * service geen concrete klassen hoeft te kennen.
 */
public class ScoreCalculatorFactory {
    public ScoreCalculator getCalculator(GameMode gameMode) {

        return switch (gameMode) {
            case TYPING -> new TypingScoreCalculator();
            case FALLING_WORDS -> new FallingWordsScoreCalculator();
            case LETTER_HERO -> new LetterHeroScoreCalculator(); 
        };
    }
}
