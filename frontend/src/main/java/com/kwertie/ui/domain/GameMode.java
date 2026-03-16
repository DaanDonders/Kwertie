package com.kwertie.ui.domain;

/**
 * GameMode
 *
 * Enum voor game modes:
 * - Bevat naam en FXML pad voor elke mode
 * - Wordt gebruikt door controllers en navigation manager
 */
public enum GameMode {

    TYPING(
            "TYPING",
            "/screens/modes/typing/TypingPlaying.fxml"),
    TYPING_RESULT(
            "TYPING RESULT",
            "/screens/modes/typing/TypingResult.fxml"),
    FALLING_WORDS(
            "FALLING WORDS",
            "/screens/modes/fallingwords/FallingWordsPlaying.fxml"),
    TYPING_HERO(
            "TYPING HERO",
            "/screens/modes/guitarhero/TypingHeroPlaying.fxml");

    private final String displayName;
    private final String playingViewPath;

    GameMode(String displayName, String playingViewPath) {
        this.displayName = displayName;
        this.playingViewPath = playingViewPath;
    }

    public String getPlayingViewPath() {
        return playingViewPath;
    }

    @Override
    public String toString() {
        // Wordt getoond in ChoiceBox in de UI
        return displayName;
    }
}