package uz.pdp.online_university.entity;

import jakarta.persistence.*;
import lombok.*;
import uz.pdp.online_university.enums.LectureStatus;

@Entity
@Table(name = "lectures", indexes = {
        @Index(name = "idx_lecture_module", columnList = "module_id"),
        @Index(name = "idx_lecture_order", columnList = "module_id, order_index")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Lecture extends BaseEntity {

    @Column(name = "module_id", nullable = false)
    private Long moduleId;

    @Column(name = "title", nullable = false, length = 255)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "order_index", nullable = false)
    private Integer orderIndex;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    @Builder.Default
    private LectureStatus status = LectureStatus.DRAFT;

    @Version
    @Column(name = "version")
    private Long version;
}
