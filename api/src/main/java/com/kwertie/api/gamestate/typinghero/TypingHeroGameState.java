package com.kwertie.api.gamestate.typinghero;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.kwertie.api.gamestate.GameState;

public record TypingHeroGameState(

        @JsonProperty("lanes") List<LaneState> lanes,
        @JsonProperty("hitWindowStart") double hitWindowStart,
        @JsonProperty("hitWindowEnd") double hitWindowEnd,
        @JsonProperty("misses") int misses,
        @JsonProperty("score") int score,
        @JsonProperty("timeAlive") double timeAlive,
        @JsonProperty("gameOver") boolean gameOver

) implements GameState {
}
