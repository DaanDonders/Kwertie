package com.kwertie.service;

import java.util.ArrayList;
import java.util.List;

public class WordCheckService {
    // woord wordt meegegeven aan de frond-end en gebruiker in front-end invoere

    boolean checkWord(String word) {
        if (word.equals("test")) {
            return true;
        } else
            return false;
    }
}
