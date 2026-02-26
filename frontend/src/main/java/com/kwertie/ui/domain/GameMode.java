package com.kwertie.ui.domain;

public enum GameMode {

    TYPING(
            "Typing",
            "/screens/modes/typing/TypingPlaying.fxml"),

    FALLING_WORDS(
            "Falling Words",
            "/screens/modes/fallingwords/FallingWordsPlaying.fxml");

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
        return displayName;// ChoiceBox toont deze waarde in plaats van de enum constant naam
    }
}