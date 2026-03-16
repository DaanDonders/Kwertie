package com.kwertie.controller;

import com.kwertie.api.dto.ApiResponse;
import com.kwertie.api.dto.game.GameStartRequest;
import com.kwertie.api.dto.game.GameUpdate;
import com.kwertie.api.dto.game.LetterHitRequest;
import com.kwertie.api.dto.game.WordSubmitRequest;
import com.kwertie.api.dto.score.ScoreCalculationResponse;
import com.kwertie.game.enums.Difficulty;
import com.kwertie.game.enums.GameMode;
import com.kwertie.game.session.GameSession;
import com.kwertie.score.Score;
import com.kwertie.service.GameService;

import io.javalin.Javalin;
import io.javalin.http.Handler;

import java.sql.SQLException;
import java.util.UUID;

public class GameController {

    private GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    public void registerRoutes(Javalin app) {

        app.post("/api/game/start", startGame);
        app.post("/api/game/input", processInput);
        app.post("/api/game/end", endGame);
        app.get("api/game/state", getGameState);
    }

    private final Handler startGame = ctx -> {

        GameStartRequest request = ctx.bodyAsClass(GameStartRequest.class);
        GameMode mode;
        try {
            mode = GameMode.valueOf(request.getGameMode());
        } catch (IllegalArgumentException e) {
            ctx.status(400).json(new ApiResponse<>(null, "Invalid game mode"));
            return;
        }

        GameUpdate response = gameService.startGame(mode, Difficulty.valueOf(request.getDifficulty()));

        ctx.json(new ApiResponse<>(response, "Game started"));
    };

    private final Handler processInput = ctx -> {

        String sessionIdParam = ctx.queryParam("sessionId");

        if (sessionIdParam == null) {
            ctx.status(400).json(new ApiResponse<>(null, "Session ID required"));
            return;
        }

        UUID sessionId = UUID.fromString(sessionIdParam);

        try {

            GameSession session = gameService.getSession(sessionId);

            // Null check immediately
            if (session == null) {
                ctx.status(404).json(new ApiResponse<>(null, "Session not found"));
                return;
            }

            GameUpdate response;

            switch (session.getGameMode()) {

                case TYPING -> {
                    WordSubmitRequest request = ctx.bodyAsClass(WordSubmitRequest.class);
                    response = gameService.submitInput(sessionId, request.getTypedWord());
                }

                case TYPING_HERO -> {
                    LetterHitRequest request = ctx.bodyAsClass(LetterHitRequest.class);
                    response = gameService.submitInput(sessionId, request.letter());
                }

                default -> {
                    ctx.status(400).json(new ApiResponse<>(null, "Unsupported game mode"));
                    return;
                }
            }

            if (session.isGameOver()) {
                ctx.json(new ApiResponse<>(response, "Game over"));
                return;
            }

            ctx.json(new ApiResponse<>(response, "Input processed"));

        } catch (SQLException e) {
            ctx.status(500).json(new ApiResponse<>(null, "Database error"));
        }
    };

    private final Handler endGame = ctx -> {

        String sessionIdParam = ctx.queryParam("sessionId");

        UUID sessionId = UUID.fromString(sessionIdParam);

        Score score = gameService.endSession(sessionId);

        ScoreCalculationResponse response = new ScoreCalculationResponse(
                score.getValue(),
                score.getBreakdown(),
                sessionId);

        ctx.json(new ApiResponse<>(response, "Game finished"));
    };

    private final Handler getGameState = ctx -> {
        String sessionIdParam = ctx.queryParam("sessionId");

        if (sessionIdParam == null) {
            ctx.status(400).json(new ApiResponse<>(null, "Session ID required"));
            return;
        }

        UUID sessionId = UUID.fromString(sessionIdParam);
        GameSession session = gameService.getSession(sessionId);

        if (session == null) {
            ctx.status(404).json(new ApiResponse<>(null, "Session not found"));
            return;
        }

        GameUpdate response = new GameUpdate(
                sessionId,
                false, // no new input
                session.getGameState(),
                0, // optional score
                session.isGameOver());

        ctx.json(new ApiResponse<>(response, "Game state snapshot"));
    };
}
