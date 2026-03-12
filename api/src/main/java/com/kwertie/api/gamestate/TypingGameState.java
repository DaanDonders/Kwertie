package com.kwertie.api.gamestate;

public record TypingGameState(String currentWord, int remainingTime) implements GameState {
}