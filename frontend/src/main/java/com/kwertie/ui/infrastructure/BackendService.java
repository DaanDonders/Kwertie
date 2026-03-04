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

import com.kwertie.api.dto.ApiResponse;
import com.kwertie.api.dto.ScoreCalculationRequest;
import com.kwertie.api.dto.ScoreCalculationResponse;
import com.kwertie.api.dto.WordListResponse;
import com.kwertie.ui.domain.Difficulty;
import com.kwertie.ui.domain.GameMode;

/**
 * BackendService
 *
 * Service-laag voor communicatie met de backend:
 * - Haalt woordenlijsten op
 * - Stuurt scoreberekeningen naar backend
 * - Bevat generieke async GET/POST helpers
 */
public class BackendService {

    private static final String BASE_URL = "http://localhost:7001/api";
    private final HttpClient httpClient = HttpClient.newHttpClient();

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

    // Verstuur scoreberekening naar backend
    public CompletableFuture<ScoreCalculationResponse> calculateScore(ScoreCalculationRequest request) {
        return post("/scores/calculate", request, ScoreCalculationResponse.class);
    }

    // ========================
    // Leaderboard (nieuw)
    // ========================

    /**
     * Submit username + points naar backend.
     * Backend endpoint: POST /api/leaderboard
     *
     * Let op: jouw backend moet een ApiResponse wrapper teruggeven (data mag null/{} zijn),
     * omdat de post() helper altijd ApiResponse parse't.
     */
    public CompletableFuture<Void> submitScore(String username, int points) {
        Map<String, Object> body = new HashMap<>();
        body.put("username", username);
        body.put("points", points);

        // We hebben geen response-data nodig
        return post("/leaderboard", body, Object.class).thenApply(r -> null);
    }

    /**
     * Haal leaderboard op (gesorteerd vanuit backend).
     * Backend endpoint: GET /api/leaderboard
     *
     * Verwachte backend JSON (via ApiResponse):
     * {
     *   "data": {
     *     "entries": [ { "username": "AAA", "points": 10 }, ... ]
     *   }
     * }
     */
    public CompletableFuture<List<LeaderboardEntryDto>> getLeaderboard() {
        return get("/leaderboard", LeaderboardResponse.class)
                .thenApply(resp -> (resp != null && resp.getEntries() != null)
                        ? resp.getEntries()
                        : Collections.emptyList());
    }

    // DTO voor response data
    public static class LeaderboardResponse {

        private List<LeaderboardEntryDto> entries;

        public List<LeaderboardEntryDto> getEntries() {
            return entries;
        }

        public void setEntries(List<LeaderboardEntryDto> entries) {
            this.entries = entries;
        }
    }

    // DTO voor individuele leaderboard entries
    public static class LeaderboardEntryDto {

        private String username;
        private int points;

        public String getUsername() {
            return username;
        }

        public int getPoints() {
            return points;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public void setPoints(int points) {
            this.points = points;
        }
    }

    // ========================
    // Generic HTTP helpers
    // ========================

    // Async GET naar backend en parse naar TResponse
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
                            ApiResponse<TResponse> apiResponse = JsonParser.parse(body, responseClass);
                            return apiResponse.getData();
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

    // Async POST naar backend en parse naar TResponse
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
                            ApiResponse<TResponse> apiResponse = JsonParser.parse(body, responseClass);
                            return apiResponse.getData();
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