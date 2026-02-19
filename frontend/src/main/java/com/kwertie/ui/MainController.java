package com.kwertie.ui;

import com.kwertie.ui.controllers.*;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;


import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import com.google.gson.Gson;
import com.google.gson.annotations.SerializedName;
import java.util.List;


import com.kwertie.ui.util.JsonParser;

public class MainController {
    
    @FXML
    private VBox messageContainer = new VBox();

    /**
     * Adds a message to the VBox with the "message" CSS class applied.
     */
    public void addMessage(String text) {
        Label messageLabel = new Label(text);
        messageLabel.getStyleClass().add("message"); // your CSS class
        messageLabel.setWrapText(true);

        messageContainer.getChildren().add(messageLabel);
    }

    /**
     * Clears all previous messages in the container.
     */
    public void clearMessages() {
        messageContainer.getChildren().clear();
    }

    /**
     * Called automatically when FXML loads.
     * Clears previous messages and fetches the message from the backend.
     */
    @FXML
    public void initialize() {
        clearMessages();
        fetchMessageFromBackend();
    }

    /**
     * Fetches the Hello World message from the backend REST endpoint.
     */
    private void fetchMessageFromBackend() {
        try {
            URL url = new URL("http://localhost:7001/api/List"); // <-- backend endpoint
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");

            BufferedReader reader = new BufferedReader(
                new InputStreamReader(connection.getInputStream()));

            String response = reader.readLine(); // assume single-line message
            reader.close();
            System.out.println(response);

            //String message = JsonParser.getField(response, "message");
            List<String> Listmessage = JsonParser.getFieldAsList(response, "message"); 
            // TypingController typingController = new TypingController();
            
            // for(String message1 : Listmessage){
            //     typingController.initialize(message1);
            // }



        } catch (Exception e) {
            e.printStackTrace();
            addMessage("Error connecting to backend");
        }

        
        
    }
}





