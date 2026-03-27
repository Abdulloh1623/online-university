package uz.pdp.online_university.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "material_versions", indexes = {
        @Index(name = "idx_version_material", columnList = "material_id"),
        @Index(name = "idx_version_number", columnList = "material_id, version_number")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MaterialVersion extends BaseEntity {

    @Column(name = "material_id", nullable = false)
    private Long materialId;

    @Column(name = "storage_key_or_url", nullable = false, columnDefinition = "TEXT")
    private String storageKeyOrUrl;

    @Column(name = "version_number", nullable = false)
    private Integer versionNumber;

    @Column(name = "is_major_change", nullable = false)
    @Builder.Default
    private boolean majorChange = false;

    @Column(name = "uploaded_by", nullable = false)
    private Long uploadedBy;

    @Column(name = "uploaded_at", nullable = false)
    private LocalDateTime uploadedAt;

    @Version
    @Column(name = "entity_version")
    private Long entityVersion;
}
