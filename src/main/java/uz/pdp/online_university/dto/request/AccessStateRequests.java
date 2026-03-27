package uz.pdp.online_university.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

public class AccessStateRequests {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Request to suspend user access")
    public static class SuspendRequest {
        @NotBlank(message = "Reason code is required")
        @Schema(description = "Short machine-readable reason code", example = "POLICY_VIOLATION")
        private String reasonCode;
        
        @Schema(description = "Detailed human-readable reason", example = "User violated platform terms of service regarding academic integrity")
        private String reasonText;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Request to block user due to financial debt")
    public static class DebtBlockRequest {
        @NotBlank(message = "Reason code is required")
        @Schema(description = "Short machine-readable reason code", example = "UNPAID_TUITION")
        private String reasonCode;
        
        @Schema(description = "The amount of debt", example = "1500.00")
        private Double amount;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Request to apply a temporary access override")
    public static class OverrideRequest {
        @NotBlank(message = "Reason is required")
        @Schema(description = "Reason for the override", example = "Student needs access for final exam during payment grace period")
        private String reason;
        
        @NotNull(message = "Expiry is required")
        @Future(message = "Expiry must be in the future")
        @Schema(description = "Timestamp when the override expires")
        private Instant expiry;
        
        @NotBlank(message = "Scope is required")
        @Schema(description = "The scope of the override (e.g. FULL, LIMITED_EXAMS)", example = "FULL")
        private String scope;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Request to block user due to fraud suspicion")
    public static class FraudBlockRequest {
        @NotBlank(message = "Reason code is required")
        @Schema(description = "Short machine-readable reason code", example = "SUSPICIOUS_LOGIN")
        private String reasonCode;
    }
}
