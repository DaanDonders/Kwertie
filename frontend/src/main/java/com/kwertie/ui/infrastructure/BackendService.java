package com.kwertie.ui.infrastructure;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import com.fasterxml.jackson.core.type.TypeReference;
import com.kwertie.api.dto.ApiResponse;
import com.kwertie.api.dto.game.GameStartRequest;
import com.kwertie.api.dto.game.GameUpdate;
import com.kwertie.api.dto.game.LetterHitRequest;
import com.kwertie.api.dto.game.WordSubmitRequest;
import com.kwertie.api.dto.leaderboard.LeaderboardResponse;
import com.kwertie.api.dto.leaderboard.SubmitScoreRequest;
import com.kwertie.api.dto.score.ScoreCalculationRequest;
import com.kwertie.api.dto.score.ScoreCalculationResponse;
import com.kwertie.api.dto.wordlist.AddWordRequest;
import com.kwertie.api.dto.wordlist.AddWordResponse;
import com.kwertie.api.dto.wordlist.WordListResponse;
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

    // ========================
    // Word list
    // ========================

    public CompletableFuture<List<String>> fetchWordList() {
        return get("/wordList", new TypeReference<ApiResponse<WordListResponse>>() {
        })
                .thenApply(resp -> resp != null && resp.getWords() != null
                        ? resp.getWords()
                        : Collections.emptyList());
    }

    public CompletableFuture<AddWordResponse> postWord(AddWordRequest request) {
        return post("/wordList", request, new TypeReference<ApiResponse<AddWordResponse>>() {
        });
    }

    // ========================
    // Score calculation
    // ========================

    public CompletableFuture<ScoreCalculationResponse> calculateScore(ScoreCalculationRequest request) {
        return post("/scores/calculate", request,
                new TypeReference<ApiResponse<ScoreCalculationResponse>>() {
                });
    }

    // ========================
    // Typing Game
    // ========================

    public CompletableFuture<GameUpdate> startGame(GameStartRequest request) {
        return post("/game/start", request,
                new TypeReference<ApiResponse<GameUpdate>>() {
                });
    }

    public CompletableFuture<GameUpdate> submitWord(WordSubmitRequest request) {
        String endpoint = "/game/input?sessionId=" + request.getSessionId();
        return post(endpoint, request,
                new TypeReference<ApiResponse<GameUpdate>>() {
                });
    }

    public CompletableFuture<ScoreCalculationResponse> endGame(UUID sessionId) {

        String endpoint = "/game/end?sessionId=" + sessionId;

        return post(endpoint, null,
                new TypeReference<ApiResponse<ScoreCalculationResponse>>() {
                });
    }

    // ------------------------
    // TypingHero / Letter Hero
    // ------------------------
    public CompletableFuture<GameUpdate> submitLetter(LetterHitRequest request) {
        String endpoint = "/game/input?sessionId=" + request.sessionId();
        return post(endpoint, request, new TypeReference<ApiResponse<GameUpdate>>() {
        });
    }

    public CompletableFuture<GameUpdate> getGameState(UUID sessionId) {
        String endpoint = "/game/state?sessionId=" + sessionId;
        return get(endpoint, new TypeReference<ApiResponse<GameUpdate>>() {
        });
    }

    // ========================
    // Leaderboard
    // ========================

    /**
     * Submit username + points naar backend en ontvang direct de updated top
     * leaderboard + player rank
     */
    public CompletableFuture<LeaderboardResponse> submitScore(SubmitScoreRequest request) {
        return post("/leaderboard/submit", request,
                new TypeReference<ApiResponse<LeaderboardResponse>>() {
                });
    }

    /**
     * Haal top leaderboard voor specifieke game mode
     */
    public CompletableFuture<LeaderboardResponse> fetchTopLeaderboard(String gameMode) {
        String endpoint = "/leaderboard/" + gameMode;
        return get(endpoint, new TypeReference<ApiResponse<LeaderboardResponse>>() {
        });
    }

    // ------------------------
    // Async GET method
    // ------------------------
    public <TResponse> CompletableFuture<TResponse> get(String endpoint,
            TypeReference<ApiResponse<TResponse>> typeRef) {
        try {
            HttpRequest httpRequest = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + endpoint))
                    .GET()
                    .build();

            return httpClient.sendAsync(httpRequest, HttpResponse.BodyHandlers.ofString())
                    .thenApply(HttpResponse::body)
                    .thenApply(body -> {
                        try {
                            // Debug: raw JSON
                            // System.out.println("RAW GET " + endpoint + ": " + body);

                            ApiResponse<TResponse> apiResponse = JsonParser.parse(body, typeRef);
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

    // ------------------------
    // Async POST method
    // ------------------------
    public <TRequest, TResponse> CompletableFuture<TResponse> post(
            String endpoint, TRequest requestBody, TypeReference<ApiResponse<TResponse>> typeRef) {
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
                            // Debug: raw JSON
                            // System.out.println("RAW POST " + endpoint + ": " + body);

                            ApiResponse<TResponse> apiResponse = JsonParser.parse(body, typeRef);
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