package uz.pdp.online_university.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import uz.pdp.online_university.dto.request.AccessStateRequests.*;
import uz.pdp.online_university.dto.response.MessageResponse;
import uz.pdp.online_university.service.AccessManagerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import uz.pdp.online_university.annotation.Auditable;
import uz.pdp.online_university.enums.AuditAction;

@RestController
@RequestMapping("/api")
@Tag(name = "Access Manager", description = "Endpoints for managing user access states (Active, Blocked, Suspended, Override)")
@RequiredArgsConstructor
public class AccessManagerController {

    private final AccessManagerService accessManagerService;

    @PostMapping("/admin/users/{id}/suspend")
    @PreAuthorize("hasRole('ADMIN')")
    @Auditable(entityType = "User", action = AuditAction.STATE_CHANGE, entityIdExpression = "#id")
    @Operation(summary = "Suspend user by Admin", description = "Sets user state to SUSPENDED_BY_ADMIN. Requires Admin role.")
    @ApiResponse(responseCode = "200", description = "User successfully suspended")
    public ResponseEntity<MessageResponse> suspendByAdmin(
            @PathVariable Long id,
            @Valid @RequestBody SuspendRequest request) {
        
        accessManagerService.suspendByAdmin(id, request);
        return ResponseEntity.ok(new MessageResponse("User suspended by admin"));
    }

    @PostMapping("/finance/users/{id}/block-debt")
    @PreAuthorize("hasRole('FINANCE')")
    @Auditable(entityType = "User", action = AuditAction.STATE_CHANGE, entityIdExpression = "#id")
    @Operation(summary = "Block user by Debt", description = "Sets user state to BLOCKED_BY_DEBT. Requires Finance role.")
    @ApiResponse(responseCode = "200", description = "User successfully blocked due to debt")
    public ResponseEntity<MessageResponse> blockByDebt(
            @PathVariable Long id,
            @Valid @RequestBody DebtBlockRequest request) {
        
        accessManagerService.blockByDebt(id, request);
        return ResponseEntity.ok(new MessageResponse("User blocked due to debt"));
    }

    @PostMapping("/academic/users/{id}/override")
    @PreAuthorize("hasRole('ACADEMIC_DEPARTMENT')")
    @Auditable(entityType = "User", action = AuditAction.STATE_CHANGE, entityIdExpression = "#id")
    @Operation(summary = "Override user access", description = "Temporarily restores access for a blocked user. Requires Academic Department role.")
    @ApiResponse(responseCode = "200", description = "Access override successfully applied")
    public ResponseEntity<MessageResponse> overrideAccess(
            @PathVariable Long id,
            @Valid @RequestBody OverrideRequest request) {
        
        accessManagerService.overrideAccess(id, request);
        return ResponseEntity.ok(new MessageResponse("Access override applied"));
    }

    @PostMapping("/security/users/{id}/block-fraud")
    @PreAuthorize("hasRole('ADMIN') or hasRole('IT_OPERATIONS')")
    @Auditable(entityType = "User", action = AuditAction.STATE_CHANGE, entityIdExpression = "#id")
    @Operation(summary = "Block user by Fraud", description = "Sets user state to BLOCKED_BY_FRAUD. Requires Admin or IT Operations role.")
    @ApiResponse(responseCode = "200", description = "User successfully blocked due to fraud")
    public ResponseEntity<MessageResponse> blockByFraud(
            @PathVariable Long id,
            @Valid @RequestBody FraudBlockRequest request) {
        
        accessManagerService.blockByFraud(id, request);
        return ResponseEntity.ok(new MessageResponse("User blocked due to fraud"));
    }

    @PostMapping("/admin/users/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    @Auditable(entityType = "User", action = AuditAction.STATE_CHANGE, entityIdExpression = "#id")
    @Operation(summary = "Restore user access", description = "Sets user state back to ACTIVE. Requires Admin role.")
    @ApiResponse(responseCode = "200", description = "User access successfully restored to Active")
    public ResponseEntity<MessageResponse> activate(
            @PathVariable Long id) {
        
        accessManagerService.activate(id);
        return ResponseEntity.ok(new MessageResponse("User access restored to ACTIVE"));
    }
}
