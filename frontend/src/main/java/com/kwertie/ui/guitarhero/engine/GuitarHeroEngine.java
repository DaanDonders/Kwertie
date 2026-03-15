package com.kwertie.ui.guitarhero.engine;

import com.kwertie.ui.guitarhero.config.GuitarHeroSettings;
import com.kwertie.ui.guitarhero.model.FallingLetter;
import com.kwertie.ui.guitarhero.model.GameState;
import com.kwertie.ui.guitarhero.model.HitResult;
import com.kwertie.ui.guitarhero.model.Lane;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class GuitarHeroEngine {

    private final GuitarHeroSettings settings;

    private final List<Lane> lanes = new ArrayList<>();
    private double timeAlive = 0.0;
    private boolean gameOver = false;
    private int misses = 0;

    private final Random random = new Random();

    // Spawn timer
    private double spawnTimer = 0.0;
    private double currentSpawnInterval;

    public GuitarHeroEngine(GuitarHeroSettings settings) {
        this.settings = settings;

        // Initialize 4 lanes
        for (int i = 0; i < 4; i++) {
            lanes.add(new Lane(i));
        }

        // Initialize spawn interval
        currentSpawnInterval = settings.getBaseSpawnInterval();

        // Add a single test note in lane 0 at top
        lanes.get(0).getLetters().add(new FallingLetter('A', 0, 0.0));
    }

    /**
     * Updates the engine state by deltaTime seconds.
     */
    public void update(double deltaTime) {
        if (gameOver)
            return;

        timeAlive += deltaTime;

        // Move all notes down according to baseSpeed
        for (Lane lane : lanes) {
            Iterator<FallingLetter> iter = lane.getLetters().iterator();
            while (iter.hasNext()) {
                FallingLetter note = iter.next();
                double newPos = note.getPosition() + settings.getBaseSpeed() * deltaTime;
                note.setPosition(newPos);
                // miss detecnetion if note is typed before window start
                // moet nog gemaakt worden

                // Miss detection if note passes hit window end
                if (newPos >= settings.getHitWindowEnd()) {
                    iter.remove();
                    misses++;

                    System.out.println(misses);
                    if (misses >= settings.getMaxMisses()) {
                        gameOver = true;
                    }
                }

                // Also fail if note reaches bottom
                if (newPos >= 1.0) {
                    gameOver = true;
                }
            }
        }

        // Handle spawning
        spawnTimer += deltaTime;
        if (spawnTimer >= currentSpawnInterval) {
            spawnTimer = 0.0;
            spawnRandomLetter();
        }

        // Gradually decrease spawn interval to increase difficulty
        currentSpawnInterval = Math.max(0.2,
                settings.getBaseSpawnInterval() - timeAlive * settings.getSpawnAccelerationPerSecond());
    }

    private void spawnRandomLetter() {
        int laneIndex = random.nextInt(4); // 0-3
        char letter = (char) ('A' + random.nextInt(26)); // A-Z
        FallingLetter note = new FallingLetter(letter, laneIndex, 0.0);
        lanes.get(laneIndex).getLetters().add(note);
    }

    /**
     * Handles player input. Returns HIT if a note was successfully hit,
     * MISS if no note in hit window matches, NONE if nothing is in window.
     */
    public HitResult handleInput(char input) {
        if (gameOver)
            return HitResult.NONE;

        for (Lane lane : lanes) {
            Iterator<FallingLetter> iter = lane.getLetters().iterator();
            while (iter.hasNext()) {
                FallingLetter note = iter.next();
                double pos = note.getPosition(); // normalized 0.0 - 1.0
                if (pos >= settings.getHitWindowStart() && pos <= settings.getHitWindowEnd()) {
                    if (Character.toUpperCase(input) == note.getLetter()) {
                        iter.remove();
                        return HitResult.HIT;
                    }
                }
            }
        }
        misses = misses + 1;
        return HitResult.MISS;
    }

    /**
     * Returns a snapshot of the current game state.
     */
    public GameState getState() {
        return new GameState(lanes, timeAlive, settings.getBaseSpeed(), gameOver, misses);
    }

    public boolean isGameOver() {
        return gameOver;
    }
}