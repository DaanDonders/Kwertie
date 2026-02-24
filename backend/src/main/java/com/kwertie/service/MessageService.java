package com.kwertie.service;

import java.util.List;

import com.kwertie.repository.MessageRepository;
import com.kwertie.repository.WordRepository;

/**
 * MessageService
 *
 * Service-laag:
 * - Verwerkt data van de repository.
 * - Hier kan later business logic / regels toegevoegd worden.
 * - Scheidt de logica van de controller en de database.
 */
public class MessageService {

    private final MessageRepository messageRepository;
    private final WordRepository wordRepository;

    public MessageService() {
        this.messageRepository = new MessageRepository();
        this.wordRepository = new WordRepository();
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
        return messageRepository.getMessageById(1);
    }

    public List<String> getWordArray() {
        return wordRepository.getAllWords();
    }
    
    public List<String> getWordArrayAscending(){
        return wordRepository.getAllWordsAscending();
    }
    
    public List<String> getWordArrayDescending(){
        return wordRepository.getAllWordsDescending();
    }
    public List<String> getWordArrayRandom(){
        return wordRepository.getAllWordsRandom();  
    }

}
