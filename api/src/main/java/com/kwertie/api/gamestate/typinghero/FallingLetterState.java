package com.kwertie.api.gamestate.typinghero;

import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonProperty;

public record FallingLetterState(

        @JsonProperty("id") UUID id,
        @JsonProperty("character") char character,
        @JsonProperty("laneIndex") int laneIndex,
        @JsonProperty("spawnTime") long spawnTime,
        @JsonProperty("speed") double speed) {
}
