package com.kwertie.controller;

import com.kwertie.service.MessageService;
import io.javalin.Javalin;
import io.javalin.http.Handler;
import java.util.List;

/**
 * MessageController
 *
 * Controller-laag:
 * - Verantwoordelijk voor HTTP endpoints / routes
 * - Roept de Service-laag aan voor data
 * - Stuurt de data terug naar de client (JSON)
 *
 * LET OP: Hier doen we géén database queries direct!
 */
public class MessageController {

    private final MessageService service;

    public MessageController() {
        this.service = new MessageService();
    }

    /**
     * Registreert de HTTP routes bij Javalin
     *
     * @param app De Javalin server waarop routes worden toegevoegd
     */
    public void registerRoutes(Javalin app) {

        // Handler voor /api/hello endpoint
        Handler helloHandler = ctx -> {
            // Haal het bericht op via de service
            String message = service.getHelloMessage();

            // We sturen de database inhoud door als een object zodat de JSON-response
            // duidelijk gestructureerd is. Hierdoor heeft elk veld een naam (key)
            // en is het makkelijk uit te breiden of te verwerken aan de frontend kant.
            ctx.json(new ApiResponse<>(message, "success"));

        };

        Handler listHandler = ctx -> {
            List<String> words = service.getWordArray();
            ctx.json(new ApiResponse<>(words, "success"));
        };

        // Registratie van GET endpoint
        app.get("/api/hello", helloHandler);
        app.get("/api/list", listHandler);
    }

    /**
     * Generieke API-response wrapper
     *
     * @param <T> Type van de data
     */
    private static class ApiResponse<T> {
        public T data;
        public String status;

        public ApiResponse(T data, String status) {
            this.data = data;
            this.status = status;
        }
    }

    /**
     * Eenvoudige inner class voor JSON response
     * Javalin kan elk object converteren naar JSON
     */
    private static class Response {
        public String message;

        public Response(String message) {
            this.message = message;
        }
    }
}