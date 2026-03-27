package uz.pdp.online_university.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import uz.pdp.online_university.dto.request.ReviewAppealRequest;
import uz.pdp.online_university.dto.request.SubmitAppealRequest;
import uz.pdp.online_university.dto.response.AppealResponse;
import uz.pdp.online_university.service.ExamAppealService;
import uz.pdp.online_university.annotation.Auditable;
import uz.pdp.online_university.enums.AuditAction;

import java.util.List;

@RestController
@RequestMapping("/api/v1/exams/appeals")
@RequiredArgsConstructor
@Tag(name = "Exam Appeal Management", description = "Endpoints for students to submit exam appeals and for staff to review them.")
public class ExamAppealController {

    private final ExamAppealService appealService;

    @PostMapping
    @PreAuthorize("hasRole('STUDENT')")
    @Auditable(entityType = "ExamAppeal", action = AuditAction.CREATE, entityIdExpression = "#result.id")
    @Operation(summary = "Submit an exam appeal", description = "Allows a student to appeal a FAILED or INVALIDATED exam result within the allowed window.")
    public ResponseEntity<AppealResponse> submitAppeal(@Valid @RequestBody SubmitAppealRequest request) {
        return ResponseEntity.ok(appealService.submitAppeal(request));
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Get my appeals", description = "Retrieves all appeals submitted by the current student.")
    public ResponseEntity<List<AppealResponse>> getMyAppeals() {
        return ResponseEntity.ok(appealService.getMyAppeals());
    }

    @GetMapping("/queue")
    @PreAuthorize("hasAnyRole('ADMIN', 'ACADEMIC_DEPARTMENT')")
    @Operation(summary = "Get appeal review queue", description = "Retrieves all active appeals (SUBMITTED or IN_REVIEW) for staff evaluation.")
    public ResponseEntity<List<AppealResponse>> getQueue() {
        return ResponseEntity.ok(appealService.getQueue());
    }

    @PutMapping("/{id}/review")
    @PreAuthorize("hasAnyRole('ADMIN', 'ACADEMIC_DEPARTMENT')")
    @Auditable(entityType = "ExamAppeal", action = AuditAction.STATE_CHANGE, entityIdExpression = "#id")
    @Operation(summary = "Review an exam appeal", description = "Allows staff to approve or reject an appeal with a decision reason.")
    public ResponseEntity<AppealResponse> reviewAppeal(
            @PathVariable Long id,
            @Valid @RequestBody ReviewAppealRequest request) {
        return ResponseEntity.ok(appealService.reviewAppeal(id, request));
    }
}
