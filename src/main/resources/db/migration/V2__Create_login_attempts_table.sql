CREATE TABLE login_attempts (
    id BIGSERIAL PRIMARY KEY,
    ip_address VARCHAR(45) NOT NULL UNIQUE,
    failed_attempts INTEGER NOT NULL DEFAULT 0,
    first_failed_at TIMESTAMP,
    last_failed_at TIMESTAMP,
    blocked_until TIMESTAMP
);
CREATE INDEX idx_login_attempts_blocked_until ON login_attempts(blocked_until);
