ALTER TABLE users
    ADD COLUMN email_verified BOOLEAN NOT NULL DEFAULT FALSE;

ALTER TABLE one_time_token
    ADD CONSTRAINT uq_one_time_token_hash_token_type UNIQUE (hash, token_type);
