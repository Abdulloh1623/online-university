package uz.pdp.online_university.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import uz.pdp.online_university.enums.AppealStatus;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReviewAppealRequest {

    @NotNull(message = "Appeal status is required")
    private AppealStatus status;

    @NotBlank(message = "Decision reason is required")
    private String decisionReason;
}
