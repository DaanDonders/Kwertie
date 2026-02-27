package com.kwertie.ui.infrastructure;

import com.kwertie.api.dto.ApiResponse;
import com.kwertie.api.dto.WordListResponse;
import com.kwertie.ui.infrastructure.JsonParser;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Collections;
import java.util.List;

import com.kwertie.ui.domain.Difficulty;
import com.kwertie.ui.domain.GameMode;

/**
 * BackendService
 * 
 * Deze klasse verzorgt alle communicatie met de backend API.
 * Alle HTTP GET requests worden hier afgehandeld.
 * Controllers hoeven dus niet zelf HTTP of JSON te verwerken.
 */
public class BackendService implements WordProvider {

    // Basis-URL van de backend API
    private static final String BASE_URL = "http://localhost:7001/api";

    @Override
    public List<String> getWords(GameMode gameMode, Difficulty difficulty) {
        // return the word list based on game mode and difficulty
        // you can later extend this to different variants
        return fetchWordList();
    }

    /**
     * Haalt de lijst met woorden op van de backend.
     * 
     * @return een lijst van Strings met woorden; lege lijst bij fout
     */
    public List<String> fetchWordList() {
        try {
            String responseJson = performGet("/wordList");

            ApiResponse<WordListResponse> apiResponse = JsonParser.parse(responseJson, WordListResponse.class);

            return apiResponse.getData() != null ? apiResponse.getData().getWords() : Collections.emptyList();

        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    /**
     * Voert een HTTP GET request uit naar het opgegeven endpoint.
     * 
     * @param endpoint het pad na de basis-URL (bijv. "/list")
     * @return de body van de HTTP response als String
     * @throws Exception bij netwerk- of leesfouten
     */
    private String performGet(String endpoint) throws Exception {
        URL url = new URL(BASE_URL + endpoint);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("GET");

        // Lees de response van de backend
        BufferedReader reader = new BufferedReader(
                new InputStreamReader(connection.getInputStream()));
        String response = reader.readLine();
        reader.close();

        return response;
    }
}