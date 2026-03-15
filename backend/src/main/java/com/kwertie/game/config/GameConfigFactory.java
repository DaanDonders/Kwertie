package com.kwertie.game.config;

import com.kwertie.game.enums.Difficulty;
import com.kwertie.game.enums.GameMode;
import com.kwertie.game.enums.TypingDifficultyPreset;
import com.kwertie.game.enums.TypingHeroDifficultyPreset;
import com.kwertie.game.config.fallingwords.FallingWordsConfig;

public class GameConfigFactory {
    public static GameConfig create(GameMode mode, Difficulty difficulty) {
        return switch (mode) {
            case TYPING -> TypingDifficultyPreset.of(difficulty);
            case FALLING_WORDS -> new FallingWordsConfig();
            case TYPING_HERO -> TypingHeroDifficultyPreset.of(difficulty);
        };
    }
}
