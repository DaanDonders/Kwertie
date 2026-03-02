package com.kwertie.service;

import com.kwertie.service.WordListService;
import com.kwertie.repository.WordListRepository;

import java.util.Comparator;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

//Class die zorgt voor logica voor sorteren van lijst
//Uitbreidingen mogelijk in aparte module, voor nu in service gelaten.
public class WordListService {

    WordListRepository wordListRepository = new WordListRepository();
    private final List<String> wordList = wordListRepository.getAllWords();

    public List<String> getAllWordsAscending() {
        List<String> wordsSmallBig = new ArrayList<>(wordList);
        wordsSmallBig.sort(Comparator.comparingInt(String::length));

        return wordsSmallBig;
    }

    // method sorteert lijst van moeilijk naar makkelijk
    public List<String> getAllWordsDescending() {
        List<String> wordsBigSmall = new ArrayList<>(wordList);
        wordsBigSmall.sort(Comparator.comparingInt(String::length).reversed());

        return wordsBigSmall;
    }

    public List<String> getAllWordsRandom() {
        List<String> wordsRandom = new ArrayList<>(wordList);
        Collections.shuffle(wordsRandom);
        return wordsRandom;
    }

    public void postWordService(String word){
        wordListRepository.postWordDB(word);
    }
}
