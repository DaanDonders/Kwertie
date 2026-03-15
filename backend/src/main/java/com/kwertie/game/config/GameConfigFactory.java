package com.kwertie.game.config;

import com.kwertie.game.enums.Difficulty;
import com.kwertie.game.enums.GameMode;
import com.kwertie.game.enums.TypingDifficultyPreset;
import com.kwertie.game.config.fallingwords.FallingWordsConfig;
import com.kwertie.game.config.typinghero.TypingHeroConfig;

public class GameConfigFactory {
    public static GameConfig create(GameMode mode, Difficulty difficulty) {
        return switch (mode) {
            case TYPING -> TypingDifficultyPreset.of(difficulty);
            case FALLING_WORDS -> new FallingWordsConfig();
            case TYPING_HERO -> new TypingHeroConfig();
        };
    }
}
