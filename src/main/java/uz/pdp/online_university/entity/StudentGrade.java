package uz.pdp.online_university.entity;

import jakarta.persistence.*;
import lombok.*;
import uz.pdp.online_university.enums.GradeStatus;

@Entity
@Table(name = "student_grades", uniqueConstraints = {
    @UniqueConstraint(name = "uq_student_course_grade", columnNames = {"student_id", "course_id"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentGrade extends BaseEntity {

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "course_id", nullable = false)
    private Long courseId;

    @Column(name = "final_score")
    private Integer finalScore;

    @Column(name = "grade_letter", length = 5)
    private String gradeLetter;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private GradeStatus status = GradeStatus.IN_PROGRESS;
}
