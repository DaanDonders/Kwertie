package com.kwertie.ui.infrastructure;

import com.kwertie.api.dto.ApiResponse;
import com.kwertie.api.dto.ScoreCalculationRequest;
import com.kwertie.api.dto.ScoreCalculationResponse;
import com.kwertie.api.dto.WordListResponse;
import com.kwertie.ui.domain.*;
import java.net.*;
import java.net.http.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;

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
            e.printStackTrace();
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
                            e.printStackTrace();
                            return null;
                        }
                    });

        } catch (Exception e) {
            e.printStackTrace();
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
                            e.printStackTrace();
                            return null;
                        }
                    });

        } catch (Exception e) {
            e.printStackTrace();
            return CompletableFuture.completedFuture(null);
        }
    }
}