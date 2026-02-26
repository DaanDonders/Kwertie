--COPY public."MainWordList"(word)
--FROM '/docker-entrypoint-initdb.d/english_words.csv'
--DELIMITER ','
--CSV HEADER;
-- >>>mogelijke optie om csv bestand aan docker toe te voegen voor betere afsplitsing data(tabel) en database init

-- Create words table
CREATE TABLE IF NOT EXISTS main_word_list (
    word VARCHAR(255) NOT NULL
);

-- Load words from CSV
COPY main_word_list(word)
FROM '/docker-entrypoint-initdb.d/word_list.csv'
CSV HEADER;