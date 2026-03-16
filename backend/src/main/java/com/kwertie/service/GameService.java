package com.kwertie.service;

import com.kwertie.api.dto.game.GameUpdate;
import com.kwertie.game.enums.Difficulty;
import com.kwertie.game.enums.GameMode;
import com.kwertie.game.session.GameSession;
import com.kwertie.game.session.GameSessionFactory;
import com.kwertie.game.word.WordProvider;
import com.kwertie.repository.WordListRepository;
import com.kwertie.score.Score;

import java.sql.SQLException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class GameService {

    private final ScoreService scoreService;
    private final WordProvider wordProvider;
    private final GameSessionFactory gameSessionFactory;

    private final Map<UUID, GameSession> sessions = new ConcurrentHashMap<>();

    public GameService(WordListRepository wordRepository, ScoreService scoreService) {
        this.scoreService = scoreService;
        this.wordProvider = new WordProvider(wordRepository);
        this.gameSessionFactory = new GameSessionFactory(wordProvider);
    }

    public GameSession getSession(UUID sessionId) {
        return sessions.get(sessionId); // returns null if not found
    }

    public GameUpdate startGame(GameMode mode, Difficulty difficulty) throws SQLException {

        GameSession session = gameSessionFactory.createSession(mode, difficulty);

        sessions.put(session.getSessionId(), session);

        return new GameUpdate(session.getSessionId(),
                true,
                session.getGameState(),
                0, session.isGameOver());
    }

    public GameUpdate submitInput(UUID sessionId, String typedWord) throws SQLException {

        GameSession session = sessions.get(sessionId);

        if (session == null) {
            throw new IllegalArgumentException("Session not found");
        }

        boolean correct = session.processInput(typedWord);

        int score = scoreService.calculateScore(session).getValue();

        session.getStats().setScore(score);

        return new GameUpdate(sessionId,
                correct,
                session.getGameState(),
                score, session.isGameOver());
    }

    public Score endSession(UUID sessionId) {

        GameSession session = getSession(sessionId);

        if (session == null) {
            throw new IllegalArgumentException("Session not found");
        }

        return scoreService.calculateScore(session);
    }

    public GameUpdate getGameState(UUID sessionId) {

        GameSession session = sessions.get(sessionId);

        if (session == null) {
            throw new IllegalArgumentException("Session not found");
        }

        int score = scoreService.calculateScore(session).getValue();

        return new GameUpdate(
                sessionId,
                false, // no new input
                session.getGameState(),
                score,
                session.isGameOver());
    }
}