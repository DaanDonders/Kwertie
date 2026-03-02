/**
 * BackendService
 * 
 * Deze klasse verzorgt alle communicatie met de backend API.
 * Alle HTTP GET requests worden hier afgehandeld.
 * Controllers hoeven dus niet zelf HTTP of JSON te verwerken.
 */
package com.kwertie.ui.infrastructure;

import com.kwertie.api.dto.ApiResponse;
import com.kwertie.api.dto.ScoreCalculationRequest;
import com.kwertie.api.dto.ScoreCalculationResponse;
import com.kwertie.api.dto.WordListResponse;
import com.kwertie.api.dto.AddWordRequest;
import com.kwertie.api.dto.AddWordResponse;
import com.kwertie.ui.domain.*;
import java.net.*;
import java.io.*;
import java.net.http.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;

/**
 * Serviceklasse die verantwoordelijk is voor alle communicatie met de backend.
 * Behandelt zowel het ophalen van woorden als het versturen van scoredata.
 */
public class BackendService implements WordProvider {

    // Basis-URL van de backend API
    private static final String BASE_URL = "http://localhost:7001/api";
    private final HttpClient httpClient = HttpClient.newHttpClient();

    /**
     * Haalt een lijst van woorden op voor een bepaalde game mode en difficulty.
     * Voor nu wordt alleen fetchWordList() gebruikt, maar later kan het uitgebreid
     * worden.
     */
    @Override
    public List<String> getWords(GameMode gameMode, Difficulty difficulty) {
        try {
            // Synchrone call voor compatibiliteit, gebruik getWordsAsync() voor async
            return fetchWordList().join();
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    /**
     * Haalt de lijst met woorden op van de backend via async GET.
     * 
     * @return CompletableFuture met lijst van woorden
     */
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
    public CompletableFuture<ScoreCalculationResponse> calculateScore(ScoreCalculationRequest request) {
        return post("/scores/calculate", request, ScoreCalculationResponse.class);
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

    /**
     * Generieke async POST helper.
     * Stuurt een DTO naar de backend en parseert de ApiResponse naar TResponse.
     * 
     * @param endpoint      pad na de basis-URL (bijv. "/api/scores/calculate")
     * @param requestBody   DTO die naar backend gestuurd wordt
     * @param responseClass Klasse van het verwachte response object
     * @param <TRequest>    type van de request DTO
     * @param <TResponse>   type van de response DTO
     * @return CompletableFuture met het geparsed TResponse object; null bij fout
     */
    public <TRequest, TResponse> CompletableFuture<TResponse> post(
            String endpoint,
            TRequest requestBody,
            Class<TResponse> responseClass) {
        try {
            // Zet request DTO om naar JSON
            String json = JsonParser.toJson(requestBody);

            // Bouw een HTTP POST request
            HttpRequest httpRequest = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + endpoint))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();
                    

            // Verstuur async en parse de response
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

    /**
     * Voert een HTTP GET request uit naar het opgegeven endpoint.
     * Dit is momenteel synchrone methode; blokkeert de thread.
     * 
     * @param endpoint pad na de basis-URL (bijv. "/wordList")
     * @return response body als String
     * @throws Exception bij netwerk- of leesfouten
     */
    private String performGet(String endpoint) throws Exception {
        URL url = new URL(BASE_URL + endpoint);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("GET");

        BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
        String response = reader.readLine();
        reader.close();

        return response;
    }
}