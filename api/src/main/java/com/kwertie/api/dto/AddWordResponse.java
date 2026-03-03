package com.kwertie.api.dto;


public class AddWordResponse {

    private String word;

    public AddWordResponse() {
    }

    public AddWordResponse(String word) {
        this.word = word;
    }

    public String getWord() {
        return word;
    }

    public void setWord(String word) {
        this.word = word;
    }
}
