package com.kwertie;

import com.kwertie.controller.MessageController;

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

        // Console output zodat je weet dat de backend draait
        System.out.println("Backend running on http://localhost:7001");
    }
}
