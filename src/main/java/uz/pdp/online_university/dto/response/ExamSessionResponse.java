package uz.pdp.online_university.dto.response;

import lombok.*;
import uz.pdp.online_university.enums.ExamSessionStatus;
import uz.pdp.online_university.enums.ExamType;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExamSessionResponse {

    private Long id;
    private UUID examSessionId;
    private Long studentId;
    private String studentName;
    private Long courseId;
    private ExamType examType;
    private ExamSessionStatus status;
    private LocalDateTime scheduledStart;
    private LocalDateTime scheduledEnd;
    private LocalDateTime actualStart;
    private LocalDateTime actualEnd;
    private Integer attemptNumber;
    private Integer score;
    private boolean isSuspicious;
    private String remarks;
}
