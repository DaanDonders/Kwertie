package com.kwertie.controller;

import java.util.List;

import com.kwertie.api.dto.ApiResponse;
import com.kwertie.api.dto.wordlist.AddWordRequest;
import com.kwertie.api.dto.wordlist.AddWordResponse;
import com.kwertie.api.dto.wordlist.WordListResponse;
import com.kwertie.database.DatabaseManager;
import com.kwertie.repository.WordListRepository;
import com.kwertie.service.WordListService;

import io.javalin.Javalin;
import io.javalin.http.Context;
import java.sql.SQLException;

/**
 * WordListController
 *
 * Controller-laag:
 * - Verantwoordelijk voor HTTP endpoints / routes voor woordenlijsten
 * - Roept de Service-laag aan voor database logica
 * - Stuurt de woordenlijst terug naar de REST API (JSON)
 *
 * LET OP: Hier doen we géén database queries direct!
 */
public class WordListController {

    private final WordListService wordListService;

    public WordListController() {
        this.wordListService = new WordListService(
                new WordListRepository(DatabaseManager.getDataSource()));
    }

    /**
     * Registreert de HTTP routes bij Javalin
     *
     * @param app De Javalin server waarop routes worden toegevoegd
     */
    public void registerRoutes(Javalin app) {
        app.get("/api/wordList", this::getWords);
        app.post("/api/wordList", this::postWord);
    }

    /**
     * Haalt woorden op uit de database en sorteert op basis van query parameter
     * order=asc, desc of random. Standaard is asc.
     */
    public void getWords(Context ctx) {
        String order = ctx.queryParam("order");
        if (order == null) {
            order = "asc"; // default waarde
        }
        List<String> words;
        try {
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

        } catch (SQLException e) {
            ctx.status(500).json(
                    new ApiResponse<>(null, "Database error: " + e.getMessage()));
        }
    }

    /**
     * Voegt een nieuw woord toe aan de database
     */
    public void postWord(Context ctx) {
        AddWordRequest request = ctx.bodyAsClass(AddWordRequest.class);

        try {
            wordListService.postWord(request.getWord());

            // echo het woord terug in de response
            ctx.status(201).json(
                    new ApiResponse<>(
                            new AddWordResponse(request.getWord()),
                            "success"));

        } catch (SQLException e) {
            ctx.status(500).json(
                    new ApiResponse<>(null, "Database error: " + e.getMessage()));
        }
    }
}