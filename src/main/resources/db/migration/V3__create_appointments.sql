CREATE TABLE appointments (
    id UUID PRIMARY KEY,
    patient_id UUID NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,
    availability_id UUID NOT NULL REFERENCES doctor_availability(id),
    status VARCHAR(16) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_appointments_status CHECK (status IN ('REQUESTED', 'ACCEPTED', 'REJECTED', 'CANCELLED'))
);
CREATE INDEX idx_appointments_patient_created ON appointments (patient_id, created_at);
CREATE INDEX idx_appointments_availability ON appointments (availability_id);