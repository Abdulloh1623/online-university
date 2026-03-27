package uz.pdp.online_university.dto.response;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MaterialVersionResponse {

    private Long id;
    private Long materialId;
    private String storageKeyOrUrl;
    private Integer versionNumber;
    private boolean majorChange;
    private Long uploadedBy;
    private LocalDateTime uploadedAt;
}
