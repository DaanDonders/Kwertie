package com.kwertie;

import com.kwertie.controller.LeaderboardController;
import com.kwertie.controller.ScoreController;
import com.kwertie.controller.WordListController;
import com.kwertie.repository.LeaderboardFileRepository;
import com.kwertie.service.LeaderboardService;

import io.javalin.Javalin;

/**
 * Application
 *
 * Backend entry point:
 * - Start Javalin server
 * - Registreert controller routes
 * - Alleen server setup, geen business logic
 */
public class Application {

    public static void main(String[] args) {
        // Maak Javalin server op poort 7001
        Javalin app = Javalin.create().start(7001);

        // Registreer controller routes
        new ScoreController().registerRoutes(app);
        new WordListController().registerRoutes(app);

        LeaderboardFileRepository leaderboardRepo = new LeaderboardFileRepository("data/leaderboard.json");
        LeaderboardService leaderboardService = new LeaderboardService(leaderboardRepo);
        new LeaderboardController(leaderboardService).registerRoutes(app);

        // Console output dat backend draait
        System.out.println("Backend running on http://localhost:7001");
    }

    public static Javalin createApp() {
        // Maak Javalin instance voor tests
        Javalin app = Javalin.create(config -> {
        });

        // Registreer controllers
        new ScoreController().registerRoutes(app);
        new WordListController().registerRoutes(app);

        LeaderboardFileRepository leaderboardRepo = new LeaderboardFileRepository("data/leaderboard.json");
        LeaderboardService leaderboardService = new LeaderboardService(leaderboardRepo);
        new LeaderboardController(leaderboardService).registerRoutes(app);

        // Zet default response type JSON
        app.before(ctx -> ctx.contentType("application/json"));

        return app;
    }
}
