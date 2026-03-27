package uz.pdp.online_university.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import uz.pdp.online_university.enums.ComplaintCategory;
import uz.pdp.online_university.enums.ComplaintStatus;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComplaintDto {
    private Long id;
    private Long studentId; // Could be null if anonymous for non-admins
    private String studentName; // Could be anonymous
    private Long courseId;
    private String courseTitle;
    private Long lectureId;
    private ComplaintCategory category;
    private String description;
    private ComplaintStatus status;
    private boolean isAnonymous;
    private List<String> attachments;
    private String resolutionNotes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
