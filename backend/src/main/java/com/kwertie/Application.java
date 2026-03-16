package com.kwertie;

import com.kwertie.controller.GameController;
import com.kwertie.controller.LeaderboardController;
import com.kwertie.controller.WordListController;
import com.kwertie.database.DatabaseManager;
import com.kwertie.repository.WordListRepository;
import com.kwertie.service.GameService;
import com.kwertie.service.ScoreService;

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

        WordListRepository repo = new WordListRepository(DatabaseManager.getDataSource());
        ScoreService scoreService = new ScoreService();
        GameService gameService = new GameService(repo, scoreService);

        // Registreer controller routes
        new GameController(gameService).registerRoutes(app);
        new WordListController().registerRoutes(app);
        new LeaderboardController(gameService).registerRoutes(app);

        // Console output dat backend draait
        System.out.println("Backend running on http://localhost:7001");
    }

    public static Javalin createApp() {
        // Maak Javalin instance voor tests
        Javalin app = Javalin.create(config -> {
        });

        WordListRepository repo = new WordListRepository(DatabaseManager.getDataSource());
        ScoreService scoreService = new ScoreService();
        GameService gameService = new GameService(repo, scoreService);

        // Registreer controllers
        new GameController(gameService).registerRoutes(app);
        new WordListController().registerRoutes(app);
        new LeaderboardController(gameService).registerRoutes(app);

        // Zet default response type JSON
        app.before(ctx -> ctx.contentType("application/json"));

        return app;
    }
}
