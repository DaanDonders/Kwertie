package com.kwertie.ui.game;

/**
 * Timerconfiguratie waarbij er in 60 seconden zoveel mogelijk woorden getypt
 * moeten worden.
 * Bij een fout woord wordt er 3 seconden van de resterende tijd afgetrokken.
 */
public class GameTimerConfig {

    private final int defaultTime;
    private final int wrongInputDeduction;

    public GameTimerConfig(int defaultTime, int wrongInputDeduction) {
        this.defaultTime = defaultTime;
        this.wrongInputDeduction = wrongInputDeduction;
    }

    public static GameTimerConfig defaultConfig() {
        return new GameTimerConfig(
                60, // 60 seconden om zoveel mogelijk woorden te typen
                3 // 3 seconden straf bij een fout woord
        );
    }

    public int getDefaultTime() {
        return defaultTime;
    }

    public int getWrongInputDeduction() {
        return wrongInputDeduction;
    }
}
