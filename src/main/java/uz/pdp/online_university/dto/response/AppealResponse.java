package uz.pdp.online_university.dto.response;

import lombok.*;
import uz.pdp.online_university.enums.AppealStatus;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppealResponse {
    private Long id;
    private UUID examSessionId;
    private Long studentId;
    private String reasonText;
    private AppealStatus status;
    private String decisionReason;
    private String reviewerName;
    private LocalDateTime reviewedAt;
    private String attachmentUrl;
    private LocalDateTime createdAt;
}
