package uz.pdp.online_university.entity;

import jakarta.persistence.*;
import lombok.*;

import uz.pdp.online_university.enums.ReviewStatus;

@Entity
@Table(name = "aqad_reviews", indexes = {
        @Index(name = "idx_aqad_review_course", columnList = "course_id"),
        @Index(name = "idx_aqad_review_status", columnList = "status")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AqadReview extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewer_id")
    private User reviewer;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    @Builder.Default
    private ReviewStatus status = ReviewStatus.OPEN;

    @Column(name = "checklist_snapshot", columnDefinition = "TEXT")
    private String checklistSnapshot;

    @Column(name = "closed_at")
    private java.time.LocalDateTime closedAt;
}
