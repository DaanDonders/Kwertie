package com.kwertie.api.dto.game;

public class WordSubmitRequest {

    private String sessionId;
    private String typedWord;

    public String getSessionId() {
        return sessionId;
    }

    public String getTypedWord() {
        return typedWord;
    }
}