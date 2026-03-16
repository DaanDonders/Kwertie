package com.kwertie.api.dto.wordlist;

public class AddWordRequest {
    private String word;

    public AddWordRequest() {
    }

    public AddWordRequest(String word) {
        this.word = word;
    }

    public String getWord() {
        return word;
    }

    // standard setter name so Jackson can bind the property correctly
    public void setWord(String word) {
        this.word = word;
    }
}
