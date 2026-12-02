-- V5__add_token_version_to_users.sql
ALTER TABLE users
    ADD COLUMN token_version INT NOT NULL DEFAULT 0;
