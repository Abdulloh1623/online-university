package uz.pdp.online_university.dto.response;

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
public class AqadDecisionDto {
    private Long id;
    private DecisionType decisionType;
    private String reasonCode;
    private String notes;
    private List<String> conditions;
    private LocalDateTime deadline;
    private boolean adminOverride;
    private LocalDateTime createdAt;
}
