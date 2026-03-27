package uz.pdp.online_university.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import uz.pdp.online_university.annotation.Auditable;
import uz.pdp.online_university.dto.request.AddAqadCommentRequest;
import uz.pdp.online_university.dto.request.SubmitDecisionRequest;
import uz.pdp.online_university.dto.response.AqadReviewCommentDto;
import uz.pdp.online_university.dto.response.AqadReviewDto;
import uz.pdp.online_university.entity.User;
import uz.pdp.online_university.enums.AuditAction;
import uz.pdp.online_university.service.AqadReviewService;
import io.swagger.v3.oas.annotations.Operation;

import java.util.List;

@RestController
@RequestMapping("/api/v1/aqad")
@RequiredArgsConstructor
@Tag(name = "Aqad Review Controller", description = "Endpoints for managing the AQAD course review process, including review initiation, comment management, and decision submission.")
public class AqadReviewController {

    private final AqadReviewService aqadReviewService;

    @PostMapping("/courses/{courseId}/start-review")
    @PreAuthorize("hasRole('TEACHER')")
    @Auditable(entityType = "AqadReview", action = AuditAction.STATE_CHANGE, entityIdExpression = "#result.id")
    @Operation(summary = "Start Course Review", description = "Submits a drafted course for AQAD quality review.")
    public ResponseEntity<AqadReviewDto> startReview(@PathVariable Long courseId,
                                                     @AuthenticationPrincipal User teacher) {
        return ResponseEntity.ok(aqadReviewService.startReview(courseId, teacher));
    }

    @GetMapping("/reviews/queue")
    @PreAuthorize("hasAnyRole('AQAD', 'ADMIN')")
    @Operation(summary = "Get Review Queue", description = "Retrieves a paginated list of all active course reviews pending AQAD action.")
    public ResponseEntity<Page<AqadReviewDto>> getReviewQueue(Pageable pageable) {
        return ResponseEntity.ok(aqadReviewService.getReviewQueue(pageable));
    }

    @GetMapping("/reviews/{id}")
    @PreAuthorize("hasAnyRole('AQAD', 'ADMIN', 'TEACHER')")
    @Operation(summary = "Get Review Details", description = "Retrieves the full details of a specific course review.")
    public ResponseEntity<AqadReviewDto> getReview(@PathVariable Long id,
                                                   @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(aqadReviewService.getReview(id, user));
    }

    @GetMapping("/reviews/{id}/comments")
    @PreAuthorize("hasAnyRole('AQAD', 'ADMIN', 'TEACHER')")
    @Operation(summary = "Get Review Comments", description = "Retrieves all comments for a specific review. Visibility is filtered based on the requester's role.")
    public ResponseEntity<List<AqadReviewCommentDto>> getReviewComments(@PathVariable Long id,
                                                                        @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(aqadReviewService.getReviewComments(id, user));
    }

    @PostMapping("/reviews/{id}/comments")
    @PreAuthorize("hasAnyRole('AQAD', 'ADMIN', 'TEACHER')")
    @Auditable(entityType = "AqadReviewComment", action = AuditAction.CREATE, entityIdExpression = "#result.id")
    @Operation(summary = "Add Review Comment", description = "Adds a new comment to an active course review.")
    public ResponseEntity<AqadReviewCommentDto> addComment(@PathVariable Long id,
                                                           @Valid @RequestBody AddAqadCommentRequest request,
                                                           @AuthenticationPrincipal User author) {
        return ResponseEntity.ok(aqadReviewService.addComment(id, request, author));
    }

    @PostMapping("/reviews/{id}/decisions")
    @PreAuthorize("hasAnyRole('AQAD', 'ADMIN')")
    @Auditable(entityType = "AqadReview", action = AuditAction.STATE_CHANGE, entityIdExpression = "#result.id")
    @Operation(summary = "Submit Course Review Decision", description = "Submits a structured decision (Approve, Reject, or Conditional Approval) with enforced conditions, reason, and checklist.")
    public ResponseEntity<AqadReviewDto> submitDecision(@PathVariable Long id,
                                                        @Valid @RequestBody SubmitDecisionRequest request,
                                                        @AuthenticationPrincipal User reviewer) {
        return ResponseEntity.ok(aqadReviewService.submitDecision(id, request, reviewer));
    }
}
