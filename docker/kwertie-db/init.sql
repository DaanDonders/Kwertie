-- Create words table
CREATE TABLE IF NOT EXISTS words (
    id SERIAL PRIMARY KEY,
    word VARCHAR(255) NOT NULL
);

-- Seed words
INSERT INTO words (word) VALUES
('appel'),
('banaan'),
('sinaasappel'),
('tafel'),
('stoel');

-- Create messages table
CREATE TABLE IF NOT EXISTS messages (
    id SERIAL PRIMARY KEY,
    text VARCHAR(255) NOT NULL
);

-- Seed messages
INSERT INTO messages (text) VALUES
('helloworld');
