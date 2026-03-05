package com.kwertie.score;

/**
 * Username domeinobject
 * - Validatie: precies 3 letters
 * - Uppercase voor consistentie
 */
public class Username {

    private final String value;

    public Username(String value) {
        if (value == null || !value.matches("[A-Za-z]{3}")) {
            throw new IllegalArgumentException("Username must be exactly 3 letters.");
        }
        this.value = value.toUpperCase();
    }

    public String getValue() {
        return value;
    }
}

