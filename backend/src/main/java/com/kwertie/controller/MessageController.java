package com.kwertie.controller;

import com.kwertie.service.MessageService;
import com.kwertie.controller.response.ApiResponse;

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

        // Handler listHandler = ctx -> {
        //     List<String> words = service.getWordArray();
        //     ctx.json(new ApiResponse<>(words, "success"));
        // };

        Handler listAscendingHandler = ctx -> {
            List<String> words = service.getWordsAscending();
            ctx.json(new ApiResponse<>(words, "success"));
        };

        Handler listDescendingHandler = ctx -> {
            List<String> words = service.getWordsDescending();
            ctx.json(new ApiResponse<>(words, "success"));
        };

        Handler listRandomHandler = ctx -> {
            List<String> words = service.getWordsRandom();
            ctx.json(new ApiResponse<>(words, "success"));
        };
        // Registratie van GET endpoint
        app.get("/api/hello", helloHandler);
        //app.get("/api/list", listHandler);
        app.get("/api/listAscending", listAscendingHandler);
        app.get("/api/listDescending", listDescendingHandler);
        app.get("/api/listRandom",listRandomHandler);

        // app.put("/updateWord", ctx -> {
        //     WordUpdateRequest request = ctx.bodyAsClass(WordUpdateRequest.class);

        // })

    }
}