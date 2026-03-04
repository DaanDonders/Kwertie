package com.kwertie.controller;

import java.util.List;

import com.kwertie.repository.LeaderboardEntryResponse;
import com.kwertie.repository.SubmitScoreRequest;
import com.kwertie.service.LeaderboardService;

import io.javalin.Javalin;
import io.javalin.http.Context;

public class LeaderboardController {

    private final LeaderboardService leaderboardService;

    public LeaderboardController(LeaderboardService leaderboardService) {
        this.leaderboardService = leaderboardService;
    }

    public void registerRoutes(Javalin app) {
        app.post("/api/leaderboard", this::submitScore);
        app.get("/api/leaderboard", this::getLeaderboard);
    }

    private void submitScore(Context ctx) {
        SubmitScoreRequest request = ctx.bodyAsClass(SubmitScoreRequest.class);

        // Service doet Username-validatie (exact 3 letters + uppercase)
        leaderboardService.addEntry(request.getUsername(), request.getPoints());

        ctx.status(200);
    }

    private void getLeaderboard(Context ctx) {
        List<LeaderboardEntryResponse> response = leaderboardService.getLeaderboard().stream()
                .map(e -> new LeaderboardEntryResponse(e.getUsername().getValue(), e.getPoints()))
                .toList();

        ctx.json(response);
        ctx.status(200);
    }
}