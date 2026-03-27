package uz.pdp.online_university.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import uz.pdp.online_university.dto.request.CreateExamSlotRequest;
import uz.pdp.online_university.dto.request.UpdateExamSlotRequest;
import uz.pdp.online_university.dto.response.ExamSlotResponse;
import uz.pdp.online_university.service.ExamSlotService;
import uz.pdp.online_university.annotation.Auditable;
import uz.pdp.online_university.enums.AuditAction;

import java.util.List;

@RestController
@RequestMapping("/api/v1/exams/slots")
@RequiredArgsConstructor
@Tag(name = "Exam Slot Management", description = "APIs for managing available exam time slots")
public class ExamSlotController {

    private final ExamSlotService slotService;

    @Operation(summary = "Create a new exam slot (Admin/Academic Dept)")
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'ACADEMIC_DEPARTMENT')")
    @Auditable(entityType = "ExamSlot", action = AuditAction.CREATE, entityIdExpression = "#result.id")
    public ResponseEntity<ExamSlotResponse> createSlot(@Valid @RequestBody CreateExamSlotRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(slotService.createSlot(request));
    }

    @Operation(summary = "Get all exam slots (Admin/Academic Dept)")
    @GetMapping("/all")
    @PreAuthorize("hasAnyRole('ADMIN', 'ACADEMIC_DEPARTMENT')")
    public ResponseEntity<List<ExamSlotResponse>> getAllSlots() {
        return ResponseEntity.ok(slotService.getAllSlots());
    }

    @Operation(summary = "Get available exam slots (Public/Student)")
    @GetMapping
    public ResponseEntity<Page<ExamSlotResponse>> getAvailableSlots(Pageable pageable) {
        return ResponseEntity.ok(slotService.getAvailableSlots(pageable));
    }

    @Operation(summary = "Update an exam slot (Admin/Academic Dept)")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ACADEMIC_DEPARTMENT')")
    @Auditable(entityType = "ExamSlot", action = AuditAction.UPDATE, entityIdExpression = "#id")
    public ResponseEntity<ExamSlotResponse> updateSlot(@PathVariable Long id, @Valid @RequestBody UpdateExamSlotRequest request) {
        return ResponseEntity.ok(slotService.updateSlot(id, request));
    }

    @Operation(summary = "Delete an exam slot (Admin/Academic Dept)")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ACADEMIC_DEPARTMENT')")
    @Auditable(entityType = "ExamSlot", action = AuditAction.DELETE, entityIdExpression = "#id")
    public ResponseEntity<Void> deleteSlot(@PathVariable Long id) {
        slotService.deleteSlot(id);
        return ResponseEntity.noContent().build();
    }
}
