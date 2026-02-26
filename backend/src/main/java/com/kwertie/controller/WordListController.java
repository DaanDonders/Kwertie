package com.kwertie.controller;

import com.kwertie.service.WordListService;
import io.javalin.Javalin;
import io.javalin.http.Context;

public class WordListController {

    private final WordListService wordListService;

    public WordListController() {
        this.wordListService =  new WordListService();
    }
    
    //Aanmaken van verschillende URLS voor 1 endpoint wordList.
    // het is mogelijk deze urls aan te roepen in het volgende format /wordList?order=asc
    //Zoals je ziet is wordList de main end-point, vervolgens wordt er door ? een extra stuk url toegevoegd via queryParam.
    //Daarna wordt er door = een toewijzing gedaan.
    
    public void registerRoutes(Javalin app) {
        app.get("/wordList", this::getWords);
    }

    public void getWords(Context ctx) {

    String order = ctx.queryParam("order");

    if (order == null) {
        order = "asc"; // default waarde
    }
        switch (order.toLowerCase()) {
            case "asc":
                ctx.json(wordListService.getAllWordsAscending());
                break;
            case "desc":
                ctx.json(wordListService.getAllWordsDescending());
                break;
            case "random":
                ctx.json(wordListService.getAllWordsRandom());
                break;
            default:
                ctx.status(400).result("Ongeldige order parameter");
        }
    }

}




