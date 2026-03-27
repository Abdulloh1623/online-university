package uz.pdp.online_university.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import uz.pdp.online_university.dto.request.UpdateDocumentStatusRequest;
import uz.pdp.online_university.dto.response.DocumentResponse;
import uz.pdp.online_university.enums.DocumentStatus;
import uz.pdp.online_university.enums.DocumentType;
import uz.pdp.online_university.security.CustomUserDetails;
import uz.pdp.online_university.service.ApplicantDocumentService;
import uz.pdp.online_university.annotation.Auditable;
import uz.pdp.online_university.enums.AuditAction;

import java.util.List;

@RestController
@RequestMapping("/api/admission/documents")
@RequiredArgsConstructor
@Tag(name = "Admission Document Management", description = "Endpoints for managing applicant documents and the review queue.")
public class AdmissionDocumentController {

    private final ApplicantDocumentService documentService;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("isAuthenticated()")
    @Auditable(entityType = "AdmissionDocument", action = AuditAction.CREATE, entityIdExpression = "#result.id")
    @Operation(summary = "Upload admission document", description = "Uploads an admission document (PASSPORT, DIPLOMA, CERTIFICATE)")
    public ResponseEntity<DocumentResponse> uploadDocument(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestParam("file") MultipartFile file,
            @RequestParam("type") DocumentType type) {

        DocumentResponse response = documentService.uploadDocument(userDetails, file, type);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get user documents", description = "Retrieves a list of documents uploaded by the authenticated user")
    public ResponseEntity<List<DocumentResponse>> getUserDocuments(
            @AuthenticationPrincipal CustomUserDetails principal) {

        List<DocumentResponse> documents = documentService.getUserDocuments(principal.getId());
        return ResponseEntity.ok(documents);
    }

    @PatchMapping("/{documentId}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'ACADEMIC_DEPARTMENT')")
    @Auditable(entityType = "AdmissionDocument", action = AuditAction.STATE_CHANGE, entityIdExpression = "#documentId")
    @Operation(summary = "Update admission document status", description = "Allows Admin or Academic Department to approve or reject an applicant's document.")
    public ResponseEntity<DocumentResponse> updateDocumentStatus(
            @PathVariable Long documentId,
            @Valid @RequestBody UpdateDocumentStatusRequest request,
            @AuthenticationPrincipal CustomUserDetails actor) {

        DocumentResponse response = documentService.updateDocumentStatus(documentId, request, actor);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/queue")
    @PreAuthorize("hasAnyRole('ADMIN', 'ACADEMIC_DEPARTMENT')")
    @Operation(summary = "Get document review queue", description = "Retrieves a list of documents pending review, sorted by date. Accessible by Admin and Academic Department.")
    public ResponseEntity<Page<DocumentResponse>> getReviewQueue(
            @RequestParam(defaultValue = "PENDING_REVIEW") DocumentStatus status,
            Pageable pageable) {

        return ResponseEntity.ok(documentService.getReviewQueue(status, pageable));
    }
}
