package com.kwertie.api.gamestate;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, // use the "type" property to know the subtype
        include = JsonTypeInfo.As.PROPERTY, property = "type" // must be included in JSON
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = TypingGameState.class, name = "TYPING")
// add other modes here in the future:
// @JsonSubTypes.Type(value = FallingWordsGameState.class, name =
// "FALLING_WORDS")
})

public interface GameState {
}
