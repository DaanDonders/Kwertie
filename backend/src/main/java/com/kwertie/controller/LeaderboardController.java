package com.kwertie.controller;

import java.util.List;

import com.kwertie.api.dto.ApiResponse;
import com.kwertie.api.dto.LeaderboardEntryResponse;
import com.kwertie.api.dto.LeaderboardResponse;
import com.kwertie.api.dto.SubmitScoreRequest;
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

            System.out.println("POST /api/leaderboard username=" + request.getUsername()
            + " points=" + request.getPoints());

        leaderboardService.addEntry(request.getUsername(), request.getPoints());

        // frontend verwacht ApiResponse JSON body
        ctx.json(new ApiResponse<>(null, "success"));
        ctx.status(200);
    }

    private void getLeaderboard(Context ctx) {
        List<LeaderboardEntryResponse> entries = leaderboardService.getLeaderboard().stream()
                .map(e -> new LeaderboardEntryResponse(
                        e.getUsername().getValue(),
                        e.getPoints()))
                .toList();

        // frontend verwacht data.entries
        LeaderboardResponse data = new LeaderboardResponse(entries);

        ctx.json(new ApiResponse<>(data, "success"));
        ctx.status(200);
    }
}