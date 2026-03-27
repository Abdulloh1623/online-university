package uz.pdp.online_university.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import uz.pdp.online_university.enums.DocumentStatus;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateDocumentStatusRequest {

    @NotNull(message = "Document status is required")
    private DocumentStatus status;
    
    private String feedback;
}
