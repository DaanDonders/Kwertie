package com.kwertie.api.gamestate.typinghero;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public record LaneState(
        @JsonProperty("laneIndex") int laneIndex,
        @JsonProperty("letters") List<FallingLetterState> letters) {

}
