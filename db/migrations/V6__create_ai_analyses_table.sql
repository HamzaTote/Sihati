-- AI Analyses table for storing AI-generated analysis results
CREATE TABLE ai_analyses (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    document_id UUID NOT NULL UNIQUE REFERENCES documents(id) ON DELETE CASCADE,
    summary TEXT NOT NULL,
    explanations JSONB NOT NULL DEFAULT '[]',
    suggested_questions JSONB NOT NULL DEFAULT '[]',
    disclaimer TEXT NOT NULL,
    tokens_used INTEGER,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

-- Index for faster lookups by document_id
CREATE INDEX idx_ai_analyses_document_id ON ai_analyses(document_id);
