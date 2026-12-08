-- DNS Lookup Simulator (JDBC + MySQL)
CREATE DATABASE IF NOT EXISTS dns_simulator;
USE dns_simulator;

DROP TABLE IF EXISTS query_log;
DROP TABLE IF EXISTS dns_cache;
DROP TABLE IF EXISTS domain_records;

-- Authoritative records (loaded into the Tree at startup)
CREATE TABLE domain_records (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    domain      VARCHAR(255) NOT NULL UNIQUE,
    ip_address  VARCHAR(45)  NOT NULL
);

-- Cache with expiry (TTL)
CREATE TABLE dns_cache (
    domain      VARCHAR(255) PRIMARY KEY,
    ip_address  VARCHAR(45)  NOT NULL,
    cached_at   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expires_at  TIMESTAMP    NOT NULL
);

-- History of every lookup
CREATE TABLE query_log (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    domain      VARCHAR(255) NOT NULL,
    ip_address  VARCHAR(45),
    result      ENUM('CACHE_HIT','TREE_HIT','NOT_FOUND') NOT NULL,
    queried_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO domain_records (domain, ip_address) VALUES
('google.com',        '142.250.190.14'),
('www.google.com',    '142.250.190.36'),
('mail.google.com',   '142.250.183.37'),
('github.com',        '140.82.114.4'),
('www.github.com',    '140.82.114.4'),
('wikipedia.org',     '208.80.154.224'),
('en.wikipedia.org',  '208.80.154.224'),
('annauniv.edu',      '14.139.161.10'),
('www.annauniv.edu',  '14.139.161.10'),
('openai.com',        '104.18.33.45');
