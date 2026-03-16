package com.kwertie.api.gamestate;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.kwertie.api.gamestate.typing.TypingGameState;
import com.kwertie.api.gamestate.typinghero.TypingHeroGameState;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, // use the "type" property to know the subtype
        include = JsonTypeInfo.As.PROPERTY, property = "type" // must be included in JSON
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = TypingGameState.class, name = "TYPING"),
        @JsonSubTypes.Type(value = TypingHeroGameState.class, name = "TYPING_HERO")
// add other modes here in the future:
// @JsonSubTypes.Type(value = FallingWordsGameState.class, name =
// "FALLING_WORDS")
})

public interface GameState {
}
