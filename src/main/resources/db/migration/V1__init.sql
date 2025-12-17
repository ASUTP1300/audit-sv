CREATE TABLE audits (
    id UUID PRIMARY KEY,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    status VARCHAR(32) NOT NULL,
    mode VARCHAR(32) NOT NULL,
    target_url TEXT NOT NULL,
    normalized_url TEXT NOT NULL,
    final_url TEXT NULL,
    host TEXT NULL,
    consent_active BOOLEAN NOT NULL,
    score INTEGER NULL,
    risk_level VARCHAR(32) NULL,
    error_code TEXT NULL,
    error_message TEXT NULL
);

CREATE INDEX idx_audits_status_created_at ON audits (status, created_at);

CREATE TABLE audit_findings (
    id BIGSERIAL PRIMARY KEY,
    audit_id UUID NOT NULL REFERENCES audits(id) ON DELETE CASCADE,
    code TEXT NOT NULL,
    title TEXT NOT NULL,
    category VARCHAR(32) NOT NULL,
    severity VARCHAR(32) NOT NULL,
    description TEXT NOT NULL,
    recommendation TEXT NOT NULL,
    evidence_json TEXT NOT NULL
);

CREATE INDEX idx_findings_audit_id ON audit_findings (audit_id);

CREATE TABLE audit_reports (
    audit_id UUID PRIMARY KEY REFERENCES audits(id) ON DELETE CASCADE,
    summary_text TEXT NOT NULL,
    report_md TEXT NOT NULL,
    report_html TEXT NOT NULL,
    generated_at TIMESTAMPTZ NOT NULL
);
