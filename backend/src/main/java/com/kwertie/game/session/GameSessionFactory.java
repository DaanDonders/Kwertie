package com.kwertie.game.session;

import java.sql.SQLException;
import java.util.UUID;

import com.kwertie.game.Enums.Difficulty;
import com.kwertie.game.Enums.GameMode;
import com.kwertie.game.config.GameConfig;
import com.kwertie.game.config.GameConfigFactory;
import com.kwertie.game.config.TypingConfig;
import com.kwertie.game.word.WordProvider;

public class GameSessionFactory {

    private final WordProvider wordProvider;

    public GameSessionFactory(WordProvider provider) {
        this.wordProvider = provider;
    }

    public GameSession createSession(GameMode mode, Difficulty difficulty) throws SQLException {

        GameConfig config = GameConfigFactory.create(mode, difficulty);
        UUID sessionId = UUID.randomUUID();

        return switch (mode) {

            case TYPING ->
                new TypingGameSession(
                        sessionId,
                        difficulty,
                        (TypingConfig) config,
                        wordProvider);

            case FALLING_WORDS ->
                new FallingWordsSession(sessionId);

            case LETTER_HERO ->
                new LetterHeroSession(sessionId);
        };
    }
}
