package com.kwertie.api.gamestate;

import com.fasterxml.jackson.annotation.JsonProperty;

public record TypingGameState(
                @JsonProperty("currentWord") String currentWord,
                @JsonProperty("remainingTime") int remainingTime,
                @JsonProperty("gameEndsAt") long gameEndsAt) implements GameState {
        // record automatically provides getters
}