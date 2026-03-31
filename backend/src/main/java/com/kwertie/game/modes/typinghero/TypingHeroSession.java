package com.kwertie.game.modes.typinghero;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.UUID;

import com.kwertie.api.gamestate.GameState;
import com.kwertie.api.gamestate.typinghero.FallingLetterState;
import com.kwertie.api.gamestate.typinghero.LaneState;
import com.kwertie.api.gamestate.typinghero.TypingHeroGameState;
import com.kwertie.game.config.typinghero.TypingHeroConfig;
import com.kwertie.game.enums.Difficulty;
import com.kwertie.game.enums.GameMode;
import com.kwertie.game.session.GameSession;
import com.kwertie.game.session.GameStats;

public class TypingHeroSession implements GameSession {

    private final UUID sessionId;
    private final GameMode gameMode = GameMode.TYPING_HERO;
    private final Difficulty difficulty;

    private final TypingHeroConfig config;

    private final List<Lane> lanes = new ArrayList<>();
    private boolean gameOver = false;

    private long gameStartTime;
    private long lastSpawnTime;
    private double currentSpawnInterval;

    private final Random random = new Random();

    private final GameStats stats = new GameStats();

    public TypingHeroSession(UUID sessionId, Difficulty difficulty, TypingHeroConfig config) {
        this.sessionId = sessionId;
        this.difficulty = difficulty;
        this.config = config;
        this.gameStartTime = System.currentTimeMillis();
        this.lastSpawnTime = gameStartTime;
        this.currentSpawnInterval = config.baseSpawnInterval();

        for (int i = 0; i < 4; i++) {
            lanes.add(new Lane(i));
        }
    }

    // --- GameSession interface methods ---
    @Override
    public UUID getSessionId() {
        return sessionId;
    }

    @Override
    public GameMode getGameMode() {
        return gameMode;
    }

    @Override
    public Difficulty getDifficulty() {
        return difficulty;
    }

    @Override
    public GameState getGameState() {
        handleSpawning();
        cleanupMissedLetters();

        List<LaneState> laneStates = lanes.stream()
                .map(lane -> new LaneState(
                        lane.getLaneIndex(),
                        lane.getLetters().stream()
                                .map(l -> new FallingLetterState(
                                        l.getId(),
                                        l.getLetter(),
                                        l.getLaneIndex(),
                                        l.getSpawnTime(),
                                        config.baseSpeed()))
                                .toList()))
                .toList();

        double timeAliveSeconds = (System.currentTimeMillis() - gameStartTime) / 1000.0;

        return new TypingHeroGameState(
                laneStates,
                config.hitWindowStart(),
                config.hitWindowEnd(),
                stats.getMissedWords(),
                stats.getScore(),
                timeAliveSeconds,
                gameOver);
    }

    private List<FallingLetter> collectAllLetters() {
        List<FallingLetter> all = new ArrayList<>();
        for (Lane lane : lanes) {
            all.addAll(lane.getLetters());
        }
        return all;
    }

    @Override
    public GameStats getStats() {
        return stats;
    }

    @Override
    public boolean processInput(String typedWord) throws SQLException {
        if (typedWord == null || typedWord.isEmpty())
            return false;

        char input = Character.toUpperCase(typedWord.charAt(0));
        HitResult result = handleInput(input);

        return result == HitResult.HIT;
    }

    @Override
    public boolean isGameOver() {
        return gameOver;
    }

    private double calculateLetterPosition(FallingLetter letter) {
        long now = System.currentTimeMillis();
        double timeElapsedSeconds = (now - letter.getSpawnTime()) / 1000.0;
        return config.baseSpeed() * timeElapsedSeconds;
    }

    private void handleSpawning() {
        long now = System.currentTimeMillis();
        double elapsedSinceLastSpawn = (now - lastSpawnTime) / 1000.0;

        if (elapsedSinceLastSpawn >= currentSpawnInterval) {
            spawnRandomLetter();
            lastSpawnTime = now;

            double timeAliveSeconds = (now - gameStartTime) / 1000.0;
            currentSpawnInterval = Math.max(
                    0.2,
                    config.baseSpawnInterval() - timeAliveSeconds * config.spawnAccelerationPerSecond());
        }
    }

    private void spawnRandomLetter() {
        int laneIndex = random.nextInt(4);
        char character = (char) ('A' + random.nextInt(26));

        FallingLetter letter = new FallingLetter(
                UUID.randomUUID(),
                character,
                laneIndex,
                System.currentTimeMillis(),
                config.baseSpeed());

        lanes.get(laneIndex).getLetters().add(letter);
    }

    private HitResult handleInput(char input) {
        if (gameOver)
            return HitResult.NONE;

        for (Lane lane : lanes) {
            Iterator<FallingLetter> iter = lane.getLetters().iterator();
            while (iter.hasNext()) {
                FallingLetter letter = iter.next();
                double pos = calculateLetterPosition(letter);
                if (pos >= config.hitWindowStart() && pos <= config.hitWindowEnd()) {
                    if (input == letter.getLetter()) {
                        iter.remove();
                        stats.recordSuccess();
                        return HitResult.HIT;
                    }
                }
            }
        }

        removeIncorrectOrOutOfWindowLetter(input);
        stats.recordMiss();
        if (stats.getMissedWords() >= config.maxMisses()) {
            gameOver = true;
        }

        return HitResult.MISS;
    }

    private boolean removeIncorrectOrOutOfWindowLetter(char input) {

        for (Lane lane : lanes) {
            Iterator<FallingLetter> iter = lane.getLetters().iterator();
            while (iter.hasNext()) {
                FallingLetter letter = iter.next();
                double pos = calculateLetterPosition(letter);
                if (pos < config.hitWindowStart() || pos > config.hitWindowEnd()) {
                    if (input == letter.getLetter()) {
                        iter.remove();
                        return true;
                    }
                }
            }
        }

        for (Lane lane : lanes) {
            Iterator<FallingLetter> iter = lane.getLetters().iterator();
            while (iter.hasNext()) {
                FallingLetter letter = iter.next();
                double pos = calculateLetterPosition(letter);
                if (pos >= config.hitWindowStart() && pos <= config.hitWindowEnd()) {
                    iter.remove();
                    return true;
                }
            }
        }

        for (Lane lane : lanes) {
            Iterator<FallingLetter> iter = lane.getLetters().iterator();
            if (iter.hasNext()) {
                iter.next();
                iter.remove();
                return true;
            }
        }

        return false;
    }

    private void cleanupMissedLetters() {
        for (Lane lane : lanes) {

            Iterator<FallingLetter> iter = lane.getLetters().iterator();

            while (iter.hasNext()) {
                FallingLetter letter = iter.next();

                double pos = calculateLetterPosition(letter);

                if (pos >= config.hitWindowEnd()) {

                    iter.remove();

                    stats.recordMiss();

                    if (stats.getMissedWords() >= config.maxMisses()) {
                        gameOver = true;
                    }
                }
            }
        }
    }
}