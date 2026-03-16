package com.kwertie.game;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.kwertie.Application;
import com.kwertie.api.dto.ApiResponse;
import io.javalin.Javalin;
import org.junit.jupiter.api.*;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class GameFlowTest {

    private Javalin app;
    private HttpClient client;
    private Gson gson;

    @BeforeAll
    void setup() {
        app = Application.createApp();
        app.start(0); // random free port
        client = HttpClient.newHttpClient();
        gson = new Gson();
    }

    @AfterAll
    void teardown() {
        if (app != null) {
            app.stop();
        }
    }

    @Test
    void testFullGameFlow() throws Exception {
        int port = app.port();
        String baseUrl = "http://localhost:" + port;

        // 1️⃣ Start a new game
        String startJson = "{\"gameMode\":\"TYPING\",\"difficulty\":\"EASY\"}";
        HttpRequest startRequest = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/game/start"))
                .POST(HttpRequest.BodyPublishers.ofString(startJson))
                .header("Content-Type", "application/json")
                .build();

        HttpResponse<String> startResponse = client.send(startRequest, HttpResponse.BodyHandlers.ofString());
        ApiResponse<JsonObject> startApi = gson.fromJson(startResponse.body(), ApiResponse.class);

        JsonObject startData = gson.toJsonTree(startApi.getData()).getAsJsonObject();
        String sessionId = startData.get("sessionId").getAsString();
        String firstWord = startData.get("currentWord").getAsString();

        assertNotNull(sessionId);
        assertNotNull(firstWord);

        // 2️⃣ Submit first word correctly
        String submitJson = "{\"sessionId\":\"" + sessionId + "\",\"typedWord\":\"" + firstWord + "\"}";
        HttpRequest submitRequest = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/game/submit"))
                .POST(HttpRequest.BodyPublishers.ofString(submitJson))
                .header("Content-Type", "application/json")
                .build();

        HttpResponse<String> submitResponse = client.send(submitRequest, HttpResponse.BodyHandlers.ofString());
        ApiResponse<JsonObject> submitApi = gson.fromJson(submitResponse.body(), ApiResponse.class);

        JsonObject submitData = gson.toJsonTree(submitApi.getData()).getAsJsonObject();
        String nextWord = submitData.get("currentWord").getAsString();
        int scoreAfterFirst = submitData.get("score").getAsInt();

        assertNotNull(nextWord);
        assertTrue(scoreAfterFirst > 0);

        // 3️⃣ Submit second word incorrectly
        String wrongWord = "WRONGWORD";
        String submitJson2 = "{\"sessionId\":\"" + sessionId + "\",\"typedWord\":\"" + wrongWord + "\"}";
        HttpRequest submitRequest2 = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/game/submit"))
                .POST(HttpRequest.BodyPublishers.ofString(submitJson2))
                .header("Content-Type", "application/json")
                .build();

        HttpResponse<String> submitResponse2 = client.send(submitRequest2, HttpResponse.BodyHandlers.ofString());
        ApiResponse<JsonObject> submitApi2 = gson.fromJson(submitResponse2.body(), ApiResponse.class);

        JsonObject submitData2 = gson.toJsonTree(submitApi2.getData()).getAsJsonObject();
        int scoreAfterSecond = submitData2.get("score").getAsInt();

        // Score should not decrease below zero in this example (depends on calculator)
        assertTrue(scoreAfterSecond >= 0);

        // 4️⃣ End game
        HttpRequest endRequest = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/game/end?sessionId=" + sessionId))
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();

        HttpResponse<String> endResponse = client.send(endRequest, HttpResponse.BodyHandlers.ofString());
        ApiResponse<JsonObject> endApi = gson.fromJson(endResponse.body(), ApiResponse.class);

        JsonObject endData = gson.toJsonTree(endApi.getData()).getAsJsonObject();
        int finalScore = endData.get("value").getAsInt();

        assertTrue(finalScore >= scoreAfterSecond);

        System.out.println("Full game flow test completed. Final score: " + finalScore);
    }
}