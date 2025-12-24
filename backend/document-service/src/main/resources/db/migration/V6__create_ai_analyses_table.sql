-- Create AI analyses table for storing AI analysis results
CREATE TABLE ai_analyses (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    document_id UUID NOT NULL UNIQUE,
    summary TEXT NOT NULL,
    explanations JSONB,
    suggested_questions JSONB,
    disclaimer TEXT NOT NULL,
    tokens_used INTEGER,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_ai_analyses_document FOREIGN KEY (document_id) REFERENCES documents(id) ON DELETE CASCADE
);

-- Create index for faster lookups by document_id
CREATE INDEX idx_ai_analyses_document_id ON ai_analyses(document_id);
