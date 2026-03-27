package uz.pdp.online_university.dto.response;

import lombok.*;
import uz.pdp.online_university.enums.MaterialType;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LectureMaterialResponse {

    private Long id;
    private Long lectureId;
    private MaterialType type;
    private String title;
    private String description;
    private boolean active;
    private Long version;
    private MaterialVersionResponse latestVersion;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
