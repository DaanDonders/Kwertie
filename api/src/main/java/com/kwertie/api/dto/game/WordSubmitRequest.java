package com.kwertie.api.dto.game;

public class WordSubmitRequest {

    private String sessionId;
    private String typedWord;

    public WordSubmitRequest() {
    }

    public String getSessionId() {
        return sessionId;
    }

    public String getTypedWord() {
        return typedWord;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public void setTypedWord(String typedWord) {
        this.typedWord = typedWord;
    }
}