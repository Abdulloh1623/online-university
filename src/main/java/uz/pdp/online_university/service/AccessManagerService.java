package uz.pdp.online_university.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.pdp.online_university.audit.AuditLogService;
import uz.pdp.online_university.dto.request.AccessStateRequests.DebtBlockRequest;
import uz.pdp.online_university.dto.request.AccessStateRequests.FraudBlockRequest;
import uz.pdp.online_university.dto.request.AccessStateRequests.OverrideRequest;
import uz.pdp.online_university.dto.request.AccessStateRequests.SuspendRequest;
import uz.pdp.online_university.entity.User;
import uz.pdp.online_university.enums.AccessState;
import uz.pdp.online_university.enums.AuditAction;
import uz.pdp.online_university.exception.ResourceNotFoundException;
import uz.pdp.online_university.repository.UserRepository;
import uz.pdp.online_university.security.CustomUserDetails;

import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class AccessManagerService {

    private final UserRepository userRepository;
    private final AuditLogService auditLogService;

    @Transactional
    public void suspendByAdmin(Long userId, SuspendRequest request) {
        updateState(userId, AccessState.SUSPENDED_BY_ADMIN, request.getReasonCode(), null, null);
    }

    @Transactional
    public void blockByDebt(Long userId, DebtBlockRequest request) {
        updateState(userId, AccessState.BLOCKED_BY_DEBT, request.getReasonCode(), null, null);
    }

    @Transactional
    public void blockByFraud(Long userId, FraudBlockRequest request) {
        updateState(userId, AccessState.BLOCKED_BY_FRAUD, request.getReasonCode(), null, null);
    }

    @Transactional
    public void overrideAccess(Long userId, OverrideRequest request) {
        updateState(userId, AccessState.TEMPORARY_OVERRIDE, "OVERRIDE", request.getExpiry(), request.getScope());
    }

    @Transactional
    public void activate(Long userId) {
        updateState(userId, AccessState.ACTIVE, "RESTORED", null, null);
    }

    @SuppressWarnings("unused")
    public boolean isAccessAllowed(User user) {
        AccessState state = user.getAccessState();

        if (state == AccessState.ACTIVE) {
            return true;
        }

        if (state == AccessState.BLOCKED_BY_FRAUD || state == AccessState.SUSPENDED_BY_ADMIN) {
            return false;
        }

        if (state == AccessState.BLOCKED_BY_DEBT) {
            // Check if there is a valid (non-expired) override
            // Note: If the current state IS TEMPORARY_OVERRIDE, it means it's ALREADY an override.
            // But if it's BLOCKED_BY_DEBT, we need to know if there WAS an override.
            // Wait, the requirements say "TemporaryOverride works until expiry then auto-reverts".
            // This suggests TEMPORARY_OVERRIDE is a state itself.
            return false; 
        }

        if (state == AccessState.TEMPORARY_OVERRIDE) {
            return user.getAccessExpiry() != null && user.getAccessExpiry().isAfter(Instant.now());
            // If expired, treat as blocked (or we should have a background task to revert)
        }

        return false;
    }

    private void updateState(Long userId, AccessState newState, String reasonCode, Instant expiry, String scope) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        AccessState oldState = user.getAccessState();
        String beforeSnapshot = String.format("{\"state\":\"%s\"}", oldState);
        
        user.setAccessState(newState);
        user.setAccessReasonCode(reasonCode);
        user.setAccessExpiry(expiry);
        user.setAccessScope(scope);
        user.setAccessUpdatedBy(getCurrentUserId());
        
        // Force session termination if blocking
        if (newState != AccessState.ACTIVE && newState != AccessState.TEMPORARY_OVERRIDE) {
            user.incrementTokenVersion();
        }

        userRepository.save(user);

        String afterSnapshot = String.format("{\"state\":\"%s\", \"reason\":\"%s\", \"expiry\":\"%s\", \"scope\":\"%s\"}", 
                newState, reasonCode, expiry, scope);

        auditLogService.logAsync(
                getCurrentUserId(),
                null, // roles will be picked up from context if available
                "UserAccess",
                user.getId().toString(),
                AuditAction.STATE_CHANGE,
                beforeSnapshot,
                afterSnapshot
        );

        log.info("Access state changed for user {}: {} -> {} (Reason: {})", 
                userId, oldState, newState, reasonCode);
    }

    private Long getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof CustomUserDetails) {
            return ((CustomUserDetails) auth.getPrincipal()).getId();
        }
        return null;
    }
}
