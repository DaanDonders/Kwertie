package com.kwertie.api.gamestate.typing;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.kwertie.api.gamestate.GameState;

public record TypingGameState(
                @JsonProperty("currentWord") String currentWord,
                @JsonProperty("remainingTime") int remainingTime,
                @JsonProperty("gameEndsAt") long gameEndsAt) implements GameState {
        // record automatically provides getters
}