package uz.pdp.online_university.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReplaceMaterialRequest {

    @NotBlank(message = "New storage key or URL is required")
    private String storageKeyOrUrl;

    private Long version;
}
