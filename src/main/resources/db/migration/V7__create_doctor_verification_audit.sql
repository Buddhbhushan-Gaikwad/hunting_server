CREATE TABLE doctor_verification_decisions (
    id UUID PRIMARY KEY,
    doctor_id UUID NOT NULL REFERENCES doctor_profiles(id),
    reviewer_id UUID NOT NULL REFERENCES app_users(id),
    decision VARCHAR(16) NOT NULL,
    reason VARCHAR(1000),
    reviewed_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_doctor_verification_decision CHECK (decision IN ('APPROVED', 'REJECTED'))
);
CREATE INDEX idx_doctor_verification_decisions_doctor ON doctor_verification_decisions (doctor_id, reviewed_at);