package com.huntingtoncare.reports;

import com.huntingtoncare.caregiver.CaregiverConsentService;
import com.huntingtoncare.appointment.AppointmentRepository;
import com.huntingtoncare.appointment.AppointmentStatus;

import com.huntingtoncare.user.AppRole;
import com.huntingtoncare.user.AppUser;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import static com.huntingtoncare.reports.MedicalDocumentDtos.DocumentResponse;

@Service
public class MedicalDocumentService {
    private static final long MAX_SIZE = 10L * 1024 * 1024;
    private final MedicalDocumentRepository documents;
    private final CaregiverConsentService caregivers;
    private final AppointmentRepository appointments;
    private final Path storageDirectory;

    public MedicalDocumentService(MedicalDocumentRepository documents, CaregiverConsentService caregivers,
                                  AppointmentRepository appointments,
                                  @Value("${app.medical-documents-dir}") String storageDirectory) {
        this.documents = documents;
        this.caregivers = caregivers;
        this.appointments = appointments;
        this.storageDirectory = Path.of(storageDirectory).toAbsolutePath().normalize();
    }

    @Transactional
    public DocumentResponse upload(AppUser user, MultipartFile file, MedicalDocumentType type) {
        if (user.getRole() != AppRole.PATIENT) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only patients can upload their documents");
        if (file == null || file.isEmpty() || file.getSize() > MAX_SIZE) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a document no larger than 10 MB");
        String contentType = file.getContentType() == null ? "" : file.getContentType().toLowerCase(Locale.ROOT);
        String extension = allowedExtension(contentType);
        String originalName = safeOriginalName(file.getOriginalFilename());
        UUID storedId = UUID.randomUUID();
        Path destination = storageDirectory.resolve(storedId + extension).normalize();
        if (!destination.startsWith(storageDirectory)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid file name");
        try {
            Files.createDirectories(storageDirectory);
            file.transferTo(destination);
            verifyFileSignature(destination, contentType);
            MedicalDocument document = documents.save(new MedicalDocument(user, originalName,
                    destination.getFileName().toString(), contentType, type, file.getSize()));
            return DocumentResponse.from(document);
        } catch (IOException | RuntimeException exception) {
            try { Files.deleteIfExists(destination); } catch (IOException ignored) { }
            if (exception instanceof ResponseStatusException statusException) throw statusException;
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Document could not be stored securely");
        }
    }

    @Transactional(readOnly = true)
    public List<DocumentResponse> list(AppUser user, UUID patientId) {
        UUID ownerId = authorizedOwnerId(user, patientId);
        return documents.findAllByOwnerIdOrderByCreatedAtDesc(ownerId).stream().map(DocumentResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public DownloadedDocument download(AppUser user, UUID id, UUID patientId) {
        MedicalDocument document = documents.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Document not found"));
        UUID ownerId = authorizedOwnerId(user, patientId == null && user.getRole() == AppRole.PATIENT
                ? user.getId() : patientId);
        if (!document.getOwner().getId().equals(ownerId)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Document not found");
        Path file = storageDirectory.resolve(document.getStoredName()).normalize();
        if (!file.startsWith(storageDirectory) || !Files.isRegularFile(file)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Document file not found");
        return new DownloadedDocument(document, new FileSystemResource(file));
    }

    private UUID authorizedOwnerId(AppUser user, UUID patientId) {
        if (user.getRole() == AppRole.PATIENT) {
            if (patientId != null && !patientId.equals(user.getId())) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Documents are not authorized for this account");
            return user.getId();
        }
        if (user.getRole() == AppRole.CAREGIVER && patientId != null
                && caregivers.canViewReports(patientId, user.getId())) return patientId;
        if (user.getRole() == AppRole.DOCTOR && patientId != null
                && appointments.hasAcceptedAppointmentBetween(patientId, user.getId(), AppointmentStatus.ACCEPTED)) return patientId;
        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Documents are not authorized for this account");
    }

    private String allowedExtension(String contentType) {
        return switch (contentType) {
            case "application/pdf" -> ".pdf";
            case "image/jpeg" -> ".jpg";
            case "image/png" -> ".png";
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only PDF, JPEG, or PNG files are accepted");
        };
    }

    private String safeOriginalName(String originalName) {
        if (originalName == null || originalName.isBlank()) return "medical-document";
        String normalized = originalName.replace('\\', '/');
        String name = normalized.substring(normalized.lastIndexOf('/') + 1).replaceAll("[^A-Za-z0-9._ -]", "_");
        return name.length() > 255 ? name.substring(name.length() - 255) : name;
    }

    private void verifyFileSignature(Path file, String contentType) throws IOException {
        byte[] bytes = Files.readAllBytes(file);
        boolean valid = switch (contentType) {
            case "application/pdf" -> bytes.length >= 5 && new String(bytes, 0, 5, java.nio.charset.StandardCharsets.US_ASCII).equals("%PDF-");
            case "image/png" -> bytes.length >= 8 && (bytes[0] & 0xff) == 0x89 && bytes[1] == 0x50 && bytes[2] == 0x4e && bytes[3] == 0x47;
            case "image/jpeg" -> bytes.length >= 3 && (bytes[0] & 0xff) == 0xff && (bytes[1] & 0xff) == 0xd8 && (bytes[2] & 0xff) == 0xff;
            default -> false;
        };
        if (!valid) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File contents do not match the selected document type");
    }

    public record DownloadedDocument(MedicalDocument document, Resource resource) { }
}