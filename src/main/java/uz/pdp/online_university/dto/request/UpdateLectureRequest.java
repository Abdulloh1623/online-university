package uz.pdp.online_university.dto.request;

import jakarta.validation.constraints.Size;
import lombok.*;
import uz.pdp.online_university.enums.LectureStatus;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateLectureRequest {

    @Size(max = 255, message = "Title must not exceed 255 characters")
    private String title;

    private String description;

    private LectureStatus status;

    private Long version;
}
