package com.huntingtoncare.reports;

import com.huntingtoncare.user.AppUser;
import jakarta.validation.constraints.NotNull;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

import static com.huntingtoncare.reports.MedicalDocumentDtos.DocumentResponse;

@RestController
@RequestMapping("/api/v1/reports")
@Validated
public class MedicalDocumentController {
    private final MedicalDocumentService documents;

    public MedicalDocumentController(MedicalDocumentService documents) { this.documents = documents; }

    @GetMapping
    public List<DocumentResponse> list(@AuthenticationPrincipal AppUser user,
                                       @RequestParam(required = false) UUID patientId) {
        return documents.list(user, patientId);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public DocumentResponse upload(@AuthenticationPrincipal AppUser user,
                                   @RequestParam("file") @NotNull MultipartFile file,
                                   @RequestParam("documentType") MedicalDocumentType type) {
        return documents.upload(user, file, type);
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> download(@AuthenticationPrincipal AppUser user, @PathVariable UUID id,
                                             @RequestParam(required = false) UUID patientId) {
        var downloaded = documents.download(user, id, patientId);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(downloaded.document().getContentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(downloaded.document().getOriginalName()).build().toString())
                .body(downloaded.resource());
    }
}