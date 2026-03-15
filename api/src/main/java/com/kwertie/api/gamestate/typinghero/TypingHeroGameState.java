package com.kwertie.api.gamestate.typinghero;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.kwertie.api.gamestate.GameState;

public record TypingHeroGameState(

                @JsonProperty("lanes") List<LaneState> lanes,
                @JsonProperty("misses") int misses,
                @JsonProperty("timeAlive") double timeAlive,
                @JsonProperty("gameOver") boolean gameOver

) implements GameState {
}
