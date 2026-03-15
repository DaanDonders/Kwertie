package com.kwertie.controller;

import java.util.List;
import java.util.UUID;

import com.kwertie.api.dto.ApiResponse;
import com.kwertie.api.dto.leaderboard.LeaderboardEntry;
import com.kwertie.api.dto.leaderboard.LeaderboardResponse;
import com.kwertie.api.dto.leaderboard.SubmitScoreRequest;
import com.kwertie.database.DatabaseManager;
import com.kwertie.game.enums.Difficulty;
import com.kwertie.game.session.GameSession;
import com.kwertie.repository.LeaderboardRepository;
import com.kwertie.service.GameService;
import com.kwertie.service.LeaderboardService;

import io.javalin.Javalin;
import io.javalin.http.Context;

import java.sql.SQLException;

/**
 * LeaderboardController
 *
 * Controller-laag:
 * - Verantwoordelijk voor HTTP endpoints / routes voor leaderboard
 * - Roept de Service-laag aan voor leaderboard logica
 * - Stuurt de leaderboard data terug naar de REST API (JSON)
 *
 * LET OP: Hier doen we géén database queries direct!
 */

public class LeaderboardController {

    private final LeaderboardService leaderboardService;
    private final GameService gameService;

    public LeaderboardController(GameService gameService) {
        this.leaderboardService = new LeaderboardService(
                new LeaderboardRepository(DatabaseManager.getDataSource()));
        this.gameService = gameService;
    }

    /**
     * Registreert de HTTP routes bij Javalin
     *
     * @param app De Javalin server waarop routes worden toegevoegd
     */
    public void registerRoutes(Javalin app) {

        // POST endpoint: score indienen en meteen top leaderboard + player rank
        // teruggeven
        app.post("/api/leaderboard/submit", this::submitScore);

        // GET endpoint: top leaderboard ophalen voor een specifieke game mode
        app.get("/api/leaderboard/{gameMode}", this::getTopLeaderboard);
    }

    /**
     * Verwerkt een score submission
     * - Ontvangt JSON body met username, gameMode, score, accuracy
     * - Valideert username en converteert naar uppercase
     * - Roept service aan om score toe te voegen en top leaderboard + player rank
     * op te halen
     */
    public void submitScore(Context ctx) {
        SubmitScoreRequest request = ctx.bodyAsClass(SubmitScoreRequest.class);

        UUID sessionId = request.getSessionId();
        GameSession session = gameService.getSession(sessionId);

        // username naar uppercase + validatie
        String username = request.getUsername().toUpperCase();

        if (!username.matches("[A-Z0-9]{3}")) {
            ctx.status(400).json(new ApiResponse<>(null, "Username must be exactly 3 characters (A-Z / 0-9)"));
            return;
        }

        try {
            // submit via service
            LeaderboardResponse response = leaderboardService.submitScore(
                    username,
                    session.getGameMode().toString(),
                    session.getDifficulty(),
                    session.getStats().getScore(),
                    95);
            // stuur terug naar frontend
            ctx.status(200).json(new ApiResponse<>(response, "success"));

        } catch (SQLException e) {
            ctx.status(500).json(new ApiResponse<>(null, "Database error: " + e.getMessage()));
        }
    }

    /**
     * Haalt top leaderboard op voor een specifieke game mode
     * - :gameMode path parameter bepaalt de mode
     */
    public void getTopLeaderboard(Context ctx) {
        String gameMode = ctx.pathParam("gameMode");
        Difficulty difficulty = Difficulty.valueOf(ctx.pathParam("difficulty").toUpperCase());

        try {
            List<LeaderboardEntry> topLeaderboard = leaderboardService.getTopLeaderboard(gameMode, difficulty);

            ctx.status(200).json(new ApiResponse<>(topLeaderboard, "success"));

        } catch (SQLException e) {
            ctx.status(500).json(new ApiResponse<>(null, "Database error: " + e.getMessage()));
        }
    }
}