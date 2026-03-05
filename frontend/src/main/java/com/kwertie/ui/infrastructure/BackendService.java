package com.kwertie.ui.infrastructure;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import com.kwertie.api.dto.AddWordRequest;
import com.kwertie.api.dto.AddWordResponse;
import com.kwertie.api.dto.ApiResponse;
import com.kwertie.api.dto.LeaderboardEntryResponse;
import com.kwertie.api.dto.LeaderboardResponse;
import com.kwertie.api.dto.ScoreCalculationRequest;
import com.kwertie.api.dto.ScoreCalculationResponse;
import com.kwertie.api.dto.SubmitScoreRequest;
import com.kwertie.api.dto.WordListResponse;
import com.kwertie.ui.domain.Difficulty;
import com.kwertie.ui.domain.GameMode;

/**
 * BackendService
 *
 * Service-laag voor communicatie met de backend:
 * - Haalt woordenlijsten op
 * - Stuurt scoreberekeningen naar backend
 * - Submit scores + haalt leaderboard op
 * - Generic async GET/POST helpers die ApiResponse<T> verwachten
 */
public class BackendService {

    private static final String BASE_URL = "http://localhost:7001/api";
    private final HttpClient httpClient = HttpClient.newHttpClient();

    // ========================
    // Words / Score calculation
    // ========================

    // Haal woordenlijst synchronously (bij init)
    public List<String> getWords(GameMode gameMode, Difficulty difficulty) {
        try {
            return fetchWordList().join();
        } catch (Exception e) {
            System.err.println(e.getMessage());
            return Collections.emptyList();
        }
    }

    // Haal woordenlijst async van backend
    public CompletableFuture<List<String>> fetchWordList() {
        return get("/wordList", WordListResponse.class)
                .thenApply(resp -> resp != null && resp.getWords() != null
                        ? resp.getWords()
                        : Collections.emptyList());
    }

    /**
     * Stuurt een scoreberekening request naar de backend.
     * Dit gebruikt de generieke post helper.
     * 
     * @param request WordRequest met dummy of echte data
     * @return CompletableFuture met WordResponse van de backend
     */
    // Verstuur scoreberekening naar backend
    public CompletableFuture<ScoreCalculationResponse> calculateScore(ScoreCalculationRequest request) {
        return post("/scores/calculate", request, ScoreCalculationResponse.class);
    }

    // ========================
    // Leaderboard
    // ========================

    /**
     * Submit username + points naar backend.
     * Backend endpoint: POST /api/leaderboard
     *
     * Backend moet JSON terugsturen als ApiResponse (data mag null zijn),
     * omdat post() altijd ApiResponse parse't.
     */
    public CompletableFuture<Void> submitScore(String username, int points) {
        Map<String, Object> body = new HashMap<>();
        SubmitScoreRequest request = new SubmitScoreRequest();
        request.setUsername(username);
        request.setPoints(points);

        return post("/leaderboard", request, SubmitScoreRequest.class).thenApply(r -> null);
    }

    /**
     * Haal leaderboard op.
     * Backend endpoint: GET /api/leaderboard
     *
     * Verwachte backend JSON:
     * {
     *   "status": "success",
     *   "data": {
     *     "entries": [ { "username": "AAA", "points": 10 }, ... ]
     *   }
     * }
     */
    public CompletableFuture<List<LeaderboardEntryResponse>> getLeaderboard() {
        return get("/leaderboard", LeaderboardResponse.class)
                .thenApply(resp -> (resp != null && resp.getEntries() != null)
                        ? resp.getEntries()
                        : Collections.emptyList());
    }


    /**
     * Stuurt een scoreberekening request naar de backend.
     * Dit gebruikt de generieke post helper.
     * 
     * @param request AddWordResponse met dummy of echte data
     * @return CompletableFuture met AddWordResponse van de backend
     */
    public CompletableFuture<AddWordResponse> postWord(AddWordRequest request) {
        return post("/wordList", request, AddWordResponse.class);
    }

    /**
     * Generieke async GET helper die een endpoint ophaalt en parsed naar TResponse.
     * 
     * @param endpoint      pad na de basis-URL
     * @param responseClass klasse van het verwachte response object
     * @param <TResponse>   type van response DTO
     * @return CompletableFuture met TResponse of null bij fout
     */
    public <TResponse> CompletableFuture<TResponse> get(String endpoint, Class<TResponse> responseClass) {
        try {
            HttpRequest httpRequest = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + endpoint))
                    .GET()
                    .build();

            return httpClient.sendAsync(httpRequest, HttpResponse.BodyHandlers.ofString())
                    .thenApply(HttpResponse::body)
                    .thenApply(body -> {
                        try {
                            // (optioneel) debug:
                            // System.out.println("RAW GET " + endpoint + ": " + body);

                            ApiResponse<TResponse> apiResponse = JsonParser.parse(body, responseClass);
                            return apiResponse != null ? apiResponse.getData() : null;
                        } catch (Exception e) {
                            System.err.println(e.getMessage());
                            return null;
                        }
                    });

        } catch (Exception e) {
            System.err.println(e.getMessage());
            return CompletableFuture.completedFuture(null);
        }
    }

    /**
     * Async POST naar backend en parse naar TResponse, verwacht ApiResponse<TResponse>.
     */
    public <TRequest, TResponse> CompletableFuture<TResponse> post(
            String endpoint, TRequest requestBody, Class<TResponse> responseClass) {
        try {
            String json = JsonParser.toJson(requestBody);

            HttpRequest httpRequest = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + endpoint))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            return httpClient.sendAsync(httpRequest, HttpResponse.BodyHandlers.ofString())
                    .thenApply(HttpResponse::body)
                    .thenApply(body -> {
                        try {
                            // (optioneel) debug:
                            // System.out.println("RAW POST " + endpoint + ": " + body);

                            ApiResponse<TResponse> apiResponse = JsonParser.parse(body, responseClass);
                            return apiResponse != null ? apiResponse.getData() : null;
                        } catch (Exception e) {
                            System.err.println(e.getMessage());
                            return null;
                        }
                    });

        } catch (Exception e) {
            System.err.println(e.getMessage());
            return CompletableFuture.completedFuture(null);
        }
    }
}