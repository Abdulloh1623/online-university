package uz.pdp.online_university.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import uz.pdp.online_university.dto.request.SubmitExamResultRequest;
import uz.pdp.online_university.dto.response.ExamSlotResponse;
import uz.pdp.online_university.security.CustomUserDetails;
import uz.pdp.online_university.service.ExamService;
import uz.pdp.online_university.annotation.Auditable;
import uz.pdp.online_university.enums.AuditAction;

@RestController
@RequestMapping("/api/admission/exams")
@RequiredArgsConstructor
@Tag(name = "Admission Exam Scheduling", description = "Endpoints for applicants to browse and book exam slots.")
public class AdmissionExamController {

    private final ExamService examService;

    @GetMapping("/slots")
    @PreAuthorize("hasRole('APPLICANT')")
    @Operation(summary = "Get available exam slots", description = "Retrieves a paginated list of upcoming exam slots with available capacity.")
    public ResponseEntity<Page<ExamSlotResponse>> getAvailableSlots(Pageable pageable) {
        return ResponseEntity.ok(examService.getAvailableSlots(pageable));
    }

    @PostMapping("/slots/{slotId}/book")
    @PreAuthorize("hasRole('APPLICANT')")
    @Auditable(entityType = "ExamSlot", action = AuditAction.STATE_CHANGE, entityIdExpression = "#slotId")
    @Operation(summary = "Book an exam slot", description = "Allows a verified applicant to confirm an exam slot. Updates state to EXAM_SCHEDULED and sends notification.")
    public ResponseEntity<Void> bookSlot(
            @PathVariable Long slotId,
            @AuthenticationPrincipal CustomUserDetails user) {

        examService.bookSlot(slotId, user.getId());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/sessions/{sessionId}/results")
    @PreAuthorize("hasAnyRole('ADMIN', 'ACADEMIC_DEPARTMENT')")
    @Auditable(entityType = "ExamSession", action = AuditAction.STATE_CHANGE, entityIdExpression = "#sessionId")
    @Operation(summary = "Submit exam result", description = "Allows Academic Department or Admin to submit scores and flag suspicious behavior. Updates applicant state and sends notification.")
    public ResponseEntity<Void> submitResult(
            @PathVariable Long sessionId,
            @jakarta.validation.Valid @RequestBody SubmitExamResultRequest request) {

        examService.submitResult(sessionId, request);
        return ResponseEntity.noContent().build();
    }
}
