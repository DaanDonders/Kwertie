package com.kwertie.service;

import java.util.ArrayList;
import java.util.List;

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
    public List<String> getWordArray(){
        List<String> words = new ArrayList<>();
        words.add("apple");
        words.add("banana");
        words.add("orange");
        words.add("table");
        words.add("chair");
        return words;
    }
}
