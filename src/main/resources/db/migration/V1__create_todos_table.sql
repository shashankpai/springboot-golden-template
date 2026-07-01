-- V1: Initial schema — Todos table
CREATE TABLE IF NOT EXISTS todos (
    id          BIGSERIAL       PRIMARY KEY,
    version     BIGINT          NOT NULL DEFAULT 0,
    title       VARCHAR(255)    NOT NULL,
    description VARCHAR(2000),
    status      VARCHAR(20)     NOT NULL DEFAULT 'OPEN',
    completed   BOOLEAN         NOT NULL DEFAULT FALSE,
    created_at  TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ     NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_todos_status    ON todos (status);
CREATE INDEX idx_todos_completed ON todos (completed);
CREATE INDEX idx_todos_created_at ON todos (created_at DESC);
