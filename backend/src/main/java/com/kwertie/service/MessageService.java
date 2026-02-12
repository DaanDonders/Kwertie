package com.kwertie.service;

import com.kwertie.repository.MessageRepository;

/**
 * MessageService
 *
 * Service-laag:
 * - Verwerkt data van de repository.
 * - Hier kan later business logic / regels toegevoegd worden.
 * - Scheidt de logica van de controller en de database.
 */
public class MessageService {

    private final MessageRepository repository;

    public MessageService() {
        this.repository = new MessageRepository();
    }

    /**
     * Haalt het 'hello' bericht op.
     * 
     * Voor nu: gewoon message ID 1 uit de database.
     * Later kan hier business logic toegevoegd worden (bijv. filteren,
     * transformeren, validatie).
     *
     * @return Een bericht als String
     */
    public String getHelloMessage() {
        return repository.getMessageById(1);
    }
}
