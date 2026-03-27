package uz.pdp.online_university.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import uz.pdp.online_university.dto.request.*;
import uz.pdp.online_university.dto.request.UpdateUserRoleRequest;
import uz.pdp.online_university.dto.response.*;
import uz.pdp.online_university.enums.RoleName;
import uz.pdp.online_university.enums.UserStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import uz.pdp.online_university.annotation.Auditable;
import uz.pdp.online_university.enums.AuditAction;
import uz.pdp.online_university.service.RbacService;
import uz.pdp.online_university.service.UserService;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Tag(name = "Admin Controller", description = "Endpoints for administrative user and RBAC management, including user creation, role assignments, status updates, and retrieval of RBAC matrices and permissions.")
public class AdminController {

    private final UserService userService;
    private final RbacService rbacService;

    @GetMapping("/rbac/matrix")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get RBAC Matrix", description = "Retrieves the Role-Based Access Control matrix containing roles and their assigned permissions.")
    public ResponseEntity<RbacMatrixResponse> getMatrix() {
        return ResponseEntity.ok(rbacService.getMatrix());
    }

    @GetMapping("/rbac/roles")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get All Roles", description = "Retrieves a list of all available roles in the system.")
    public ResponseEntity<List<RoleResponse>> getRoles() {
        return ResponseEntity.ok(rbacService.getAllRoles());
    }

    @GetMapping("/rbac/permissions")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get All Permissions", description = "Retrieves a list of all available permissions, optionally filtered by module.")
    public ResponseEntity<List<PermissionResponse>> getPermissions(
            @RequestParam(required = false) String module) {

        if (module != null && !module.isBlank()) {
            return ResponseEntity.ok(rbacService.getPermissionsByModule(module));
        }
        return ResponseEntity.ok(rbacService.getAllPermissions());
    }

    @PostMapping("/users")
    @PreAuthorize("hasAuthority('user.create')")
    @Auditable(entityType = "User", action = AuditAction.CREATE, entityIdExpression = "#result.id")
    @Operation(summary = "Create User", description = "Creates a new user account in the system.")
    public ResponseEntity<UserDetailResponse> createUser(
            @Valid @RequestBody CreateUserRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED).body(userService.createUser(request));
    }

    @GetMapping("/users/{userId}")
    @PreAuthorize("hasAuthority('user.read')")
    @Operation(summary = "Get User by ID", description = "Retrieves detailed information of a specific user by their ID.")
    public ResponseEntity<UserDetailResponse> getUser(@PathVariable Long userId) {

        return ResponseEntity.ok(userService.getUserById(userId));
    }

    @GetMapping("/users")
    @PreAuthorize("hasAuthority('user.read')")
    @Operation(summary = "Get All Users", description = "Retrieves a paginated list of users with optional filtering and sorting.")
    public ResponseEntity<PagedResponse<UserDetailResponse>> getUsers(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) UserStatus status,
            @RequestParam(required = false) RoleName role,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);

        return ResponseEntity.ok(userService.getUsers(search, status, role, pageable));
    }

    @PutMapping("/users/{userId}")
    @PreAuthorize("hasAuthority('user.update')")
    @Auditable(entityType = "User", action = AuditAction.UPDATE, entityIdExpression = "#userId")
    @Operation(summary = "Update User", description = "Updates the information of an existing user.")
    public ResponseEntity<UserDetailResponse> updateUser(
            @PathVariable Long userId,
            @Valid @RequestBody UpdateUserRequest request) {

        return ResponseEntity.ok(userService.updateUser(userId, request));
    }

    @PutMapping("/users/{userId}/roles")
    @PreAuthorize("hasAuthority('user.role.assign')")
    @Auditable(entityType = "User", action = AuditAction.UPDATE, entityIdExpression = "#userId")
    @Operation(summary = "Assign Multiple Roles to User", description = "Updates and assigns multiple roles to a user.")
    public ResponseEntity<UserDetailResponse> updateUserRoles(
            @PathVariable Long userId,
            @Valid @RequestBody UpdateUserRolesRequest request) {

        return ResponseEntity.ok(userService.updateUserRoles(userId, request));
    }

    @PatchMapping("/users/{userId}/role")
    @PreAuthorize("hasAuthority('user.role.assign')")
    @Auditable(entityType = "User", action = AuditAction.UPDATE, entityIdExpression = "#userId")
    @Operation(summary = "Update single user role", description = "Replaces all current user roles with a single new role. Useful for transitions like Applicant to Student.")
    @ApiResponse(responseCode = "200", description = "User role successfully updated")
    public ResponseEntity<UserDetailResponse> updateUserRole(
            @PathVariable Long userId,
            @Valid @RequestBody UpdateUserRoleRequest request) {

        return ResponseEntity.ok(userService.updateUserRole(userId, request));
    }

    @PatchMapping("/users/{userId}/status")
    @PreAuthorize("hasAuthority('user.deactivate')")
    @Auditable(entityType = "User", action = AuditAction.STATE_CHANGE, entityIdExpression = "#userId")
    @Operation(summary = "Update User Status", description = "Updates the active status (e.g., ACTIVE, INACTIVE, SUSPENDED) of a user.")
    public ResponseEntity<UserDetailResponse> updateUserStatus(
            @PathVariable Long userId,
            @Valid @RequestBody UpdateUserStatusRequest request) {

        return ResponseEntity.ok(userService.updateUserStatus(userId, request));
    }

    @PatchMapping("/users/{userId}/access-state")
    @PreAuthorize("hasAuthority('user.deactivate')")
    @Auditable(entityType = "User", action = AuditAction.STATE_CHANGE, entityIdExpression = "#userId")
    @Operation(summary = "Update Access State", description = "Updates the access state and restrictions of a user.")
    public ResponseEntity<UserDetailResponse> updateAccessState(
            @PathVariable Long userId,
            @Valid @RequestBody UpdateAccessStateRequest request) {

        return ResponseEntity.ok(userService.updateAccessState(userId, request));
    }

    @PostMapping("/users/{userId}/terminate-sessions")
    @PreAuthorize("hasAuthority('user.session.terminate')")
    @Auditable(entityType = "User", action = AuditAction.STATE_CHANGE, entityIdExpression = "#userId")
    @Operation(summary = "Terminate User Sessions", description = "Terminates all active sessions for a specific user.")
    public ResponseEntity<MessageResponse> terminateSessions(@PathVariable Long userId) {

        return ResponseEntity.ok(userService.terminateSessions(userId));
    }
}
