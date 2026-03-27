package uz.pdp.online_university.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.*;
import uz.pdp.online_university.enums.ExamSessionStatus;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateExamSessionStatusRequest {

    @NotNull(message = "New status is required")
    private ExamSessionStatus status;

    private String reason;

    private Integer score;

    private Integer maxScore;
}
