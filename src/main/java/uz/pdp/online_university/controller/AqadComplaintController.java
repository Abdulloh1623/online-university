package uz.pdp.online_university.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import uz.pdp.online_university.annotation.Auditable;
import uz.pdp.online_university.dto.request.UpdateComplaintStatusRequest;
import uz.pdp.online_university.dto.response.ComplaintDto;
import uz.pdp.online_university.dto.response.PagedResponse;
import uz.pdp.online_university.entity.User;
import uz.pdp.online_university.enums.AuditAction;
import uz.pdp.online_university.service.StudentComplaintService;

@RestController
@RequestMapping("/api/v1/aqad/complaints")
@RequiredArgsConstructor
@Tag(name = "Aqad Complaint Controller", description = "Endpoints for AQAD to manage student complaints related to courses, including viewing all complaints and updating complaint statuses with resolution notes.")
public class AqadComplaintController {

    private final StudentComplaintService complaintService;

    @GetMapping
    @PreAuthorize("hasAnyRole('AQAD', 'ADMIN')")
    @Operation(summary = "Get All Complaints", description = "Retrieves a paginated list of all student complaints.")
    public ResponseEntity<PagedResponse<ComplaintDto>> getAllComplaints(Pageable pageable) {
        return ResponseEntity.ok(complaintService.getAllComplaints(pageable));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('AQAD', 'ADMIN')")
    @Auditable(entityType = "StudentComplaint", action = AuditAction.STATE_CHANGE, entityIdExpression = "#result.id")
    @Operation(summary = "Update Complaint Status", description = "Updates the status of a complaint and records resolution notes in history.")
    public ResponseEntity<ComplaintDto> updateComplaintStatus(@PathVariable Long id,
                                                              @Valid @RequestBody UpdateComplaintStatusRequest request,
                                                              @AuthenticationPrincipal User reviewer) {
        return ResponseEntity.ok(complaintService.updateComplaintStatus(id, request, reviewer));
    }
}
