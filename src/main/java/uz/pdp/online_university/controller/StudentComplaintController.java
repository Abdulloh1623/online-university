package uz.pdp.online_university.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import uz.pdp.online_university.annotation.Auditable;
import uz.pdp.online_university.dto.request.CreateComplaintRequest;
import uz.pdp.online_university.dto.response.ComplaintDto;
import uz.pdp.online_university.dto.response.PagedResponse;
import uz.pdp.online_university.entity.User;
import uz.pdp.online_university.enums.AuditAction;
import uz.pdp.online_university.service.StudentComplaintService;

@RestController
@RequestMapping("/api/v1/complaints")
@RequiredArgsConstructor
@Tag(name = "Student Complaint Controller", description = "Endpoints for students to submit and view their academic complaints related to courses, with rate limiting and course enrollment checks.")
public class StudentComplaintController {

    private final StudentComplaintService complaintService;

    @PostMapping
    @PreAuthorize("hasRole('STUDENT')")
    @Auditable(entityType = "StudentComplaint", action = AuditAction.CREATE, entityIdExpression = "#result.id")
    @Operation(summary = "Submit a Complaint", description = "Submits a new academic complaint. Rate limited to 5 per day. Requires course enrollment.")
    public ResponseEntity<ComplaintDto> createComplaint(@Valid @RequestBody CreateComplaintRequest request,
                                                        @AuthenticationPrincipal User student) {
        return ResponseEntity.status(HttpStatus.CREATED).body(complaintService.createComplaint(request, student));
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Get My Complaints", description = "Retrieves all complaints submitted by the authenticated student.")
    public ResponseEntity<PagedResponse<ComplaintDto>> getMyComplaints(@AuthenticationPrincipal User student,
                                                                       Pageable pageable) {
        return ResponseEntity.ok(complaintService.getMyComplaints(student, pageable));
    }
}
