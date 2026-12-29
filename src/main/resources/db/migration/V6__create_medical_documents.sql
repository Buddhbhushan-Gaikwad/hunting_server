CREATE TABLE medical_documents (
    id UUID PRIMARY KEY,
    owner_id UUID NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,
    original_name VARCHAR(255) NOT NULL,
    stored_name VARCHAR(80) NOT NULL UNIQUE,
    content_type VARCHAR(100) NOT NULL,
    document_type VARCHAR(16) NOT NULL,
    size_bytes BIGINT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_medical_document_type CHECK (document_type IN ('REPORT', 'PRESCRIPTION')),
    CONSTRAINT chk_medical_document_size CHECK (size_bytes > 0 AND size_bytes <= 10485760)
);
CREATE INDEX idx_medical_documents_owner_created ON medical_documents (owner_id, created_at);