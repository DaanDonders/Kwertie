package com.kwertie.controller;

import com.kwertie.api.dto.ApiResponse;
import com.kwertie.api.dto.ScoreCalculationRequest;
import com.kwertie.api.dto.ScoreCalculationResponse;
import com.kwertie.configuration.GameMode;
import com.kwertie.score.GameSession;
import com.kwertie.score.Score;
import com.kwertie.service.ScoreService;

import io.javalin.Javalin;
import io.javalin.http.Handler;

/**
 * ScoreController
 *
 * Controller-laag:
 * - Verantwoordelijk voor HTTP endpoints / routes
 * - Roept de Service-laag aan voor scoreberekeningen
 * - Stuurt de score data terug naar de REST API (JSON)
 *
 * LET OP: Hier doen we géén database queries direct!
 */
public class ScoreController {

    private final ScoreService scoreService;

    public ScoreController() {
        this.scoreService = new ScoreService();
    }

    /**
     * Registreert de HTTP routes bij Javalin
     *
     * @param app De Javalin server waarop routes worden toegevoegd
     */
    public void registerRoutes(Javalin app) {

        Handler calculateHandler = ctx -> {

            // JSON body naar DTO (Data Transfer Object)
            ScoreCalculationRequest request = ctx.bodyAsClass(ScoreCalculationRequest.class);

            // Validatie voor gameMode
            GameMode mode;
            try {
                mode = GameMode.valueOf(request.getGameMode());
            } catch (IllegalArgumentException e) {
                ctx.status(400).json(new ApiResponse<>(null, "Invalid game mode"));
                return;
            }

            // Converteer naar domein object
            GameSession session = new GameSession(
                    mode,
                    request.getSuccessfulWords(),
                    request.getMissedWords(),
                    request.getSurvivalTime());

            // Bereken score via service
            Score score = scoreService.calculateScore(session);

            // Maak response DTO
            ScoreCalculationResponse response = new ScoreCalculationResponse(
                    score.getValue(),
                    score.getBreakdown());

            // Stuur terug met ApiResponse wrapper
            ctx.json(new ApiResponse<>(response, "success"));
        };

        // Registratie van POST endpoint
        app.post("/api/scores/calculate", calculateHandler);
    }
}
