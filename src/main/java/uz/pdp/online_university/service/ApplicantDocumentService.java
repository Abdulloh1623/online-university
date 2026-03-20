package uz.pdp.online_university.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import uz.pdp.online_university.audit.AuditLogService;
import uz.pdp.online_university.dto.request.UpdateDocumentStatusRequest;
import uz.pdp.online_university.dto.response.DocumentResponse;
import uz.pdp.online_university.entity.ApplicantDocument;
import uz.pdp.online_university.entity.ApplicantProfile;
import uz.pdp.online_university.entity.User;
import uz.pdp.online_university.enums.AuditAction;
import uz.pdp.online_university.enums.DocumentStatus;
import uz.pdp.online_university.enums.DocumentType;
import uz.pdp.online_university.exception.ResourceNotFoundException;
import uz.pdp.online_university.repository.ApplicantDocumentRepository;
import uz.pdp.online_university.repository.ApplicantProfileRepository;
import uz.pdp.online_university.repository.UserRepository;
import uz.pdp.online_university.security.CustomUserDetails;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ApplicantDocumentService {

    private final ApplicantDocumentRepository repository;
    private final UserRepository userRepository;
    private final ApplicantProfileRepository profileRepository;
    private final StorageService storageService;
    private final DocumentVirusScanner virusScanner;
    private final AuditLogService auditLogService;
    private final NotificationService notificationService;

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5MB

    @Transactional
    public DocumentResponse uploadDocument(CustomUserDetails userDetails, MultipartFile file, DocumentType type) {

        Long id = userDetails.getId();
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));

        validateFile(file);

        if (!virusScanner.isSafe(file)) {
            throw new IllegalArgumentException("File failed virus scan");
        }

        // Check if pending document exists, we might overwrite it
        Optional<ApplicantDocument> existingOpt = repository.findByUserIdAndType(user.getId(), type);
        if (existingOpt.isPresent()) {
            ApplicantDocument existing = existingOpt.get();
            if (existing.getStatus() == DocumentStatus.PENDING_REVIEW || existing.getStatus() == DocumentStatus.REJECTED) {
                // Delete old file
                storageService.delete(existing.getFilePath());
                repository.delete(existing);
            } else {
                throw new IllegalArgumentException("Cannot re-upload document that is already approved.");
            }
        }

        String storedFilename = storageService.store(file);

        ApplicantDocument document = new ApplicantDocument();
        document.setUser(user);
        document.setType(type);
        document.setFilePath(storedFilename);
        document.setStatus(DocumentStatus.PENDING_REVIEW);

        document = repository.save(document);

        // Record Audit log
        auditLogService.logAsync(
                user.getId(),
                "USER", // simplified actor role
                "ApplicantDocument",
                document.getId().toString(),
                AuditAction.CREATE,
                null,
                "Uploaded " + type + " document"
        );

        return DocumentResponse.builder()
                .id(document.getId())
                .type(document.getType())
                .status(document.getStatus())
                .uploadedAt(document.getUploadedAt())
                .build();
    }

    public List<DocumentResponse> getUserDocuments(Long userId) {
        return repository.findByUserId(userId).stream()
                .map(doc -> DocumentResponse.builder()
                        .id(doc.getId())
                        .type(doc.getType())
                        .status(doc.getStatus())
                        .uploadedAt(doc.getUploadedAt())
                        .build())
                .collect(Collectors.toList());
    }

    private void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("File size exceeds 5MB limit");
        }

        String contentType = file.getContentType();
        if (contentType == null || !(
                contentType.equals("application/pdf") ||
                        contentType.equals("image/jpeg") ||
                        contentType.equals("image/png") ||
                        contentType.equals("image/jpg"))) {
            throw new IllegalArgumentException("Only PDF, JPG, and PNG files are allowed");
        }
    }

    public Page<DocumentResponse> getReviewQueue(DocumentStatus status, Pageable pageable) {
        return repository.findAllByStatusOrderByUploadedAtAsc(status, pageable)
                .map(this::mapToResponse);
    }

    @Transactional
    public DocumentResponse updateDocumentStatus(Long documentId, UpdateDocumentStatusRequest request, CustomUserDetails actor) {
        ApplicantDocument document = repository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("ApplicantDocument", "id", documentId));

        DocumentStatus oldStatus = document.getStatus();
        document.setStatus(request.getStatus());
        document = repository.save(document);

        // Record Audit log
        auditLogService.logAsync(
                actor.getId(),
                actor.getAuthorities().toString(),
                "ApplicantDocument",
                document.getId().toString(),
                AuditAction.UPDATE,
                null,
                String.format("Changed document status from %s to %s. Feedback: %s",
                        oldStatus, request.getStatus(), request.getFeedback())
        );

        // Update Applicant Profile State
        updateApplicantProfileState(document.getUser().getId());

        // Send Notification
        notificationService.send(uz.pdp.online_university.dto.request.NotifyRequest.builder()
                .userId(document.getUser().getId())
                .templateKey(request.getStatus() == DocumentStatus.APPROVED 
                    ? uz.pdp.online_university.enums.NotificationTemplateKey.DOC_APPROVED 
                    : uz.pdp.online_university.enums.NotificationTemplateKey.DOC_REJECTED)
                .variables(java.util.Map.of(
                        "docType", document.getType().name(),
                        "feedback", request.getFeedback() != null ? request.getFeedback() : ""
                ))
                .build());

        return mapToResponse(document);
    }

    private void updateApplicantProfileState(Long userId) {
        ApplicantProfile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("ApplicantProfile", "userId", userId));

        List<ApplicantDocument> docs = repository.findByUserId(userId);

        boolean anyRejected = docs.stream().anyMatch(d -> d.getStatus() == DocumentStatus.REJECTED);
        boolean allApproved = docs.size() >= 2 && docs.stream().allMatch(d -> d.getStatus() == DocumentStatus.APPROVED);

        if (anyRejected) {
            profile.setCurrentState(uz.pdp.online_university.enums.ApplicantState.REJECTED_DOCS);
        } else if (allApproved) {
            profile.setCurrentState(uz.pdp.online_university.enums.ApplicantState.VERIFIED);
        } else {
            profile.setCurrentState(uz.pdp.online_university.enums.ApplicantState.DOCS_IN_REVIEW);
        }
        profileRepository.save(profile);
    }

    private DocumentResponse mapToResponse(ApplicantDocument doc) {
        return DocumentResponse.builder()
                .id(doc.getId())
                .userId(doc.getUser().getId())
                .fullName(doc.getUser().getFirstName() + " " + doc.getUser().getLastName())
                .type(doc.getType())
                .status(doc.getStatus())
                .uploadedAt(doc.getUploadedAt())
                .build();
    }
}
