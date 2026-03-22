package uz.pdp.online_university.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChangeProgramRequest {
    @NotNull(message = "New program ID is required")
    private Long newProgramId;

    @NotBlank(message = "Reason for program change is required")
    private String reason;
}
