package com.kwertie.ui.controllers;

import com.kwertie.ui.controllers.*;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;


import com.kwertie.ui.util.JsonParser;

public class EndpointController {
    
    
    
    public List<String> fetchListFromBackend() {
        List<String> listMessage = null;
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
            listMessage = JsonParser.getFieldAsList(response, "message");


        } catch (Exception e) {
            e.printStackTrace();
        }

        return listMessage;
        
        
    }
}
