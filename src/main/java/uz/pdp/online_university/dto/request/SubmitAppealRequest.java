package uz.pdp.online_university.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubmitAppealRequest {

    @NotNull(message = "Exam session ID is required")
    private UUID examSessionId;

    @NotBlank(message = "Reason text is required")
    private String reasonText;

    private String attachmentUrl;
}
