CREATE TABLE consultation_requests (
    id UUID PRIMARY KEY,
    appointment_id UUID NOT NULL REFERENCES appointments(id),
    requester_id UUID NOT NULL REFERENCES app_users(id),
    media_type VARCHAR(8) NOT NULL,
    status VARCHAR(16) NOT NULL,
    demo_mode BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_consultation_appointment UNIQUE (appointment_id),
    CONSTRAINT chk_consultation_media CHECK (media_type IN ('AUDIO', 'VIDEO')),
    CONSTRAINT chk_consultation_status CHECK (status IN ('REQUESTED', 'ACCEPTED', 'REJECTED', 'CANCELLED'))
);
CREATE INDEX idx_consultations_requester ON consultation_requests (requester_id, created_at);