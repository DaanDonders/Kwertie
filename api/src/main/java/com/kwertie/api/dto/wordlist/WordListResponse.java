package com.kwertie.api.dto.wordlist;

import java.util.List;

public class WordListResponse {

    private List<String> words;

    /** Default constructor nodig voor Jackson */
    public WordListResponse() {
    }

    public WordListResponse(List<String> words) {
        this.words = words;
    }

    public List<String> getWords() {
        return words;
    }
}