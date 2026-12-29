CREATE TABLE chat_conversations (
    id UUID PRIMARY KEY,
    appointment_id UUID NOT NULL REFERENCES appointments(id),
    patient_id UUID NOT NULL REFERENCES app_users(id),
    doctor_id UUID NOT NULL REFERENCES app_users(id),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_chat_conversation_appointment UNIQUE (appointment_id)
);
CREATE INDEX idx_chat_conversations_patient ON chat_conversations (patient_id, created_at);
CREATE INDEX idx_chat_conversations_doctor ON chat_conversations (doctor_id, created_at);

CREATE TABLE chat_messages (
    id UUID PRIMARY KEY,
    conversation_id UUID NOT NULL REFERENCES chat_conversations(id) ON DELETE CASCADE,
    sender_id UUID NOT NULL REFERENCES app_users(id),
    content VARCHAR(2000) NOT NULL,
    sent_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_chat_message_content CHECK (length(trim(content)) > 0)
);
CREATE INDEX idx_chat_messages_conversation_sent ON chat_messages (conversation_id, sent_at);