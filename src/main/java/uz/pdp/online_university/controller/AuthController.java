package uz.pdp.online_university.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uz.pdp.online_university.dto.request.*;
import uz.pdp.online_university.dto.response.AuthResponse;
import uz.pdp.online_university.dto.response.MessageResponse;
import uz.pdp.online_university.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import uz.pdp.online_university.annotation.Auditable;
import uz.pdp.online_university.enums.AuditAction;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Auth Controller", description = "Endpoints for user authentication and registration, including account creation, email verification, login, and token refresh.")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @Auditable(entityType = "User", action = AuditAction.CREATE, entityIdExpression = "#request.email")
    @Operation(summary = "User Registration", description = "Registers a new user account.")
    public ResponseEntity<MessageResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/verify-email")
    @Operation(summary = "Verify Email", description = "Verifies a user's email address using an OTP.")
    public ResponseEntity<MessageResponse> verifyEmail(@Valid @RequestBody VerifyEmailRequest request) {
        return ResponseEntity.ok(authService.verifyEmail(request));
    }

    @PostMapping("/resend-otp")
    @Operation(summary = "Resend OTP", description = "Resends the verification OTP to the user's email address.")
    public ResponseEntity<MessageResponse> resendOtp(@Valid @RequestBody ResendOtpRequest request) {
        return ResponseEntity.ok(authService.resendOtp(request));
    }

    @PostMapping("/login")
    @Auditable(entityType = "User", action = AuditAction.LOGIN, entityIdExpression = "#result.body.user.id")
    @Operation(summary = "User Login", description = "Authenticates a user and returns JWT access and refresh tokens.")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Refresh Token", description = "Obtains a new access token using a valid refresh token.")
    public ResponseEntity<AuthResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return ResponseEntity.ok(authService.refresh(request));
    }
}
