package uz.pdp.online_university.entity;

import jakarta.persistence.*;
import lombok.*;
import uz.pdp.online_university.enums.StudentProgramStatus;

import java.time.Instant;

@Entity
@Table(name = "student_programs", indexes = {
        @Index(name = "idx_student_prog_student", columnList = "student_id"),
        @Index(name = "idx_student_prog_program", columnList = "program_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentProgram extends BaseEntity {

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "program_id", nullable = false)
    private Long programId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    @Builder.Default
    private StudentProgramStatus status = StudentProgramStatus.ACTIVE;

    @Column(name = "joined_at", nullable = false)
    private Instant joinedAt;

    @Column(name = "changed_by")
    private Long changedBy;

    @Column(name = "change_reason", columnDefinition = "TEXT")
    private String changeReason;
}
