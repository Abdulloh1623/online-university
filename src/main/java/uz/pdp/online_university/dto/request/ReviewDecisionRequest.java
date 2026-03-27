package uz.pdp.online_university.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReviewDecisionRequest {

    private String optionalNotes;

    @Valid
    @NotNull(message = "Checklist is required")
    private AqadChecklistDto checklist;
}
