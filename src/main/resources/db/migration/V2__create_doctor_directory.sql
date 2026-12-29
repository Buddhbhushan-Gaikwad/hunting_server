CREATE TABLE doctor_profiles (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,
    qualification VARCHAR(200) NOT NULL,
    specialization VARCHAR(120) NOT NULL,
    experience_years INTEGER NOT NULL,
    profile_photo_url VARCHAR(500),
    clinic_name VARCHAR(160) NOT NULL,
    city VARCHAR(100) NOT NULL,
    bio VARCHAR(1000) NOT NULL,
    verification_status VARCHAR(24) NOT NULL,
    CONSTRAINT uq_doctor_profiles_user_id UNIQUE (user_id),
    CONSTRAINT chk_doctor_profiles_experience CHECK (experience_years >= 0),
    CONSTRAINT chk_doctor_profiles_status CHECK (verification_status IN ('PENDING', 'APPROVED', 'REJECTED', 'VERIFIED_DEMO'))
);
CREATE INDEX idx_doctor_profiles_status ON doctor_profiles (verification_status);
CREATE INDEX idx_doctor_profiles_specialization ON doctor_profiles (specialization);
CREATE INDEX idx_doctor_profiles_city ON doctor_profiles (city);

CREATE TABLE doctor_availability (
    id UUID PRIMARY KEY,
    doctor_id UUID NOT NULL REFERENCES doctor_profiles(id) ON DELETE CASCADE,
    starts_at TIMESTAMP WITH TIME ZONE NOT NULL,
    ends_at TIMESTAMP WITH TIME ZONE NOT NULL,
    available BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT uq_doctor_availability_start UNIQUE (doctor_id, starts_at),
    CONSTRAINT chk_doctor_availability_range CHECK (ends_at > starts_at)
);
CREATE INDEX idx_doctor_availability_lookup ON doctor_availability (doctor_id, starts_at, available);