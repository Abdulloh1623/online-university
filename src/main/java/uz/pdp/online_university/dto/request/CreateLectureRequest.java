package uz.pdp.online_university.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateLectureRequest {

    @NotBlank(message = "Lecture title is required")
    @Size(max = 255, message = "Title must not exceed 255 characters")
    private String title;

    private String description;
}
