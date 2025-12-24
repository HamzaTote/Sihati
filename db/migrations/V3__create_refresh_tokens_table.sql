-- V3: Create refresh_tokens table
-- This migration creates the refresh tokens table for JWT session management

CREATE TABLE refresh_tokens (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    token_hash VARCHAR(255) NOT NULL UNIQUE,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

-- Index for token lookups
CREATE INDEX idx_refresh_tokens_token_hash ON refresh_tokens(token_hash);

-- Index for user token cleanup
CREATE INDEX idx_refresh_tokens_user_id ON refresh_tokens(user_id);

-- Index for expired token cleanup
CREATE INDEX idx_refresh_tokens_expires_at ON refresh_tokens(expires_at);
