package com.huntingtoncare.reports;

import java.time.Instant;
import java.util.UUID;

public final class MedicalDocumentDtos {
    private MedicalDocumentDtos() { }

    public record DocumentResponse(UUID id, String fileName, String contentType, MedicalDocumentType documentType,
                                   long sizeBytes, Instant createdAt) {
        public static DocumentResponse from(MedicalDocument document) {
            return new DocumentResponse(document.getId(), document.getOriginalName(), document.getContentType(),
                    document.getDocumentType(), document.getSizeBytes(), document.getCreatedAt());
        }
    }
}