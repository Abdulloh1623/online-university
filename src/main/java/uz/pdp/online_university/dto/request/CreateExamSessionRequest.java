package uz.pdp.online_university.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.*;
import uz.pdp.online_university.enums.ExamType;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateExamSessionRequest {

    @NotNull(message = "Student ID is required")
    private Long studentId;

    private Long courseId;

    @NotNull(message = "Exam type is required")
    private ExamType examType;

    private LocalDateTime scheduledStart;
    private LocalDateTime scheduledEnd;
    private Long slotId;
    
    private String proctoringProvider;
}
