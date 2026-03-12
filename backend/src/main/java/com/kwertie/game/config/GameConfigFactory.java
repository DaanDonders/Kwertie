package com.kwertie.game.config;

import com.kwertie.game.Enums.Difficulty;
import com.kwertie.game.Enums.GameMode;
import com.kwertie.game.Enums.TypingDifficultyPreset;

public class GameConfigFactory {
    public static GameConfig create(GameMode mode, Difficulty difficulty) {
        return switch (mode) {
            case TYPING -> TypingDifficultyPreset.of(difficulty);
            case FALLING_WORDS -> new FallingWordsConfig();
            case LETTER_HERO -> new LetterHeroConfig();
        };
    }
}
