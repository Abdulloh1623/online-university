package uz.pdp.online_university.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import uz.pdp.online_university.dto.request.CreateExamSessionRequest;
import uz.pdp.online_university.dto.request.UpdateExamSessionStatusRequest;
import uz.pdp.online_university.dto.response.ExamSessionResponse;
import uz.pdp.online_university.service.ExamSessionService;
import uz.pdp.online_university.annotation.Auditable;
import uz.pdp.online_university.enums.AuditAction;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/exams/sessions")
@RequiredArgsConstructor
@Tag(name = "Exam Session Management", description = "Endpoints for managing the lifecycle of exam sessions, including creation, status updates, and starting exams.")
public class ExamSessionController {

    private final ExamSessionService examSessionService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'ACADEMIC_DEPARTMENT', 'TEACHER')")
    @Auditable(entityType = "ExamSession", action = AuditAction.CREATE, entityIdExpression = "#result.id")
    @Operation(summary = "Create a new exam session", description = "Creates a scheduled exam session for a student. Only accessible by Admin, Academic Dept, or Teacher.")
    public ResponseEntity<ExamSessionResponse> createSession(@Valid @RequestBody CreateExamSessionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(examSessionService.createSession(request));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ACADEMIC_DEPARTMENT', 'TEACHER')")
    @Operation(summary = "Get exam session details", description = "Retrieves full details of a specific exam session by its UUID.")
    public ResponseEntity<ExamSessionResponse> getSession(@PathVariable UUID id) {
        return ResponseEntity.ok(examSessionService.getSession(id));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'ACADEMIC_DEPARTMENT', 'TEACHER')")
    @Auditable(entityType = "ExamSession", action = AuditAction.STATE_CHANGE, entityIdExpression = "#id")
    @Operation(summary = "Update exam session status", description = "Updates the status of an exam session (e.g., to GRADED or INVALIDATED). Triggers result processing if status is GRADED.")
    public ResponseEntity<ExamSessionResponse> updateStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateExamSessionStatusRequest request) {
        return ResponseEntity.ok(examSessionService.updateStatus(id, request));
    }

    @PostMapping("/{id}/start")
    @PreAuthorize("hasRole('STUDENT')")
    @Auditable(entityType = "ExamSession", action = AuditAction.STATE_CHANGE, entityIdExpression = "#id")
    @Operation(summary = "Start exam session", description = "Allows a student to start their scheduled exam. Transitions status to IN_PROGRESS if eligible.")
    public ResponseEntity<ExamSessionResponse> startSession(@PathVariable UUID id) {
        return ResponseEntity.ok(examSessionService.startSession(id));
    }

    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ACADEMIC_DEPARTMENT', 'TEACHER') or #studentId == authentication.principal.id")
    @Operation(summary = "Get student exam sessions", description = "Retrieves all exam sessions for a specific student. Students can only see their own sessions.")
    public ResponseEntity<List<ExamSessionResponse>> getStudentSessions(@PathVariable Long studentId) {
        return ResponseEntity.ok(examSessionService.getSessionsByStudent(studentId));
    }
}
