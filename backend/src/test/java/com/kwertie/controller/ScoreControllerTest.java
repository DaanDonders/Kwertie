package com.kwertie.controller;

import com.kwertie.Application;
import com.kwertie.controller.dto.ScoreCalculationRequest;
import com.kwertie.controller.response.ApiResponse;
import com.google.gson.Gson;
import io.javalin.Javalin;
import org.junit.jupiter.api.Test;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ScoreControllerTest {

    private final Gson gson = new Gson();

    @Test
    void testFallingWordsScoreCalculation() throws Exception {
        // 1️⃣ Create and configure a Javalin instance
        Javalin app = Application.createApp(); // Make sure Application has a createApp() method returning configured
                                               // Javalin
        app.start(0); // 0 = random free port
        int port = app.port();

        try {
            // 2️⃣ Prepare request DTO
            ScoreCalculationRequest request = new ScoreCalculationRequest();
            request.setGameMode("FALLING_WORDS");
            request.setSuccessfulWords(25);
            request.setMissedWords(3);
            request.setSurvivalTimeSeconds(60);

            String jsonRequest = gson.toJson(request);

            // 3️⃣ Send HTTP POST request to /api/scores/calculate
            URL url = new URL("http://localhost:" + port + "/api/scores/calculate");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);

            try (OutputStream os = conn.getOutputStream()) {
                os.write(jsonRequest.getBytes());
                os.flush();
            }

            // 4️⃣ Read the response
            Scanner scanner = new Scanner(conn.getInputStream());
            StringBuilder responseStr = new StringBuilder();
            while (scanner.hasNext()) {
                responseStr.append(scanner.nextLine());
            }
            scanner.close();

            // 5️⃣ Deserialize ApiResponse
            ApiResponse<?> apiResponse = gson.fromJson(responseStr.toString(), ApiResponse.class);
            assertEquals("success", apiResponse.getStatus());

        } finally {
            // 6️⃣ Stop the Javalin instance to free the port
            app.stop();
        }
    }
}