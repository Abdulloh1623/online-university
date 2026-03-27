package uz.pdp.online_university.dto.response;

import lombok.*;
import uz.pdp.online_university.enums.LectureStatus;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LectureResponse {

    private Long id;
    private Long moduleId;
    private String title;
    private String description;
    private Integer orderIndex;
    private LectureStatus status;
    private Long version;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
