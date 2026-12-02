-- Skrip Basis Data SPACE STRIKE : ALIEN ATTTACK
-- Game Arcade Luar Angkasa Berbasis Java Swing & MySQL

CREATE DATABASE IF NOT EXISTS db_spacestrike
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
USE db_spacestrike;

DROP TABLE IF EXISTS high_scores;
DROP TABLE IF EXISTS pilots;

CREATE TABLE pilots (
    id INT AUTO_INCREMENT PRIMARY KEY,
    callsign VARCHAR(30) NOT NULL UNIQUE,
    favorite_mode VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE high_scores (
    id INT AUTO_INCREMENT PRIMARY KEY,
    callsign VARCHAR(30) NOT NULL,
    difficulty_mode VARCHAR(20) NOT NULL,
    wave_reached INT NOT NULL DEFAULT 1,
    score INT NOT NULL DEFAULT 0,
    recorded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_score_desc (score DESC),
    CONSTRAINT fk_high_scores_pilot
        FOREIGN KEY (callsign) REFERENCES pilots(callsign)
        ON UPDATE CASCADE
        ON DELETE CASCADE
);

-- Data Contoh Profil Pilot
INSERT INTO pilots (callsign, favorite_mode) VALUES
('AKMAL', 'MEDIUM'),
('NOVA', 'HARD'),
('VANGUARD', 'EASY'),
('ECLIPSE', 'NIGHTMARE')
ON DUPLICATE KEY UPDATE
    favorite_mode = VALUES(favorite_mode);

-- Data Contoh Papan Skor Tertinggi
INSERT INTO high_scores (callsign, difficulty_mode, wave_reached, score) VALUES
('AKMAL', 'MEDIUM', 3, 1450),
('NOVA', 'HARD', 4, 2380),
('VANGUARD', 'EASY', 2, 760),
('ECLIPSE', 'NIGHTMARE', 5, 4120);