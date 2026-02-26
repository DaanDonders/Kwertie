package com.kwertie;

import com.kwertie.controller.MessageController;
import com.kwertie.controller.ScoreController;
import com.kwertie.controller.WordListController;
import com.kwertie.service.WordListService;

import io.javalin.Javalin;

public class Application {

    public static void main(String[] args) {

        // Maak een Javalin server instance aan op poort 7001
        // Javalin regelt alle HTTP-verzoeken (GET, POST, PUT, DELETE)
        // Dit is de ingang van de backend
        Javalin app = Javalin.create().start(7001);



        // Registreer de routes van de controller
        // Elke route koppelt een URL endpoint aan een handler
        new MessageController().registerRoutes(app);
        new ScoreController().registerRoutes(app);
        new WordListController().registerRoutes(app);

        // Console output zodat je weet dat de backend draait
        System.out.println("Backend running on http://localhost:7001");
    }

    // Deze methode is handig voor tests, zodat we een Javalin instance kunnen maken
    // zonder de main() te starten
    public static Javalin createApp() {
        Javalin app = Javalin.create(config -> {
            // You can still configure things here if needed
        });

        // Register controllers
        new ScoreController().registerRoutes(app);
        new MessageController().registerRoutes(app);
        new WordListController().registerRoutes(app);



        // Set default response content type to JSON for all responses
        app.before(ctx -> ctx.contentType("application/json"));

        return app;
    }
}
