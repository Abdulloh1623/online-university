package uz.pdp.online_university.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import uz.pdp.online_university.enums.MaterialType;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateMaterialRequest {

    @NotNull(message = "Material type is required")
    private MaterialType type;

    @NotBlank(message = "Material title is required")
    @Size(max = 255, message = "Title must not exceed 255 characters")
    private String title;

    private String description;

    @NotBlank(message = "Storage key or URL is required")
    private String storageKeyOrUrl;
}
