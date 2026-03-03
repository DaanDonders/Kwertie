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
            "Typing",
            "/screens/modes/typing/TypingPlaying.fxml"),
    TYPING_RESULT(
            "Typing Result",
            "/screens/modes/typing/TypingResult.fxml"),
    FALLING_WORDS(
            "Falling Words",
            "/screens/modes/fallingwords/FallingWordsPlaying.fxml"),
    GUITAR_HERO(
            "Letter Hero",
            "/screens/modes/guitarhero/GuitarHeroPlaying.fxml");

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