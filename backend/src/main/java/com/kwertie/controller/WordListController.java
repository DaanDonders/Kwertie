package com.kwertie.controller;

import java.util.List;

import com.kwertie.api.dto.AddWordRequest;
import com.kwertie.api.dto.AddWordResponse;
import com.kwertie.api.dto.ApiResponse;
import com.kwertie.api.dto.WordListResponse;
import com.kwertie.service.WordListService;
import io.javalin.Javalin;
import io.javalin.http.Context;

public class WordListController {

    private final WordListService wordListService;

    public WordListController() {
        this.wordListService = new WordListService();
    }

    // Aanmaken van verschillende URLS voor 1 endpoint wordList.
    // het is mogelijk deze urls aan te roepen in het volgende format
    // /wordList?order=asc
    // Zoals je ziet is wordList de main end-point, vervolgens wordt er door ? een
    // extra stuk url toegevoegd via queryParam.
    // Daarna wordt er door = een toewijzing gedaan.

    public void registerRoutes(Javalin app) {
        app.get("/api/wordList", this::getWords);
        // allow clients to add a new word to the list
        app.post("/api/wordList", this::postWord);
    }

    public void getWords(Context ctx) {

        String order = ctx.queryParam("order");

        if (order == null) {
            order = "asc"; // default waarde
        }

        List<String> words;

        switch (order.toLowerCase()) {
            case "asc":
                words = wordListService.getAllWordsAscending();
                break;
            case "desc":
                words = wordListService.getAllWordsDescending();
                break;
            case "random":
                words = wordListService.getAllWordsRandom();
                break;
            default:
                ctx.status(400).json(
                        new ApiResponse<>("Ongeldige order parameter", "error"));
                return;
        }

        ctx.json(
                new ApiResponse<>(
                        new WordListResponse(words),
                        "success"));
    }

    public void postWord(Context ctx){
        System.out.println("controller post");

        AddWordRequest request = ctx.bodyAsClass(AddWordRequest.class);
        // perform service action
        wordListService.postWordService(request.getWord());
        // echo the word back in the response
        ctx.json(
                new ApiResponse<>(
                    new AddWordResponse(request.getWord()),
                    "success"));
    
        
    }
}