package uz.pdp.online_university.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import uz.pdp.online_university.enums.DecisionType;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubmitDecisionRequest {

    @NotNull(message = "Decision mode is required")
    private DecisionType decisionType;

    @NotNull(message = "Reason code is required")
    private String reasonCode;

    private String notes;

    private List<String> conditions;

    private LocalDateTime deadline;

    @Valid
    @NotNull(message = "Checklist is required")
    private AqadChecklistDto checklist;
}
