-- Health Metrics table for analytics service
CREATE TABLE IF NOT EXISTS health_metrics (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL,
    document_id UUID NOT NULL,
    metric_name VARCHAR(100) NOT NULL,
    value DECIMAL(10,3) NOT NULL,
    unit VARCHAR(50) NOT NULL,
    reference_min DECIMAL(10,3),
    reference_max DECIMAL(10,3),
    status VARCHAR(20) NOT NULL,
    recorded_date DATE NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

-- Index for user metrics lookup
CREATE INDEX idx_health_metrics_user_metric ON health_metrics(user_id, metric_name);

-- Index for trend queries
CREATE INDEX idx_health_metrics_trend ON health_metrics(user_id, metric_name, recorded_date);

-- Index for document lookup
CREATE INDEX idx_health_metrics_document ON health_metrics(document_id);
