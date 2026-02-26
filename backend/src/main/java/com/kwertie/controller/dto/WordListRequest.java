package com.kwertie.controller.dto;
import java.util.List;

public class WordListRequest {


    
    private List<String> wordList;
    
    public List<String>getWordList() {
        return wordList;
    }

    public void setWordList(List<String> wordList){
        this.wordList = wordList;
    }


}

