CREATE TABLE caregiver_consents (
    id UUID PRIMARY KEY,
    patient_id UUID NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,
    caregiver_id UUID NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,
    can_view_reports BOOLEAN NOT NULL DEFAULT FALSE,
    can_view_appointments BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    revoked_at TIMESTAMP WITH TIME ZONE,
    CONSTRAINT uq_caregiver_consent_pair UNIQUE (patient_id, caregiver_id),
    CONSTRAINT chk_caregiver_consent_distinct CHECK (patient_id <> caregiver_id)
);
CREATE INDEX idx_caregiver_consents_caregiver ON caregiver_consents (caregiver_id, revoked_at);