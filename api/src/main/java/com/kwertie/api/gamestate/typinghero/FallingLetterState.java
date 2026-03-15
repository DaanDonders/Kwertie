package com.kwertie.api.gamestate.typinghero;

import com.fasterxml.jackson.annotation.JsonProperty;

public record FallingLetterState(

                @JsonProperty("letter") char letter,
                @JsonProperty("laneIndex") int laneIndex,
                @JsonProperty("position") double position) {

}
