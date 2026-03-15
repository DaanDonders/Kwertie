--COPY public."MainWordList"(word)
--FROM '/docker-entrypoint-initdb.d/english_words.csv'
--DELIMITER ','
--CSV HEADER;
-- >>>mogelijke optie om csv bestand aan docker toe te voegen voor betere afsplitsing data(tabel) en database init
-- Create words table
CREATE TABLE IF NOT EXISTS main_word_list (
    word VARCHAR(255) NOT NULL,
    difficulty INTEGER NOT NULL CHECK (
        difficulty BETWEEN 1
        AND 10
    ),
    CONSTRAINT unique_word UNIQUE (word) -- De 'safety bit' tegen duplicaten
);

COPY main_word_list(word, difficulty)
FROM
    '/docker-entrypoint-initdb.d/word_list.csv' DELIMITER ',' CSV HEADER;

-- Create leaderboard table
CREATE TABLE IF NOT EXISTS leaderboard_entries (
    id SERIAL PRIMARY KEY,
    username CHAR(3) NOT NULL CHECK (username ~ '^[A-Z0-9]{3}$'),
    game_mode VARCHAR(50) NOT NULL,
    difficulty VARCHAR(50) NOT NULL,
    score INTEGER NOT NULL,
    accuracy NUMERIC(5, 2),
    wpm INTEGER,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Index for faster retrieval of top scores per game mode
CREATE INDEX idx_leaderboard_mode_score ON leaderboard_entries (game_mode, difficulty, score DESC);

-- Prevent negative scores
ALTER TABLE
    leaderboard_entries
ADD
    CONSTRAINT positive_score CHECK (score >= 0);

COPY leaderboard_entries(username, game_mode, difficulty, score, accuracy, wpm)
FROM
    '/docker-entrypoint-initdb.d/leaderboard_seed.csv' DELIMITER ',' CSV HEADER;